package com.muslim.app.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import java.util.Random

/**
 * Extended brand palette and lighting tokens that sit on top of the Material color scheme.
 * Dark mode is the canonical MUSLIM identity; light mode keeps the same violet / blue DNA on
 * soft porcelain surfaces while hero panels stay deep indigo for contrast.
 */
@Immutable
data class MuslimPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val glowViolet: Color,
    val glowBlue: Color,
    val glowCyan: Color,
    val glowAlphaViolet: Float,
    val glowAlphaBlue: Float,
    val glowAlphaCyan: Float,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorderTop: Color,
    val cardBorderBottom: Color,
    val navBackground: Color,
    val navBorder: Color,
    val navInactive: Color,
    val navActiveLabel: Color,
    val starColor: Color,
    val gridAlpha: Float,
    val violet: Color = MuslimViolet,
    val blue: Color = MuslimBlue,
    val cyan: Color = MuslimCyan,
    val gold: Color = MuslimGold
)

val DarkMuslimPalette = MuslimPalette(
    isDark = true,
    backgroundTop = Color(0xFF0B0A22),
    backgroundMid = Color(0xFF060814),
    backgroundBottom = Color(0xFF03040B),
    glowViolet = Color(0xFF6D4DFF),
    glowBlue = Color(0xFF2F6BFF),
    glowCyan = Color(0xFF2ED3C6),
    glowAlphaViolet = 0.24f,
    glowAlphaBlue = 0.17f,
    glowAlphaCyan = 0.08f,
    heroStart = Color(0xFF3F1E9C),
    heroMid = Color(0xFF1B2368),
    heroEnd = Color(0xFF0E3A69),
    heroAccent = Color(0xFFB39BFF),
    cardTop = Color(0xFF171C3D),
    cardBottom = Color(0xFF0C1027),
    cardBorderTop = Color(0x998B7AFF),
    cardBorderBottom = Color(0x8C343C70),
    navBackground = Color(0xFF0D1129),
    navBorder = Color(0xFF4C51A6),
    navInactive = Color(0xFF8C95BC),
    navActiveLabel = Color(0xFFFFFFFF),
    starColor = Color(0xFFFFFFFF),
    gridAlpha = 0.035f
)

val LightMuslimPalette = MuslimPalette(
    isDark = false,
    backgroundTop = Color(0xFFF4F3FF),
    backgroundMid = Color(0xFFEEF1FB),
    backgroundBottom = Color(0xFFF8F9FE),
    glowViolet = Color(0xFFB7A8FF),
    glowBlue = Color(0xFF9FC6FF),
    glowCyan = Color(0xFF9CE9E0),
    glowAlphaViolet = 0.55f,
    glowAlphaBlue = 0.45f,
    glowAlphaCyan = 0.32f,
    heroStart = Color(0xFF352389),
    heroMid = Color(0xFF1E2A72),
    heroEnd = Color(0xFF14407A),
    heroAccent = Color(0xFFB7A4FF),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF4F5FF),
    cardBorderTop = Color(0xFFFFFFFF),
    cardBorderBottom = Color(0xFFC8CDEC),
    navBackground = Color(0xFFFCFCFF),
    navBorder = Color(0xFFC6CCE8),
    navInactive = Color(0xFF6A7198),
    navActiveLabel = Color(0xFF2A1F9E),
    starColor = Color(0xFF5A45E0),
    gridAlpha = 0.028f,
    violet = Color(0xFF6A54F5),
    blue = Color(0xFF2F7BF0),
    cyan = Color(0xFF12A99C)
)

val LocalMuslimPalette = staticCompositionLocalOf { DarkMuslimPalette }

// ---------------------------------------------------------------------------
// Surfaces, glass and glow modifiers
// ---------------------------------------------------------------------------

/** Applies the signature MUSLIM glass surface: soft coloured shadow, gradient fill and light border. */
@Composable
fun Modifier.glassSurface(
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 8.dp
): Modifier {
    val p = LocalMuslimPalette.current
    val fill = if (containerColor == null) {
        Brush.verticalGradient(listOf(p.cardTop, p.cardBottom))
    } else {
        Brush.verticalGradient(listOf(containerColor, containerColor.copy(alpha = 0.86f)))
    }
    val borderBrush = if (borderColor == null) {
        Brush.verticalGradient(listOf(p.cardBorderTop, p.cardBorderBottom))
    } else {
        SolidColor(borderColor)
    }
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = p.glowViolet.copy(alpha = if (p.isDark) 0.55f else 0.32f),
            spotColor = p.glowBlue.copy(alpha = if (p.isDark) 0.42f else 0.24f)
        )
        .clip(shape)
        .background(fill)
        .border(1.dp, borderBrush, shape)
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.glassSurface(shape, containerColor, borderColor, elevation), content = content)
}

/** Rounded gradient icon badge with a soft coloured glow behind it. */
@Composable
fun GlowIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    solid: Boolean = false
) {
    val p = LocalMuslimPalette.current
    Box(
        modifier = modifier
            .size(size)
            .shadow(10.dp, shape, ambientColor = tint.copy(alpha = 0.7f), spotColor = tint.copy(alpha = 0.45f))
            .clip(shape)
            .background(
                if (solid) Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.72f)))
                else Brush.linearGradient(listOf(tint.copy(alpha = 0.32f), tint.copy(alpha = 0.10f)))
            )
            .border(1.dp, tint.copy(alpha = if (p.isDark) 0.45f else 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (solid) Color.White else tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val p = LocalMuslimPalette.current
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(p.violet, p.blue))
    } else {
        SolidColor(MaterialTheme.colorScheme.surfaceVariant)
    }
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = modifier
                .shadow(
                    elevation = if (enabled) 12.dp else 0.dp,
                    shape = shape,
                    ambientColor = p.violet.copy(alpha = 0.7f),
                    spotColor = p.blue.copy(alpha = 0.5f)
                )
                .clip(shape)
                .background(brush)
                .then(
                    if (enabled) Modifier.border(
                        1.dp,
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.05f))),
                        shape
                    ) else Modifier
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val p = LocalMuslimPalette.current
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = modifier
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (p.isDark) 0.12f else 0.55f),
                            Color.White.copy(alpha = if (p.isDark) 0.04f else 0.25f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), p.violet.copy(alpha = 0.22f))),
                    shape
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

// ---------------------------------------------------------------------------
// Ambient background, emblem, splash and gauges
// ---------------------------------------------------------------------------

private data class StarSpec(val x: Float, val y: Float, val radius: Float, val alpha: Float, val glow: Boolean)

private val starField: List<StarSpec> = run {
    val rng = Random(42L)
    List(56) {
        StarSpec(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            radius = 0.7f + rng.nextFloat() * 1.5f,
            alpha = 0.10f + rng.nextFloat() * 0.35f,
            glow = rng.nextFloat() > 0.82f
        )
    }
}

/**
 * Static layered backdrop: deep vertical gradient, violet / blue / cyan ambient glows, faint
 * blueprint grid, orbit rings and a subtle star field. Drawn once per size (no per-frame work).
 */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val p = LocalMuslimPalette.current
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(
                Brush.verticalGradient(
                    0f to p.backgroundTop,
                    0.42f to p.backgroundMid,
                    1f to p.backgroundBottom
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(p.glowViolet.copy(alpha = p.glowAlphaViolet), Color.Transparent),
                    center = Offset(size.width * 0.94f, size.height * 0.02f),
                    radius = size.width * 0.95f
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(p.glowBlue.copy(alpha = p.glowAlphaBlue), Color.Transparent),
                    center = Offset(size.width * 0.02f, size.height * 0.36f),
                    radius = size.width * 0.88f
                )
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(p.glowCyan.copy(alpha = p.glowAlphaCyan), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.94f),
                    radius = size.width * 0.82f
                )
            )

            // Faint blueprint grid.
            val step = 64.dp.toPx()
            var gx = step
            while (gx < size.width) {
                drawLine(p.starColor.copy(alpha = p.gridAlpha), Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += step
            }
            var gy = step
            while (gy < size.height) {
                drawLine(p.starColor.copy(alpha = p.gridAlpha), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += step
            }

            // Orbit rings.
            drawCircle(
                color = p.starColor.copy(alpha = if (p.isDark) 0.045f else 0.055f),
                radius = size.width * 0.58f,
                center = Offset(size.width * 1.04f, size.height * 0.06f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(
                color = p.starColor.copy(alpha = if (p.isDark) 0.035f else 0.045f),
                radius = size.width * 0.40f,
                center = Offset(size.width * 1.04f, size.height * 0.06f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = p.violet.copy(alpha = if (p.isDark) 0.06f else 0.10f),
                radius = size.width * 0.48f,
                center = Offset(-size.width * 0.08f, size.height * 0.86f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Star field.
            for (star in starField) {
                val c = Offset(star.x * size.width, star.y * size.height)
                val r = star.radius.dp.toPx()
                if (star.glow) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(p.starColor.copy(alpha = 0.22f), Color.Transparent),
                            center = c,
                            radius = r * 5f
                        ),
                        radius = r * 5f,
                        center = c
                    )
                }
                drawCircle(p.starColor.copy(alpha = if (p.isDark) star.alpha else star.alpha * 0.55f), radius = r, center = c)
            }
        }
        content()
    }
}

/** Geometric MUSLIM emblem: gradient octagon, crescent arc and four-point star. */
@Composable
fun MuslimEmblem(modifier: Modifier = Modifier, glow: Boolean = true) {
    val p = LocalMuslimPalette.current
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        if (glow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.violet.copy(alpha = 0.55f), p.blue.copy(alpha = 0.20f), Color.Transparent),
                    center = c,
                    radius = r * 1.22f
                ),
                radius = r * 1.22f,
                center = c
            )
        }
        // Octagon frame.
        val oct = Path()
        val ro = r * 0.86f
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0 - 22.5)
            val x = c.x + (ro * cos(angle)).toFloat()
            val y = c.y + (ro * sin(angle)).toFloat()
            if (i == 0) oct.moveTo(x, y) else oct.lineTo(x, y)
        }
        oct.close()
        drawPath(
            oct,
            brush = Brush.linearGradient(
                listOf(p.violet, p.blue, p.cyan),
                start = Offset(c.x - r, c.y - r),
                end = Offset(c.x + r, c.y + r)
            ),
            style = Stroke(width = r * 0.05f, join = StrokeJoin.Round)
        )
        // Inner diamond ring.
        rotate(45f, pivot = c) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(c.x - r * 0.52f, c.y - r * 0.52f),
                size = Size(r * 1.04f, r * 1.04f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f),
                style = Stroke(width = r * 0.025f)
            )
        }
        // Crescent.
        drawArc(
            brush = Brush.linearGradient(
                listOf(Color.White, Color(0xFFDAD2FF), Color(0xFF8FD8FF)),
                start = Offset(c.x - r * 0.4f, c.y - r * 0.5f),
                end = Offset(c.x + r * 0.5f, c.y + r * 0.5f)
            ),
            startAngle = -58f,
            sweepAngle = 268f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.46f, c.y - r * 0.46f),
            size = Size(r * 0.92f, r * 0.92f),
            style = Stroke(width = r * 0.17f, cap = StrokeCap.Round)
        )
        // Four-point sparkle.
        val sx = c.x + r * 0.44f
        val sy = c.y - r * 0.34f
        val sr = r * 0.16f
        val spark = Path()
        spark.moveTo(sx, sy - sr)
        spark.quadraticTo(sx + sr * 0.18f, sy - sr * 0.18f, sx + sr, sy)
        spark.quadraticTo(sx + sr * 0.18f, sy + sr * 0.18f, sx, sy + sr)
        spark.quadraticTo(sx - sr * 0.18f, sy + sr * 0.18f, sx - sr, sy)
        spark.quadraticTo(sx - sr * 0.18f, sy - sr * 0.18f, sx, sy - sr)
        spark.close()
        drawPath(spark, color = Color.White.copy(alpha = 0.95f))
    }
}

/** Brief branded launch overlay with an animated emblem and wordmark. Tap to skip. */
@Composable
fun MuslimSplash(arabic: Boolean, onFinished: () -> Unit) {
    val p = LocalMuslimPalette.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
        delay(950L)
        onFinished()
    }
    val scale by animateFloatAsState(if (entered) 1f else 0.76f, tween(720, easing = FastOutSlowInEasing), label = "splashScale")
    val alpha by animateFloatAsState(if (entered) 1f else 0f, tween(620), label = "splashAlpha")
    val sweep by rememberInfiniteTransition(label = "splashSweep").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "splashSweep"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.backgroundTop, p.backgroundMid, p.backgroundBottom)))
            .clickable { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(
                Brush.radialGradient(
                    colors = listOf(p.glowViolet.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.38f),
                    radius = size.width * 0.9f
                )
            )
            drawCircle(
                color = p.violet.copy(alpha = 0.12f),
                radius = size.width * 0.46f,
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = p.blue.copy(alpha = 0.08f),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                style = Stroke(width = 1.dp.toPx())
            )
            val start = -90f + sweep * 360f
            drawArc(
                brush = Brush.sweepGradient(listOf(TransparentColor, p.violet, p.blue, TransparentColor), center = Offset(size.width * 0.5f, size.height * 0.42f)),
                startAngle = start,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(size.width * 0.5f - size.width * 0.46f, size.height * 0.42f - size.width * 0.46f),
                size = Size(size.width * 0.92f, size.width * 0.92f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            MuslimEmblem(
                modifier = Modifier
                    .size(132.dp)
                    .scale(scale)
                    .alpha(alpha)
            )
            Text(
                text = "MUSLIM",
                style = MaterialTheme.typography.displaySmall.copy(letterSpacing = 7.sp),
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.alpha(alpha)
            )
            Text(
                text = if (arabic) "انضباط · روحانية · ذكاء" else "DISCIPLINE · SPIRIT · INTELLIGENCE",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.2.sp),
                color = Color(0xFFC9C0FF),
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

private val TransparentColor = Color.Transparent

/** Circular progress ring with gradient stroke and soft glow, used on dashboards and cards. */
@Composable
fun RingGauge(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 10.dp,
    colors: List<Color> = listOf(MuslimViolet, MuslimBlue, MuslimCyan),
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    startAngle: Float = 135f,
    sweepAngle: Float = 270f,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(850, easing = FastOutSlowInEasing),
        label = "ringGauge"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animated > 0.001f) {
                val brush = Brush.sweepGradient(colors + colors.first(), center = center)
                drawArc(
                    brush = brush,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle * animated,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    alpha = 0.16f,
                    style = Stroke(width = stroke * 1.9f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = brush,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle * animated,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/** Subtle animated ambient light halo, reusable behind hero or AI elements. */
@Composable
fun AmbientHalo(
    modifier: Modifier = Modifier,
    colorA: Color = MuslimViolet,
    colorB: Color = MuslimBlue,
    durationMillis: Int = 9000
) {
    val transition = rememberInfiniteTransition(label = "halo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Reverse),
        label = "haloPhase"
    )
    Canvas(modifier = modifier) {
        val cx = size.width * (0.25f + phase * 0.5f)
        val cy = size.height * (0.35f + phase * 0.25f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colorA.copy(alpha = 0.55f), colorB.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(cx, cy),
                radius = size.maxDimension * 0.7f
            ),
            radius = size.maxDimension * 0.7f,
            center = Offset(cx, cy)
        )
    }
}

/** Small helper for drawing a soft coloured glow inside custom canvases. */
fun DrawScope.softGlow(center: Offset, radius: Float, color: Color, alpha: Float = 0.35f) {
    if (radius <= 0f || alpha <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.35f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

/** Decorative diagonal accent line used behind headers. */
fun Modifier.diagonalSheen(alpha: Float = 0.06f): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w * 0.72f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path, Brush.horizontalGradient(listOf(Color.White.copy(alpha = alpha), Color.Transparent)))
}
