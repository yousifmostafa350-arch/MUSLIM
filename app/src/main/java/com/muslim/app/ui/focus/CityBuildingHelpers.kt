package com.muslim.app.ui.focus

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val CREAM_WALL = Color(0xFFF4E9D2)
internal val CREAM_SHADE = Color(0xFFE3D3B3)
internal val CREAM_TOP = Color(0xFFFBF2E0)
internal val SAND_WALL = Color(0xFFEAD9B8)
internal val SAND_SHADE = Color(0xFFD4BE97)
internal val TERRACOTTA = Color(0xFFDD7355)
internal val TERRACOTTA_SHADE = Color(0xFFC25E44)
internal val ROOF_DARK = Color(0xFF4E5568)
internal val GLASS_BLUE = Color(0xFF7FB4E6)
internal val GLASS_DARK = Color(0xFF3F5C8C)
internal val WARM_WINDOW = Color(0xFFFFE08A)
internal val SMOKE = Color(0xFFE8E4DE)

/** Row of windows evenly spread along one wall. */
internal fun DrawScope.windowRow(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    count: Int, v0: Float, v1: Float, startU: Float = 0.12f, endU: Float = 0.88f,
    litPattern: (Int) -> Boolean
) {
    val span = (endU - startU) / count
    for (i in 0 until count) {
        val u0 = startU + i * span + span * 0.18f
        val u1 = startU + (i + 1) * span - span * 0.18f
        windowOnWall(cx, cy, w, h, wallH, left, u0, u1, v0, v1, litPattern(i))
    }
}

/** Rows of windows from bottom to top; returns nothing. Row 0 is the lowest. */
internal fun DrawScope.windowGrid(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    cols: Int, rows: Int, bottomV: Float = 0.10f, topV: Float = 0.90f,
    startU: Float = 0.12f, endU: Float = 0.88f, litPattern: (col: Int, row: Int) -> Boolean
) {
    val rowSpan = (topV - bottomV) / rows
    for (row in 0 until rows) {
        val v0 = bottomV + row * rowSpan + rowSpan * 0.16f
        val v1 = bottomV + (row + 1) * rowSpan - rowSpan * 0.20f
        if (v1 - v0 < 0.02f) continue
        windowRow(cx, cy, w, h, wallH, left, cols, v0, v1, startU, endU) { col -> litPattern(col, row) }
    }
}

internal fun DrawScope.smokePuffs(x: Float, topY: Float, tw: Float, t: Float, phase: Float) {
    for (i in 0 until 3) {
        val p = ((t * 0.16f + i * 0.33f + phase * 0.11f) % 1f)
        val alpha = (1f - p) * 0.55f
        val px = x + sin(t * 1.3f + i * 2f + phase) * tw * 0.04f + p * tw * 0.10f
        val py = topY - p * tw * 0.34f
        val r = tw * (0.05f + 0.07f * p)
        drawCircle(SMOKE.copy(alpha = alpha), radius = r, center = Offset(px, py))
        drawCircle(Color.White.copy(alpha = alpha * 0.5f), radius = r * 0.55f, center = Offset(px - r * 0.25f, py - r * 0.25f))
    }
}

/** Small background tree used to dress plazas / buildings. */
internal fun DrawScope.miniTree(cx: Float, cy: Float, s: Float, t: Float, phase: Float, pink: Boolean = false) {
    val sway = sin(t * 1.2f + phase) * s * 0.05f
    drawRect(Color(0xFF7A5236), topLeft = Offset(cx - s * 0.05f, cy - s * 0.34f), size = Size(s * 0.10f, s * 0.34f))
    val base = if (pink) Color(0xFFF08CAE) else Color(0xFF4FA85A)
    val hi = if (pink) Color(0xFFFFC2D6) else Color(0xFF7BD17A)
    foliage(cx - s * 0.14f + sway, cy - s * 0.42f, s * 0.22f, base.darken(0.06f), hi)
    foliage(cx + s * 0.14f + sway, cy - s * 0.44f, s * 0.20f, base.darken(0.12f), hi)
    foliage(cx + sway, cy - s * 0.62f, s * 0.25f, base, hi)
}

/** Warm glow + windows on an arched door/window on a wall face. */
internal fun DrawScope.archedOpening(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    u0: Float, u1: Float, v0: Float, v1: Float, color: Color, frame: Color? = null, glow: Boolean = false
) {
    val um = (u0 + u1) / 2f
    if (frame != null) {
        val pad = 0.025f
        wallPanel(cx, cy, w, h, wallH, left, u0 - pad, u1 + pad, v0, v1 + 0.015f, frame)
        val fq = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 - pad, um, v1 + 0.015f, v1 + 0.075f)
        val fq2 = wallQuad(cx, cy, w, h, 0f, wallH, left, um, u1 + pad, v1 + 0.015f, v1 + 0.075f)
        poly(fq, color = frame)
        poly(fq2, color = frame)
    }
    wallPanel(cx, cy, w, h, wallH, left, u0, u1, v0, v1, color)
    val apex = wallQuad(cx, cy, w, h, 0f, wallH, left, um, um, v1, v1 + 0.065f)[0]
    val baseL = wallQuad(cx, cy, w, h, 0f, wallH, left, u0, u0, v1, v1)[0]
    val baseR = wallQuad(cx, cy, w, h, 0f, wallH, left, u1, u1, v1, v1)[0]
    poly(baseL, apex, baseR, color = color)
    if (glow) {
        val mid = wallQuad(cx, cy, w, h, 0f, wallH, left, um, um, (v0 + v1) / 2f, (v0 + v1) / 2f)[0]
        softGlow(mid, w * 0.55f, color, 0.28f)
    }
}

/** Waving flag on a short pole planted at (x, y) with height [poleH]. */
internal fun DrawScope.smallFlag(x: Float, y: Float, tw: Float, poleH: Float, t: Float, colorA: Color, colorB: Color, phase: Float = 0f) {
    polyStroke(Offset(x, y), Offset(x, y - poleH), color = Color(0xFF6B5A45), width = tw * 0.022f, cap = StrokeCap.Round)
    val w = tw * 0.20f
    val h = tw * 0.12f
    val steps = 4
    for (i in 0 until steps) {
        val f0 = i / steps.toFloat()
        val f1 = (i + 1) / steps.toFloat()
        val y0 = y - poleH + sin(t * 3f + phase + f0 * 4f) * tw * 0.02f * f0
        val y1 = y - poleH + sin(t * 3f + phase + f1 * 4f) * tw * 0.02f * f1
        val col = if (i % 2 == 0) colorA else colorB
        poly(Offset(x + w * f0, y0), Offset(x + w * f1, y1), Offset(x + w * f1, y1 + h), Offset(x + w * f0, y0 + h), color = col)
    }
}

/** A little string of glowing bulbs from one point to another (catenary). */
internal fun DrawScope.stringLights(a: Offset, b: Offset, count: Int, tw: Float, t: Float, phase: Float) {
    val mid = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f + tw * 0.09f)
    val path = Path().apply {
        moveTo(a.x, a.y)
        quadraticBezierTo(mid.x, mid.y, b.x, b.y)
    }
    drawPath(path, Color(0xFF3E3428).copy(alpha = 0.7f), style = Stroke(width = tw * 0.015f))
    for (i in 1 until count) {
        val f = i / count.toFloat()
        val inv = 1f - f
        val px = inv * inv * a.x + 2 * inv * f * mid.x + f * f * b.x
        val py = inv * inv * a.y + 2 * inv * f * mid.y + f * f * b.y
        val blink = 0.55f + 0.45f * sin(t * 2.4f + i * 1.3f + phase)
        val col = when (i % 3) { 0 -> Color(0xFFFFD166); 1 -> Color(0xFFFF9F9F); else -> Color(0xFF9AD8FF) }
        softGlow(Offset(px, py + tw * 0.015f), tw * 0.09f, col, 0.42f * blink)
        drawCircle(col, radius = tw * 0.028f, center = Offset(px, py + tw * 0.015f))
    }
}

/** Thin iso slab (roof overhang / canopy). */
internal fun DrawScope.roofSlab(cx: Float, cy: Float, w: Float, h: Float, y: Float, color: Color, thickness: Float) {
    isoBox(cx, cy - y, w, h, thickness, color.lighten(0.12f), color, color.darken(0.14f), outlineWidth = 0.9f)
}

/** Pointed cone roof. */
internal fun DrawScope.coneRoof(cx: Float, cy: Float, w: Float, h: Float, height: Float, left: Color, right: Color) {
    val l = Offset(cx - w / 2f, cy)
    val b = Offset(cx, cy + h / 2f)
    val r = Offset(cx + w / 2f, cy)
    val apex = Offset(cx, cy - height)
    poly(l, b, apex, color = left)
    poly(b, r, apex, color = right)
    polyStroke(l, apex, r, color = Color(0x33000000), width = 1f)
    polyStroke(l, b, r, color = Color(0x22000000), width = 1f)
}

/** Radial burst for stadium floodlights. */
internal fun DrawScope.floodlight(x: Float, y: Float, tw: Float, t: Float, phase: Float, strength: Float = 1f) {
    val pulse = 0.85f + 0.15f * sin(t * 1.7f + phase)
    softGlow(Offset(x, y), tw * 0.42f, Color(0xFFFFF0B8), 0.34f * strength * pulse)
    drawOval(Color(0xFF4A5368), topLeft = Offset(x - tw * 0.07f, y - tw * 0.04f), size = Size(tw * 0.14f, tw * 0.075f))
    drawOval(Color(0xFFFFF6CC), topLeft = Offset(x - tw * 0.055f, y - tw * 0.03f), size = Size(tw * 0.11f, tw * 0.055f))
}

/** Base shadow blob for a building footprint. */
internal fun DrawScope.buildingShadow(cx: Float, cy: Float, tw: Float, w: Float = 0.86f) {
    groundShadow(cx + tw * 0.02f, cy + tw * 0.08f, tw * w, 0.26f)
}
