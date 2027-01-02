package com.muslim.app.ui.focus

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.focus.ExitProtection
import com.muslim.app.focus.FocusOverview
import com.muslim.app.focus.FocusProtection
import com.muslim.app.focus.FocusRewards
import com.muslim.app.focus.FocusSettings
import com.muslim.app.focus.SessionRewardInput
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.LabeledSwitchRow
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.SurfaceCard
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Focus setup screen: duration, breaks, Deep Focus and exit protection, plus a hero summary
 * of the user's level, streak and today's progress.
 */
@Composable
fun FocusHomeTab(
    overview: FocusOverview,
    settings: FocusSettings,
    viewModel: MuslimViewModel,
    arabic: Boolean,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var guardVerified by remember { mutableStateOf(FocusProtection.isVerified(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            guardVerified = FocusProtection.isVerified(context)
            delay(900)
        }
    }
    var showDeepInfo by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showApps by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GradientHero {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(arabic, "جاهز للتركيز؟", "Ready to focus?"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            tr(arabic, "ابنِ مدينتك بكل دقيقة تركيز حقيقية.", "Grow your city with every real minute of focus."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Star, contentDescription = null, tint = FocusGold, modifier = Modifier.size(18.dp))
                            Text(
                                "${overview.coins}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = FocusGold
                            )
                        }
                        Text(
                            tr(
                                arabic,
                                "المستوى ${overview.level.level} • ${overview.city.stage.name(arabic)}",
                                "Level ${overview.level.level} • ${overview.city.stage.name(arabic)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProgressBar(overview.level.fraction)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${overview.level.intoLevel} / ${overview.level.span} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                        Text(
                            tr(
                                arabic,
                                "${overview.level.pointsToNext} نقطة للمستوى ${overview.level.level + 1}",
                                "${overview.level.pointsToNext} pts to level ${overview.level.level + 1}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    FocusMetricColumn(
                        label = tr(arabic, "تركيز اليوم", "Focused today"),
                        value = formatDurationText(overview.todaySeconds, arabic),
                        modifier = Modifier.weight(1f)
                    )
                    FocusMetricColumn(
                        label = tr(arabic, "السلسلة", "Streak"),
                        value = tr(arabic, "${overview.currentStreak} يوم", "${overview.currentStreak} days"),
                        valueColor = FocusGold,
                        modifier = Modifier.weight(1f)
                    )
                    FocusMetricColumn(
                        label = tr(arabic, "جلسات اليوم", "Sessions today"),
                        value = "${overview.todaySessions}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        SurfaceCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.Timer, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(arabic, "إعداد جلسة التركيز", "Focus session setup"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr(arabic, "اضبط كل شيء قبل أن تبدأ", "Tune everything before you start"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = tr(arabic, "الإعدادات", "Settings"))
                    }
                }

                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${settings.durationMinutes}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        tr(arabic, "دقيقة", "minutes"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        tr(arabic, "من 1 إلى 100", "1 – 100"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }
                Slider(
                    value = settings.durationMinutes.toFloat(),
                    onValueChange = { viewModel.setFocusDuration(it.roundToInt()) },
                    valueRange = 1f..100f,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 25, 45, 60, 90).forEach { minutes ->
                        FilterChip(
                            selected = settings.durationMinutes == minutes,
                            onClick = { viewModel.setFocusDuration(minutes) },
                            label = { Text(tr(arabic, "$minutes د", "$minutes min")) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                LabeledSwitchRow(
                    title = tr(arabic, "فترة الراحة", "Break time"),
                    subtitle = tr(
                        arabic,
                        "راحة قصيرة تلقائية بعد إكمال التركيز",
                        "An automatic short break after you finish focusing"
                    ),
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
                        valueRange = 1f..30f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(
                        icon = if (settings.deepFocus && guardVerified) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                        tint = when {
                            !settings.deepFocus -> MaterialTheme.colorScheme.primary
                            guardVerified -> FocusGreen
                            else -> FocusGold
                        }
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(arabic, "التركيز العميق", "Deep Focus"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            when {
                                !settings.deepFocus -> tr(
                                    arabic,
                                    "احجب التطبيقات المشتتة أثناء الجلسة",
                                    "Block distracting apps during the session"
                                )
                                guardVerified -> tr(
                                    arabic,
                                    "الحماية مفعّلة ومتصلة — ستبدأ مع كل جلسة",
                                    "Protection is enabled and connected — it starts with each session"
                                )
                                else -> tr(
                                    arabic,
                                    "الوضع الموجّه: صلاحية إمكانية الوصول غير مفعّلة",
                                    "Guided Mode: accessibility permission isn't enabled"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (settings.deepFocus && !guardVerified) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.deepFocus,
                        onCheckedChange = { checked ->
                            viewModel.setFocusDeepFocus(checked)
                            if (checked && !guardVerified) showDeepInfo = true
                        }
                    )
                }
                if (settings.deepFocus) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (!guardVerified) {
                            TextButton(
                                onClick = { showDeepInfo = true },
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) { Text(tr(arabic, "شرح الصلاحية وتفعيلها", "Permission details & setup")) }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = { showApps = true },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) { Text(tr(arabic, "التطبيقات المسموحة (${settings.allowedPackages.size})", "Allowed apps (${settings.allowedPackages.size})")) }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Text(tr(arabic, "حماية الخروج", "Exit protection"), style = MaterialTheme.typography.titleSmall)
                Text(
                    tr(
                        arabic,
                        "اختر كيف تمنع نفسك من إنهاء الجلسة بسهولة.",
                        "Choose how you want to make ending a session harder."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                            else showPasswordDialog = true
                        },
                        label = { Text(tr(arabic, "كلمة مرور", "Password")) }
                    )
                }
                if (settings.hasPassword) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            tr(arabic, "كلمة المرور محفوظة على جهازك فقط", "Password is stored on this device only"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showPasswordDialog = true }) { Text(tr(arabic, "تغيير", "Change")) }
                    }
                }

                val preview = FocusRewards.calculate(
                    SessionRewardInput(
                        plannedMinutes = settings.durationMinutes,
                        focusedSeconds = settings.durationMinutes * 60,
                        completed = true,
                        deepFocus = settings.deepFocus,
                        currentStreak = overview.currentStreak,
                        lastFocusDay = overview.profile.lastFocusDay,
                        todayKey = overview.todayKey,
                        coinsEarnedToday = overview.todayCoins
                    )
                )
                Text(
                    tr(
                        arabic,
                        "مكافأة الجلسة الكاملة المتوقعة: ~${preview.coins} عملة و${preview.points} نقطة",
                        "Expected full-session reward: ~${preview.coins} coins and ${preview.points} points"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { viewModel.startFocusSession() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr(arabic, "ابدأ التركيز", "Start focusing"), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }

    if (showDeepInfo) {
        DeepFocusInfoDialog(arabic = arabic, onDismiss = { showDeepInfo = false })
    }
    if (showPasswordDialog) {
        FocusPasswordDialog(
            arabic = arabic,
            onDismiss = { showPasswordDialog = false },
            onSave = { pwd ->
                val ok = viewModel.setFocusExitPassword(pwd)
                if (ok) viewModel.setFocusExitProtection(ExitProtection.PASSWORD)
                ok
            }
        )
    }
    if (showApps) {
        AllowedAppsDialog(
            selectedPackages = settings.allowedPackages,
            arabic = arabic,
            onDismiss = { showApps = false },
            onSave = { viewModel.setFocusAllowedPackages(it); showApps = false }
        )
    }
}

/** Explains exactly what the accessibility permission is used for before it is enabled. */
@Composable
internal fun DeepFocusInfoDialog(arabic: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
        title = { Text(tr(arabic, "صلاحية إمكانية الوصول", "Accessibility permission")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    tr(
                        arabic,
                        "يستخدم التركيز العميق خدمة إمكانية الوصول لمعرفة التطبيق الظاهر على شاشة هاتفك أثناء جلسة التركيز فقط، ثم يعرض شاشة تذكير ويعيدك إلى التركيز.",
                        "Deep Focus uses an accessibility service to notice which app is on top of your phone screen only during a focus session, then shows a reminder and brings you back to focus."
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(tr(arabic, "ما لن يفعله أبداً:", "What it will never do:"), style = MaterialTheme.typography.labelLarge)
                Text(
                    "• " + tr(arabic, "لن يقرأ نصوصك أو كلمات مرورك ولن يرسل بياناتك إلى أي مكان.", "It never reads your texts or passwords and never sends your data anywhere."),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "• " + tr(arabic, "لن يحجب الاتصال الطارئ أو لوحة الهاتف أو التطبيقات الأساسية أو التطبيق نفسه.", "It never blocks emergency calls, the dialer, essential system apps or this app."),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "• " + tr(arabic, "إن لم تُفعَّل الصلاحية، تعمل الجلسة بالوضع الموجّه دون حجب أي تطبيق.", "If the permission isn't enabled, sessions run in Guided Mode without blocking anything."),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                FocusProtection.openAccessibilitySettings(context)
            }) { Text(tr(arabic, "فتح إعدادات إمكانية الوصول", "Open accessibility settings")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(arabic, "استخدام الوضع الموجّه", "Use Guided Mode")) }
        }
    )
}
