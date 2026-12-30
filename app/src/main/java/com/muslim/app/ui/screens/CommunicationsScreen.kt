package com.muslim.app.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muslim.app.data.CommunicationAnalyzer
import com.muslim.app.data.CommunicationEntity
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ChipRow
import com.muslim.app.ui.components.ConfirmDialog
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.FormDialog
import com.muslim.app.ui.components.FormTextField
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.formatDateTime

private fun priorityColor(priority: String): Color = when (priority) {
    CommunicationAnalyzer.PRIORITY_HIGH -> Color(0xFFFF8F9B)
    CommunicationAnalyzer.PRIORITY_MEDIUM -> Color(0xFFF5B86B)
    else -> Color(0xFF5FD4A0)
}

private fun priorityLabel(priority: String, arabic: Boolean): String = when (priority) {
    CommunicationAnalyzer.PRIORITY_HIGH -> if (arabic) "عاجل" else "Urgent"
    CommunicationAnalyzer.PRIORITY_MEDIUM -> if (arabic) "متوسط" else "Medium"
    else -> if (arabic) "عادي" else "Low"
}

private fun sourceLabel(source: String, arabic: Boolean): String = when (source) {
    "share" -> if (arabic) "مشاركة من تطبيق آخر" else "Shared from another app"
    "manual" -> if (arabic) "إضافة يدوية" else "Added manually"
    else -> source
}

@Composable
fun CommunicationsScreen(viewModel: MuslimViewModel, arabic: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val communications by viewModel.communications.collectAsState()
    var filter by remember { mutableStateOf("ALL") }
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<CommunicationEntity?>(null) }

    val filtered = when (filter) {
        "HIGH" -> communications.filter { it.priority == CommunicationAnalyzer.PRIORITY_HIGH }
        "UNREAD" -> communications.filter { !it.isRead }
        else -> communications
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (arabic) "التواصل" else "Communications",
            subtitle = if (arabic) "شارك رسائل من أي تطبيق، وهنلخصها ونحدد أولويتها ونقترح رد" else "Share messages from any app to get a summary, priority and draft reply",
            onBack = onBack,
            actions = {
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = if (arabic) "إضافة رسالة" else "Add message")
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SurfaceCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f), borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (arabic) "التحليل محلي بالكامل (بدون إنترنت): ملخص سريع، أولوية حسب كلمات مفتاحية، ورد مقترح قابل للنسخ. تقدر تضيف رسالة يدويًا أو تشارك نص من أي تطبيق إلى MUSLIM."
                            else "Analysis is fully offline: a quick summary, keyword-based priority and a copyable draft reply. Add a message manually or share text from any app to MUSLIM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                ChipRow(
                    items = listOf(
                        "ALL" to (if (arabic) "الكل (${communications.size})" else "All (${communications.size})"),
                        "HIGH" to (if (arabic) "عاجل" else "Urgent"),
                        "UNREAD" to (if (arabic) "غير مقروء" else "Unread")
                    ),
                    selected = filter,
                    onSelect = { filter = it }
                )
            }
            if (filtered.isEmpty()) {
                item {
                    SurfaceCard {
                        EmptyState(
                            Icons.Outlined.ChatBubbleOutline,
                            if (arabic) "مفيش رسائل هنا" else "No messages here",
                            if (arabic) "شارك رسالة من واتساب أو أي تطبيق مع MUSLIM، أو اضغط + لإضافتها يدويًا."
                            else "Share a message from WhatsApp or any app to MUSLIM, or tap + to add one manually."
                        )
                    }
                }
            }
            items(filtered, key = { it.id }) { message ->
                CommunicationCard(
                    message = message, arabic = arabic,
                    onMarkRead = { viewModel.markCommunicationRead(message.id) },
                    onConvert = { viewModel.communicationToTask(message.id) },
                    onCopy = {
                        clipboard.setText(AnnotatedString(message.draftReply))
                        Toast.makeText(context, if (arabic) "تم نسخ الرد المقترح" else "Draft reply copied", Toast.LENGTH_SHORT).show()
                    },
                    onShare = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, message.draftReply)
                        }
                        context.startActivity(Intent.createChooser(share, if (arabic) "مشاركة الرد" else "Share reply"))
                    },
                    onDelete = { deleteTarget = message }
                )
            }
        }
    }

    if (showAddDialog) {
        AddCommunicationDialog(
            arabic = arabic,
            onDismiss = { showAddDialog = false },
            onSave = { sender, body ->
                viewModel.captureCommunication(sender, "manual", body)
                showAddDialog = false
            }
        )
    }
    deleteTarget?.let { target ->
        ConfirmDialog(
            title = if (arabic) "حذف الرسالة" else "Delete message",
            message = if (arabic) "هتحذف الرسالة الواردة من «${target.sender}»." else "Delete the message from \"${target.sender}\"?",
            confirmLabel = if (arabic) "حذف" else "Delete",
            dismissLabel = if (arabic) "إلغاء" else "Cancel",
            onConfirm = { viewModel.deleteCommunication(target.id) },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun CommunicationCard(
    message: CommunicationEntity,
    arabic: Boolean,
    onMarkRead: () -> Unit,
    onConvert: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember(message.id) { mutableStateOf(false) }
    val color = priorityColor(message.priority)
    SurfaceCard(onClick = { if (!expanded) expanded = true }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
                        Text(
                            message.sender.trim().take(1).uppercase().ifBlank { "?" },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!message.isRead) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(7.dp)) {}
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            message.sender,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (message.isRead) FontWeight.Medium else FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        sourceLabel(message.source, arabic) + " · " + formatDateTime(message.receivedAt, arabic),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Pill(priorityLabel(message.priority, arabic), color)
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = if (arabic) "حذف" else "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (arabic) "الملخص" else "Summary", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(message.summary, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        message.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(
                        onClick = { expanded = !expanded },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                    ) {
                        Text(if (expanded) (if (arabic) "عرض أقل" else "Show less") else (if (arabic) "عرض الرسالة كاملة" else "Show full message"))
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (arabic) "رد مقترح" else "Draft reply", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(message.draftReply, style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onCopy, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (arabic) "نسخ" else "Copy")
                        }
                        OutlinedButton(onClick = onShare, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (arabic) "مشاركة" else "Share")
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (message.linkedTaskId != null) {
                    Pill((if (arabic) "مرتبطة بمهمة #" else "Linked to task #") + message.linkedTaskId, MaterialTheme.colorScheme.tertiary)
                } else {
                    Button(onClick = onConvert, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                        Icon(Icons.Outlined.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (arabic) "تحويل لمهمة" else "Convert to task")
                    }
                }
                Spacer(Modifier.weight(1f))
                if (!message.isRead) {
                    TextButton(onClick = onMarkRead) {
                        Icon(Icons.Outlined.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (arabic) "تمت القراءة" else "Mark read")
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCommunicationDialog(
    arabic: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var sender by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    FormDialog(
        title = if (arabic) "رسالة جديدة" else "New message",
        onDismiss = onDismiss,
        onConfirm = { onSave(sender.trim(), body.trim()) },
        confirmLabel = if (arabic) "حفظ وتحليل" else "Save & analyze",
        arabic = arabic,
        confirmEnabled = body.isNotBlank()
    ) {
        FormTextField(sender, { sender = it }, if (arabic) "المرسل (اختياري)" else "Sender (optional)", placeholder = if (arabic) "مثال: محمد" else "e.g. Ahmed")
        FormTextField(body, { body = it }, if (arabic) "نص الرسالة" else "Message text", singleLine = false, minLines = 5)
        Text(
            if (arabic) "اكتب الرسالة زي ما وصلتك، وهنحللها محليًا ونقترح رد مناسب."
            else "Paste or type the message as received; it will be analyzed locally with a draft reply.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
