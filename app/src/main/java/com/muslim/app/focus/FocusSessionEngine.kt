package com.muslim.app.focus

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import com.muslim.app.data.AutomationEngine
import com.muslim.app.data.MuslimDatabase
import com.muslim.app.notifications.FocusTimerReceiver
import com.muslim.app.notifications.NotificationCenter
import com.muslim.app.notifications.NotificationPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale
import java.util.UUID

data class SessionConfig(
    val plannedMinutes: Int,
    val breakEnabled: Boolean,
    val breakMinutes: Int,
    val deepFocus: Boolean,
    val exitProtected: Boolean,
    val taskId: Long?,
    val arabic: Boolean
)

data class SessionSnapshot(
    val sessionKey: String,
    val phase: String,
    val running: Boolean,
    val plannedMinutes: Int,
    val breakMinutes: Int,
    val breakEnabled: Boolean,
    val totalMillis: Long,
    val remainingMillis: Long,
    val elapsedMillis: Long,
    val focusedMillis: Long,
    val progress: Float,
    val deepFocus: Boolean,
    val exitProtected: Boolean,
    val taskId: Long?,
    val startedAt: Long,
    val blockedCount: Int
) {
    val isFocusPhase: Boolean get() = phase == FocusSessionEngine.PHASE_FOCUS
    val isBreakPhase: Boolean get() = phase == FocusSessionEngine.PHASE_BREAK
}

/**
 * Wall-clock based focus session state machine persisted in SharedPreferences.
 *
 * The engine supports focus and break phases, pause/resume, automatic break start, early ending
 * with partial credit, crash-safe / reboot-safe recovery and exactly-once reward finalisation
 * (the repository deduplicates by sessionKey).
 */
object FocusSessionEngine {
    const val PHASE_FOCUS = "FOCUS"
    const val PHASE_BREAK = "BREAK"
    private const val PREFS = "focus_active_session"
    private const val ACTION = "com.muslim.app.FOCUS_PHASE_ALARM"
    private const val REQUEST_CODE = 7101

    private val lock = Any()
    private val mutex = Mutex()

    internal data class ActiveState(
        val key: String,
        val phase: String,
        val running: Boolean,
        val phaseStartedAt: Long,
        val phaseAccumulated: Long,
        val focusTotalMs: Long,
        val plannedMinutes: Int,
        val breakEnabled: Boolean,
        val breakMs: Long,
        val breakMinutes: Int,
        val deepFocus: Boolean,
        val exitProtected: Boolean,
        val taskId: Long?,
        val startedAt: Long,
        val arabic: Boolean
    ) {
        fun phaseTotalMs(): Long = if (phase == PHASE_BREAK) breakMs else focusTotalMs
        fun elapsedAt(now: Long): Long =
            (phaseAccumulated + if (running) (now - phaseStartedAt).coerceAtLeast(0L) else 0L).coerceAtLeast(0L)
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun readState(context: Context): ActiveState? {
        val p = prefs(context)
        val key = p.getString("key", null) ?: return null
        return ActiveState(
            key = key,
            phase = p.getString("phase", PHASE_FOCUS) ?: PHASE_FOCUS,
            running = p.getBoolean("running", false),
            phaseStartedAt = p.getLong("phase_started_at", 0L),
            phaseAccumulated = p.getLong("phase_accumulated", 0L),
            focusTotalMs = p.getLong("focus_total_ms", 25 * 60_000L),
            plannedMinutes = p.getInt("planned_minutes", 25),
            breakEnabled = p.getBoolean("break_enabled", false),
            breakMs = p.getLong("break_ms", 0L),
            breakMinutes = p.getInt("break_minutes", 5),
            deepFocus = p.getBoolean("deep_focus", false),
            exitProtected = p.getBoolean("exit_protected", false),
            taskId = p.getLong("task_id", 0L).takeIf { it > 0L },
            startedAt = p.getLong("started_at", 0L),
            arabic = p.getBoolean("arabic", true)
        )
    }

    private fun writeState(context: Context, state: ActiveState) {
        prefs(context).edit()
            .putString("key", state.key)
            .putString("phase", state.phase)
            .putBoolean("running", state.running)
            .putLong("phase_started_at", state.phaseStartedAt)
            .putLong("phase_accumulated", state.phaseAccumulated)
            .putLong("focus_total_ms", state.focusTotalMs)
            .putInt("planned_minutes", state.plannedMinutes)
            .putBoolean("break_enabled", state.breakEnabled)
            .putLong("break_ms", state.breakMs)
            .putInt("break_minutes", state.breakMinutes)
            .putBoolean("deep_focus", state.deepFocus)
            .putBoolean("exit_protected", state.exitProtected)
            .putLong("task_id", state.taskId ?: 0L)
            .putLong("started_at", state.startedAt)
            .putBoolean("arabic", state.arabic)
            .apply()
    }

    private fun clearState(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun syncGuard(context: Context, state: ActiveState?, now: Long) {
        if (state == null) {
            FocusPrefs.updateGuardState(context, active = false, deadlineAt = 0L, allowedPackages = FocusPrefs.readSettings(context).allowedPackages)
            return
        }
        val total = state.phaseTotalMs()
        val remaining = (total - state.elapsedAt(now)).coerceAtLeast(0L)
        val active = state.running && state.phase == PHASE_FOCUS && state.deepFocus && remaining > 0L
        FocusPrefs.updateGuardState(
            context = context,
            active = active,
            deadlineAt = if (active) now + remaining else 0L,
            allowedPackages = FocusPrefs.readSettings(context).allowedPackages,
            arabic = state.arabic
        )
    }

    // ------------------------------------------------------------------
    // Public UI API
    // ------------------------------------------------------------------

    /** Starts a new focus session. Returns false when a session is already active. */
    fun start(context: Context, config: SessionConfig): Boolean {
        val ctx = context.applicationContext
        synchronized(lock) {
            if (readState(ctx) != null) return false
            val now = System.currentTimeMillis()
            val minutes = config.plannedMinutes.coerceIn(1, 100)
            val breakMinutes = config.breakMinutes.coerceIn(1, 30)
            val state = ActiveState(
                key = UUID.randomUUID().toString(),
                phase = PHASE_FOCUS,
                running = true,
                phaseStartedAt = now,
                phaseAccumulated = 0L,
                focusTotalMs = minutes * 60_000L,
                plannedMinutes = minutes,
                breakEnabled = config.breakEnabled,
                breakMs = if (config.breakEnabled) breakMinutes * 60_000L else 0L,
                breakMinutes = breakMinutes,
                deepFocus = config.deepFocus,
                exitProtected = config.exitProtected,
                taskId = config.taskId,
                startedAt = now,
                arabic = config.arabic
            )
            FocusPrefs.resetBlockedCount(ctx)
            writeState(ctx, state)
            syncGuard(ctx, state, now)
            scheduleAlarm(ctx, now + state.focusTotalMs)
        }
        return true
    }

    fun pause(context: Context) {
        val ctx = context.applicationContext
        synchronized(lock) {
            val state = readState(ctx) ?: return
            if (!state.running) return
            val now = System.currentTimeMillis()
            val elapsed = state.elapsedAt(now).coerceAtMost(state.phaseTotalMs())
            writeState(ctx, state.copy(running = false, phaseAccumulated = elapsed, phaseStartedAt = 0L))
            cancelAlarm(ctx)
            syncGuard(ctx, null, now)
        }
    }

    fun resume(context: Context) {
        val ctx = context.applicationContext
        synchronized(lock) {
            val state = readState(ctx) ?: return
            if (state.running) return
            val now = System.currentTimeMillis()
            val remaining = (state.phaseTotalMs() - state.phaseAccumulated).coerceAtLeast(0L)
            val updated = state.copy(running = true, phaseStartedAt = now)
            writeState(ctx, updated)
            // If the phase already expired while paused, fire almost immediately so reconcile runs.
            scheduleAlarm(ctx, now + remaining.coerceAtLeast(250L))
            syncGuard(ctx, updated, now)
        }
    }

    /** Cancels the current phase: records a partial session for focus, or skips a break. */
    suspend fun endSession(context: Context): EndResult = mutex.withLock {
        val ctx = context.applicationContext
        val now = System.currentTimeMillis()
        val state = synchronized(lock) { readState(ctx) } ?: return@withLock EndResult(EndOutcome.NONE)
        if (state.phase == PHASE_BREAK) {
            synchronized(lock) {
                clearState(ctx)
                cancelAlarm(ctx)
                syncGuard(ctx, null, now)
            }
            return@withLock EndResult(EndOutcome.BREAK_SKIPPED)
        }
        val elapsed = state.elapsedAt(now).coerceAtMost(state.focusTotalMs)
        // If the planned focus time was already reached but the alarm has not fired yet, ending
        // now must be treated as a full completion — never as a lower-paid partial session.
        val reachedGoal = elapsed >= state.focusTotalMs
        val focusedSeconds = if (reachedGoal) {
            ((state.focusTotalMs + 999L) / 1000L).toInt()
        } else {
            (elapsed / 1000L).toInt()
        }
        val award = finalizeFocus(ctx, state, completed = reachedGoal, focusedSeconds = focusedSeconds, endedAt = now)
        synchronized(lock) {
            val current = readState(ctx)
            if (current?.key == state.key) {
                clearState(ctx)
                cancelAlarm(ctx)
                syncGuard(ctx, null, now)
            }
        }
        if (award != null) {
            EndResult(
                if (reachedGoal) EndOutcome.COMPLETED_RECORDED else EndOutcome.PARTIAL_RECORDED,
                award,
                focusedSeconds
            )
        } else {
            EndResult(EndOutcome.TOO_SHORT, null, focusedSeconds)
        }
    }

    fun snapshot(context: Context, now: Long = System.currentTimeMillis()): SessionSnapshot? {
        val state = synchronized(lock) { readState(context) } ?: return null
        val total = state.phaseTotalMs().coerceAtLeast(1L)
        val elapsed = state.elapsedAt(now)
        val remaining = (total - elapsed).coerceAtLeast(0L)
        return SessionSnapshot(
            sessionKey = state.key,
            phase = state.phase,
            running = state.running,
            plannedMinutes = state.plannedMinutes,
            breakMinutes = state.breakMinutes,
            breakEnabled = state.breakEnabled,
            totalMillis = total,
            remainingMillis = remaining,
            elapsedMillis = elapsed.coerceAtMost(total),
            focusedMillis = if (state.phase == PHASE_FOCUS) elapsed.coerceAtMost(total) else state.focusTotalMs,
            progress = (elapsed.toFloat() / total.toFloat()).coerceIn(0f, 1f),
            deepFocus = state.deepFocus,
            exitProtected = state.exitProtected,
            taskId = state.taskId,
            startedAt = state.startedAt,
            blockedCount = if (state.phase == PHASE_FOCUS) FocusPrefs.blockedCount(context) else 0
        )
    }

    // ------------------------------------------------------------------
    // Completion & recovery
    // ------------------------------------------------------------------

    /**
     * Processes any expired phase. Safe to call from alarms, app resume, boot reschedule and
     * multiple threads; rewards are finalised once thanks to the sessionKey deduplication.
     */
    suspend fun reconcile(context: Context): Boolean {
        val ctx = context.applicationContext
        var didSomething = false
        mutex.withLock {
            val now = System.currentTimeMillis()
            val state = synchronized(lock) { readState(ctx) } ?: return@withLock
            val total = state.phaseTotalMs()
            val elapsed = state.elapsedAt(now)
            if (elapsed < total) {
                if (state.running) scheduleAlarm(ctx, now + (total - elapsed).coerceAtLeast(500L))
                return@withLock
            }
            if (state.phase == PHASE_FOCUS) {
                val endedAt = if (state.running) state.phaseStartedAt + (total - state.phaseAccumulated) else now
                val award = finalizeFocus(
                    ctx, state, completed = true,
                    focusedSeconds = ((total + 999L) / 1000L).toInt(), endedAt = endedAt
                )
                synchronized(lock) {
                    val current = readState(ctx)
                    if (current?.key != state.key) return@synchronized
                    val breakStarted = state.breakEnabled && state.breakMs > 0L
                    if (breakStarted) {
                        val breakState = state.copy(
                            phase = PHASE_BREAK,
                            running = true,
                            phaseStartedAt = now,
                            phaseAccumulated = 0L
                        )
                        writeState(ctx, breakState)
                        syncGuard(ctx, breakState, now)
                        scheduleAlarm(ctx, now + state.breakMs)
                    } else {
                        clearState(ctx)
                        cancelAlarm(ctx)
                        syncGuard(ctx, null, now)
                    }
                }
                if (award != null) {
                    didSomething = true
                    // Pass the original session state: after completion the persisted state may
                    // already be cleared (no break) or replaced by the break phase, but the
                    // notification still needs this session's language and task.
                    notifyAward(ctx, award, state.breakEnabled && state.breakMs > 0L, state)
                }
            } else if (state.phase == PHASE_BREAK) {
                var cleared = false
                synchronized(lock) {
                    val current = readState(ctx)
                    if (current?.key == state.key) {
                        clearState(ctx)
                        cancelAlarm(ctx)
                        syncGuard(ctx, null, now)
                        cleared = true
                    }
                }
                if (cleared) {
                    didSomething = true
                    val arabic = state.arabic
                    NotificationCenter.send(
                        ctx, MuslimDatabase.getInstance(ctx).inboxDao(), NotificationPolicy.TYPE_FOCUS, 7101,
                        if (arabic) "انتهت الاستراحة" else "Break finished",
                        if (arabic) "خد نفس عميق وابدأ جلسة تركيز جديدة." else "Take a breath and start your next focus session.",
                        arabic
                    )
                }
            }
        }
        return didSomething
    }

    private suspend fun finalizeFocus(
        context: Context,
        state: ActiveState,
        completed: Boolean,
        focusedSeconds: Int,
        endedAt: Long
    ): SessionAward? {
        val db = MuslimDatabase.getInstance(context)
        val repository = FocusRepository(context, db)
        return repository.finalizeSession(
            SessionFinalizeInput(
                sessionKey = state.key,
                plannedMinutes = state.plannedMinutes,
                focusedSeconds = focusedSeconds,
                completed = completed,
                deepFocus = state.deepFocus,
                taskId = state.taskId,
                startedAt = state.startedAt,
                endedAt = endedAt,
                blockedCount = FocusPrefs.blockedCount(context),
                arabic = state.arabic
            )
        )
    }

    private suspend fun notifyAward(
        context: Context,
        award: SessionAward,
        breakStarted: Boolean,
        state: ActiveState
    ) {
        val db = MuslimDatabase.getInstance(context)
        val arabic = state.arabic
        val task = state.taskId?.let { runCatching { db.plannerDao().getTask(it)?.title }.getOrNull() }
        val minutes = if (award.completed) award.plannedMinutes else (award.focusedSeconds / 60)
        val title: String
        val body: String
        if (award.completed) {
            title = if (arabic) "أحسنت! اكتملت جلسة التركيز" else "Well done! Focus session complete"
            val parts = mutableListOf<String>()
            parts.add(if (arabic) "+${award.coins} عملة و +${award.points} نقطة" else "+${award.coins} coins · +${award.points} points")
            parts.add(if (arabic) "$minutes دقيقة تركيز" else "$minutes min focused")
            if (award.newStreak > 0) parts.add(if (arabic) "سلسلة ${award.newStreak} يوم" else "${award.newStreak}-day streak")
            if (award.leveledUp) parts.add(if (arabic) "المستوى ${award.newLevel}!" else "Level ${award.newLevel}!")
            if (award.unlockedAchievements.isNotEmpty()) {
                parts.add((if (arabic) "إنجاز: " else "Achievement: ") + award.unlockedAchievements.joinToString("، ") { it.title(arabic) })
            }
            if (breakStarted) parts.add(if (arabic) "بدأت الاستراحة تلقائيًا" else "Break started automatically")
            if (!task.isNullOrBlank()) parts.add((if (arabic) "على: " else "Task: ") + task)
            body = parts.joinToString(if (arabic) " · " else " · ")
        } else {
            title = if (arabic) "انتهت الجلسة — تقدّمك محفوظ" else "Session ended — progress saved"
            body = if (arabic) {
                "ركّزت $minutes دقيقة وحصلت على ${award.coins} عملة. مدينةك تنتظرك في الجلسة القادمة."
            } else {
                "You focused $minutes minutes and earned ${award.coins} coins. Your city will be waiting for your next session."
            }
        }
        NotificationCenter.send(context, db.inboxDao(), NotificationPolicy.TYPE_FOCUS, 7101, title, body, arabic)
        if (award.coins > 0 || award.points > 0) {
            runCatching {
                AutomationEngine(context).fire(
                    "FOCUS_COMPLETED",
                    mapOf("minutes" to String.format(Locale.US, "%d", minutes), "task" to task.orEmpty())
                )
            }
        }
    }

    // ------------------------------------------------------------------
    // Alarms & rescheduling
    // ------------------------------------------------------------------

    private fun alarmIntent(context: Context, action: String = ACTION): Intent =
        Intent(context, FocusTimerReceiver::class.java).setAction(action)

    fun scheduleAlarm(context: Context, triggerAt: Long) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, alarmIntent(context), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val safeTrigger = triggerAt.coerceAtLeast(System.currentTimeMillis() + 100L)
        try {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarm.canScheduleExactAlarms()
            if (canExact) {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pending)
            } else {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pending)
            }
        } catch (_: SecurityException) {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, safeTrigger, pending)
        }
    }

    private fun cancelAlarm(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context, REQUEST_CODE, alarmIntent(context), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarm.cancel(pending)
            pending.cancel()
        }
    }

    /** Re-arms the alarm after reboot, time change or app update. */
    fun reschedule(context: Context) {
        val ctx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val state = synchronized(lock) { readState(ctx) } ?: return@launch
            val now = System.currentTimeMillis()
            val remaining = state.phaseTotalMs() - state.elapsedAt(now)
            if (state.running) {
                if (remaining <= 0L) {
                    reconcile(ctx)
                } else {
                    scheduleAlarm(ctx, now + remaining)
                    synchronized(lock) { syncGuard(ctx, state, now) }
                }
            } else {
                // Paused: ensure the guard is not left in an active state after reboot.
                synchronized(lock) { syncGuard(ctx, null, now) }
            }
        }
    }

    fun onAlarm(context: Context) {
        val ctx = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { reconcile(ctx) }
        }
    }
}

enum class EndOutcome { NONE, BREAK_SKIPPED, COMPLETED_RECORDED, PARTIAL_RECORDED, TOO_SHORT }

data class EndResult(
    val outcome: EndOutcome,
    val award: SessionAward? = null,
    val focusedSeconds: Int = 0
)
