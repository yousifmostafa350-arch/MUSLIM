package com.muslim.app.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.muslim.app.ui.theme.GlassPanel
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.GradientButton
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDateTime(millis: Long, arabic: Boolean = false): String {
    val locale = if (arabic) Locale("ar") else Locale.US
    return SimpleDateFormat("d MMM yyyy · hh:mm a", locale).format(Date(millis))
}

fun formatDate(millis: Long, arabic: Boolean = false): String {
    val locale = if (arabic) Locale("ar") else Locale.US
    return SimpleDateFormat("EEE، d MMM yyyy", locale).format(Date(millis))
}

fun formatTime(millis: Long, arabic: Boolean = false): String {
    val locale = if (arabic) Locale("ar") else Locale.US
    return SimpleDateFormat("hh:mm a", locale).format(Date(millis))
}

fun formatDateTimeInput(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))

fun formatDayInput(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

fun parseInputMillis(value: String): Long? =
    try {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { isLenient = false }.parse(value)?.time
    } catch (_: ParseException) {
        null
    }

/** Shared text field colours so every input in MUSLIM matches the premium glass language. */
@Composable
fun premiumTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f),
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.16f),
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
)

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val p = LocalMuslimPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .glassSurface(
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        elevation = 4.dp
                    )
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val p = LocalMuslimPalette.current
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(p.violet, p.blue)))
            )
            Spacer(Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        }
        action?.invoke()
    }
}

@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    val p = LocalMuslimPalette.current
    val shape = MaterialTheme.shapes.large
    val isGlass = containerColor == MaterialTheme.colorScheme.surface
    val fill = if (isGlass) {
        Brush.verticalGradient(listOf(p.cardTop, p.cardBottom))
    } else {
        Brush.verticalGradient(listOf(containerColor.copy(alpha = 0.94f), containerColor.copy(alpha = 0.80f)))
    }
    val border = if (borderColor != null) {
        Brush.verticalGradient(listOf(borderColor, borderColor.copy(alpha = 0.5f)))
    } else {
        Brush.verticalGradient(listOf(p.cardBorderTop, p.cardBorderBottom))
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (onClick != null) 12.dp else 6.dp,
                shape = shape,
                ambientColor = p.glowViolet.copy(alpha = if (p.isDark) 0.45f else 0.25f),
                spotColor = p.glowBlue.copy(alpha = if (p.isDark) 0.35f else 0.18f)
            )
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) { content() }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.32f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    val p = LocalMuslimPalette.current
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 26.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(p.violet.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = size.minDimension / 2f
                    ),
                    radius = size.minDimension / 2f,
                    center = center
                )
                drawCircle(p.violet.copy(alpha = 0.22f), radius = size.minDimension * 0.34f, style = Stroke(1.2.dp.toPx()))
                drawCircle(p.blue.copy(alpha = 0.14f), radius = size.minDimension * 0.46f, style = Stroke(1.dp.toPx()))
            }
            GlowIconBadge(icon = icon, tint = p.violet, size = 48.dp, iconSize = 24.dp, shape = RoundedCornerShape(16.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    caption: String? = null,
    onClick: (() -> Unit)? = null
) {
    SurfaceCard(modifier = modifier, onClick = onClick) {
        Box(Modifier.fillMaxWidth().padding(14.dp)) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.98f, 0f),
                        radius = size.width * 0.8f
                    ),
                    radius = size.width * 0.8f,
                    center = Offset(size.width * 0.98f, 0f)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                GlowIconBadge(
                    icon = icon,
                    tint = accent,
                    size = 38.dp,
                    iconSize = 19.dp,
                    shape = RoundedCornerShape(13.dp)
                )
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!caption.isNullOrBlank()) {
                    Text(
                        caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LabeledSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalMuslimPalette.current
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = p.violet,
                checkedBorderColor = p.violet,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
    }
}

@Composable
fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    val p = LocalMuslimPalette.current
    val shape = RoundedCornerShape(50)
    val bg: Brush = if (selected) {
        Brush.horizontalGradient(listOf(p.violet, p.blue))
    } else {
        SolidColor(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (p.isDark) 0.6f else 0.85f))
    }
    val borderBrush: Brush = if (selected) {
        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.4f), Color.White.copy(alpha = 0.08f)))
    } else {
        SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f))
    }
    Box(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderBrush, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun <T> ChipRow(
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (value, label) ->
            SelectableChip(label = label, selected = selected == value, onClick = { onSelect(value) })
        }
    }
}

@Composable
fun DropdownSelector(
    label: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second ?: selected
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label.isNotBlank()) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (enabled) 1f else 0.5f)
                    .glassSurface(shape = MaterialTheme.shapes.medium, elevation = 2.dp)
                    .clickable(enabled = enabled) { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    selectedLabel,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 320.dp)
            ) {
                options.forEach { (value, text) ->
                    DropdownMenuItem(
                        text = { Text(text) },
                        onClick = {
                            expanded = false
                            onSelect(value)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FormDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmLabel: String,
    arabic: Boolean,
    confirmEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val p = LocalMuslimPalette.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 700.dp)
                    .glassSurface(shape = MaterialTheme.shapes.extraLarge, elevation = 24.dp)
            ) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .width(4.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.verticalGradient(listOf(p.violet, p.blue)))
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .glassSurface(
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    elevation = 0.dp
                                )
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = if (arabic) "إغلاق" else "Close",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(if (arabic) "إلغاء" else "Cancel")
                        }
                        GradientButton(
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 11.dp)
                        ) {
                            Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DateTimeField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    arabic: Boolean,
    modifier: Modifier = Modifier,
    allowClear: Boolean = true
) {
    val context = LocalContext.current
    val existing = remember(value) {
        if (value.isBlank()) null else runCatching {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { isLenient = false }.parse(value)
        }.getOrNull()
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = {
                    val base = Calendar.getInstance().apply {
                        existing?.let { timeInMillis = it.time }
                        if (existing == null) add(Calendar.HOUR_OF_DAY, 1)
                    }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val date = Calendar.getInstance().apply {
                                set(Calendar.YEAR, year)
                                set(Calendar.MONTH, month)
                                set(Calendar.DAY_OF_MONTH, day)
                            }
                            val initialHour = if (existing != null) base.get(Calendar.HOUR_OF_DAY) else 9
                            val initialMinute = if (existing != null) base.get(Calendar.MINUTE) else 0
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    onChange(
                                        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date.time) +
                                            String.format(Locale.US, " %02d:%02d", hour, minute)
                                    )
                                },
                                initialHour,
                                initialMinute,
                                true
                            ).show()
                        },
                        base.get(Calendar.YEAR),
                        base.get(Calendar.MONTH),
                        base.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    value.ifBlank {
                        if (arabic) "اختر التاريخ والوقت" else "Pick date & time"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
            }
            if (allowClear && value.isNotBlank()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = if (arabic) "مسح" else "Clear")
                }
            }
        }
    }
}

@Composable
fun TimeField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    arabic: Boolean,
    modifier: Modifier = Modifier,
    allowClear: Boolean = true
) {
    val context = LocalContext.current
    val parts = remember(value) {
        val match = Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$").matchEntire(value.trim())
        if (match == null) null else match.groupValues[1].toInt() to match.groupValues[2].toInt()
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> onChange(String.format(Locale.US, "%02d:%02d", hour, minute)) },
                        parts?.first ?: 8,
                        parts?.second ?: 0,
                        true
                    ).show()
                },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    value.ifBlank { if (arabic) "بدون وقت" else "No time" },
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    textAlign = TextAlign.Start
                )
            }
            if (allowClear && value.isNotBlank()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = if (arabic) "مسح" else "Clear")
                }
            }
        }
    }
}

@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    placeholder: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        placeholder = placeholder?.let { { Text(it) } },
        shape = MaterialTheme.shapes.medium,
        colors = premiumTextFieldColors()
    )
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val p = LocalMuslimPalette.current
    val fraction = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
    ) {
        if (fraction > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(Brush.horizontalGradient(listOf(color, p.blue, p.violet)))
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(
                    confirmLabel,
                    color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } }
    )
}

/** Translucent glass action chip for use inside dark GradientHero panels. */
@Composable
fun HeroActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.13f))
            .border(
                1.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.46f), Color.White.copy(alpha = 0.10f))),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp), tint = LocalContentColor.current)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GradientHero(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val p = LocalMuslimPalette.current
    val transition = rememberInfiniteTransition(label = "heroGlow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8200, easing = LinearEasing), RepeatMode.Reverse),
        label = "heroPhase"
    )
    val shape = MaterialTheme.shapes.large
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = p.violet.copy(alpha = 0.55f),
                spotColor = p.blue.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(Brush.linearGradient(0f to p.heroStart, 0.52f to p.heroMid, 1f to p.heroEnd))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(p.heroAccent.copy(alpha = 0.58f), Color.Transparent),
                        center = Offset(size.width * (0.08f + phase * 0.14f), size.height * 0.04f),
                        radius = size.width * 0.78f
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF2E9BFF).copy(alpha = 0.34f), Color.Transparent),
                        center = Offset(size.width * 0.96f, size.height * (0.88f - phase * 0.12f)),
                        radius = size.width * 0.72f
                    )
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.085f),
                    radius = size.width * 0.44f,
                    center = Offset(size.width * 0.96f, -size.height * 0.08f),
                    style = Stroke(width = 1.3.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.055f),
                    radius = size.width * 0.31f,
                    center = Offset(size.width * 0.96f, -size.height * 0.08f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = p.heroAccent.copy(alpha = 0.12f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * 0.02f, size.height * 1.04f),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Small deterministic sparkle accents.
                val spots = listOf(
                    Triple(0.16f, 0.22f, 1.5f),
                    Triple(0.72f, 0.18f, 1.1f),
                    Triple(0.86f, 0.62f, 1.6f),
                    Triple(0.34f, 0.82f, 1.0f),
                    Triple(0.56f, 0.38f, 0.9f)
                )
                for ((sx, sy, sr) in spots) {
                    drawCircle(
                        Color.White.copy(alpha = 0.32f),
                        radius = sr.dp.toPx(),
                        center = Offset(size.width * sx, size.height * sy)
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.07f), p.heroAccent.copy(alpha = 0.35f))
                ),
                shape = shape
            )
            .padding(18.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides Color(0xFFF6F3FF)) {
            content()
        }
    }
}
