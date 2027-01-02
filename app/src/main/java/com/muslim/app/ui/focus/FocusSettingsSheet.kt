package com.muslim.app.ui.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muslim.app.focus.ExitProtection
import com.muslim.app.focus.FocusProtection
import com.muslim.app.focus.FocusSettings
import com.muslim.app.focus.InstalledAppInfo
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.LabeledSwitchRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/** All focus preferences in one polished bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusSettingsSheet(
    settings: FocusSettings,
    viewModel: MuslimViewModel,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onShowOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var guardVerified by remember { mutableStateOf(FocusProtection.isVerified(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            guardVerified = FocusProtection.isVerified(context)
            delay(900)
        }
    }
    var showDeepInfo by remember { mutableStateOf(false) }
    var showApps by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    var confirmRemovePassword by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr(arabic, "إعدادات التركيز", "Focus settings"), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = tr(arabic, "إغلاق", "Close"))
                }
            }

            // ---------------- Deep Focus ----------------
            SectionHeader(tr(arabic, "التركيز العميق", "Deep Focus"))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FocusBadge(
                    icon = if (guardVerified) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
                    tint = if (guardVerified) FocusGreen else FocusGold
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr(arabic, "حجب التطبيقات المشتتة", "Block distracting apps"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (guardVerified) tr(arabic, "خدمة الحماية مفعّلة ومتصلة", "Protection service is enabled and connected")
                        else tr(arabic, "خدمة الحماية غير مفعّلة — الوضع الموجّه", "Protection service isn't enabled — Guided Mode"),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (guardVerified) FocusGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = settings.deepFocus, onCheckedChange = { viewModel.setFocusDeepFocus(it) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showDeepInfo = true }) {
                    Text(tr(arabic, "كيف تعمل الحماية؟", "How protection works"))
                }
                OutlinedButton(onClick = { showApps = true }) {
                    Text(tr(arabic, "المسموحة (${settings.allowedPackages.size})", "Allowed (${settings.allowedPackages.size})"))
                }
            }
            Text(
                tr(
                    arabic,
                    "تُحجب التطبيقات المشتتة أثناء التركيز فقط. الاتصال والطوارئ والتطبيق نفسه مسموحة دائماً. عند تعذّر الصلاحية تعمل الجلسة بالوضع الموجّه.",
                    "Distracting apps are blocked only during focus. Phone, emergency dialer and this app are always allowed. Without the permission, sessions fall back to Guided Mode."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // ---------------- Breaks ----------------
            SectionHeader(tr(arabic, "الراحة", "Breaks"))
            LabeledSwitchRow(
                title = tr(arabic, "فترة راحة تلقائية", "Automatic break"),
                subtitle = tr(arabic, "تبدأ فور إكمال التركيز", "Starts right after you finish focusing"),
                checked = settings.breakEnabled,
                onCheckedChange = { viewModel.setFocusBreakEnabled(it) }
            )
            if (settings.breakEnabled) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(arabic, "مدة الراحة", "Break length"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Text(
                        tr(arabic, "${settings.breakMinutes} دقيقة", "${settings.breakMinutes} min"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.breakMinutes.toFloat(),
                    onValueChange = { viewModel.setFocusBreakMinutes(it.roundToInt()) },
                    valueRange = 1f..30f
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // ---------------- Exit protection ----------------
            SectionHeader(tr(arabic, "حماية الخروج", "Exit protection"))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.exitProtectionMode == ExitProtection.CONFIRM,
                    onClick = { viewModel.setFocusExitProtection(ExitProtection.CONFIRM) },
                    label = { Text(tr(arabic, "تأكيد فقط", "Confirm only")) }
                )
                FilterChip(
                    selected = settings.exitProtectionMode == ExitProtection.PASSWORD,
                    onClick = {
                        if (settings.hasPassword) viewModel.setFocusExitProtection(ExitProtection.PASSWORD)
                        else showPassword = true
                    },
                    label = { Text(tr(arabic, "كلمة مرور", "Password")) }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settings.hasPassword) {
                    OutlinedButton(onClick = { showPassword = true }) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(arabic, "تغيير كلمة المرور", "Change password"))
                    }
                    TextButton(onClick = { confirmRemovePassword = true }) {
                        Text(tr(arabic, "إزالة", "Remove"), color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    OutlinedButton(onClick = { showPassword = true }) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(arabic, "تعيين كلمة مرور", "Set password"))
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            // ---------------- Notifications ----------------
            SectionHeader(tr(arabic, "التذكيرات والإشعارات", "Reminders & notifications"))
            Row(verticalAlignment = Alignment.CenterVertically) {
                FocusBadge(Icons.Outlined.Notifications, MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(10.dp))
                Text(
                    tr(arabic, "تحترم التذكيرات أوقات الهدوء في إعدادات الإشعارات", "Reminders respect quiet hours from notification settings"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LabeledSwitchRow(
                title = tr(arabic, "تذكير بالتركيز", "Focus reminder"),
                subtitle = tr(arabic, "تذكير واحد لطيف في منتصف النهار إن لم تبدأ جلسة", "One gentle midday nudge if you haven't focused yet"),
                checked = settings.remindersEnabled,
                onCheckedChange = { viewModel.setFocusReminders(it) }
            )
            LabeledSwitchRow(
                title = tr(arabic, "الملخص اليومي", "Daily summary"),
                subtitle = tr(arabic, "ملخص مسائي لتركيزك وإنجازاتك", "An evening recap of your focus and progress"),
                checked = settings.dailySummaryEnabled,
                onCheckedChange = { viewModel.setFocusDailySummary(it) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            TextButton(
                onClick = {
                    onDismiss()
                    onShowOnboarding()
                },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) { Text(tr(arabic, "كيف يعمل نظام التركيز والمدينة؟", "How focus & the city work")) }
        }
    }

    if (showDeepInfo) {
        DeepFocusInfoDialog(arabic = arabic, onDismiss = { showDeepInfo = false })
    }
    if (showApps) {
        AllowedAppsDialog(
            selectedPackages = settings.allowedPackages,
            arabic = arabic,
            onDismiss = { showApps = false },
            onSave = { viewModel.setFocusAllowedPackages(it); showApps = false }
        )
    }
    if (showPassword) {
        FocusPasswordDialog(
            arabic = arabic,
            onDismiss = { showPassword = false },
            onSave = { pwd ->
                val ok = viewModel.setFocusExitPassword(pwd)
                if (ok) viewModel.setFocusExitProtection(ExitProtection.PASSWORD)
                ok
            }
        )
    }
    if (confirmRemovePassword) {
        AlertDialog(
            onDismissRequest = { confirmRemovePassword = false },
            title = { Text(tr(arabic, "إزالة كلمة المرور؟", "Remove the password?")) },
            text = {
                Text(
                    tr(
                        arabic,
                        "سيتم حذف كلمة المرور وإعادة حماية الخروج إلى وضع التأكيد فقط.",
                        "The password will be deleted and exit protection returns to confirm-only mode."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRemovePassword = false
                    viewModel.clearFocusExitPassword()
                }) { Text(tr(arabic, "إزالة", "Remove"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemovePassword = false }) { Text(tr(arabic, "إلغاء", "Cancel")) }
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

/** Creates or changes the exit password. [onSave] returns true when the password was accepted. */
@Composable
internal fun FocusPasswordDialog(
    arabic: Boolean,
    title: String? = null,
    onDismiss: () -> Unit,
    onSave: (String) -> Boolean
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        title = { Text(title ?: tr(arabic, "تعيين كلمة مرور الخروج", "Set an exit password")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr(
                        arabic,
                        "4 خانات أو أكثر. تُحفظ كلمة المرور مشفّرة على هذا الجهاز فقط ولا تُرسل لأي مكان.",
                        "4 characters or more. It is stored hashed on this device only and never sent anywhere."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text(tr(arabic, "كلمة المرور", "Password")) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmation,
                    onValueChange = { confirmation = it; error = null },
                    label = { Text(tr(arabic, "تأكيد كلمة المرور", "Confirm password")) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = password.trim()
                error = when {
                    clean.length < 4 -> tr(arabic, "استخدم 4 خانات على الأقل", "Use at least 4 characters")
                    clean != confirmation.trim() -> tr(arabic, "كلمتا المرور غير متطابقتين", "Passwords don't match")
                    else -> null
                }
                if (error == null) {
                    if (onSave(clean)) onDismiss()
                    else error = tr(arabic, "تعذّر حفظ كلمة المرور", "Could not save the password")
                }
            }) { Text(tr(arabic, "حفظ", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(arabic, "إلغاء", "Cancel")) }
        }
    )
}

/** Picker for apps that stay usable during Deep Focus. */
@Composable
internal fun AllowedAppsDialog(
    selectedPackages: Set<String>,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) {
            runCatching { FocusProtection.loadLaunchableApps(context) }.getOrDefault(emptyList())
        }
        loading = false
    }
    var query by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf(selectedPackages) }
    val filtered = remember(apps, query) {
        val q = query.trim()
        if (q.isEmpty()) apps else apps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
        title = { Text(tr(arabic, "التطبيقات المسموحة", "Allowed apps")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr(
                        arabic,
                        "هذه التطبيقات لن تُحجب أثناء التركيز العميق. الهاتف والطوارئ والتطبيق نفسه مسموحة دائماً.",
                        "These apps are never blocked during Deep Focus. Phone, emergency dialer and this app are always allowed."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(tr(arabic, "بحث", "Search")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) }
                )
                when {
                    loading -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    filtered.isEmpty() -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        Text(
                            tr(arabic, "لا توجد تطبيقات مطابقة", "No matching apps"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> LazyColumn(Modifier.fillMaxWidth().height(260.dp)) {
                        items(filtered, key = { it.packageName }) { app ->
                            val checked = app.packageName in picked
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        picked = if (checked) picked - app.packageName else picked + app.packageName
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { on ->
                                        picked = if (on) picked + app.packageName else picked - app.packageName
                                    }
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        app.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(picked) }) { Text(tr(arabic, "حفظ", "Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(arabic, "إلغاء", "Cancel")) }
        }
    )
}
