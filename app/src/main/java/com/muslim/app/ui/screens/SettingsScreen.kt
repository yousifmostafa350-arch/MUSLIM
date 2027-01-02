package com.muslim.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.BuildConfig
import com.muslim.app.data.AppSettings
import com.muslim.app.data.PrayerMethods
import com.muslim.app.data.findPrayerCity
import com.muslim.app.data.prayerCities
import com.muslim.app.notifications.NotificationCenter
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ChipRow
import com.muslim.app.ui.components.DropdownSelector
import com.muslim.app.ui.theme.GradientButton
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.LabeledSwitchRow
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.TimeField
import com.muslim.app.ui.components.premiumTextFieldColors
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface

@Composable
fun SettingsScreen(
    viewModel: MuslimViewModel,
    settings: AppSettings,
    arabic: Boolean,
    onBack: () -> Unit
) {
    val p = LocalMuslimPalette.current
    val city = findPrayerCity(settings.prayerCity)
    val context = LocalContext.current
    val keyConfigured by viewModel.aiKeyConfigured.collectAsState()
    var hasPermission by remember { mutableStateOf(NotificationCenter.hasPermission(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    var aiBaseUrl by remember(settings.aiBaseUrl) { mutableStateOf(settings.aiBaseUrl) }
    var aiModel by remember(settings.aiModel) { mutableStateOf(settings.aiModel) }
    var aiKey by remember { mutableStateOf("") }
    var aiEnabled by remember(settings.aiEnabled) { mutableStateOf(settings.aiEnabled) }
    var aiNotice by remember { mutableStateOf<String?>(null) }

    fun saveAi(enabled: Boolean = aiEnabled, clearKey: Boolean = false) {
        viewModel.saveAiConfig(aiBaseUrl, aiModel, aiKey.ifBlank { null }, enabled, clearKey)
        if (clearKey || aiKey.isNotBlank()) aiKey = ""
        aiNotice = if (arabic) "تم حفظ إعدادات الذكاء الاصطناعي." else "AI settings saved."
    }

    val languageOptions = listOf("ar" to "العربية", "en" to "English")
    val themeOptions = listOf(
        "dark" to (if (arabic) "داكن" else "Dark"),
        "light" to (if (arabic) "فاتح" else "Light"),
        "system" to (if (arabic) "حسب النظام" else "System")
    )
    val cityOptions = prayerCities.map { it.id to (if (arabic) it.nameAr else it.nameEn) }
    val methodOptions = PrayerMethods.all.map { it.id to (if (arabic) it.nameAr else it.nameEn) }
    val providerPresets = listOf(
        "OpenAI" to ("https://api.openai.com/v1" to "gpt-4o-mini"),
        "OpenRouter" to ("https://openrouter.ai/api/v1" to "openai/gpt-4o-mini"),
        "Ollama (local)" to ("http://127.0.0.1:11434/v1" to "llama3.2")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = if (arabic) "الإعدادات" else "Settings",
                subtitle = if (arabic) "كذا خلي MUSLIM على مزاجك" else "Make MUSLIM work the way you like",
                onBack = onBack
            )
        }

        item {
            GradientHero {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlowIconBadge(
                        icon = Icons.Outlined.Palette,
                        tint = Color(0xFFFFD37A),
                        size = 44.dp,
                        iconSize = 22.dp,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (arabic) "تجربتك الخاصة" else "YOUR EXPERIENCE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (arabic) 0.sp else 2.sp),
                            color = Color.White.copy(alpha = 0.68f)
                        )
                        Text(
                            if (arabic) "خصص MUSLIM على ذوقك" else "Tailor MUSLIM to you",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            (languageOptions.firstOrNull { it.first == settings.language }?.second ?: settings.language) +
                                " · " +
                                (themeOptions.firstOrNull { it.first == settings.themeMode }?.second ?: settings.themeMode) +
                                " · " +
                                (if (arabic) city.nameAr else city.nameEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.Translate, title = if (arabic) "اللغة والاتجاه" else "Language & direction", accent = p.blue) {
                ChipRow(items = languageOptions, selected = settings.language, onSelect = { viewModel.setLanguage(it) })
                Text(
                    if (arabic) "العربية هي الافتراضية مع اتجاه من اليمين لليسار. English يفعّل اتجاه LTR."
                    else "Arabic is default with RTL layout. English switches the whole app to LTR.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.Palette, title = if (arabic) "المظهر" else "Appearance", accent = p.violet) {
                ChipRow(items = themeOptions, selected = settings.themeMode, onSelect = { viewModel.setThemeMode(it) })
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.SelfImprovement, title = if (arabic) "الصلاة والورد" else "Prayer & daily worship", accent = p.cyan) {
                DropdownSelector(
                    label = if (arabic) "مدينتك لحساب المواقيت" else "Your city for prayer times",
                    selected = settings.prayerCity,
                    options = cityOptions,
                    onSelect = { viewModel.setPrayerCity(it) }
                )
                DropdownSelector(
                    label = if (arabic) "طريقة الحساب" else "Calculation method",
                    selected = settings.prayerMethod,
                    options = methodOptions,
                    onSelect = { viewModel.setPrayerMethod(it) }
                )
                Text(
                    if (arabic) "المواعيد تقديرية بالحساب الفلكي؛ راجع تقويم مسجدك للاحتياط."
                    else "Times are calculated estimates; cross-check your local mosque calendar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.Notifications, title = if (arabic) "الإشعارات والتنبيهات" else "Notifications & reminders", accent = p.gold) {
                if (Build.VERSION.SDK_INT >= 33 && !hasPermission) {
                    SurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (arabic) "إذن عرض الإشعارات غير ممنوح — التنبيهات تتسجل لكن مش هتظهر على الشاشة."
                                    else "Notification permission is missing — alerts are logged but won't show on screen.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            GradientButton(
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                shape = MaterialTheme.shapes.medium,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(if (arabic) "السماح بالإشعارات" else "Allow notifications", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                LabeledSwitchRow(
                    title = if (arabic) "تنبيهات الصلاة" else "Prayer notifications",
                    subtitle = if (arabic) "تنبيه عند دخول وقت كل صلاة (لا تتأثر بأوقات الهدوء)." else "Alert at each prayer time (not affected by quiet hours).",
                    checked = settings.prayerNotificationsEnabled,
                    onCheckedChange = { enabled ->
                        if (!enabled) viewModel.setPrayerNotifications(false)
                        else if (Build.VERSION.SDK_INT >= 33 && !hasPermission) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else viewModel.setPrayerNotifications(true)
                    }
                )
                HorizontalDivider()
                LabeledSwitchRow(
                    title = if (arabic) "تذكيرات المهام" else "Task reminders",
                    subtitle = if (arabic) "تذكير قبل موعد المهمة أو وقتها." else "Reminders at or before task due time.",
                    checked = settings.taskNotificationsEnabled,
                    onCheckedChange = { viewModel.setTaskNotifications(it) }
                )
                LabeledSwitchRow(
                    title = if (arabic) "انتهاء جلسات التركيز" else "Focus session end",
                    subtitle = if (arabic) "إشعار عند انتهاء المؤقت." else "Alert when the timer completes.",
                    checked = settings.focusNotificationsEnabled,
                    onCheckedChange = { viewModel.setFocusNotifications(it) }
                )
                LabeledSwitchRow(
                    title = if (arabic) "تذكيرات العادات" else "Habit reminders",
                    subtitle = if (arabic) "تذكير يومي للعادات اللي لها وقت محدد." else "Daily reminder for habits with a set time.",
                    checked = settings.habitNotificationsEnabled,
                    onCheckedChange = { viewModel.setHabitNotifications(it) }
                )
                LabeledSwitchRow(
                    title = if (arabic) "تنبيهات الأتمتة" else "Automation alerts",
                    subtitle = if (arabic) "تنبيهات القواعد اللي تعمل في الخلفية." else "Alerts from background automations.",
                    checked = settings.automationNotificationsEnabled,
                    onCheckedChange = { viewModel.setAutomationNotifications(it) }
                )
                HorizontalDivider()
                LabeledSwitchRow(
                    title = if (arabic) "أوقات الهدوء" else "Quiet hours",
                    subtitle = if (arabic) "كتم التنبيهات غير العاجلة في الفترة دي (الصلاة مستثناة)." else "Mute non-urgent alerts during this window (prayer is exempt).",
                    checked = settings.quietHoursEnabled,
                    onCheckedChange = { viewModel.setQuietHoursEnabled(it) }
                )
                if (settings.quietHoursEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TimeField(
                            label = if (arabic) "من" else "From", value = settings.quietStart,
                            onChange = { viewModel.setQuietStart(it) }, arabic = arabic, allowClear = false,
                            modifier = Modifier.weight(1f)
                        )
                        TimeField(
                            label = if (arabic) "إلى" else "To", value = settings.quietEnd,
                            onChange = { viewModel.setQuietEnd(it) }, arabic = arabic, allowClear = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text(
                    if (arabic) "تنبيهات أندرويد قد تتأخر دقائق حسب توفير البطارية (Doze). التطبيق يستخدم AlarmManager مع السماح أثناء الخمول."
                    else "Android alerts can be delayed a few minutes by Doze/battery saving. The app uses AlarmManager setAndAllowWhileIdle.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.SelfImprovement, title = if (arabic) "الأهداف اليومية" else "Daily targets", accent = p.blue) {
                NumberStepper(
                    label = if (arabic) "ورد القرآن (صفحات/يوم)" else "Quran pages / day",
                    value = settings.quranDailyTarget, min = 1, max = 60, arabic = arabic,
                    onChange = { viewModel.setQuranDailyTarget(it) }
                )
                NumberStepper(
                    label = if (arabic) "هدف أذكار الصباح" else "Morning adhkar target",
                    value = settings.morningAdhkarTarget, min = 1, max = 10, arabic = arabic,
                    onChange = { viewModel.setMorningAdhkarTarget(it) }
                )
                NumberStepper(
                    label = if (arabic) "هدف أذكار المساء" else "Evening adhkar target",
                    value = settings.eveningAdhkarTarget, min = 1, max = 10, arabic = arabic,
                    onChange = { viewModel.setEveningAdhkarTarget(it) }
                )
            }
        }

        item {
            SettingsSection(icon = Icons.Outlined.AutoAwesome, title = if (arabic) "مساعد الذكاء الاصطناعي (اختياري)" else "AI assistant (optional)", accent = p.violet) {
                Text(
                    if (arabic) "المساعد المحلي يعمل بدون إنترنت للأوامر المحددة. لو عايز أسئلة مفتوحة، فعّل مزود متوافق مع OpenAI واستخدم مفتاحك الخاص — المفتاح بيتخزن مشفرًا على جهازك عبر Android Keystore ومش بيتبعت لأي مكان غير المزود اللي تختاره."
                    else "The local assistant works offline for supported commands. For open-ended questions, enable an OpenAI-compatible provider with your own key — stored encrypted on-device with Android Keystore and sent only to the provider you choose.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ChipRow(
                    items = providerPresets.map { it.first to it.first },
                    selected = providerPresets.firstOrNull { it.second.first == aiBaseUrl.trim() }?.first ?: "",
                    onSelect = { name ->
                        providerPresets.firstOrNull { it.first == name }?.let { (_, cfg) ->
                            aiBaseUrl = cfg.first
                            aiModel = cfg.second
                        }
                    }
                )
                OutlinedTextField(
                    value = aiBaseUrl, onValueChange = { aiBaseUrl = it },
                    label = { Text(if (arabic) "عنوان الـ API (Base URL)" else "API base URL") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, shape = MaterialTheme.shapes.medium,
                    colors = premiumTextFieldColors()
                )
                OutlinedTextField(
                    value = aiModel, onValueChange = { aiModel = it },
                    label = { Text(if (arabic) "اسم الموديل" else "Model name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, shape = MaterialTheme.shapes.medium,
                    colors = premiumTextFieldColors()
                )
                OutlinedTextField(
                    value = aiKey, onValueChange = { aiKey = it },
                    label = { Text(if (arabic) "مفتاح API (اختياري للمزود المحلي)" else "API key (optional for local providers)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, shape = MaterialTheme.shapes.medium,
                    colors = premiumTextFieldColors(),
                    visualTransformation = PasswordVisualTransformation()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(
                        if (keyConfigured) (if (arabic) "مفتاح محفوظ ومشفر" else "Key stored encrypted")
                        else (if (arabic) "لا يوجد مفتاح محفوظ" else "No key stored"),
                        if (keyConfigured) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    if (keyConfigured) {
                        TextButton(onClick = { saveAi(clearKey = true) }) {
                            Text(if (arabic) "مسح المفتاح" else "Clear key", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                LabeledSwitchRow(
                    title = if (arabic) "تفعيل المساعد السحابي" else "Enable cloud assistant",
                    subtitle = if (arabic) "لو المفتاح مش متوفر أو الاتصال فشل، المساعد بيرجع تلقائيًا للأوامر المحلية." else "If the key is missing or the request fails, it falls back to local commands automatically.",
                    checked = aiEnabled,
                    onCheckedChange = { enabled ->
                        aiEnabled = enabled
                        saveAi(enabled = enabled)
                    }
                )
                GradientButton(
                    onClick = { saveAi() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = aiBaseUrl.isNotBlank() && aiModel.isNotBlank(),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
                ) {
                    Text(if (arabic) "حفظ إعدادات المساعد" else "Save assistant settings", fontWeight = FontWeight.SemiBold)
                }
                aiNotice?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }

        item {
            GradientHero {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (arabic) "خصوصيتك وبياناتك" else "Your privacy & data", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                    Text(
                        if (arabic) "كل بياناتك (المهام، العادات، العبادات، الملاحظات، سجل الإشعارات) محفوظة محليًا على جهازك في قاعدة بيانات Room. التطبيق لا يرسل شيئًا للإنترنت إلا لو فعّلت المساعد السحابي بنفسك."
                        else "All your data (tasks, habits, worship logs, notes, notification history) lives on your device in the Room database. Nothing is sent online unless you enable the cloud assistant yourself.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            (if (arabic) "إصدار التطبيق " else "App version ") + BuildConfig.VERSION_NAME,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    icon: ImageVector,
    title: String,
    accent: Color = LocalMuslimPalette.current.violet,
    content: @Composable () -> Unit
) {
    SurfaceCard {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlowIconBadge(
                    icon = icon,
                    tint = accent,
                    size = 38.dp,
                    iconSize = 19.dp,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(11.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent.copy(alpha = 0.45f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
            )
            content()
        }
    }
}

@Composable
private fun NumberStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    arabic: Boolean,
    onChange: (Int) -> Unit
) {
    val p = LocalMuslimPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier
                .glassSurface(shape = RoundedCornerShape(50), elevation = 3.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperButton(
                icon = Icons.Default.Remove,
                contentDescription = if (arabic) "تقليل" else "Decrease",
                enabled = value > min,
                onClick = { onChange((value - 1).coerceAtLeast(min)) }
            )
            Box(Modifier.width(38.dp), contentAlignment = Alignment.Center) {
                Text(
                    "$value",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = p.violet
                )
            }
            StepperButton(
                icon = Icons.Default.Add,
                contentDescription = if (arabic) "زيادة" else "Increase",
                enabled = value < max,
                onClick = { onChange((value + 1).coerceAtMost(max)) }
            )
        }
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val p = LocalMuslimPalette.current
    Box(
        modifier = Modifier
            .size(32.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clip(CircleShape)
            .background(
                if (enabled) Brush.linearGradient(listOf(p.violet, p.blue))
                else Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(17.dp)
        )
    }
}
