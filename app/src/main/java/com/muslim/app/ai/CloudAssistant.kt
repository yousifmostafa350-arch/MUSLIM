package com.muslim.app.ai

import com.muslim.app.data.EventDraft
import com.muslim.app.data.NoteDraft
import com.muslim.app.data.PlannerEventEntity
import com.muslim.app.data.PlannerValidation
import com.muslim.app.data.ProjectEntity
import com.muslim.app.data.TaskEntity
import com.muslim.app.data.TaskDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AiConfig(
    val baseUrl: String,
    val model: String,
    val apiKey: String,
    val enabled: Boolean
) {
    val isUsable: Boolean get() = enabled && baseUrl.startsWith("http") && model.isNotBlank()
}

data class AiMessage(val role: String, val content: String)

data class ProposedAction(
    val type: String,
    val args: Map<String, String>
) {
    val isDestructive: Boolean get() = type == "delete_task"
}

data class CloudReply(val reply: String, val action: ProposedAction?)

class AssistantException(message: String) : Exception(message)

object CloudAssistant {
    private val allowedActions = setOf("create_task", "complete_task", "create_project", "create_event", "create_note", "delete_task")

    fun buildSystemPrompt(arabic: Boolean, context: String): String {
        val language = if (arabic) "Arabic (Egyptian-friendly Modern Standard Arabic)" else "English"
        return """
You are MUSLIM's personal assistant inside the MUSLIM life OS. Reply in $language.
Use only the provided app data. Never invent tasks, events, notes, or completed actions.
If the user asks you to perform an action, return ONLY a JSON object (no markdown) with this shape:
{"reply":"short confirmation or answer","action":"none|create_task|complete_task|create_project|create_event|create_note|delete_task","arguments":{}}
Action arguments:
- create_task: {"title":"...","description":"...","due_at":"YYYY-MM-DD HH:mm or empty","priority":"0|1|2"}
- complete_task: {"query":"task title or phrase"}
- create_project: {"title":"...","description":"..."}
- create_event: {"title":"...","starts_at":"YYYY-MM-DD HH:mm","description":"..."}
- create_note: {"title":"...","content":"..."}
- delete_task: {"query":"task title or phrase"}
If no action is needed use "action":"none" and explain in "reply". Keep replies concise and practical.
For delete_task always explain what will be deleted; the app asks the user for confirmation before executing.
Current app data:
$context
""".trimIndent()
    }

    fun buildContext(
        now: Long,
        tasks: List<TaskEntity>,
        projects: List<ProjectEntity>,
        notes: List<com.muslim.app.data.NoteEntity>,
        events: List<PlannerEventEntity>,
        habits: List<com.muslim.app.data.HabitEntity>,
        nowArabic: Boolean = false
    ): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("Now: ${format.format(Date(now))} (device local time)")
        sb.appendLine("Tasks:")
        tasks.take(40).forEach { task ->
            sb.append("- [${if (task.isCompleted) "done" else "open"}] #${task.id} ${task.title}")
            if (task.dueAt != null) sb.append(" | due ${format.format(Date(task.dueAt))}")
            sb.append(" | priority ${task.priority}")
            if (task.projectId != null) sb.append(" | project ${task.projectId}")
            sb.appendLine()
        }
        if (tasks.isEmpty()) sb.appendLine("- none")
        sb.appendLine("Projects:")
        projects.take(20).forEach { p -> sb.appendLine("- #${p.id} ${p.title} (${p.status})") }
        if (projects.isEmpty()) sb.appendLine("- none")
        sb.appendLine("Notes (titles):")
        notes.filter { !it.title.startsWith("[DAILY REVIEW]") && !it.title.startsWith("[WEEKLY REVIEW]") }.take(20)
            .forEach { n -> sb.appendLine("- ${n.title}") }
        sb.appendLine("Events:")
        events.take(20).forEach { e -> sb.appendLine("- ${e.title} at ${format.format(Date(e.startsAt))}") }
        if (events.isEmpty()) sb.appendLine("- none")
        sb.appendLine("Habits:")
        habits.take(20).forEach { h -> sb.appendLine("- ${h.title} (weekly target ${h.weeklyTarget})") }
        if (habits.isEmpty()) sb.appendLine("- none")
        return sb.toString()
    }

    suspend fun complete(
        config: AiConfig,
        systemPrompt: String,
        messages: List<AiMessage>,
        arabic: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!config.isUsable) throw AssistantException(if (arabic) "إعدادات الذكاء الاصطناعي غير مكتملة." else "AI settings are incomplete.")
            val endpoint = config.baseUrl.trimEnd('/') + "/chat/completions"
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 45_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (config.apiKey.isNotBlank()) setRequestProperty("Authorization", "Bearer ${config.apiKey}")
            }
            val payload = JSONObject().apply {
                put("model", config.model)
                put("temperature", 0.2)
                put("max_tokens", 600)
                put("messages", JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemPrompt))
                    messages.takeLast(12).forEach { message ->
                        put(JSONObject().put("role", message.role).put("content", message.content))
                    }
                })
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (code !in 200..299) {
                val message = when (code) {
                    401, 403 -> if (arabic) "المفتاح غير صالح أو غير مصرح له (HTTP $code)." else "API key is invalid or unauthorized (HTTP $code)."
                    404 -> if (arabic) "رابط الخدمة أو اسم الموديل غير صحيح (HTTP 404)." else "Provider URL or model was not found (HTTP 404)."
                    429 -> if (arabic) "تم تجاوز حد الطلبات (HTTP 429). جرّب بعد قليل." else "Rate limit reached (HTTP 429). Try again shortly."
                    else -> if (arabic) "فشل الطلب إلى مزود الذكاء الاصطناعي (HTTP $code)." else "AI provider request failed (HTTP $code)."
                }
                throw AssistantException(message)
            }
            val content = JSONObject(raw).optJSONArray("choices")?.optJSONObject(0)
                ?.optJSONObject("message")?.optString("content").orEmpty()
            if (content.isBlank()) throw AssistantException(if (arabic) "رد المزود فارغ." else "The provider returned an empty response.")
            content
        }.recoverCatching { error ->
            if (error is AssistantException) throw error
            throw AssistantException(if (arabic) "تعذر الاتصال بمزود الذكاء الاصطناعي. راجع الإنترنت والإعدادات." else "Could not reach the AI provider. Check your connection and settings.")
        }
    }

    fun parseReply(content: String, arabic: Boolean = true): CloudReply {
        val start = content.indexOf('{')
        val end = content.lastIndexOf('}')
        if (start < 0 || end <= start) return CloudReply(content.trim(), null)
        val json = runCatching { JSONObject(content.substring(start, end + 1)) }.getOrNull()
            ?: return CloudReply(content.trim(), null)
        val reply = json.optString("reply").trim().ifEmpty { content.trim() }
        val actionName = json.optString("action").trim().lowercase(Locale.ROOT)
        if (actionName !in allowedActions) return CloudReply(reply, null)
        val argsJson = json.optJSONObject("arguments") ?: JSONObject()
        val raw = argsJson.keys().asSequence().associateWith { argsJson.optString(it).trim() }
        val action = buildAction(actionName, raw) ?: return CloudReply(reply, null)
        return CloudReply(reply, action)
    }

    fun buildAction(type: String, raw: Map<String, String>): ProposedAction? {
        fun clean(key: String, max: Int = 140): String = raw[key].orEmpty().trim().take(max)
        return when (type) {
            "create_task" -> {
                val title = clean("title")
                if (title.isEmpty()) return null
                val due = clean("due_at", 20)
                val dueAt = if (due.isBlank()) "" else PlannerValidation.parseDateTime(due)?.toString() ?: return null
                val priority = clean("priority", 1).toIntOrNull()?.coerceIn(0, 2) ?: 1
                ProposedAction(type, mapOf(
                    "title" to title,
                    "description" to clean("description", 500),
                    "dueAt" to dueAt,
                    "priority" to priority.toString()
                ))
            }
            "complete_task", "delete_task" -> {
                val query = clean("query")
                if (query.isEmpty()) return null
                ProposedAction(type, mapOf("query" to query))
            }
            "create_project" -> {
                val title = clean("title")
                if (title.isEmpty()) return null
                ProposedAction(type, mapOf("title" to title, "description" to clean("description", 500)))
            }
            "create_event" -> {
                val title = clean("title")
                val starts = PlannerValidation.parseDateTime(clean("starts_at", 20))
                if (title.isEmpty() || starts == null) return null
                ProposedAction(type, mapOf(
                    "title" to title,
                    "description" to clean("description", 500),
                    "startsAt" to starts.toString()
                ))
            }
            "create_note" -> {
                val title = clean("title")
                if (title.isEmpty()) return null
                ProposedAction(type, mapOf("title" to title, "content" to clean("content", 2000)))
            }
            else -> null
        }
    }

    /** Converts a proposed cloud action into repository drafts so both local and cloud paths share one executor. */
    fun taskDraft(action: ProposedAction): TaskDraft? {
        if (action.type != "create_task") return null
        val dueAt = action.args["dueAt"]?.toLongOrNull()
        return TaskDraft(
            title = action.args["title"].orEmpty(),
            description = action.args["description"].orEmpty(),
            priority = action.args["priority"]?.toIntOrNull() ?: 1,
            dueDateTime = dueAt?.let(PlannerValidation::formatDateTime).orEmpty()
        )
    }

    fun projectDraft(action: ProposedAction): com.muslim.app.data.ProjectDraft? {
        if (action.type != "create_project") return null
        return com.muslim.app.data.ProjectDraft(
            title = action.args["title"].orEmpty(),
            description = action.args["description"].orEmpty()
        )
    }

    fun eventDraft(action: ProposedAction): EventDraft? {
        if (action.type != "create_event") return null
        val startsAt = action.args["startsAt"]?.toLongOrNull() ?: return null
        return EventDraft(
            title = action.args["title"].orEmpty(),
            description = action.args["description"].orEmpty(),
            dateTime = PlannerValidation.formatDateTime(startsAt)
        )
    }

    fun noteDraft(action: ProposedAction): NoteDraft? {
        if (action.type != "create_note") return null
        return NoteDraft(
            title = action.args["title"].orEmpty(),
            content = action.args["content"].orEmpty()
        )
    }
}

object AssistantTaskMatcher {
    fun findBest(tasks: List<TaskEntity>, query: String?, lastTaskId: Long?): TaskEntity? {
        if (query.isNullOrBlank()) return tasks.firstOrNull { it.id == lastTaskId }
        val needle = LocalAssistant.normalize(query).lowercase(Locale.ROOT)
        if (needle.isEmpty()) return null
        val needleTokens = needle.split(' ').filter { it.length >= 2 }
        val scored = tasks.mapNotNull { task ->
            val title = LocalAssistant.normalize(task.title).lowercase(Locale.ROOT)
            if (title.isEmpty()) return@mapNotNull null
            var score = 0
            if (title == needle) score += 1000
            if (title.contains(needle)) score += 500 + minOf(needle.length, 50)
            if (needle.contains(title) && title.length >= 3) score += 400
            val titleTokens = title.split(' ').filter { it.length >= 2 }
            if (tokenMatches(titleTokens, needleTokens)) score += 300 + tokenOverlapScore(titleTokens, needleTokens)
            // Partial token matches (e.g. "الفيزيا" vs "الفيزياء") get a smaller score.
            val partial = needleTokens.count { n -> titleTokens.any { t -> t.contains(n) || n.contains(t) } }
            if (partial > 0) score += partial * 40
            if (score == 0) return@mapNotNull null
            Triple(score, task, title.length)
        }.sortedWith(compareByDescending<Triple<Int, TaskEntity, Int>> { it.first }
            .thenBy { it.second.isCompleted }
            .thenBy { if (it.second.id == lastTaskId) 0 else 1 }
            .thenByDescending { it.second.priority }
            .thenBy { it.second.dueAt ?: Long.MAX_VALUE })
        return scored.firstOrNull()?.second
    }

    private fun tokenMatches(titleTokens: List<String>, needleTokens: List<String>): Boolean =
        needleTokens.isNotEmpty() && needleTokens.all { n -> titleTokens.any { t -> t == n || t.contains(n) } }

    private fun tokenOverlapScore(titleTokens: List<String>, needleTokens: List<String>): Int {
        if (needleTokens.isEmpty()) return 0
        val matched = needleTokens.count { n -> titleTokens.any { t -> t == n || t.contains(n) } }
        return matched * 20 / needleTokens.size
    }
}
