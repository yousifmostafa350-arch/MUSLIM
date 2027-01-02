package com.muslim.app.ui.focus

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.muslim.app.focus.CityActionResult
import com.muslim.app.focus.CityCatalog
import com.muslim.app.focus.FocusAchievements
import com.muslim.app.focus.PendingCelebration
import com.muslim.app.ui.components.SurfaceCard
import kotlin.math.PI
import kotlin.math.sin

/** Celebration shown after a completed or partial focus session. */
@Composable
fun FocusCelebrationDialog(
    data: PendingCelebration,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onOpenShop: () -> Unit
) {
    val confettiColors = listOf(
        FocusGold, FocusTeal, FocusRose, Color(0xFF7C9CFF),
        Color(0xFF9BE8D8), MaterialTheme.colorScheme.secondary
    )
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            ConfettiOverlay(confettiColors, Modifier.fillMaxSize())
            SurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 28.dp)
                    .verticalScroll(rememberScrollState()),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FocusBadge(
                            icon = if (data.completed) Icons.Outlined.CheckCircle else Icons.Outlined.Timer,
                            tint = if (data.completed) FocusGreen else FocusGold,
                            size = 46.dp,
                            iconSize = 26.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (data.completed) tr(arabic, "أحسنت! جلسة مكتملة", "Great work! Session complete")
                                else tr(arabic, "جلسة جزئية محفوظة", "Partial session saved"),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                tr(
                                    arabic,
                                    "${data.plannedMinutes} دقيقة مخطط لها • ${formatDurationText(data.focusedSeconds, arabic)} تركيز فعلي",
                                    "${data.plannedMinutes} min planned • ${formatDurationText(data.focusedSeconds, arabic)} focused"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(shape = RoundedCornerShape(20.dp), color = FocusGold.copy(alpha = 0.14f)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Star, contentDescription = null, tint = FocusGold, modifier = Modifier.size(30.dp))
                                Text(
                                    "+${data.coins}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = FocusGold
                                )
                            }
                            Text(
                                if (data.coins > 0) {
                                    tr(
                                        arabic,
                                        "عملة أُضيفت إلى رصيدك — المجموع ${data.totalCoins}",
                                        "coins added to your balance — total ${data.totalCoins}"
                                    )
                                } else {
                                    tr(
                                        arabic,
                                        "لا عملات إضافية لهذه الجلسة — رصيدك الحالي ${data.totalCoins}",
                                        "No extra coins for this session — your balance stays ${data.totalCoins}"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (data.dailyCapApplied) {
                                Text(
                                    tr(arabic, "تم تطبيق الحد اليومي لمكافآت الجلسات", "The daily session-coin cap was applied"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FocusGoldDeep
                                )
                            }
                        }
                    }

                    SurfaceCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            if (data.baseCoins > 0) {
                                FocusLabelValueRow(tr(arabic, "مكافأة الوقت المركّز", "Focused time"), "+${data.baseCoins}")
                            }
                            if (data.completionBonus > 0) {
                                FocusLabelValueRow(tr(arabic, "مكافأة إكمال الجلسة", "Full-session bonus"), "+${data.completionBonus}")
                            }
                            if (data.deepBonus > 0) {
                                FocusLabelValueRow(tr(arabic, "مكافأة التركيز العميق", "Deep Focus bonus"), "+${data.deepBonus}")
                            }
                            if (data.streakBonus > 0) {
                                FocusLabelValueRow(tr(arabic, "مكافأة السلسلة", "Streak bonus"), "+${data.streakBonus}")
                            }
                            if (!data.completed) {
                                FocusLabelValueRow(
                                    tr(arabic, "جلسة جزئية بدون مكافآت إضافية", "Partial session without bonuses"),
                                    tr(arabic, "معدل مخفّض", "Reduced rate"),
                                    valueColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                            FocusLabelValueRow(
                                tr(arabic, "النقاط المكتسبة", "Points earned"),
                                "+${data.points}",
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                            if (data.streakIncreased) {
                                FocusLabelValueRow(
                                    tr(arabic, "السلسلة الحالية", "Current streak"),
                                    tr(arabic, "${data.newStreak} يوم", "${data.newStreak} days"),
                                    valueColor = FocusGold
                                )
                            }
                            if (data.deepFocus) {
                                FocusLabelValueRow(
                                    tr(arabic, "المشتتات المحجوبة", "Distractions blocked"),
                                    "${data.blockedCount}"
                                )
                            }
                            FocusLabelValueRow(
                                tr(arabic, "مدينتك", "Your city"),
                                tr(
                                    arabic,
                                    "المستوى ${data.cityLevel} • ${data.cityXp} XP",
                                    "Level ${data.cityLevel} • ${data.cityXp} XP"
                                ),
                                valueColor = FocusTeal
                            )
                        }
                    }

                    if (data.leveledUp) {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    tr(
                                        arabic,
                                        "ارتفع مستواك من ${data.oldLevel} إلى ${data.newLevel}!",
                                        "You leveled up from ${data.oldLevel} to ${data.newLevel}!"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (data.achievements.isNotEmpty()) {
                        Text(tr(arabic, "إنجازات جديدة", "New achievements"), style = MaterialTheme.typography.titleSmall)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            data.achievements.forEach { achievement ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FocusBadge(Icons.Outlined.AutoAwesome, FocusGold, size = 32.dp, iconSize = 16.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            if (arabic) achievement.titleAr.ifBlank { achievement.title } else achievement.title,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            tr(
                                                arabic,
                                                "+${achievement.coins} عملة • +${achievement.points} نقطة",
                                                "+${achievement.coins} coins • +${achievement.points} pts"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenShop,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(arabic, "متجر المدينة", "City shop"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(tr(arabic, "متابعة", "Continue"), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfettiOverlay(colors: List<Color>, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_fall"
    )
    Canvas(modifier) {
        for (i in 0 until 46) {
            val seed = i * 7 + 3
            val speed = 0.55f + seeded(seed) * 0.6f
            val phase = seeded(seed + 1)
            val progress = (time * speed + phase) % 1f
            val baseX = seeded(seed + 2) * size.width
            val wobble = sin((time * (1.5f + seeded(seed + 4) * 2f) + i) * 2f * PI.toFloat()) * size.width * 0.035f
            val x = baseX + wobble
            val y = progress * (size.height + 80f) - 40f
            val w = size.width * (0.012f + seeded(seed + 5) * 0.012f)
            val h = w * 0.55f
            val angle = time * 360f * (1f + seeded(seed + 6)) + i * 31f
            val color = colors[i % colors.size].copy(alpha = (1f - progress * 0.55f).coerceIn(0f, 1f))
            rotate(degrees = angle, pivot = Offset(x, y)) {
                drawRect(color = color, topLeft = Offset(x - w / 2f, y - h / 2f), size = Size(w, h))
            }
        }
    }
}

/** Dialog for city level-ups, new stages and achievements unlocked while building. */
@Composable
fun CityEventDialog(event: CityActionResult, arabic: Boolean, onDismiss: () -> Unit) {
    val title = when {
        event.newStageUnlocked -> tr(arabic, "مرحلة جديدة في المدينة!", "New city stage!")
        event.cityLeveledUp -> tr(arabic, "ارتفع مستوى مدينتك!", "City level up!")
        else -> tr(arabic, "إنجاز جديد!", "New achievement!")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = FocusGold) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (event.cityLeveledUp) {
                    Text(
                        tr(
                            arabic,
                            "وصلت مدينتك إلى المستوى ${event.newCityLevel}.",
                            "Your city reached level ${event.newCityLevel}."
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (event.newStageUnlocked) {
                    val stage = CityCatalog.stageForCityLevel(event.newCityLevel.coerceAtLeast(1))
                    Text(
                        tr(arabic, "المرحلة: ${stage.name(arabic)}", "Stage: ${stage.name(arabic)}"),
                        style = MaterialTheme.typography.titleSmall,
                        color = FocusTeal
                    )
                    Text(stage.desc(arabic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                event.unlockedAchievements.forEach { achievement ->
                    val def = FocusAchievements.byId(achievement.id)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FocusBadge(Icons.Outlined.Flag, FocusGold, size = 32.dp, iconSize = 16.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (arabic) achievement.titleAr.ifBlank { achievement.title } else achievement.title,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (def != null) {
                                Text(def.desc(arabic), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr(arabic, "رائع", "Awesome")) }
        }
    )
}

/** First-run explanation of the focus loop and the city. */
@Composable
fun FocusOnboardingDialog(arabic: Boolean, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = FocusGold) },
        title = { Text(tr(arabic, "مرحباً بك في نظام التركيز", "Welcome to your focus system")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OnboardingLine(arabic, "1", tr(arabic, "اختر مدة من 1 إلى 100 دقيقة، وفعّل الراحة والتركيز العميق وحماية الخروج كما تحب.", "Pick 1–100 minutes and configure breaks, Deep Focus and exit protection the way you like."))
                OnboardingLine(arabic, "2", tr(arabic, "ركّز فعلياً: المكافآت تُحسب من الوقت المركّز فقط. الجلسات القصيرة أقل من 5 دقائق لا تُسجَّل.", "Focus for real: rewards come from focused time only. Sessions shorter than 5 minutes aren't saved."))
                OnboardingLine(arabic, "3", tr(arabic, "اكسب العملات والنقاط والمستويات وسلسلة الأيام، وافتح إنجازات جديدة.", "Earn coins, points, levels and daily streaks, and unlock achievements."))
                OnboardingLine(arabic, "4", tr(arabic, "أنفق العملات في متجر المدينة: اشترِ، ضع، حرّك، دوّر، وطوّر المباني. البيوت المجاورة للطرق تكسب XP إضافياً!", "Spend coins in the city shop: buy, place, move, rotate and upgrade. Buildings next to roads earn bonus XP!"))
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr(arabic, "لنبدأ", "Let's begin")) }
        }
    )
}

@Composable
private fun OnboardingLine(arabic: Boolean, number: String, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)) {
            Text(
                number,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}
