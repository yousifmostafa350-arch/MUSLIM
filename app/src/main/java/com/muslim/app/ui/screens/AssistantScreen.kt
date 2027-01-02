package com.muslim.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muslim.app.data.AppSettings
import com.muslim.app.data.AssistantMessageEntity
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.EmptyState
import com.muslim.app.ui.components.GradientHero
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.components.SectionTitle
import com.muslim.app.ui.components.SurfaceCard
import com.muslim.app.ui.components.premiumTextFieldColors
import com.muslim.app.ui.theme.GlowIconBadge
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface

@Composable
private fun AssistantOrb(modifier: Modifier = Modifier, size: Dp = 84.dp) {
    val p = LocalMuslimPalette.current
    val transition = rememberInfiniteTransition(label = "assistantOrb")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "orbRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orbPulse"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().scale(pulse)) {
            val c = center
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.violet.copy(alpha = 0.60f), p.blue.copy(alpha = 0.22f), Color.Transparent),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )
            rotate(rotation, pivot = c) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(p.violet, p.blue, p.cyan, p.violet), center = c),
                    startAngle = 0f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(c.x - r * 0.80f, c.y - r * 0.80f),
                    size = androidx.compose.ui.geometry.Size(r * 1.60f, r * 1.60f),
                    style = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(Color.Transparent, p.cyan.copy(alpha = 0.9f), Color.Transparent), center = c),
                    startAngle = 150f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(c.x - r * 0.94f, c.y - r * 0.94f),
                    size = androidx.compose.ui.geometry.Size(r * 1.88f, r * 1.88f),
                    style = Stroke(width = r * 0.045f, cap = StrokeCap.Round)
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), p.violet.copy(alpha = 0.34f), Color(0xFF130C45)),
                    center = androidx.compose.ui.geometry.Offset(c.x - r * 0.24f, c.y - r * 0.28f),
                    radius = r * 1.25f
                ),
                radius = r * 0.58f,
                center = c
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = r * 0.58f,
                center = c,
                style = Stroke(width = r * 0.02f)
            )
        }
        Icon(
            Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.34f)
        )
    }
}

@Composable
private fun HeroStatusChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp), tint = tint)
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
    }
}

@Composable
fun AssistantScreen(viewModel: MuslimViewModel, settings: AppSettings, arabic: Boolean) {
    val p = LocalMuslimPalette.current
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .glassSurface(shape = CircleShape, elevation = 4.dp)
                            .clickable { viewModel.clearAssistant() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = if (arabic) "مسح المحادثة" else "Clear chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )

        if (messages.isEmpty() && !busy) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientHero {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssistantOrb(size = 76.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "MUSLIM AI",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
                                        color = Color.White.copy(alpha = 0.68f)
                                    )
                                    Text(
                                        if (arabic) "مساعدك الشخصي" else "Your personal assistant",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        if (arabic) "قولي عايز تعمل إيه، وأنا أضيف المهام والمواعيد والملاحظات أو ألخص يومك."
                                        else "Tell me what you want to do. I can add tasks, events and notes or summarize your day.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                HeroStatusChip(
                                    icon = Icons.Outlined.Lock,
                                    text = if (arabic) "محلي وخاص" else "Local & private",
                                    tint = Color(0xFF8FE9DD)
                                )
                                HeroStatusChip(
                                    icon = if (settings.aiEnabled) Icons.Outlined.Bolt else Icons.Outlined.Lock,
                                    text = if (settings.aiEnabled) {
                                        if (keyConfigured) (if (arabic) "سحابي مفعّل" else "Cloud on")
                                        else (if (arabic) "سحابي بدون مفتاح" else "Cloud, no key")
                                    } else (if (arabic) "السحابة متوقفة" else "Cloud off"),
                                    tint = Color(0xFFC9BCFF)
                                )
                            }
                        }
                    }
                }
                item {
                    SectionTitle(if (arabic) "جرّب تقول" else "Try saying")
                }
                items(suggestions.size) { index ->
                    val suggestion = suggestions[index]
                    val accents = listOf(p.violet, p.blue, p.cyan, p.gold)
                    SurfaceCard(onClick = { viewModel.sendAssistantMessage(suggestion) }) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlowIconBadge(
                                icon = Icons.Outlined.AutoAwesome,
                                tint = accents[index % accents.size],
                                size = 36.dp,
                                iconSize = 17.dp,
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                suggestion,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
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
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    AssistantBubble(message = message, arabic = arabic)
                }
                if (busy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .glassSurface(shape = CircleShape, elevation = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = p.violet,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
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

        // Premium glass composer.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .glassSurface(shape = RoundedCornerShape(26.dp), elevation = 12.dp)
                .padding(6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 1000) input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(if (arabic) "اكتب رسالتك..." else "Type a message...") },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = premiumTextFieldColors()
            )
            val canSend = input.isNotBlank() && !busy
            Box(
                modifier = Modifier
                    .padding(bottom = 6.dp, end = 4.dp)
                    .size(46.dp)
                    .shadow(
                        elevation = if (canSend) 10.dp else 0.dp,
                        shape = CircleShape,
                        ambientColor = p.violet.copy(alpha = 0.7f),
                        spotColor = p.blue.copy(alpha = 0.5f)
                    )
                    .clip(CircleShape)
                    .background(
                        if (canSend) Brush.linearGradient(listOf(p.violet, p.blue))
                        else androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    .border(1.dp, Color.White.copy(alpha = if (canSend) 0.35f else 0.08f), CircleShape)
                    .clickable(enabled = canSend) {
                        val text = input.trim()
                        if (text.isNotEmpty() && !busy) {
                            viewModel.sendAssistantMessage(text)
                            input = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = if (arabic) "إرسال" else "Send",
                    tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun AssistantBubble(message: AssistantMessageEntity, arabic: Boolean) {
    val p = LocalMuslimPalette.current
    val fromUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!fromUser) {
            Box(
                Modifier
                    .padding(end = 8.dp, bottom = 4.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(p.violet, p.blue))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            }
        }
        val shape = RoundedCornerShape(
            topStart = 20.dp, topEnd = 20.dp,
            bottomStart = if (fromUser) 20.dp else 6.dp,
            bottomEnd = if (fromUser) 6.dp else 20.dp
        )
        if (fromUser) {
            val bg = Brush.linearGradient(listOf(p.violet, p.blue))
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 300.dp)
                        .shadow(10.dp, shape, ambientColor = p.violet.copy(alpha = 0.55f), spotColor = p.blue.copy(alpha = 0.4f))
                        .clip(shape)
                        .background(bg)
                        .border(1.dp, Color.White.copy(alpha = 0.26f), shape)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(message.content, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .glassSurface(shape = shape, elevation = 6.dp)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = p.violet, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (arabic) "مساعد MUSLIM" else "MUSLIM Assistant",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = p.violet
                    )
                }
                Text(message.content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun PendingActionCard(title: String, arabic: Boolean, onConfirm: () -> Unit, onCancel: () -> Unit) {
    SurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlowIconBadge(
                    icon = Icons.Outlined.Warning,
                    tint = MaterialTheme.colorScheme.error,
                    size = 38.dp,
                    iconSize = 19.dp,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(if (arabic) "تأكيد إجراء حساس" else "Confirm sensitive action", style = MaterialTheme.typography.titleSmall)
            }
            Text(
                if (arabic) "هيتم حذف المهمة «$title» نهائيًا. الإجراء ده مش ممكن التراجع عنه."
                else "The task \"$title\" will be permanently deleted. This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                ) {
                    Text(if (arabic) "نعم، احذف" else "Yes, delete", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                    Text(if (arabic) "إلغاء" else "Cancel")
                }
            }
        }
    }
}
