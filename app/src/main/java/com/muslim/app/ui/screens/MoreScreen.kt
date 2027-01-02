package com.muslim.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.data.AppSettings
import com.muslim.app.data.CommunicationAnalyzer
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette

@Composable
fun MoreScreen(
    viewModel: MuslimViewModel,
    settings: AppSettings,
    arabic: Boolean,
    onNavigate: (String) -> Unit
) {
    val p = LocalMuslimPalette.current
    val notifications by viewModel.notifications.collectAsState()
    val communications by viewModel.communications.collectAsState()
    val rules by viewModel.automationRules.collectAsState()
    val messages by viewModel.assistantMessages.collectAsState()
    val unreadNotifications = notifications.count { !it.isRead }
    val unreadCommunications = communications.count { !it.isRead }
    val urgentCommunications = communications.count { !it.isRead && it.priority == CommunicationAnalyzer.PRIORITY_HIGH }
    val activeRules = rules.count { it.enabled }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenHeader(
                title = if (arabic) "المزيد" else "More",
                subtitle = if (arabic) "أدواتك اليومية كلها في مكان واحد" else "All your daily tools in one place"
            )
        }
        item {
            GradientHero {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlowIconBadge(
                            icon = Icons.Outlined.AutoAwesome,
                            tint = Color(0xFFFFD37A),
                            size = 44.dp,
                            iconSize = 22.dp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "MUSLIM OS",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
                                color = Color.White.copy(alpha = 0.68f)
                            )
                            Text(
                                if (arabic) "نظام حياتك المتكامل" else "Your life operating system",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        if (arabic) "إسلاميات، تواصل، أتمتة، وأدوات هاتف — كله مترابط مع مخططك ومساعدك."
                        else "Islamic life, communications, automation and phone tools — connected to your planner and assistant.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Pill(
                            if (arabic) "$activeRules قاعدة نشطة" else "$activeRules active rules",
                            Color(0xFFFFD37A)
                        )
                        Pill(
                            if (arabic) "${messages.size} رسالة مساعد" else "${messages.size} assistant msgs",
                            Color(0xFF8FE9DD)
                        )
                    }
                }
            }
        }

        item { SectionTitle(if (arabic) "مساحات العمل" else "Workspaces") }
        item {
            FeatureCard(
                icon = Icons.Outlined.MenuBook,
                title = if (arabic) "حياتي الإسلامية" else "Islamic Life",
                subtitle = if (arabic) "مواقيت الصلاة، الورد، الأذكار، التسبيح، وعلامات القرآن" else "Prayer times, Quran target, adhkar, tasbeeh and bookmarks",
                accent = p.cyan,
                onClick = { onNavigate("islamic") }
            )
        }
        item {
            FeatureCard(
                icon = Icons.Outlined.Inbox,
                title = if (arabic) "الإشعارات" else "Notifications",
                subtitle = if (arabic) "سجل كل التنبيهات مع أوقات الهدوء والتحكم الكامل" else "History of every alert with quiet hours and full control",
                accent = p.violet,
                badge = if (unreadNotifications > 0) unreadNotifications.toString() else null,
                onClick = { onNavigate("inbox") }
            )
        }
        item {
            FeatureCard(
                icon = Icons.Outlined.ChatBubbleOutline,
                title = if (arabic) "التواصل" else "Communications",
                subtitle = if (arabic) "رسائل مشاركة من التطبيقات، تلخيص وأولوية وردود جاهزة" else "Shared messages with offline summaries, priority and draft replies",
                accent = p.blue,
                badge = when {
                    urgentCommunications > 0 -> if (arabic) "$urgentCommunications عاجل" else "$urgentCommunications urgent"
                    unreadCommunications > 0 -> unreadCommunications.toString()
                    else -> null
                },
                badgeColor = if (urgentCommunications > 0) MaterialTheme.colorScheme.error else p.blue,
                onClick = { onNavigate("communications") }
            )
        }
        item {
            FeatureCard(
                icon = Icons.Outlined.Bolt,
                title = if (arabic) "الأتمتة" else "Automations",
                subtitle = if (arabic) "قواعد ذكية: وقت محدد، إنجاز مهمة أو عادة، انتهاء تركيز، أو مهمة متأخرة" else "Smart rules: time of day, task/habit completion, focus done, or overdue task",
                accent = p.gold,
                badge = if (activeRules > 0) activeRules.toString() else null,
                badgeColor = p.gold,
                onClick = { onNavigate("automations") }
            )
        }
        item {
            FeatureCard(
                icon = Icons.Outlined.PhoneAndroid,
                title = if (arabic) "مشغّل الهاتف" else "Phone Operator",
                subtitle = if (arabic) "فتح التطبيقات، بحث ويب وخرائط، اتصال ورسائل وبريد عبر واجهات آمنة" else "Open apps, search web/maps, dial, SMS and email through safe intents",
                accent = MaterialTheme.colorScheme.tertiary,
                onClick = { onNavigate("operator") }
            )
        }

        item { SectionTitle(if (arabic) "الإعدادات" else "Settings") }
        item {
            FeatureCard(
                icon = Icons.Outlined.Settings,
                title = if (arabic) "الإعدادات" else "Settings",
                subtitle = if (arabic) "اللغة، المظهر، الصلاة، الإشعارات، الأهداف، والذكاء الاصطناعي" else "Language, theme, prayer, notifications, targets and AI",
                accent = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { onNavigate("settings") }
            )
        }
        item {
            SurfaceCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    GlowIconBadge(
                        icon = Icons.Outlined.Lock,
                        tint = p.cyan,
                        size = 40.dp,
                        iconSize = 19.dp,
                        shape = RoundedCornerShape(13.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(if (arabic) "خصوصيتك أولًا" else "Privacy first", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (arabic) "بياناتك اليومية محفوظة على جهازك في قاعدة بيانات التطبيق. الذكاء السحابي لا يعمل إلا لو فعّلته أنت بمفتاحك، ومفتاحك محفوظ مشفرًا عبر Android Keystore."
                            else "Your daily data stays on-device in the app's database. Cloud AI only runs when you enable it with your own key, stored encrypted with Android Keystore.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    badge: String? = null,
    badgeColor: Color = accent
) {
    SurfaceCard(onClick = onClick) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowIconBadge(
                icon = icon,
                tint = accent,
                size = 46.dp,
                iconSize = 22.dp,
                shape = RoundedCornerShape(15.dp)
            )
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                Spacer(Modifier.width(8.dp))
                Pill(badge, badgeColor)
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
