package com.muslim.app.ui.focus

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muslim.app.data.RewardEventEntity
import com.muslim.app.focus.FocusAchievements
import com.muslim.app.focus.FocusOverview
import com.muslim.app.focus.FocusTime
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.StatTile
import com.muslim.app.ui.components.SurfaceCard

/**
 * Dashboard for the focus system: real statistics, level/city progress, weekly and monthly
 * focus charts, achievements and recent sessions.
 */
@Composable
fun FocusStatsTab(
    overview: FocusOverview,
    rewardEvents: List<RewardEventEntity> = emptyList(),
    arabic: Boolean
) {
    var monthly by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---------------- Level & city summary ----------------
        SurfaceCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.Bolt, MaterialTheme.colorScheme.primary, size = 42.dp, iconSize = 22.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(arabic, "المستوى ${overview.level.level}", "Level ${overview.level.level}"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            tr(
                                arabic,
                                "${overview.points} نقطة إجمالية",
                                "${overview.points} total points"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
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
                            tr(arabic, "العملات", "Coins"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProgressBar(overview.level.fraction)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${overview.level.intoLevel} / ${overview.level.span} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            tr(
                                arabic,
                                "تبقّى ${overview.level.pointsToNext} نقطة للمستوى ${overview.level.level + 1}",
                                "${overview.level.pointsToNext} pts to level ${overview.level.level + 1}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.Home, FocusTeal, size = 38.dp, iconSize = 19.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr(arabic, "المدينة • ${overview.city.stage.name(arabic)}", "City • ${overview.city.stage.name(arabic)}"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            tr(
                                arabic,
                                "مستوى المدينة ${overview.city.level} • ${overview.city.xp} XP",
                                "City level ${overview.city.level} • ${overview.city.xp} XP"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        tr(
                            arabic,
                            "${overview.placedCount} عنصر",
                            "${overview.placedCount} items"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = FocusTeal
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProgressBar(overview.city.fraction, color = FocusTeal)
                    val next = overview.city.nextStage
                    Text(
                        text = if (next != null) {
                            tr(
                                arabic,
                                "المرحلة التالية: ${next.name(arabic)} عند مستوى المدينة ${next.requiredLevel}",
                                "Next stage: ${next.name(arabic)} at city level ${next.requiredLevel}"
                            )
                        } else {
                            tr(arabic, "وصلت مدينتك إلى أعلى مرحلة!", "Your city reached the highest stage!")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------------- Headline numbers ----------------
        val earned = overview.totalCoinsEarned
        val spent = overview.totalCoinsSpent
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                icon = Icons.Outlined.Timer,
                label = tr(arabic, "إجمالي ساعات التركيز", "Total focus hours"),
                value = formatHoursText(overview.totalFocusSeconds, arabic),
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = Icons.Outlined.CheckCircle,
                label = tr(arabic, "الجلسات المكتملة", "Completed sessions"),
                value = "${overview.completedSessions}",
                accent = FocusGreen,
                modifier = Modifier.weight(1f),
                caption = if (overview.partialSessions > 0) {
                    tr(arabic, "و${overview.partialSessions} جزئية", "+${overview.partialSessions} partial")
                } else null
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                icon = Icons.Outlined.CalendarMonth,
                label = tr(arabic, "متوسط الجلسة", "Average session"),
                value = tr(arabic, "${overview.avgSessionMinutes} د", "${overview.avgSessionMinutes} min"),
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                icon = Icons.Outlined.Flag,
                label = tr(arabic, "أطول جلسة", "Longest session"),
                value = tr(arabic, "${overview.longestSessionMinutes} د", "${overview.longestSessionMinutes} min"),
                accent = FocusTeal,
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                icon = Icons.Outlined.AutoAwesome,
                label = tr(arabic, "السلسلة الحالية", "Current streak"),
                value = tr(arabic, "${overview.currentStreak} يوم", "${overview.currentStreak} days"),
                accent = FocusGold,
                modifier = Modifier.weight(1f),
                caption = tr(arabic, "الأفضل: ${overview.longestStreak} يوم", "Best: ${overview.longestStreak} days")
            )
            StatTile(
                icon = Icons.Outlined.Star,
                label = tr(arabic, "العملات المكتسبة", "Coins earned"),
                value = "$earned",
                accent = FocusGold,
                modifier = Modifier.weight(1f),
                caption = tr(arabic, "أُنفقت: $spent", "Spent: $spent")
            )
        }

        // ---------------- Weekly / monthly chart ----------------
        SurfaceCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (monthly) tr(arabic, "التركيز خلال 30 يوماً", "Focus over 30 days")
                            else tr(arabic, "التركيز خلال 7 أيام", "Focus over 7 days"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (monthly) {
                                tr(arabic, "${formatDurationText(overview.monthlySeconds, arabic)} • ${overview.monthlySessions} جلسة", "${formatDurationText(overview.monthlySeconds, arabic)} • ${overview.monthlySessions} sessions")
                            } else {
                                tr(arabic, "${formatDurationText(overview.weeklySeconds, arabic)} • ${overview.weeklySessions} جلسة", "${formatDurationText(overview.weeklySeconds, arabic)} • ${overview.weeklySessions} sessions")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !monthly,
                            onClick = { monthly = false },
                            label = { Text(tr(arabic, "أسبوعي", "Weekly")) }
                        )
                        FilterChip(
                            selected = monthly,
                            onClick = { monthly = true },
                            label = { Text(tr(arabic, "شهري", "Monthly")) }
                        )
                    }
                }
                val keys = remember(overview.todayKey, monthly) {
                    FocusTime.lastDayKeys(overview.todayKey, if (monthly) 30 else 7)
                }
                val values = remember(keys, overview.dailyRows) {
                    keys.map { overview.dailySecondsFor(it) }
                }
                val maxSeconds = remember(values) { maxOf(values.maxOrNull() ?: 0, 60) }
                val barColor = MaterialTheme.colorScheme.primary
                val todayColor = FocusGold
                val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                val todayKey = overview.todayKey
                val showWeekday = !monthly

                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(if (monthly) 150.dp else 165.dp)
                ) {
                    val n = values.size.coerceAtLeast(1)
                    val labelHeight = if (showWeekday) 26f else 22f
                    val chartHeight = size.height - labelHeight
                    val slot = size.width / n
                    val barWidth = (slot * if (monthly) 0.62f else 0.46f).coerceAtLeast(3f)
                    // horizontal guide lines at 50% and 100%
                    for (fraction in listOf(0.5f, 1f)) {
                        val y = chartHeight * (1f - fraction)
                        drawLine(
                            color = trackColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f
                        )
                    }
                    values.forEachIndexed { index, seconds ->
                        val key = keys[index]
                        val fraction = (seconds.toFloat() / maxSeconds.toFloat()).coerceIn(0f, 1f)
                        val h = (chartHeight * fraction).coerceAtLeast(if (seconds > 0) 4f else 0f)
                        val left = index * slot + (slot - barWidth) / 2f
                        val top = chartHeight - h
                        val isToday = key == todayKey
                        drawRoundRect(
                            color = trackColor.copy(alpha = 0.35f),
                            topLeft = Offset(left, chartHeight - 3f),
                            size = Size(barWidth, 3f),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                        )
                        if (h > 0f) {
                            val color = if (isToday) todayColor else barColor
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    listOf(color, color.copy(alpha = 0.62f)),
                                    startY = top,
                                    endY = chartHeight
                                ),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(barWidth / 2.2f, barWidth / 2.2f)
                            )
                        }
                    }
                }
                // Accessible labels below the chart: weekday for weekly, date ticks for monthly.
                if (showWeekday) {
                    Row(Modifier.fillMaxWidth()) {
                        keys.forEachIndexed { index, key ->
                            val isToday = key == overview.todayKey
                            val seconds = overview.dailySecondsFor(key)
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    weekdayShort(key, arabic),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    if (seconds > 0) formatDurationText(seconds, arabic) else "—",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        listOf(0, 9, 19, 29).forEach { i ->
                            val key = keys.getOrNull(i)
                            if (key != null) {
                                Text(
                                    dayNumberOf(key),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (key == overview.todayKey) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------------- Achievements ----------------
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tr(arabic, "الإنجازات", "Achievements"),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${overview.unlockedCount} / ${FocusAchievements.all.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 4.dp)) {
                FocusAchievements.all.forEachIndexed { index, def ->
                    val unlocked = def.id in overview.unlockedAchievementIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FocusBadge(
                            icon = if (unlocked) Icons.Outlined.AutoAwesome else Icons.Outlined.Lock,
                            tint = if (unlocked) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                def.title(arabic),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                def.desc(arabic),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (unlocked) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    tr(arabic, "مكتمل", "Done"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FocusGreen
                                )
                                Text(
                                    "+${def.rewardCoins} / +${def.rewardPoints}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FocusGold
                                )
                            }
                        } else {
                            Text(
                                "+${def.rewardCoins}",
                                style = MaterialTheme.typography.labelMedium,
                                color = FocusGold.copy(alpha = 0.85f)
                            )
                        }
                    }
                    if (index < FocusAchievements.all.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }

        // ---------------- Reward history ----------------
        Text(tr(arabic, "سجل المكافآت", "Reward history"), style = MaterialTheme.typography.titleMedium)
        if (rewardEvents.isEmpty()) {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.EmojiEvents, FocusGold)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        tr(
                            arabic,
                            "كل جلسة ناجحة تُضيف عملة ونقاطاً إلى سجلك الدائم هنا.",
                            "Every successful session adds coins and points to your permanent ledger here."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    val shown = rewardEvents.take(12)
                    shown.forEachIndexed { index, event ->
                        val isAchievement = event.kind == "ACHIEVEMENT"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FocusBadge(
                                icon = if (isAchievement) Icons.Outlined.EmojiEvents else Icons.Outlined.Timer,
                                tint = if (isAchievement) FocusTeal else FocusGold,
                                size = 34.dp,
                                iconSize = 17.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (arabic) event.descriptionAr else event.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    formatFullDate(event.createdAt, arabic),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                if (event.coins > 0) {
                                    Text(
                                        "+${event.coins}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = FocusGold
                                    )
                                }
                                if (event.points > 0) {
                                    Text(
                                        "+${event.points} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FocusTeal
                                    )
                                }
                            }
                        }
                        if (index < shown.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        // ---------------- Recent sessions ----------------
        Text(tr(arabic, "آخر الجلسات", "Recent sessions"), style = MaterialTheme.typography.titleMedium)
        if (overview.sessions.isEmpty()) {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.History, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        tr(
                            arabic,
                            "لا توجد جلسات بعد. ابدأ أول جلسة تركيز لتظهر إحصاءاتك هنا.",
                            "No sessions yet. Start your first focus session and your stats will appear here."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    overview.sessions.sortedByDescending { it.completedAt }.take(10).forEachIndexed { index, session ->
                        val completed = session.status == "COMPLETED"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FocusBadge(
                                icon = if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.Timer,
                                tint = if (completed) FocusGreen else FocusGold,
                                size = 34.dp,
                                iconSize = 17.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    tr(
                                        arabic,
                                        "${formatDurationText(session.focusedSeconds, arabic)} تركيز من ${session.plannedMinutes} دقيقة",
                                        "${formatDurationText(session.focusedSeconds, arabic)} focused of ${session.plannedMinutes} min"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    formatFullDate(session.completedAt, arabic) +
                                        if (session.deepFocus) tr(arabic, " • تركيز عميق", " • Deep Focus") else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "+${session.coinsAwarded}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = FocusGold
                                )
                                if (!completed) {
                                    Text(
                                        tr(arabic, "جزئية", "Partial"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (index < minOf(10, overview.sessions.size) - 1) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }

        if (!overview.hasAnySession) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.AutoAwesome, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        tr(
                            arabic,
                            "أول جلسة 25 دقيقة تكفي لشراء أول عنصر في المدينة!",
                            "Your first 25-minute session is enough to buy your first city item!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
