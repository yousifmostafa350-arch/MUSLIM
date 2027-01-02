package com.muslim.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muslim.app.data.OperatorLogEntity
import com.muslim.app.operator.OperatorApp
import com.muslim.app.operator.PhoneOperator
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.components.premiumTextFieldColors
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface
import java.util.Locale

private data class OperatorRequest(
    val type: String,
    val title: String,
    val description: String,
    val target: String = "",
    val targetLabel: String = "",
    val targetEditable: Boolean = true,
    val detail: String = "",
    val detailLabel: String = "",
    val needsDetail: Boolean = false
)

private fun actionIcon(type: String): ImageVector = when (type) {
    PhoneOperator.WEB_SEARCH -> Icons.Default.Language
    PhoneOperator.MAPS -> Icons.Default.Place
    PhoneOperator.DIAL -> Icons.Default.Phone
    PhoneOperator.SMS -> Icons.Default.Sms
    PhoneOperator.EMAIL -> Icons.Default.Email
    else -> Icons.Default.Apps
}

private fun actionColor(type: String): Color = when (type) {
    PhoneOperator.WEB_SEARCH -> Color(0xFF8EA8FF)
    PhoneOperator.MAPS -> Color(0xFF5FD4A0)
    PhoneOperator.DIAL -> Color(0xFFC3A8FF)
    PhoneOperator.SMS -> Color(0xFFF5B86B)
    PhoneOperator.EMAIL -> Color(0xFF5FD4C6)
    else -> Color(0xFFB6C2DC)
}

@Composable
fun OperatorScreen(viewModel: MuslimViewModel, arabic: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    val logs by viewModel.operatorLogs.collectAsState()
    val installedApps = remember { PhoneOperator.installedApps(context) }
    var appQuery by remember { mutableStateOf("") }
    var request by remember { mutableStateOf<OperatorRequest?>(null) }

    val filteredApps = remember(installedApps, appQuery) {
        val needle = appQuery.trim().lowercase(Locale.ROOT)
        if (needle.isEmpty()) installedApps.take(24)
        else installedApps.filter { it.label.lowercase(Locale.ROOT).contains(needle) || it.packageName.lowercase(Locale.ROOT).contains(needle) }.take(40)
    }

    fun quickRequest(type: String): OperatorRequest = when (type) {
        PhoneOperator.WEB_SEARCH -> OperatorRequest(
            type, if (arabic) "بحث في الويب" else "Web search",
            if (arabic) "يفتح المتصفح مباشرة على نتائج البحث." else "Opens your browser on search results.",
            targetLabel = if (arabic) "نص البحث" else "Search text"
        )
        PhoneOperator.MAPS -> OperatorRequest(
            type, if (arabic) "بحث في الخرائط" else "Search maps",
            if (arabic) "يفتح تطبيق الخرائط على المكان المطلوب." else "Opens your maps app on the place you enter.",
            targetLabel = if (arabic) "المكان أو العنوان" else "Place or address"
        )
        PhoneOperator.DIAL -> OperatorRequest(
            type, if (arabic) "فتح لوحة الاتصال" else "Open dialer",
            if (arabic) "يفتح لوحة الاتصال بالرقم جاهزًا — لازم تأكد الاتصال بنفسك." else "Opens the dialer with the number ready — you confirm the call yourself.",
            targetLabel = if (arabic) "رقم الهاتف" else "Phone number"
        )
        PhoneOperator.SMS -> OperatorRequest(
            type, if (arabic) "كتابة رسالة نصية" else "Compose SMS",
            if (arabic) "يفتح تطبيق الرسائل برقم ونص جاهزين للإرسال." else "Opens your messaging app with number and text ready to send.",
            targetLabel = if (arabic) "رقم الهاتف" else "Phone number",
            detailLabel = if (arabic) "نص الرسالة (اختياري)" else "Message text (optional)",
            needsDetail = true
        )
        else -> OperatorRequest(
            type, if (arabic) "كتابة بريد إلكتروني" else "Compose email",
            if (arabic) "يفتح تطبيق البريد بعنوان ونص جاهزين." else "Opens your email app with recipient and body ready.",
            targetLabel = if (arabic) "البريد الإلكتروني" else "Email address",
            detailLabel = if (arabic) "نص الرسالة (اختياري)" else "Message text (optional)",
            needsDetail = true
        )
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (arabic) "مشغّل الهاتف" else "Phone Operator",
            subtitle = if (arabic) "أدوات آمنة لفتح التطبيقات والبحث والاتصال" else "Safe tools to open apps, search, call and message",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GradientHero {
                    Row(verticalAlignment = Alignment.Top) {
                        GlowIconBadge(
                            icon = Icons.Outlined.PhoneAndroid,
                            tint = Color(0xFF8FE9DD),
                            size = 44.dp,
                            iconSize = 22.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                if (arabic) "تحكم آمن بدون صلاحيات خطرة" else "SAFE CONTROL, NO DANGEROUS PERMISSIONS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                if (arabic) "التطبيق بيستخدم واجهات أندرويد الرسمية فقط: يفتح تطبيق أو لوحة اتصال أو مشاركة، ومش بيقرأ شاشات التطبيقات التانية ومش بيضغط بدالك."
                                else "The app only uses documented Android intents to open apps, dialers or share sheets. It never reads other apps' screens or taps for you.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }

            item { SectionTitle(if (arabic) "إجراءات سريعة" else "Quick actions") }
            items(PhoneOperator.quickActions, key = { it.first }) { (type, ar, en) ->
                val title = if (arabic) ar else en
                SurfaceCard(onClick = { request = quickRequest(type) }) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        val accent = actionColor(type)
                        GlowIconBadge(
                            icon = actionIcon(type),
                            tint = accent,
                            size = 42.dp,
                            iconSize = 20.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                when (type) {
                                    PhoneOperator.WEB_SEARCH -> if (arabic) "بحث سريع في جوجل عبر المتصفح" else "Quick Google search in the browser"
                                    PhoneOperator.MAPS -> if (arabic) "فتح الخرائط على عنوان" else "Open maps at an address"
                                    PhoneOperator.DIAL -> if (arabic) "تجهيز الرقم في لوحة الاتصال" else "Prepare a number in the dialer"
                                    PhoneOperator.SMS -> if (arabic) "رسالة نصية برقم ونص" else "Text message with number and body"
                                    else -> if (arabic) "بريد بعنوان ونص" else "Email with recipient and body"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(if (arabic) "تشغيل" else "Open", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item { SectionTitle(if (arabic) "تطبيقات مثبتة (${installedApps.size})" else "Installed apps (${installedApps.size})") }
            item {
                OutlinedTextField(
                    value = appQuery, onValueChange = { appQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (arabic) "ابحث عن تطبيق" else "Search apps") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = premiumTextFieldColors()
                )
            }
            if (filteredApps.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Default.Apps,
                            if (arabic) "مفيش تطبيقات ظاهرة" else "No apps found",
                            if (arabic) "جرّب اسم تاني، أو استخدم الإجراءات السريعة فوق." else "Try another name or use the quick actions above."
                        )
                    }
                }
            }
            items(filteredApps, key = { it.packageName }) { app ->
                AppRow(app = app, arabic = arabic, onClick = {
                    request = OperatorRequest(
                        type = PhoneOperator.OPEN_APP,
                        title = if (arabic) "فتح ${app.label}" else "Open ${app.label}",
                        description = app.packageName,
                        target = app.packageName,
                        targetLabel = if (arabic) "التطبيق" else "App",
                        targetEditable = false
                    )
                })
            }

            item { SectionTitle(if (arabic) "آخر العمليات" else "Recent actions") }
            if (logs.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.History,
                            if (arabic) "لسه مفيش عمليات" else "No actions yet",
                            if (arabic) "كل إجراء بتشغّله من هنا بيتسجل بالنتيجة والوقت."
                            else "Every action you launch here is recorded with its result and time."
                        )
                    }
                }
            }
            items(logs, key = { it.id }) { log ->
                OperatorLogCard(log, arabic)
            }
        }
    }

    val activeRequest = request
    if (activeRequest != null) {
        OperatorActionDialog(
            request = activeRequest, arabic = arabic,
            onDismiss = { request = null },
            onExecute = { target, detail ->
                viewModel.executeOperator(activeRequest.type, target, detail)
                request = null
            }
        )
    }
}

@Composable
private fun AppRow(app: OperatorApp, arabic: Boolean, onClick: () -> Unit) {
    SurfaceCard(onClick = onClick) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            val p = LocalMuslimPalette.current
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(p.violet, p.blue))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(if (arabic) "فتح" else "Open", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun OperatorActionDialog(
    request: OperatorRequest,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onExecute: (String, String) -> Unit
) {
    var target by remember(request) { mutableStateOf(request.target) }
    var detail by remember(request) { mutableStateOf(request.detail) }
    val valid = !request.targetEditable || target.isNotBlank()
    FormDialog(
        title = request.title,
        onDismiss = onDismiss,
        onConfirm = { if (valid) onExecute(target.trim(), detail.trim()) },
        confirmLabel = if (arabic) "تشغيل" else "Launch",
        arabic = arabic,
        confirmEnabled = valid
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(shape = MaterialTheme.shapes.medium, elevation = 0.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = LocalMuslimPalette.current.violet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(request.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (request.targetEditable) {
            FormTextField(target, { target = it }, request.targetLabel)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassSurface(shape = MaterialTheme.shapes.medium, elevation = 0.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(request.targetLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(target, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (request.needsDetail) {
            FormTextField(detail, { detail = it }, request.detailLabel, singleLine = false, minLines = 3)
        }
        Text(
            if (arabic) "هيفتح التطبيق المناسب خارج MUSLIM، والإرسال أو الاتصال النهائي يظل بيدك."
            else "The right app will open outside MUSLIM; the final send or call stays in your hands.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OperatorLogCard(log: OperatorLogEntity, arabic: Boolean) {
    SurfaceCard {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            GlowIconBadge(
                icon = if (log.success) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                tint = if (log.success) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                size = 36.dp,
                iconSize = 18.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(log.description, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(formatDateTime(log.executedAt, arabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Pill(
                if (log.success) (if (arabic) "تم" else "Done") else (if (arabic) "فشل" else "Failed"),
                if (log.success) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
            )
        }
    }
}
