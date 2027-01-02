package com.muslim.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.data.AutomationCatalog
import com.muslim.app.data.AutomationLogEntity
import com.muslim.app.data.AutomationRuleEntity
import com.muslim.app.data.AutomationValidation
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ConfirmDialog
import com.muslim.app.ui.components.DropdownSelector
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.HeroActionChip
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.TimeField
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface

@Composable
fun AutomationsScreen(viewModel: MuslimViewModel, arabic: Boolean, onBack: () -> Unit) {
    val rules by viewModel.automationRules.collectAsState()
    val logs by viewModel.automationLogs.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<AutomationRuleEntity?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (arabic) "الأتمتة" else "Automations",
            subtitle = if (arabic) "قواعد بسيطة تشغّل تنبيهات ومهام تلقائية" else "Simple rules that trigger notifications and tasks automatically",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GradientHero {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlowIconBadge(
                                icon = Icons.Outlined.Bolt,
                                tint = Color(0xFFFFD37A),
                                size = 44.dp,
                                iconSize = 22.dp,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (arabic) "أتمتة ذكية" else "SMART AUTOMATION",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (arabic) 0.sp else 1.8.sp),
                                    color = Color.White.copy(alpha = 0.68f)
                                )
                                Text(
                                    if (arabic) "خلّي التطبيق يشتغل معاك" else "Let the app work for you",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            if (arabic) "مثال: كل يوم 8 الصبح ابعت تنبيه «راجع مهام النهارده». ولما تخلص مهمة، اعمل ملاحظة بإنجازك. ولو مهمة اتأخرت، أنشئ مهمة متابعة."
                            else "Example: every day at 8 AM send \"Review today's tasks\". When you complete a task, log a note. When a task is overdue, create a follow-up.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                        HeroActionChip(
                            icon = Icons.Default.Add,
                            label = if (arabic) "قاعدة جديدة" else "New rule",
                            onClick = { showAddDialog = true }
                        )
                    }
                }
            }

            item { SectionTitle(if (arabic) "قواعدي (${rules.size})" else "My rules (${rules.size})") }
            if (rules.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.Bolt,
                            if (arabic) "لسه مفيش قواعد" else "No rules yet",
                            if (arabic) "ابدأ بقاعدة واحدة بسيطة: تنبيه يومي الساعة 8 الصبح."
                            else "Start with one simple rule: a daily reminder at 8 AM."
                        )
                    }
                }
            }
            items(rules, key = { it.id }) { rule ->
                RuleCard(
                    rule = rule, arabic = arabic,
                    onToggle = { viewModel.toggleAutomationRule(rule) },
                    onDelete = { deleteTarget = rule }
                )
            }

            item { SectionTitle(if (arabic) "سجل التنفيذ" else "Run history") }
            if (logs.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.History,
                            if (arabic) "لسه مفيش تنفيذ" else "No runs yet",
                            if (arabic) "أول ما قاعدة تشتغل، النتيجة هتظهر هنا بالتفصيل."
                            else "Once a rule runs, its result will appear here in detail."
                        )
                    }
                }
            }
            items(logs.take(30), key = { it.id }) { log ->
                LogCard(log, arabic)
            }
        }
    }

    if (showAddDialog) {
        AutomationRuleDialog(
            arabic = arabic,
            onDismiss = { showAddDialog = false },
            onSave = { name, triggerType, triggerValue, actionType, actionValue ->
                viewModel.addAutomationRule(name, triggerType, triggerValue, actionType, actionValue)
                showAddDialog = false
            }
        )
    }
    deleteTarget?.let { target ->
        ConfirmDialog(
            title = if (arabic) "حذف القاعدة" else "Delete rule",
            message = if (arabic) "هتحذف قاعدة «${target.name}». سجل التنفيذ القديم هيفضل محفوظ." else "Delete rule \"${target.name}\"? Its old run history will remain.",
            confirmLabel = if (arabic) "حذف" else "Delete",
            dismissLabel = if (arabic) "إلغاء" else "Cancel",
            onConfirm = { viewModel.deleteAutomationRule(target.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun RuleCard(rule: AutomationRuleEntity, arabic: Boolean, onToggle: () -> Unit, onDelete: () -> Unit) {
    val trigger = AutomationCatalog.trigger(rule.triggerType)
    val action = AutomationCatalog.action(rule.actionType)
    val triggerText = (if (arabic) trigger?.ar else trigger?.en) ?: rule.triggerType
    val actionText = (if (arabic) action?.ar else action?.en) ?: rule.actionType
    val p = LocalMuslimPalette.current
    val accent = p.gold
    SurfaceCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlowIconBadge(
                    icon = Icons.Outlined.Bolt,
                    tint = accent,
                    size = 40.dp,
                    iconSize = 20.dp,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(13.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(rule.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (rule.lastRunAt > 0L) {
                            (if (arabic) "آخر تشغيل: " else "Last run: ") + formatDateTime(rule.lastRunAt, arabic)
                        } else (if (arabic) "لم تعمل بعد" else "Not run yet"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = rule.enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = p.violet,
                        checkedBorderColor = p.violet,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(shape = MaterialTheme.shapes.medium, elevation = 0.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Pill(if (arabic) "المشغّل" else "Trigger", MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            triggerText + if (rule.triggerType == "TIME_OF_DAY" && rule.triggerValue.isNotBlank()) " · ${rule.triggerValue}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Pill(if (arabic) "الإجراء" else "Action", MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            actionText + if (rule.actionValue.isNotBlank()) ": ${rule.actionValue}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LogCard(log: AutomationLogEntity, arabic: Boolean) {
    SurfaceCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            GlowIconBadge(
                icon = if (log.success) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                tint = if (log.success) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                size = 36.dp,
                iconSize = 18.dp,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(log.ruleName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(log.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatDateTime(log.executedAt, arabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AutomationRuleDialog(
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var triggerType by remember { mutableStateOf("TIME_OF_DAY") }
    var triggerValue by remember { mutableStateOf("08:00") }
    var actionType by remember { mutableStateOf("NOTIFY") }
    var actionValue by remember { mutableStateOf("") }

    val triggerOptions = AutomationCatalog.triggers.map { it.id to (if (arabic) it.ar else it.en) }
    val actionOptions = AutomationCatalog.actions.map { it.id to (if (arabic) it.ar else it.en) }
    val trigger = AutomationCatalog.trigger(triggerType)
    val action = AutomationCatalog.action(actionType)
    val effectiveTriggerValue = if (triggerType == "TIME_OF_DAY") triggerValue else ""
    val error = when {
        AutomationValidation.validName(name) == null -> if (arabic) "اكتب اسمًا للقاعدة" else "Enter a rule name"
        else -> AutomationValidation.validateValue(triggerType, effectiveTriggerValue, actionType, actionValue, arabic)
    }
    val placeholders = if (triggerType == "TASK_COMPLETED") "{task}" else if (triggerType == "HABIT_COMPLETED") "{habit}" else if (triggerType == "PROJECT_CREATED") "{project}" else if (triggerType == "FOCUS_COMPLETED") "{minutes}, {task}" else if (triggerType == "TASK_OVERDUE") "{task}, {due}" else ""
    val actionPlaceholder = when (actionType) {
        "CREATE_TASK" -> if (arabic) "عنوان المهمة الجديدة" else "New task title"
        "CREATE_NOTE" -> if (arabic) "نص الملاحظة" else "Note content"
        else -> if (arabic) "نص التنبيه" else "Notification text"
    }

    FormDialog(
        title = if (arabic) "قاعدة أتمتة جديدة" else "New automation rule",
        onDismiss = onDismiss,
        onConfirm = { if (error == null) onSave(name, triggerType, effectiveTriggerValue, actionType, actionValue) },
        confirmLabel = if (arabic) "حفظ القاعدة" else "Save rule",
        arabic = arabic,
        confirmEnabled = error == null
    ) {
        FormTextField(name, { name = it }, if (arabic) "اسم القاعدة" else "Rule name", placeholder = if (arabic) "مثال: تنبيه مراجعة المساء" else "e.g. Evening review reminder")
        DropdownSelector(if (arabic) "المشغّل (متى تعمل؟)" else "Trigger (when?)", triggerType, triggerOptions, { triggerType = it })
        if (triggerType == "TIME_OF_DAY") {
            TimeField(if (arabic) "الوقت اليومي" else "Daily time", triggerValue, { triggerValue = it }, arabic)
        }
        DropdownSelector(if (arabic) "الإجراء (ماذا تفعل؟)" else "Action (what happens?)", actionType, actionOptions, { actionType = it })
        if (action?.needsValue == true) {
            FormTextField(
                actionValue, { actionValue = it },
                if (arabic) "قيمة الإجراء" else "Action value",
                singleLine = actionType != "CREATE_NOTE",
                minLines = 3,
                placeholder = actionPlaceholder
            )
        }
        if (placeholders.isNotBlank()) {
            Text(
                (if (arabic) "متاح استخدام متغيرات داخل النص: " else "You can use variables in the text: ") + placeholders,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (triggerType == "TASK_OVERDUE") {
            Text(
                if (arabic) "فحص المهام المتأخرة يتم دوريًا كل ساعة تقريبًا بواسطة نظام أندرويد (WorkManager) وقد يتأخر حسب توفير البطارية."
                else "Overdue tasks are checked about once an hour by Android WorkManager and may be delayed by battery optimization.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}
