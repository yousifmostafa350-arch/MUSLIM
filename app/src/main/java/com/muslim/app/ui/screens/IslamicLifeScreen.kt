package com.muslim.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.muslim.app.data.AdhkarLibrary
import com.muslim.app.data.AppSettings
import com.muslim.app.data.IslamicDailyLogEntity
import com.muslim.app.data.PrayerMethods
import com.muslim.app.data.PrayerTimesCalculator
import com.muslim.app.data.QuranBookmarkEntity
import com.muslim.app.data.cityTimeZoneOffsetHours
import com.muslim.app.data.dayKey
import com.muslim.app.data.findPrayerCity
import com.muslim.app.data.prayerCities
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.DropdownSelector
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.theme.GradientButton
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.LabeledSwitchRow
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.RingGauge
import com.muslim.app.ui.theme.glassSurface
import java.util.Calendar

@Composable
fun IslamicLifeScreen(viewModel: MuslimViewModel, settings: AppSettings, arabic: Boolean, onBack: () -> Unit) {
    val p = LocalMuslimPalette.current
    val context = LocalContext.current
    val todayKey = remember { dayKey() }
    val saved by viewModel.islamicToday.collectAsState()
    val dhikrCounts by viewModel.dhikrCountsToday.collectAsState()
    val bookmarks by viewModel.quranBookmarks.collectAsState()
    val log = saved ?: IslamicDailyLogEntity(dateKey = todayKey)
    val prayers = listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha)
    val prayerNames = if (arabic) listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء") else listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    val allTimesLabels = if (arabic) listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء") else listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.setPrayerNotifications(granted)
    }

    var showMorning by remember { mutableStateOf(false) }
    var showEvening by remember { mutableStateOf(false) }
    var showBookmarkDialog by remember { mutableStateOf(false) }

    fun saveLog(updated: IslamicDailyLogEntity) = viewModel.saveIslamicDay(updated.copy(dateKey = todayKey))

    val city = findPrayerCity(settings.prayerCity)
    val method = PrayerMethods.byId(settings.prayerMethod)
    val calendar = Calendar.getInstance()
    val times = PrayerTimesCalculator.calculate(
        calendar, city.latitude, city.longitude, cityTimeZoneOffsetHours(city, calendar), method
    )
    val nowMinute = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    val next = PrayerTimesCalculator.nextPrayer(times, nowMinute)
    val cityOptions = prayerCities.map { it.id to (if (arabic) it.nameAr else it.nameEn) }
    val countMap = remember(dhikrCounts) { dhikrCounts.associate { it.dhikrId to it.count } }
    val nextMinute = listOf(times.fajr, times.dhuhr, times.asr, times.maghrib, times.isha)[next.first]
    val remainingLabel = if (arabic) {
        if (next.second >= 60) "بعد ${next.second / 60} ساعة و${next.second % 60} دقيقة" else "بعد ${next.second} دقيقة"
    } else {
        if (next.second >= 60) "in ${next.second / 60}h ${next.second % 60}m" else "in ${next.second} min"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 34.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = if (arabic) "حياتي الإسلامية" else "Islamic Life",
                subtitle = if (arabic) "وردك وصلاتك وأذكارك، محفوظة على جهازك" else "Your prayers, Quran and adhkar, saved on your device",
                onBack = onBack
            )
        }

        item {
            GradientHero {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.SelfImprovement,
                            tint = Color(0xFFFFD37A),
                            size = 44.dp,
                            iconSize = 22.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (arabic) "الصلاة القادمة" else "NEXT PRAYER",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (arabic) 0.sp else 1.8.sp),
                                color = Color.White.copy(alpha = 0.68f)
                            )
                            Text(
                                (if (arabic) prayerNames else listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"))[next.first] +
                                    " · " + (if (arabic) city.nameAr else city.nameEn),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                PrayerTimesCalculator.format(nextMinute),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                remainingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD37A)
                            )
                        }
                    }
                    Text(
                        if (arabic) "المواعيد تقديرية حسب الحساب الفلكي؛ راجع تقويم مسجدك للاحتياط."
                        else "Times are calculated estimates; check your local mosque calendar to be sure.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.76f)
                    )
                }
            }
        }

        item {
            SurfaceCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.MenuBook,
                            tint = p.cyan,
                            size = 38.dp,
                            iconSize = 19.dp,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (arabic) "مواقيت الصلاة" else "Prayer times", style = MaterialTheme.typography.titleMedium)
                            Text(
                                (if (arabic) city.nameAr else city.nameEn) + " · " + (if (arabic) method.nameAr else method.nameEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Pill(if (arabic) "تقديري" else "Calculated", MaterialTheme.colorScheme.tertiary)
                    }
                    Spacer(Modifier.height(4.dp))
                    val ordered = times.ordered()
                    val prayerIndexForRow = listOf(0, null, 1, 2, 3, 4)
                    ordered.forEachIndexed { index, minute ->
                        val isNext = prayerIndexForRow[index] == next.first
                        val rowShape = RoundedCornerShape(13.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .then(
                                    if (isNext) {
                                        Modifier
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(p.violet.copy(alpha = 0.30f), p.blue.copy(alpha = 0.14f))
                                                )
                                            )
                                            .border(1.dp, p.violet.copy(alpha = 0.38f), rowShape)
                                    } else Modifier
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isNext -> p.gold
                                            prayerIndexForRow[index] == null -> p.gold.copy(alpha = 0.55f)
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                        }
                                    )
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                allTimesLabels[index],
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isNext) {
                                Pill(if (arabic) "القادمة" else "Next", p.violet)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                PrayerTimesCalculator.format(minute),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                            )
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    DropdownSelector(
                        label = if (arabic) "المدينة" else "City",
                        selected = settings.prayerCity,
                        options = cityOptions,
                        onSelect = { viewModel.setPrayerCity(it) }
                    )
                    LabeledSwitchRow(
                        title = if (arabic) "تنبيهات الصلاة" else "Prayer reminders",
                        subtitle = if (arabic) "تنبيه عند دخول وقت كل صلاة. قد يتأخر قليلًا حسب نظام أندرويد." else "Alert at each prayer time. Android may delay it slightly.",
                        checked = settings.prayerNotificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) viewModel.setPrayerNotifications(false)
                            else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else viewModel.setPrayerNotifications(true)
                        }
                    )
                }
            }
        }

        item {
            SectionTitle(if (arabic) "سجل الصلوات" else "Prayer check-in")
        }
        item {
            SurfaceCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (arabic) "تم تسجيل ${prayers.count { it }} من 5" else "${prayers.count { it }} of 5 logged",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        if (prayers.any { it }) {
                            TextButton(onClick = {
                                saveLog(log.copy(fajr = false, dhuhr = false, asr = false, maghrib = false, isha = false))
                            }) { Text(if (arabic) "مسح الكل" else "Clear") }
                        }
                    }
                    ProgressBar(prayers.count { it } / 5f, color = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.height(2.dp))
                    prayerNames.forEachIndexed { index, name ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (prayers[index]) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f) else Color.Transparent
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = prayers[index],
                                onCheckedChange = { checked ->
                                    val nextPrayers = prayers.toMutableList().also { it[index] = checked }
                                    saveLog(
                                        log.copy(
                                            fajr = nextPrayers[0], dhuhr = nextPrayers[1], asr = nextPrayers[2],
                                            maghrib = nextPrayers[3], isha = nextPrayers[4]
                                        )
                                    )
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.tertiary,
                                    checkmarkColor = MaterialTheme.colorScheme.onTertiary,
                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (prayers[index]) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(if (arabic) "ورد القرآن" else "Quran reading")
        }
        item {
            SurfaceCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val quranProgress = log.quranPages.toFloat() / settings.quranDailyTarget.coerceAtLeast(1)
                        RingGauge(
                            progress = quranProgress,
                            modifier = Modifier.size(82.dp),
                            strokeWidth = 8.dp,
                            colors = listOf(p.cyan, p.blue, p.violet),
                            startAngle = -90f,
                            sweepAngle = 360f
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "${log.quranPages}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (arabic) "صفحة" else "pages",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                if (arabic) "ورد اليوم" else "Today's portion",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (arabic) "الهدف اليومي: ${settings.quranDailyTarget} صفحة" else "Daily target: ${settings.quranDailyTarget} pages",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (log.quranPages >= settings.quranDailyTarget) {
                                Pill(if (arabic) "تم الهدف ✓" else "Target met ✓", MaterialTheme.colorScheme.tertiary)
                            } else {
                                val left = (settings.quranDailyTarget - log.quranPages).coerceAtLeast(0)
                                Text(
                                    if (arabic) "باقي $left صفحة" else "$left pages to go",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { saveLog(log.copy(quranPages = (log.quranPages - 1).coerceAtLeast(0))) },
                            enabled = log.quranPages > 0,
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (arabic) "صفحة" else "Page")
                        }
                        GradientButton(
                            onClick = { saveLog(log.copy(quranPages = (log.quranPages + 1).coerceAtMost(9999))) },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (arabic) "صفحة +1" else "Page +1", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(if (arabic) "أذكار الصباح والمساء" else "Morning & evening adhkar")
        }
        item {
            SurfaceCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdhkarCounterRow(
                        title = if (arabic) "أذكار الصباح" else "Morning adhkar",
                        count = log.morningAdhkar,
                        target = settings.morningAdhkarTarget,
                        arabic = arabic,
                        onIncrement = { if (log.morningAdhkar < 99) saveLog(log.copy(morningAdhkar = log.morningAdhkar + 1)) },
                        onDecrement = { saveLog(log.copy(morningAdhkar = (log.morningAdhkar - 1).coerceAtLeast(0))) },
                        expanded = showMorning,
                        onToggleExpand = { showMorning = !showMorning }
                    )
                    if (showMorning) {
                        AdhkarList(AdhkarLibrary.morning, arabic)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    AdhkarCounterRow(
                        title = if (arabic) "أذكار المساء" else "Evening adhkar",
                        count = log.eveningAdhkar,
                        target = settings.eveningAdhkarTarget,
                        arabic = arabic,
                        onIncrement = { if (log.eveningAdhkar < 99) saveLog(log.copy(eveningAdhkar = log.eveningAdhkar + 1)) },
                        onDecrement = { saveLog(log.copy(eveningAdhkar = (log.eveningAdhkar - 1).coerceAtLeast(0))) },
                        expanded = showEvening,
                        onToggleExpand = { showEvening = !showEvening }
                    )
                    if (showEvening) {
                        AdhkarList(AdhkarLibrary.evening, arabic)
                    }
                }
            }
        }

        item {
            SectionTitle(if (arabic) "المسبحة والأذكار" else "Tasbeeh & dhikr")
        }
        items(AdhkarLibrary.adhkar, key = { it.id }) { dhikr ->
            val count = countMap[dhikr.id] ?: 0
            val done = count >= dhikr.target
            SurfaceCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                dhikr.arabic,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                (if (arabic) dhikr.transliteration else dhikr.english) + " · ${dhikr.source}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (done) Brush.horizontalGradient(listOf(p.violet, p.blue))
                                    else Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                "$count/${dhikr.target}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (done) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    ProgressBar(count.toFloat() / dhikr.target.coerceAtLeast(1))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        GradientButton(
                            onClick = { viewModel.incrementDhikr(dhikr.id, 1) },
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(if (arabic) "سبّح +1" else "Count +1", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetDhikr(dhikr.id) },
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(if (arabic) "تصفير" else "Reset")
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(
                if (arabic) "علامات القرآن" else "Quran bookmarks",
                action = {
                    TextButton(onClick = { showBookmarkDialog = true }) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (arabic) "إضافة" else "Add")
                    }
                }
            )
        }
        if (bookmarks.isEmpty()) {
            item {
                SurfaceCard {
                    EmptyState(
                        Icons.Outlined.MenuBook,
                        if (arabic) "احفظ مكانك في القرآن" else "Save your place in the Quran",
                        if (arabic) "أضف سورة ورقم آية وملاحظة صغيرة للرجوع إليها بسرعة."
                        else "Add a surah, ayah number and a short note to return to quickly."
                    )
                }
            }
        }
        items(bookmarks, key = { it.id }) { bookmark ->
            BookmarkCard(bookmark = bookmark, arabic = arabic, onDelete = { viewModel.deleteQuranBookmark(bookmark.id) })
        }
    }

    if (showBookmarkDialog) {
        BookmarkDialog(
            arabic = arabic,
            onDismiss = { showBookmarkDialog = false },
            onSave = { surah, ayah, note ->
                viewModel.addQuranBookmark(surah, ayah, note)
                showBookmarkDialog = false
            }
        )
    }
}

@Composable
private fun AdhkarCounterRow(
    title: String,
    count: Int,
    target: Int,
    arabic: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val p = LocalMuslimPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlowIconBadge(
                icon = Icons.Outlined.SelfImprovement,
                tint = p.blue,
                size = 36.dp,
                iconSize = 18.dp,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    if (arabic) "$count مرة · الهدف $target" else "$count times · target $target",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (count >= target) {
                Pill(if (arabic) "تم ✓" else "Done ✓", p.cyan)
                Spacer(Modifier.width(4.dp))
            }
            TextButton(onClick = onToggleExpand) {
                Text(
                    if (arabic) (if (expanded) "إخفاء" else "الأذكار") else (if (expanded) "Hide" else "Adhkar"),
                    maxLines = 1
                )
                Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
            }
        }
        ProgressBar(count.toFloat() / target.coerceAtLeast(1), color = p.blue)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDecrement,
                enabled = count > 0,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            GradientButton(
                onClick = onIncrement,
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text("+1", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AdhkarList(items: List<String>, arabic: Boolean) {
    val p = LocalMuslimPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(shape = MaterialTheme.shapes.medium, elevation = 0.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { text ->
                Row(verticalAlignment = Alignment.Top) {
                    Text("•", color = p.blue, modifier = Modifier.width(14.dp))
                    Text(
                        text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start
                    )
                }
            }
            Text(
                if (arabic) "المصادر مذكورة بعد كل ذكر؛ راجعها مع أهل العلم." else "Sources are listed with each dhikr; verify with people of knowledge.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BookmarkCard(bookmark: QuranBookmarkEntity, arabic: Boolean, onDelete: () -> Unit) {
    val p = LocalMuslimPalette.current
    SurfaceCard {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlowIconBadge(
                icon = Icons.Outlined.MenuBook,
                tint = p.cyan,
                size = 40.dp,
                iconSize = 20.dp,
                shape = RoundedCornerShape(13.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    (if (arabic) "سورة " else "Surah ") + bookmark.surahName + " · " + (if (arabic) "آية " else "Ayah ") + bookmark.ayahNumber,
                    style = MaterialTheme.typography.titleSmall
                )
                if (bookmark.note.isNotBlank()) {
                    Text(bookmark.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatDateTime(bookmark.createdAt, arabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun BookmarkDialog(arabic: Boolean, onDismiss: () -> Unit, onSave: (String, Int, String) -> Unit) {
    var surah by remember { mutableStateOf("") }
    var ayah by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val ayahNumber = ayah.trim().toIntOrNull()
    val valid = surah.isNotBlank() && ayahNumber != null && ayahNumber > 0
    FormDialog(
        title = if (arabic) "علامة قرآن جديدة" else "New Quran bookmark",
        onDismiss = onDismiss,
        onConfirm = { if (valid) onSave(surah.trim(), ayahNumber!!, note) },
        confirmLabel = if (arabic) "حفظ" else "Save",
        arabic = arabic,
        confirmEnabled = valid
    ) {
        FormTextField(surah, { surah = it }, if (arabic) "اسم السورة" else "Surah name", placeholder = if (arabic) "مثال: الكهف" else "e.g. Al-Kahf")
        FormTextField(
            ayah, { value -> if (value.all { it.isDigit() } && value.length <= 4) ayah = value },
            if (arabic) "رقم الآية" else "Ayah number",
            placeholder = "1"
        )
        FormTextField(note, { note = it }, if (arabic) "ملاحظة (اختياري)" else "Note (optional)", singleLine = false, minLines = 2)
    }
}
