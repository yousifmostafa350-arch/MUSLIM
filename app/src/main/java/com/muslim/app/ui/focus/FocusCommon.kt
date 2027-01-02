package com.muslim.app.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.muslim.app.focus.FocusTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Chooses the Arabic or English string depending on the active app language. */
internal fun tr(arabic: Boolean, ar: String, en: String): String = if (arabic) ar else en

internal val FocusGold = Color(0xFFF2B33D)
internal val FocusGoldDeep = Color(0xFFB77A12)
internal val FocusGreen = Color(0xFF3FA86B)
internal val FocusTeal = Color(0xFF2FA79A)
internal val FocusRose = Color(0xFFE0607A)

/** Formats a number of seconds as mm:ss, or h:mm:ss for sessions of an hour or more. */
internal fun formatClock(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0L)
    val hours = s / 3600L
    val minutes = (s % 3600L) / 60L
    val secs = s % 60L
    return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    else String.format(Locale.US, "%02d:%02d", minutes, secs)
}

internal fun formatMillisClock(millis: Long): String {
    val total = ((millis.coerceAtLeast(0L) + 999L) / 1000L)
    return formatClock(total)
}

/** "1h 20m" / "1 س 20 د" style duration plus compact minute form. */
internal fun formatDurationText(seconds: Int, arabic: Boolean): String {
    val mins = seconds.coerceAtLeast(0) / 60
    if (mins < 60) return tr(arabic, "$mins د", "${mins}m")
    val h = mins / 60
    val m = mins % 60
    return if (m == 0) tr(arabic, "${h} س", "${h}h")
    else tr(arabic, "${h} س ${m} د", "${h}h ${m}m")
}

/** Decimal hours like "12.5 h" used on dashboard tiles. */
internal fun formatHoursText(seconds: Int, arabic: Boolean): String {
    val hours = seconds.coerceAtLeast(0) / 3600f
    return if (hours >= 10f || hours == 0f) {
        tr(arabic, String.format(Locale.US, "%.0f س", hours), String.format(Locale.US, "%.0f h", hours))
    } else {
        tr(arabic, String.format(Locale.US, "%.1f س", hours), String.format(Locale.US, "%.1f h", hours))
    }
}

internal fun dayNumberOf(key: String): String = key.substringAfterLast('-').trimStart('0').ifEmpty { "0" }

/** Localised short weekday letter(s) for a dayKey (yyyy-MM-dd), independent of locale data. */
internal fun weekdayShort(dayKey: String, arabic: Boolean): String {
    val epoch = FocusTime.epochDay(dayKey) ?: return ""
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    cal.timeInMillis = epoch * 86_400_000L + 12L * 3_600_000L
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    val en = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val ar = listOf("أحد", "اثن", "ثلا", "أرب", "خمي", "جمع", "سبت")
    return (if (arabic) ar else en)[(dow - 1).coerceIn(0, 6)]
}

internal fun formatShortDate(dayKey: String, arabic: Boolean): String =
    tr(arabic, "يوم $dayKey", dayKey)

internal fun formatFullDate(millis: Long, arabic: Boolean): String {
    val locale = if (arabic) Locale("ar") else Locale.US
    return runCatching { SimpleDateFormat("EEE d MMM • h:mm a", locale).format(Date(millis)) }
        .getOrDefault(SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis)))
}

/** Small round icon badge used across focus cards. */
@Composable
internal fun FocusBadge(icon: ImageVector, tint: Color, size: Dp = 34.dp, iconSize: Dp = 18.dp) {
    Surface(shape = RoundedCornerShape(12.dp), color = tint.copy(alpha = 0.16f)) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
internal fun FocusCoinRow(amount: Int, arabic: Boolean, modifier: Modifier = Modifier, color: Color = FocusGold) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Outlined.Star, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Text("$amount", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
internal fun FocusMetricColumn(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Color.Unspecified) {
    val resolved = if (valueColor == Color.Unspecified) LocalContentColor.current else valueColor
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = resolved, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalContentColor.current.copy(alpha = 0.76f), textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
internal fun FocusEmptyHint(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
        Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp).size(24.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun FocusLabelValueRow(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
