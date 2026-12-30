package com.muslim.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muslim.app.data.AppSettings
import com.muslim.app.data.AssistantMessageEntity
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SurfaceCard

@Composable
fun AssistantScreen(viewModel: MuslimViewModel, settings: AppSettings, arabic: Boolean) {
    val messages by viewModel.assistantMessages.collectAsState()
    val busy by viewModel.assistantBusy.collectAsState()
    val pending by viewModel.pendingAction.collectAsState()
    val keyConfigured by viewModel.aiKeyConfigured.collectAsState()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val suggestions = if (arabic) listOf(
        "إيه أهم 3 حاجات لازم أعملها النهارده؟",
        "ضيف مهمة مذاكرة الفيزياء بكرة الساعة 5",
        "نظملي يومي",
        "راجع معايا إنجاز الأسبوع"
    ) else listOf(
        "What are my top 3 priorities today?",
        "Add task study physics tomorrow at 5 pm",
        "Plan my day",
        "Weekly review"
    )

    LaunchedEffect(messages.size, busy, pending != null) {
        val target = messages.size + (if (busy) 1 else 0) + (if (pending != null) 1 else 0)
        if (target > 0) listState.animateScrollToItem(listState.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader(
            title = if (arabic) "المساعد" else "Assistant",
            subtitle = if (arabic) "أوامر محلية بدون إنترنت + ذكاء سحابي اختياري" else "Offline local commands + optional cloud AI",
            actions = {
                if (messages.isNotEmpty()) {
                    IconButton(onClick = { viewModel.clearAssistant() }) {
                        Icon(Icons.Default.Delete, contentDescription = if (arabic) "مسح المحادثة" else "Clear chat")
                    }
                }
            }
        )

        if (messages.isEmpty() && !busy) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientHero {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp).size(20.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(if (arabic) "مساعدك الشخصي" else "Your personal assistant", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Text(
                                if (arabic) "قولي عايز تعمل إيه، وأنا أضيف المهام والمواعيد والملاحظات أو ألخص يومك."
                                else "Tell me what you want to do. I can add tasks, events and notes or summarize your day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (arabic) "محلي وخاص" else "Local & private", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (settings.aiEnabled) Icons.Outlined.Bolt else Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            if (settings.aiEnabled) {
                                                if (keyConfigured) (if (arabic) "سحابي مفعّل" else "Cloud on")
                                                else (if (arabic) "سحابي بدون مفتاح" else "Cloud, no key")
                                            } else (if (arabic) "السحابة متوقفة" else "Cloud off"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text(if (arabic) "جرّب تقول:" else "Try saying:", style = MaterialTheme.typography.titleSmall)
                }
                items(suggestions) { suggestion ->
                    SurfaceCard(onClick = { viewModel.sendAssistantMessage(suggestion) }) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(suggestion, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Text(
                        if (arabic) "المساعد المحلي بيفهم أوامر محددة بدون إنترنت. للأسئلة المفتوحة، فعّل الذكاء الاصطناعي من الإعدادات."
                        else "The local assistant understands fixed commands without internet. For open questions, enable AI in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    AssistantBubble(message = message, arabic = arabic)
                }
                if (busy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(if (arabic) "بيفكر..." else "Thinking...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (pending != null) {
                    item {
                        PendingActionCard(
                            title = pending!!.taskTitle,
                            arabic = arabic,
                            onConfirm = { viewModel.confirmPendingAction() },
                            onCancel = { viewModel.cancelPendingAction() }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 1000) input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(if (arabic) "اكتب رسالتك..." else "Type a message...") },
                maxLines = 4,
                shape = MaterialTheme.shapes.large
            )
            Surface(shape = CircleShape, color = if (input.isBlank() || busy) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary) {
                IconButton(
                    onClick = {
                        val text = input.trim()
                        if (text.isNotEmpty() && !busy) {
                            viewModel.sendAssistantMessage(text)
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank() && !busy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = if (arabic) "إرسال" else "Send",
                        tint = if (input.isBlank() || busy) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantBubble(message: AssistantMessageEntity, arabic: Boolean) {
    val fromUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp, topEnd = 18.dp,
                bottomStart = if (fromUser) 18.dp else 4.dp,
                bottomEnd = if (fromUser) 4.dp else 18.dp
            ),
            color = if (fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border = if (fromUser) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!fromUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (arabic) "مساعد MUSLIM" else "MUSLIM Assistant", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (fromUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun PendingActionCard(title: String, arabic: Boolean, onConfirm: () -> Unit, onCancel: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(if (arabic) "تأكيد إجراء حساس" else "Confirm sensitive action", style = MaterialTheme.typography.titleSmall)
            }
            Text(
                if (arabic) "هيتم حذف المهمة «$title» نهائيًا. الإجراء ده مش ممكن التراجع عنه."
                else "The task \"$title\" will be permanently deleted. This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                ) {
                    Text(if (arabic) "نعم، احذف" else "Yes, delete")
                }
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text(if (arabic) "إلغاء" else "Cancel")
                }
            }
        }
    }
}
