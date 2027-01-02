package com.muslim.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Loop
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.data.AppSettings
import com.muslim.app.data.NotificationEntity
import com.muslim.app.notifications.NotificationCenter
import com.muslim.app.notifications.NotificationPolicy
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ChipRow
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.theme.GradientButton
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDateTime
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette

@Composable
fun InboxScreen(viewModel: MuslimViewModel, settings: AppSettings, arabic: Boolean, onBack: () -> Unit) {
    val p = LocalMuslimPalette.current
    val context = LocalContext.current
    val notifications by viewModel.notifications.collectAsState()
    var hasPermission by remember { mutableStateOf(NotificationCenter.hasPermission(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    var filter by remember { mutableStateOf("ALL") }
    val unread = notifications.count { !it.isRead }
    val filtered = if (filter == "UNREAD") notifications.filter { !it.isRead } else notifications

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (arabic) "الإشعارات" else "Notifications",
            subtitle = if (arabic) "كل ما أرسله التطبيق أو حاول إرساله، في سجل واحد" else "Everything the app sent or tried to send, in one history",
            onBack = onBack,
            actions = {
                if (unread > 0) {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                        Text(if (arabic) "قراءة الكل" else "Read all")
                    }
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                GradientHero {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlowIconBadge(
                                icon = Icons.Outlined.Notifications,
                                tint = Color(0xFFFFD37A),
                                size = 44.dp,
                                iconSize = 22.dp,
                                shape = RoundedCornerShape(14.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (arabic) "مركز الإشعارات" else "NOTIFICATION CENTER",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (arabic) 0.sp else 1.8.sp),
                                    color = Color.White.copy(alpha = 0.68f)
                                )
                                Text(
                                    if (arabic) "كل التنبيهات في مكان واحد" else "Everything in one place",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Pill(if (arabic) "$unread غير مقروء" else "$unread unread", Color(0xFFFFD37A))
                            Pill(if (arabic) "${notifications.size} إجمالي" else "${notifications.size} total", Color(0xFF8FE9DD))
                        }
                    }
                }
            }
            if (!hasPermission && Build.VERSION.SDK_INT >= 33) {
                item {
                    SurfaceCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(if (arabic) "إذن الإشعارات غير مفعّل" else "Notification permission is off", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                if (arabic) "من غير الإذن هنفضل نسجل التنبيهات هنا بس مش هيظهر إشعار على الشاشة. فعّل الإذن عشان تنبيهات الصلاة والمهام تشتغل."
                                else "Without permission, alerts are still logged here but won't appear on screen. Enable it so prayer and task alerts work.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
            }
            if (settings.quietHoursEnabled) {
                item {
                    SurfaceCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.NotificationsOff, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                (if (arabic) "أوقات الهدوء مفعّلة: " else "Quiet hours active: ") + settings.quietStart + " – " + settings.quietEnd,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            item {
                ChipRow(
                    items = listOf("ALL" to (if (arabic) "الكل" else "All"), "UNREAD" to (if (arabic) "غير مقروء ($unread)" else "Unread ($unread)")),
                    selected = filter,
                    onSelect = { filter = it }
                )
            }
            if (filtered.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.Notifications,
                            if (arabic) "مفيش إشعارات هنا" else "No notifications here",
                            if (arabic) "لما يحين موعد مهمة أو صلاة أو قاعدة أتمتة، هتلاقي التنبيه مسجل هنا."
                            else "When a task, prayer or automation is due, its alert will be recorded here."
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { notification ->
                NotificationCard(
                    notification = notification, arabic = arabic,
                    onClick = { if (!notification.isRead) viewModel.markNotificationRead(notification.id) },
                    onDelete = { viewModel.deleteNotification(notification.id) }
                )
            }
            if (notifications.any { it.isRead }) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { viewModel.clearReadNotifications() }) {
                            Text(if (arabic) "حذف الإشعارات المقروءة" else "Delete read notifications")
                        }
                    }
                }
            }
        }
    }
}

private fun notificationIcon(type: String): ImageVector = when (type) {
    NotificationPolicy.TYPE_FOCUS -> Icons.Outlined.CenterFocusStrong
    NotificationPolicy.TYPE_PRAYER -> Icons.Outlined.SelfImprovement
    NotificationPolicy.TYPE_AUTOMATION -> Icons.Outlined.Bolt
    NotificationPolicy.TYPE_HABIT -> Icons.Outlined.Loop
    NotificationPolicy.TYPE_CALENDAR -> Icons.Outlined.Event
    else -> Icons.Outlined.TaskAlt
}

private fun notificationColor(type: String): Color = when (type) {
    NotificationPolicy.TYPE_FOCUS -> Color(0xFFF5B86B)
    NotificationPolicy.TYPE_PRAYER -> Color(0xFF5FD4C6)
    NotificationPolicy.TYPE_AUTOMATION -> Color(0xFFC3A8FF)
    NotificationPolicy.TYPE_HABIT -> Color(0xFF5FD4A0)
    else -> Color(0xFF8EA8FF)
}

@Composable
private fun NotificationCard(notification: NotificationEntity, arabic: Boolean, onClick: () -> Unit, onDelete: () -> Unit) {
    val accent = notificationColor(notification.type)
    SurfaceCard(onClick = onClick, containerColor = if (notification.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)) {
        Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
            GlowIconBadge(
                icon = notificationIcon(notification.type),
                tint = accent,
                size = 40.dp,
                iconSize = 19.dp,
                shape = RoundedCornerShape(13.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!notification.isRead) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(7.dp)) {}
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(notification.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(formatDateTime(notification.createdAt, arabic), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (notification.delivered) {
                        Pill(if (arabic) "تم العرض" else "Shown", MaterialTheme.colorScheme.tertiary)
                    } else {
                        Pill(if (arabic) "لم يظهر على الشاشة" else "Not shown", MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}
