package com.muslim.app.ui.focus

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.focus.FocusPrefs
import com.muslim.app.focus.FocusProtection
import com.muslim.app.focus.SessionSnapshot
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ConfirmDialog
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.SurfaceCard
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen active session view: animated ring timer, pause/resume, exit protection and
 * Deep Focus status. The snapshot is refreshed by the hub ticker twice per second.
 */
@Composable
fun FocusSessionView(snapshot: SessionSnapshot, viewModel: MuslimViewModel, arabic: Boolean) {
    val context = LocalContext.current
    val isBreak = snapshot.isBreakPhase
    val accent = if (isBreak) FocusTeal else MaterialTheme.colorScheme.primary
    val accent2 = if (isBreak) Color(0xFF9BE8D8) else MaterialTheme.colorScheme.tertiary

    var confirmEnd by remember { mutableStateOf(false) }
    var askPassword by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    var guardVerified by remember { mutableStateOf(FocusProtection.isVerified(context)) }
    var guardActive by remember { mutableStateOf(FocusProtection.isActivelyBlocking(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            guardVerified = FocusProtection.isVerified(context)
            guardActive = FocusProtection.isActivelyBlocking(context)
            delay(900)
        }
    }

    fun attemptEnd() {
        if (snapshot.isFocusPhase && snapshot.exitProtected) {
            passwordInput = ""
            passwordError = false
            askPassword = true
        } else {
            confirmEnd = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.20f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Pill(
                    text = if (isBreak) tr(arabic, "فترة راحة", "Break time") else tr(arabic, "جلسة تركيز", "Focus session"),
                    color = accent
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (snapshot.deepFocus) {
                        Pill(
                            text = if (isBreak) tr(arabic, "التركيز العميق متوقف مؤقتاً", "Deep Focus paused") else tr(arabic, "تركيز عميق", "Deep Focus"),
                            color = if (isBreak) MaterialTheme.colorScheme.onSurfaceVariant else accent
                        )
                    }
                    if (snapshot.exitProtected) {
                        Pill(text = tr(arabic, "محمي بكلمة مرور", "Password protected"), color = FocusGold)
                    }
                }
            }

            if (!snapshot.running) {
                Surface(shape = RoundedCornerShape(14.dp), color = FocusGold.copy(alpha = 0.16f), contentColor = FocusGold) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(tr(arabic, "الجلسة متوقفة مؤقتاً — الوقت لا يُحتسب", "Session paused — the clock is on hold"), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            FocusTimerRing(
                progress = snapshot.progress,
                remainingMillis = snapshot.remainingMillis,
                running = snapshot.running,
                isBreak = isBreak,
                accent = accent,
                accent2 = accent2,
                phaseTitle = if (isBreak) tr(arabic, "راحة", "BREAK") else tr(arabic, "تركيز", "FOCUS"),
                phaseSub = if (isBreak) tr(arabic, "خذ نفساً واسترخِ", "Breathe and relax") else tr(arabic, "ابقَ حاضراً", "Stay present"),
                pausedLabel = tr(arabic, "متوقف", "PAUSED")
            )

            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FocusMetricColumn(
                        label = tr(arabic, "المخطط", "Planned"),
                        value = tr(arabic, "${snapshot.plannedMinutes} د", "${snapshot.plannedMinutes}m"),
                        modifier = Modifier.weight(1f)
                    )
                    FocusMetricColumn(
                        label = if (isBreak) tr(arabic, "التركيز المنجز", "Focused") else tr(arabic, "التركيز حتى الآن", "Focused so far"),
                        value = formatMillisClock(snapshot.focusedMillis),
                        valueColor = accent,
                        modifier = Modifier.weight(1f)
                    )
                    FocusMetricColumn(
                        label = if (snapshot.deepFocus) tr(arabic, "المشتتات المحجوبة", "Blocked") else tr(arabic, "الراحة", "Break"),
                        value = if (snapshot.deepFocus) "${snapshot.blockedCount}" else if (snapshot.breakEnabled) tr(arabic, "${snapshot.breakMinutes} د", "${snapshot.breakMinutes}m") else tr(arabic, "بدون", "Off"),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (snapshot.deepFocus) {
                val statusColor = when {
                    isBreak -> MaterialTheme.colorScheme.onSurfaceVariant
                    guardActive -> FocusGreen
                    else -> FocusGold
                }
                SurfaceCard(Modifier.fillMaxWidth(), borderColor = statusColor.copy(alpha = 0.4f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FocusBadge(
                            icon = when {
                                isBreak -> Icons.Outlined.Coffee
                                guardActive -> Icons.Outlined.CheckCircle
                                else -> Icons.Outlined.Warning
                            },
                            tint = statusColor
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = tr(arabic, "التركيز العميق", "Deep Focus"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = when {
                                    isBreak -> tr(
                                        arabic,
                                        "الحجب متوقف أثناء الراحة. سيُستأنف تلقائياً إذا بدأت جلسة جديدة.",
                                        "Blocking is paused during the break. It resumes automatically with your next session."
                                    )
                                    guardActive -> tr(
                                        arabic,
                                        "الحماية مفعّلة ومتصلة — التطبيقات المشتتة تُحجب الآن.",
                                        "Protection is active and connected — distracting apps are being blocked."
                                    )
                                    guardVerified -> tr(
                                        arabic,
                                        "خدمة الحماية متصلة لكنها ليست نشطة في هذه اللحظة.",
                                        "The protection service is connected but not actively blocking right now."
                                    )
                                    else -> tr(
                                        arabic,
                                        "الوضع الموجّه: صلاحية إمكانية الوصول غير مفعّلة، لذا لن تُحجب التطبيقات. ابقَ في التطبيق حتى ينتهي المؤقت.",
                                        "Guided Mode: accessibility protection isn't enabled, so apps won't be blocked. Stay in the app until the timer ends."
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (!isBreak && !guardVerified) {
                                TextButton(onClick = { FocusProtection.openAccessibilitySettings(context) }) {
                                    Text(tr(arabic, "تفعيل الحماية من الإعدادات", "Enable protection in settings"))
                                }
                            }
                        }
                    }
                }
            }

            if (isBreak) {
                Text(
                    text = tr(
                        arabic,
                        "أنجزتَ جلسة التركيز! خذ راحة قصيرة، وستُحفظ مكافآتك تلقائياً. يمكنك إنهاء الراحة الآن والعودة لمدينتك.",
                        "You completed the focus session! Take a short break — your reward is already saved. You can skip the rest and return to your city."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = tr(
                        arabic,
                        "أبعد الهاتف وابدأ مهمة واحدة. تُمنح المكافآت على الوقت الفعلي للتركيز فقط.",
                        "Put the phone away and start one task. Rewards are based on real focused time only."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { if (snapshot.running) viewModel.pauseFocusSession() else viewModel.resumeFocusSession() },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(if (snapshot.running) Icons.Outlined.Pause else Icons.Outlined.PlayArrow, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(if (snapshot.running) tr(arabic, "إيقاف مؤقت", "Pause") else tr(arabic, "استئناف", "Resume"))
                }
                OutlinedButton(
                    onClick = { attemptEnd() },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Outlined.Done, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        when {
                            isBreak -> tr(arabic, "تخطي الراحة", "Skip break")
                            snapshot.exitProtected -> tr(arabic, "إنهاء مبكر", "End early")
                            else -> tr(arabic, "إنهاء الجلسة", "End session")
                        },
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (confirmEnd) {
        ConfirmDialog(
            title = if (isBreak) tr(arabic, "إنهاء الراحة؟", "Skip the break?") else tr(arabic, "إنهاء الجلسة مبكراً؟", "End this session early?"),
            message = if (isBreak) {
                tr(
                    arabic,
                    "تم حفظ جلسة التركيز ومكافآتها بالفعل. إنهاء الراحة الآن سيعيدك إلى مدينتك.",
                    "Your focus session and reward are already saved. Skipping the break now returns you to your city."
                )
            } else {
                tr(
                    arabic,
                    "إذا أنهيت الآن، ستُسجَّل الجلسة كجلسة جزئية وتُمنح مكافأة أقل فقط إن كان تركيزك 5 دقائق أو أكثر. أقل من ذلك لا يُسجَّل.",
                    "If you end now, the session is recorded as partial and earns reduced coins only when you have focused for at least 5 minutes. Anything shorter is not saved."
                )
            },
            confirmLabel = if (isBreak) tr(arabic, "إنهاء الراحة", "Skip break") else tr(arabic, "إنهاء الآن", "End now"),
            dismissLabel = if (isBreak) tr(arabic, "متابعة الراحة", "Keep resting") else tr(arabic, "متابعة التركيز", "Keep focusing"),
            onConfirm = { viewModel.endFocusSession() },
            onDismiss = { confirmEnd = false }
        )
    }

    if (askPassword) {
        AlertDialog(
            onDismissRequest = { askPassword = false },
            icon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            title = { Text(tr(arabic, "حماية الخروج", "Exit protection")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        tr(arabic, "أدخل كلمة المرور لإنهاء الجلسة مبكراً.", "Enter your password to end this session early."),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it; passwordError = false },
                        label = { Text(tr(arabic, "كلمة المرور", "Password")) },
                        singleLine = true,
                        isError = passwordError,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (passwordError) {
                        Text(
                            tr(arabic, "كلمة المرور غير صحيحة", "Incorrect password"),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (FocusPrefs.verifyExitPassword(context, passwordInput)) {
                        askPassword = false
                        viewModel.endFocusSession()
                    } else {
                        passwordError = true
                    }
                }) { Text(tr(arabic, "فتح وإنهاء", "Unlock & end")) }
            },
            dismissButton = {
                TextButton(onClick = { askPassword = false }) { Text(tr(arabic, "إلغاء", "Cancel")) }
            }
        )
    }
}

@Composable
private fun FocusTimerRing(
    progress: Float,
    remainingMillis: Long,
    running: Boolean,
    isBreak: Boolean,
    accent: Color,
    accent2: Color,
    phaseTitle: String,
    phaseSub: String,
    pausedLabel: String
) {
    val infinite = rememberInfiniteTransition(label = "ring_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600, easing = LinearEasing),
        label = "ring_progress"
    )
    val centerText = formatMillisClock(remainingMillis)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(modifier = Modifier.size(270.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val stroke = size.minDimension * 0.072f
            val diameter = size.minDimension - stroke * 2.6f
            val topLeft = Offset(center.x - diameter / 2f, center.y - diameter / 2f)
            val arcSize = Size(diameter, diameter)

            // Soft halo that breathes while the timer is running.
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = (if (running) 0.22f else 0.10f) * pulse), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = center
            )
            drawCircle(color = accent.copy(alpha = 0.08f), radius = diameter / 2f + stroke * 0.9f, center = center, style = Stroke(stroke * 2.0f))
            drawCircle(color = trackColor.copy(alpha = 0.9f), radius = diameter / 2f, center = center, style = Stroke(stroke))

            // Minute ticks around the inside of the track.
            for (i in 0 until 60) {
                val angle = (i * 6f - 90f) * PI.toFloat() / 180f
                val major = i % 5 == 0
                val r0 = diameter / 2f - stroke * 1.45f
                val r1 = r0 - (if (major) stroke * 0.42f else stroke * 0.20f)
                drawLine(
                    color = accent.copy(alpha = if (major) 0.42f else 0.18f),
                    start = Offset(center.x + cos(angle) * r0, center.y + sin(angle) * r0),
                    end = Offset(center.x + cos(angle) * r1, center.y + sin(angle) * r1),
                    strokeWidth = if (major) stroke * 0.15f else stroke * 0.09f,
                    cap = StrokeCap.Round
                )
            }

            if (animatedProgress > 0.001f) {
                val brush = Brush.sweepGradient(
                    colors = listOf(accent, accent2, accent),
                    center = center
                )
                drawArc(
                    brush = brush,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val endAngle = (-90f + 360f * animatedProgress) * PI.toFloat() / 180f
                val endPoint = Offset(center.x + cos(endAngle) * diameter / 2f, center.y + sin(endAngle) * diameter / 2f)
                drawCircle(accent2.copy(alpha = if (running) 0.30f + 0.25f * pulse else 0.20f), radius = stroke * 1.15f, center = endPoint)
                drawCircle(Color.White, radius = stroke * 0.36f, center = endPoint)
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    if (isBreak) Icons.Outlined.Coffee else Icons.Outlined.SelfImprovement,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    phaseTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = centerText,
                fontSize = 46.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 46.sp,
                    lineHeight = 52.sp,
                    fontFeatureSettings = "tnum"
                )
            )
            Text(
                text = if (running) phaseSub else pausedLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
