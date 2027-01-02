package com.muslim.app.ui.focus

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muslim.app.data.CityItemEntity
import com.muslim.app.focus.CityCatalog
import com.muslim.app.focus.CityItemDef
import com.muslim.app.focus.VisualKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ----------------------------------------------------------------------------
// Drawing helpers shared by all artwork files
// ----------------------------------------------------------------------------

internal fun DrawScope.withLayerAlpha(alpha: Float, block: DrawScope.() -> Unit) {
    if (alpha >= 0.995f) {
        block()
        return
    }
    val a = alpha.coerceIn(0f, 1f)
    val paint = Paint().apply { this.alpha = a }
    val canvas = drawContext.canvas
    canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
    try {
        block()
    } finally {
        canvas.restore()
    }
}

internal fun DrawScope.withPivotFlip(cx: Float, mirror: Boolean, block: DrawScope.() -> Unit) {
    if (!mirror) {
        block()
        return
    }
    val canvas = drawContext.canvas
    canvas.save()
    canvas.translate(cx, 0f)
    canvas.scale(-1f, 1f)
    canvas.translate(-cx, 0f)
    try {
        block()
    } finally {
        canvas.restore()
    }
}

/** Filled ellipse on the ground plane (isometric circle). */
internal fun DrawScope.groundEllipse(cx: Float, cy: Float, w: Float, color: Color) {
    drawOval(color, topLeft = Offset(cx - w / 2f, cy - w / 4f), size = Size(w, w / 2f))
}

/** A small glowing point drawn as a radial-faded circle. */
internal fun DrawScope.glowDot(center: Offset, radius: Float, color: Color, alpha: Float) {
    softGlow(center, radius * 2.4f, color, alpha * 0.55f)
    drawCircle(color.copy(alpha = alpha), radius = radius, center = center)
}

/** Isometric strip/beam of given thickness between two ground points. */
internal fun DrawScope.groundStrip(a: Offset, b: Offset, width: Float, color: Color) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
    val nx = -dy / len * width / 2f
    val ny = dx / len * width / 2f
    poly(
        Offset(a.x + nx, a.y + ny), Offset(b.x + nx, b.y + ny),
        Offset(b.x - nx, b.y - ny), Offset(a.x - nx, a.y - ny), color = color
    )
}

/** A crisp white/soft circular dot used for flowers and lights. */
internal fun DrawScope.dot(center: Offset, radius: Float, color: Color) {
    drawCircle(color, radius = radius, center = center)
}

/** Rounded-canopy circle with darker underside for foliage. */
internal fun DrawScope.foliage(cx: Float, cy: Float, r: Float, base: Color, highlight: Color? = null) {
    drawCircle(base.darken(0.22f), radius = r, center = Offset(cx, cy + r * 0.16f))
    drawCircle(base, radius = r * 0.96f, center = Offset(cx, cy))
    if (highlight != null) {
        drawCircle(highlight, radius = r * 0.55f, center = Offset(cx - r * 0.28f, cy - r * 0.32f))
    }
}

// ----------------------------------------------------------------------------
// Dispatcher
// ----------------------------------------------------------------------------

fun DrawScope.drawFlatItem(
    item: CityItemEntity,
    def: CityItemDef,
    c: Offset,
    tw: Float,
    th: Float,
    roadTiles: Set<Pair<Int, Int>>,
    t: Float
) {
    when (def.visual) {
        VisualKind.ROAD -> drawRoadTile(item.gridX, item.gridY, c, tw, th, roadTiles, t)
        VisualKind.PLAZA -> drawPlazaTile(c, tw, th, t)
        else -> Unit
    }
}

fun DrawScope.drawCityItem(
    item: CityItemEntity,
    def: CityItemDef,
    level: Int,
    cx: Float,
    cy: Float,
    tw: Float,
    th: Float,
    t: Float,
    connected: Boolean,
    rotation: Int,
    alpha: Float
) {
    if (def.visual == VisualKind.ROAD || def.visual == VisualKind.PLAZA) return
    val mirror = rotation % 2 == 1
    val flip = rotation == 2
    withLayerAlpha(alpha) {
        withPivotFlip(cx, mirror) {
            drawArt(def.visual, level, cx, cy, tw, th, t, flip, connected, phase = (item.id % 7).toFloat())
        }
    }
}

private fun DrawScope.drawArt(
    visual: VisualKind, level: Int, cx: Float, cy: Float, tw: Float, th: Float, t: Float,
    flip: Boolean, connected: Boolean, phase: Float
) {
    when (visual) {
        VisualKind.BUSH -> drawBushArt(cx, cy, tw, t, phase)
        VisualKind.FLOWER_BED -> drawFlowerBedArt(cx, cy, tw, th, t, phase)
        VisualKind.TREE -> drawTreeArt(cx, cy, tw, t, phase, level)
        VisualKind.PINE -> drawPineArt(cx, cy, tw, t, phase, level)
        VisualKind.BLOSSOM -> drawBlossomArt(cx, cy, tw, t, phase, level)
        VisualKind.PALM -> drawPalmArt(cx, cy, tw, t, phase, level)
        VisualKind.POND -> drawPondArt(cx, cy, tw, th, t, phase)
        VisualKind.GARDEN -> drawGardenArt(cx, cy, tw, th, t, phase)
        VisualKind.FOUNTAIN -> drawFountainArt(cx, cy, tw, th, t, phase)
        VisualKind.PARK -> drawParkArt(cx, cy, tw, th, t, phase)
        VisualKind.ROAD -> Unit
        VisualKind.PLAZA -> Unit
        VisualKind.STREETLIGHT -> drawStreetlightArt(cx, cy, tw, t, phase)
        VisualKind.FLOWER_POT -> drawFlowerPotArt(cx, cy, tw, t, phase)
        VisualKind.BENCH -> drawBenchArt(cx, cy, tw, th, flip)
        VisualKind.FLAGPOLE -> drawFlagpoleArt(cx, cy, tw, t, phase)
        VisualKind.KIOSK -> drawKioskArt(cx, cy, tw, th, t)
        VisualKind.STATUE -> drawStatueArt(cx, cy, tw, th, t)
        VisualKind.SMALL_HOUSE -> drawSmallHouseArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.FAMILY_HOME -> drawFamilyHomeArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.APARTMENT -> drawApartmentArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.VILLA -> drawVillaArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.TOWER -> drawTowerArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.BAKERY -> drawBakeryArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.CORNER_SHOP -> drawCornerShopArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.CAFE -> drawCafeArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.OFFICE -> drawOfficeArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.MALL -> drawMallArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.HOTEL -> drawHotelArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.PLAYGROUND -> drawPlaygroundArt(cx, cy, tw, th, t, phase)
        VisualKind.LIBRARY -> drawLibraryArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.SPORTS_COURT -> drawSportsCourtArt(cx, cy, tw, th, t, level, flip)
        VisualKind.CINEMA -> drawCinemaArt(cx, cy, tw, th, t, level, flip, connected)
        VisualKind.FERRIS_WHEEL -> drawFerrisWheelArt(cx, cy, tw, th, t, level)
        VisualKind.STADIUM -> drawStadiumArt(cx, cy, tw, th, t, level, flip)
        VisualKind.CITY_GATE -> drawCityGateArt(cx, cy, tw, th, t, level, flip)
        VisualKind.CLOCK_TOWER -> drawClockTowerArt(cx, cy, tw, th, t, level, flip)
        VisualKind.MONUMENT -> drawMonumentArt(cx, cy, tw, th, t, level)
        VisualKind.GRAND_MOSQUE -> drawGrandMosqueArt(cx, cy, tw, th, t, level, flip, connected)
    }
}

// ----------------------------------------------------------------------------
// Flat tiles: road & plaza
// ----------------------------------------------------------------------------

private fun DrawScope.drawRoadTile(
    gx: Int, gy: Int, c: Offset, tw: Float, th: Float,
    roadTiles: Set<Pair<Int, Int>>, t: Float
) {
    // Asphalt base diamond
    drawDiamond(c, tw * 0.995f, th * 0.995f, CityPalette.roadEdge)
    drawDiamond(c, tw * 0.94f, th * 0.94f, CityPalette.road)

    // subtle asphalt texture streaks
    for (i in 0 until 3) {
        val r = seeded(gx * 31 + gy * 17 + i * 7)
        val px = c.x + (r - 0.5f) * tw * 0.4f
        val py = c.y + (seeded(gx * 13 + gy * 41 + i) - 0.5f) * th * 0.4f
        drawOval(Color(0xFF566077).copy(alpha = 0.5f), topLeft = Offset(px - tw * 0.05f, py - th * 0.02f), size = Size(tw * 0.1f, th * 0.05f))
    }

    val dirs = listOf(
        Triple(1, 0, Offset(tw / 2f, th / 2f)),
        Triple(-1, 0, Offset(-tw / 2f, -th / 2f)),
        Triple(0, 1, Offset(-tw / 2f, th / 2f)),
        Triple(0, -1, Offset(tw / 2f, -th / 2f))
    )
    val connections = dirs.filter { (dx, dy, _) -> (gx + dx to gy + dy) in roadTiles }
    // connectors toward neighbouring road tiles (drawn in asphalt colour so tiles join seamlessly)
    connections.forEach { (_, _, delta) ->
        groundStrip(c, c + delta, tw * 0.46f, CityPalette.road)
    }
    // lane edge lines + centre dashes
    connections.forEach { (_, _, delta) ->
        val dir = Offset(delta.x, delta.y)
        // edge lines (continuous)
        val perp = Offset(-dir.y, dir.x)
        val plen = kotlin.math.sqrt(perp.x * perp.x + perp.y * perp.y).coerceAtLeast(0.001f)
        val unitPerp = Offset(perp.x / plen, perp.y / plen)
        for (s in listOf(-1f, 1f)) {
            groundStrip(c + unitPerp * (s * tw * 0.17f), c + delta + unitPerp * (s * tw * 0.17f), tw * 0.022f, Color(0xFFD9DEE8).copy(alpha = 0.55f))
        }
    }
    connections.forEach { (_, _, delta) ->
        val dir = Offset(delta.x, delta.y)
        // two dashes between tile centre and neighbour centre
        for (f in listOf(0.28f, 0.72f)) {
            val p = c + dir * f
            val half = dir * 0.11f
            groundStrip(p - half, p + half, tw * 0.045f, CityPalette.roadLine.copy(alpha = 0.9f))
        }
    }
    if (connections.isEmpty()) {
        // lone road tile: small junction marker
        drawDiamond(c, tw * 0.16f, th * 0.16f, CityPalette.roadLine.copy(alpha = 0.7f))
    }
    // thin rim for definition
    val hw = tw / 2f; val hh = th / 2f
    polyStroke(
        Offset(c.x, c.y - hh * 0.95f), Offset(c.x + hw * 0.95f, c.y), Offset(c.x, c.y + hh * 0.95f), Offset(c.x - hw * 0.95f, c.y), Offset(c.x, c.y - hh * 0.95f),
        color = Color(0xFF2F3646).copy(alpha = 0.55f), width = tw * 0.022f
    )
}

private fun DrawScope.drawPlazaTile(c: Offset, tw: Float, th: Float, t: Float) {
    drawDiamond(c, tw * 0.99f, th * 0.99f, CityPalette.stoneDark)
    drawDiamond(c, tw * 0.93f, th * 0.93f, CityPalette.stone)
    // concentric paving diamonds
    drawDiamondOutline(c, tw * 0.72f, th * 0.72f, CityPalette.stoneDark.copy(alpha = 0.8f), tw * 0.022f)
    drawDiamond(c, tw * 0.36f, th * 0.36f, CityPalette.cream.copy(alpha = 0.85f))
    drawDiamondOutline(c, tw * 0.24f, th * 0.24f, CityPalette.gold.copy(alpha = 0.55f), tw * 0.018f)
    // subtle sparkle when the sun hits the stone
    val glint = (0.5f + 0.5f * sin(t * 1.3f + c.x * 0.01f)) * 0.25f
    drawDiamond(c, tw * 0.1f, th * 0.1f, Color.White.copy(alpha = glint))
}

// ----------------------------------------------------------------------------
// Nature artwork
// ----------------------------------------------------------------------------

private fun DrawScope.drawBushArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.06f, tw * 0.55f, 0.22f)
    val sway = sin(t * 1.4f + phase) * tw * 0.012f
    foliage(cx - tw * 0.14f + sway, cy - tw * 0.10f, tw * 0.17f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + tw * 0.15f + sway, cy - tw * 0.08f, tw * 0.16f, Color(0xFF469B55), Color(0xFF6FC673))
    foliage(cx + sway, cy - tw * 0.20f, tw * 0.21f, Color(0xFF57B45F), Color(0xFF8ADB82))
    // tiny blossoms
    dot(Offset(cx - tw * 0.08f + sway, cy - tw * 0.24f), tw * 0.025f, Color(0xFFFFD1E0))
    dot(Offset(cx + tw * 0.12f + sway, cy - tw * 0.16f), tw * 0.022f, Color(0xFFFFF0A8))
    dot(Offset(cx + tw * 0.02f + sway, cy - tw * 0.32f), tw * 0.02f, Color(0xFFFFFFFF).copy(alpha = 0.9f))
}

private fun DrawScope.drawFlowerBedArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.05f, tw * 0.74f, 0.18f)
    // soil bed (low box)
    isoBox(cx, cy + tw * 0.06f, tw * 0.66f, th * 0.66f, tw * 0.055f, Color(0xFF8A6A4F), Color(0xFF6E523D), Color(0xFF5A4332), outlineWidth = 0.9f)
    // little brick border stones
    for (i in listOf(-1, 0, 1)) {
        dot(Offset(cx + i * tw * 0.16f, cy + tw * 0.14f - kotlin.math.abs(i) * tw * 0.02f), tw * 0.028f, Color(0xFFD9C7A8))
    }
    val petals = listOf(Color(0xFFFF7B8F), Color(0xFFFFD166), Color(0xFFC7A2FF), Color(0xFFFF9F5A), Color(0xFFFFFFFF))
    val sway = sin(t * 1.8f + phase) * tw * 0.012f
    val cols = 4
    for (i in 0 until cols) {
        val r = seeded(i * 17 + 5)
        val px = cx + (i - 1.5f) * tw * 0.135f + (r - 0.5f) * tw * 0.03f + sway * (0.5f + r)
        val py = cy - tw * 0.02f - (1f - kotlin.math.abs(i - 1.5f) / 1.5f) * tw * 0.05f
        val h = tw * (0.09f + 0.05f * seeded(i * 7 + 2))
        polyStroke(Offset(px, py), Offset(px + sway, py - h), color = Color(0xFF3E8F4C), width = tw * 0.018f)
        val col = petals[(i + (phase.toInt())) % petals.size]
        val head = Offset(px + sway, py - h)
        for (k in 0 until 5) {
            val a = k * 2f * PI.toFloat() / 5f + i
            dot(head + Offset(cos(a) * tw * 0.03f, sin(a) * tw * 0.02f), tw * 0.028f, col)
        }
        dot(head, tw * 0.022f, Color(0xFFFFE27A))
    }
}

private fun DrawScope.drawTreeArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float, level: Int) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.62f, 0.24f)
    val sway = sin(t * 1.1f + phase) * tw * 0.022f
    val trunkH = tw * (0.30f + 0.02f * level)
    // trunk
    isoBox(cx, cy + tw * 0.02f, tw * 0.14f, tw * 0.07f, trunkH, Color(0xFF9A6B47), Color(0xFF7A5236), Color(0xFF64422C), outlineWidth = 0.8f)
    // branch
    polyStroke(Offset(cx, cy - trunkH), Offset(cx + tw * 0.10f + sway * 0.5f, cy - trunkH - tw * 0.12f), color = Color(0xFF7A5236), width = tw * 0.045f)
    val baseY = cy - trunkH - tw * 0.22f
    val grow = 1f + 0.05f * (level - 1)
    foliage(cx - tw * 0.17f + sway, baseY - tw * 0.02f, tw * 0.20f * grow, Color(0xFF3F9B55), Color(0xFF6FC779))
    foliage(cx + tw * 0.18f + sway, baseY - tw * 0.04f, tw * 0.19f * grow, Color(0xFF389050), Color(0xFF61BA70))
    foliage(cx + sway, baseY - tw * 0.18f, tw * 0.25f * grow, Color(0xFF46A65B), Color(0xFF82D48A))
    foliage(cx - tw * 0.07f + sway, baseY - tw * 0.26f, tw * 0.16f * grow, Color(0xFF54B667), Color(0xFF95E09A))
    foliage(cx + tw * 0.12f + sway * 1.2f, baseY - tw * 0.28f, tw * 0.14f * grow, Color(0xFF4DAE60), Color(0xFF8AD98F))
    // light dapples
    dot(Offset(cx - tw * 0.12f + sway, baseY - tw * 0.30f), tw * 0.03f, Color(0xFFB4EFA6).copy(alpha = 0.8f))
    if (level >= 2) {
        // little red fruits at higher levels
        for (i in 0 until level) {
            val r = seeded(i * 23 + 9)
            dot(Offset(cx + (r - 0.5f) * tw * 0.36f + sway, baseY - tw * (0.10f + 0.2f * r)), tw * 0.024f, Color(0xFFE85D5D))
        }
    }
}

private fun DrawScope.drawPineArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float, level: Int) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.56f, 0.24f)
    val sway = sin(t * 1.2f + phase) * tw * 0.018f
    isoBox(cx, cy + tw * 0.02f, tw * 0.12f, tw * 0.06f, tw * 0.16f, Color(0xFF8F6242), Color(0xFF70492F), Color(0xFF5A3925), outlineWidth = 0.8f)
    val baseY = cy - tw * 0.12f
    val layers = 3 + (level - 1).coerceAtMost(2)
    val totalH = tw * (0.86f + 0.06f * (level - 1))
    for (i in 0 until layers) {
        val f = i.toFloat() / (layers - 1).coerceAtLeast(1)
        val w = tw * (0.58f - 0.30f * f)
        val h = totalH * 0.46f
        val y = baseY - f * (totalH * 0.54f)
        val tip = Offset(cx + sway * (0.4f + f * 0.6f), y - h)
        val l = Offset(cx - w / 2f + sway * (0.4f + f * 0.5f), y)
        val b = Offset(cx + sway * (0.4f + f * 0.5f), y + w * 0.24f)
        val r = Offset(cx + w / 2f + sway * (0.4f + f * 0.5f), y)
        // underside shadow
        poly(l, b, r, Offset(cx, y + w * 0.30f), color = Color(0xFF215E3F))
        poly(l, b, tip, color = Color(0xFF2C7A4E))
        poly(b, r, tip, color = Color(0xFF236844))
        poly(l, Offset(cx, y - h * 0.15f), tip, color = Color(0xFF3C9360).copy(alpha = 0.5f))
        // snow / light tip
        poly(Offset(cx, y - h * 0.7f), Offset(tip.x, tip.y), Offset(cx + w * 0.06f, y - h * 0.74f), color = Color(0xFF7FD69A).copy(alpha = 0.35f))
    }
}

private fun DrawScope.drawBlossomArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float, level: Int) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.6f, 0.22f)
    val sway = sin(t * 1.0f + phase) * tw * 0.024f
    val trunkH = tw * 0.34f
    // slightly leaning trunk
    poly(Offset(cx - tw * 0.05f, cy + tw * 0.02f), Offset(cx + tw * 0.03f, cy + tw * 0.03f), Offset(cx + tw * 0.015f + sway * 0.4f, cy - trunkH), Offset(cx - tw * 0.025f + sway * 0.4f, cy - trunkH), color = Color(0xFF6B4A3A))
    polyStroke(Offset(cx - tw * 0.02f + sway * 0.4f, cy - trunkH), Offset(cx + tw * 0.16f + sway, cy - trunkH - tw * 0.16f), color = Color(0xFF6B4A3A), width = tw * 0.04f)
    val baseY = cy - trunkH - tw * 0.20f
    val grow = 1f + 0.05f * (level - 1)
    foliage(cx - tw * 0.18f + sway, baseY + tw * 0.01f, tw * 0.19f * grow, Color(0xFFF08CAE), Color(0xFFFFC2D6))
    foliage(cx + tw * 0.18f + sway, baseY - tw * 0.02f, tw * 0.18f * grow, Color(0xFFE97BA1), Color(0xFFFFB3CC))
    foliage(cx + sway, baseY - tw * 0.16f, tw * 0.24f * grow, Color(0xFFF49BB9), Color(0xFFFFD6E4))
    foliage(cx - tw * 0.08f + sway, baseY - tw * 0.25f, tw * 0.15f * grow, Color(0xFFFFABC6), Color(0xFFFFE3EE))
    // deep pink accents
    dot(Offset(cx + tw * 0.10f + sway, baseY - tw * 0.06f), tw * 0.035f, Color(0xFFE46A97))
    dot(Offset(cx - tw * 0.20f + sway, baseY - tw * 0.08f), tw * 0.03f, Color(0xFFE46A97))
    dot(Offset(cx - tw * 0.02f + sway, baseY - tw * 0.30f), tw * 0.032f, Color(0xFFFFE9F1))
    // drifting petals
    for (i in 0 until 3) {
        val fall = ((t * 0.22f + i * 0.37f + phase * 0.13f) % 1f)
        val px = cx + (seeded(i * 13 + 4) - 0.5f) * tw * 0.7f + sin(t * 2f + i) * tw * 0.05f
        val py = baseY - tw * 0.05f + fall * tw * 0.55f
        val alpha = (1f - fall) * 0.85f
        drawOval(Color(0xFFFFB8D2).copy(alpha = alpha), topLeft = Offset(px, py), size = Size(tw * 0.055f, tw * 0.032f))
    }
}

private fun DrawScope.drawPalmArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float, level: Int) {
    groundShadow(cx - tw * 0.02f, cy + tw * 0.08f, tw * 0.62f, 0.24f)
    val sway = sin(t * 1.0f + phase) * tw * 0.035f
    val height = tw * (0.78f + 0.06f * (level - 1))
    // curved trunk
    val p0 = Offset(cx, cy + tw * 0.03f)
    val p1 = Offset(cx - tw * 0.06f + sway * 0.3f, cy - height * 0.5f)
    val p2 = Offset(cx + tw * 0.05f + sway * 0.8f, cy - height)
    var prev = p0
    for (i in 1..7) {
        val f = i / 7f
        val inv = 1f - f
        val p = Offset(
            inv * inv * p0.x + 2 * inv * f * p1.x + f * f * p2.x,
            inv * inv * p0.y + 2 * inv * f * p1.y + f * f * p2.y
        )
        val w = tw * (0.075f - 0.03f * f)
        polyStroke(prev, p, color = if (i % 2 == 0) Color(0xFFA67C52) else Color(0xFF8E6742), width = w, cap = StrokeCap.Round)
        prev = p
    }
    val crown = p2
    // fronds
    val fronds = 7
    for (i in 0 until fronds) {
        val baseAng = -PI.toFloat() * 0.5f + (i - (fronds - 1) / 2f) * 0.52f
        val wobble = sin(t * 1.6f + phase + i * 0.8f) * 0.12f
        val ang = baseAng + wobble + (if (i < 3) -0.25f else 0f)
        val len = tw * (0.40f + 0.07f * (i % 2))
        val tip = Offset(crown.x + cos(ang) * len, crown.y + sin(ang) * len * 0.72f + len * 0.30f)
        val mid = Offset(crown.x + cos(ang) * len * 0.55f, crown.y + sin(ang) * len * 0.55f - len * 0.10f)
        val col = if (i % 2 == 0) Color(0xFF3E9B57) else Color(0xFF2F8449)
        // leaf blade as tapered ribbon
        val n = Offset(-sin(ang), cos(ang))
        poly(crown, mid + n * tw * 0.055f, tip + n * tw * 0.02f, tip, mid + n * tw * 0.01f, mid - n * tw * 0.04f, color = col)
        poly(crown, mid - n * tw * 0.04f, tip, mid + n * tw * 0.01f, color = col.darken(0.18f))
        polyStroke(crown, mid, tip, color = Color(0xFF6EC27E).copy(alpha = 0.55f), width = tw * 0.016f)
    }
    // coconuts
    dot(Offset(crown.x - tw * 0.045f, crown.y + tw * 0.03f), tw * 0.045f, Color(0xFF7A5236))
    dot(Offset(crown.x + tw * 0.035f, crown.y + tw * 0.04f), tw * 0.042f, Color(0xFF6B4630))
    dot(Offset(crown.x - tw * 0.008f, crown.y + tw * 0.055f), tw * 0.036f, Color(0xFF8A5E3E))
    dot(Offset(crown.x - tw * 0.055f, crown.y + tw * 0.02f), tw * 0.018f, Color(0xFF9C7050))
}

private fun DrawScope.drawPondArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    // stone rim (slightly raised oval) then water
    val rimW = tw * 0.88f
    val rimH = th * 0.88f
    drawOval(Color(0xFF6E7F72), topLeft = Offset(cx - rimW / 2f, cy - rimH / 2f + tw * 0.05f), size = Size(rimW, rimH))
    drawOval(Color(0xFF9FB1A2), topLeft = Offset(cx - rimW / 2f, cy - rimH / 2f), size = Size(rimW, rimH))
    val wW = tw * 0.76f
    val wH = th * 0.76f
    // water gradient via two nested ovals
    drawOval(Color(0xFF3C9BD6), topLeft = Offset(cx - wW / 2f, cy - wH / 2f), size = Size(wW, wH))
    drawOval(Color(0xFF63BCE8), topLeft = Offset(cx - wW * 0.42f, cy - wH * 0.42f), size = Size(wW * 0.84f, wH * 0.84f))
    drawOval(CityPalette.waterLight.copy(alpha = 0.55f), topLeft = Offset(cx - wW * 0.28f, cy - wH * 0.34f), size = Size(wW * 0.5f, wH * 0.36f))
    // animated ripples
    for (i in 0 until 3) {
        val rp = ((t * 0.25f + i * 0.33f + phase * 0.1f) % 1f)
        val a = (1f - rp) * 0.55f
        val rw = tw * (0.14f + rp * 0.5f)
        val rh = th * (0.14f + rp * 0.5f)
        drawOval(
            Color.White.copy(alpha = a), topLeft = Offset(cx - rw / 2f + tw * 0.05f, cy - rh / 2f + tw * 0.02f),
            size = Size(rw, rh), style = Stroke(width = tw * 0.018f)
        )
    }
    // lily pads
    val pads = listOf(Triple(-0.18f, 0.04f, 0.11f), Triple(0.17f, -0.05f, 0.09f), Triple(0.05f, 0.11f, 0.08f))
    pads.forEachIndexed { i, (dx, dy, size) ->
        val bob = sin(t * 1.2f + i * 1.3f) * tw * 0.006f
        val px = cx + dx * tw
        val py = cy + dy * tw + bob
        drawOval(Color(0xFF3F9B58), topLeft = Offset(px - tw * size / 2f, py - tw * size / 4f), size = Size(tw * size, tw * size * 0.5f))
        drawOval(Color(0xFF6EC782), topLeft = Offset(px - tw * size * 0.32f, py - tw * size * 0.18f), size = Size(tw * size * 0.5f, tw * size * 0.26f))
        if (i == 0) {
            dot(Offset(px + tw * 0.01f, py - tw * 0.02f), tw * 0.036f, Color(0xFFFFC2D6))
            dot(Offset(px + tw * 0.01f, py - tw * 0.02f), tw * 0.016f, Color(0xFFFFE27A))
        }
    }
    // reeds in the back corner
    for (i in 0 until 3) {
        val bx = cx + tw * (0.26f + i * 0.035f)
        val by = cy - th * 0.22f - i * tw * 0.01f
        val sway = sin(t * 1.7f + i + phase) * tw * 0.02f
        polyStroke(Offset(bx, by + tw * 0.10f), Offset(bx + sway, by - tw * 0.14f), color = Color(0xFF4E8F4A), width = tw * 0.018f)
        drawOval(Color(0xFF7A5236), topLeft = Offset(bx + sway - tw * 0.016f, by - tw * 0.19f), size = Size(tw * 0.032f, tw * 0.085f))
    }
    // glint
    val gl = 0.35f + 0.35f * sin(t * 2.1f + phase)
    dot(Offset(cx - tw * 0.10f, cy - tw * 0.02f), tw * 0.018f, Color.White.copy(alpha = gl))
}

private fun DrawScope.drawGardenArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.86f, 0.16f)
    // lawn
    drawDiamond(Offset(cx, cy + tw * 0.04f), tw * 0.88f, th * 0.88f, Color(0xFF7FCE6C))
    drawDiamond(Offset(cx, cy + tw * 0.04f), tw * 0.74f, th * 0.74f, Color(0xFF93DB7D))
    // path stripe
    groundStrip(Offset(cx - tw * 0.05f, cy + tw * 0.03f), Offset(cx + tw * 0.28f, cy + tw * 0.16f), tw * 0.12f, Color(0xFFE2D2B4))
    // hedges on the back edges of the tile
    val hedge = Color(0xFF3F9B52)
    val hedgeLight = Color(0xFF5FBC6B)
    isoBox(cx - tw * 0.24f, cy - tw * 0.06f, tw * 0.14f, th * 0.14f, tw * 0.16f, hedgeLight, hedge, hedge.darken(0.15f), outlineWidth = 0.7f)
    isoBox(cx - tw * 0.12f, cy - tw * 0.18f, tw * 0.14f, th * 0.14f, tw * 0.16f, hedgeLight, hedge, hedge.darken(0.15f), outlineWidth = 0.7f)
    isoBox(cx + tw * 0.02f, cy - tw * 0.28f, tw * 0.16f, th * 0.16f, tw * 0.16f, hedgeLight, hedge, hedge.darken(0.15f), outlineWidth = 0.7f)
    isoBox(cx + tw * 0.19f, cy - tw * 0.14f, tw * 0.14f, th * 0.14f, tw * 0.16f, hedgeLight, hedge, hedge.darken(0.15f), outlineWidth = 0.7f)
    // tree
    drawTreeArt(cx + tw * 0.19f, cy - tw * 0.10f, tw * 0.62f, t, phase, 0)
    // flowers along the front
    val petals = listOf(Color(0xFFFF7B8F), Color(0xFFFFD166), Color(0xFFC7A2FF), Color(0xFFFFFFFF))
    for (i in 0 until 5) {
        val px = cx - tw * 0.30f + i * tw * 0.115f
        val py = cy + tw * (0.16f + kotlin.math.abs(i - 2) * 0.018f)
        polyStroke(Offset(px, py), Offset(px, py - tw * 0.06f), color = Color(0xFF3E8F4C), width = tw * 0.016f)
        dot(Offset(px, py - tw * 0.065f), tw * 0.032f, petals[i % petals.size])
        dot(Offset(px, py - tw * 0.065f), tw * 0.014f, Color(0xFFFFF0B0))
    }
    // tiny bench
    drawBenchArt(cx - tw * 0.08f, cy + tw * 0.04f, tw * 0.58f, th * 0.58f, flip = false)
}

private fun DrawScope.drawFountainArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.09f, tw * 0.82f, 0.2f)
    // basin wall (extruded oval)
    val bw = tw * 0.76f
    val bh = th * 0.76f
    drawOval(CityPalette.stoneDark, topLeft = Offset(cx - bw / 2f, cy - bh / 2f + tw * 0.07f), size = Size(bw, bh))
    drawOval(Color(0xFFB5A68E), topLeft = Offset(cx - bw / 2f, cy - bh / 2f + tw * 0.045f), size = Size(bw, bh))
    drawOval(Color(0xFFE6DBC7), topLeft = Offset(cx - bw / 2f, cy - bh / 2f), size = Size(bw, bh))
    drawOval(Color(0xFF4FAEE0), topLeft = Offset(cx - bw * 0.38f, cy - bh * 0.38f), size = Size(bw * 0.76f, bh * 0.76f))
    drawOval(Color(0xFF7FD0F2), topLeft = Offset(cx - bw * 0.30f, cy - bh * 0.32f), size = Size(bw * 0.52f, bh * 0.42f))
    // central pedestal
    isoBox(cx, cy - tw * 0.02f, tw * 0.20f, tw * 0.10f, tw * 0.24f, Color(0xFFE9DFCB), Color(0xFFCDBFA6), Color(0xFFB3A48B), outlineWidth = 0.8f)
    drawOval(Color(0xFFE6DBC7), topLeft = Offset(cx - tw * 0.17f, cy - tw * 0.17f), size = Size(tw * 0.34f, tw * 0.17f))
    drawOval(Color(0xFF59B6E6), topLeft = Offset(cx - tw * 0.12f, cy - tw * 0.155f), size = Size(tw * 0.24f, tw * 0.12f))
    isoBox(cx, cy - tw * 0.19f, tw * 0.09f, tw * 0.045f, tw * 0.10f, Color(0xFFF0E7D6), Color(0xFFD8CCB6), Color(0xFFBFB29B), outlineWidth = 0.7f)
    dot(Offset(cx, cy - tw * 0.30f), tw * 0.045f, Color(0xFFF4EBD9))
    // water jets (animated arcs)
    val top = Offset(cx, cy - tw * 0.31f)
    val jet = 0.55f + 0.45f * sin(t * 3.2f + phase)
    for (i in 0 until 6) {
        val ang = -PI.toFloat() * 0.5f + (i - 2.5f) * 0.42f
        val len = tw * (0.24f + 0.08f * (i % 2)) * (0.8f + 0.2f * jet)
        val mid = Offset(top.x + cos(ang) * len * 0.55f, top.y + sin(ang) * len * 0.8f)
        val end = Offset(top.x + cos(ang) * len, top.y + sin(ang) * len * 0.35f + tw * 0.20f)
        val ctrl = Offset(top.x + cos(ang) * len * 0.4f, top.y - tw * 0.13f * jet)
        val path = Path().apply {
            moveTo(top.x, top.y)
            quadraticBezierTo(ctrl.x, ctrl.y, end.x, end.y)
        }
        drawPath(path, CityPalette.waterLight.copy(alpha = 0.85f), style = Stroke(width = tw * 0.028f, cap = StrokeCap.Round))
        // droplets
        dot(Offset(end.x + sin(t * 5f + i) * tw * 0.02f, end.y + ((t * 1.6f + i * 0.2f) % 0.3f) * tw * 0.5f), tw * 0.018f, Color.White.copy(alpha = 0.8f))
        dot(mid, tw * 0.014f, Color.White.copy(alpha = 0.7f))
    }
    // ripples in basin
    val rp = (t * 0.4f + phase) % 1f
    drawOval(Color.White.copy(alpha = (1f - rp) * 0.5f), topLeft = Offset(cx - bw * 0.3f * rp - bw * 0.08f, cy - bh * 0.3f * rp), size = Size(bw * 0.3f * rp * 2f, bh * 0.3f * rp * 2f), style = Stroke(width = tw * 0.016f))
}

private fun DrawScope.drawParkArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.88f, 0.16f)
    drawDiamond(Offset(cx, cy + tw * 0.04f), tw * 0.90f, th * 0.90f, Color(0xFF77C966))
    // winding path
    groundStrip(Offset(cx - tw * 0.28f, cy + tw * 0.16f), Offset(cx + tw * 0.10f, cy + tw * 0.02f), tw * 0.15f, Color(0xFFE3D3B4))
    groundStrip(Offset(cx + tw * 0.10f, cy + tw * 0.02f), Offset(cx + tw * 0.30f, cy - tw * 0.06f), tw * 0.15f, Color(0xFFE3D3B4))
    // trees
    drawTreeArt(cx + tw * 0.22f, cy - tw * 0.16f, tw * 0.58f, t, phase + 1f, 1)
    drawTreeArt(cx - tw * 0.26f, cy + tw * 0.04f, tw * 0.46f, t, phase + 2f, 0)
    // bushes
    foliage(cx - tw * 0.02f, cy - tw * 0.16f, tw * 0.10f, Color(0xFF57B45F), Color(0xFF8ADB82))
    foliage(cx + tw * 0.08f, cy - tw * 0.12f, tw * 0.085f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    // bench
    drawBenchArt(cx + tw * 0.13f, cy + tw * 0.10f, tw * 0.62f, th * 0.62f, flip = false)
    // flowers
    val petals = listOf(Color(0xFFFF7B8F), Color(0xFFFFD166), Color(0xFFC7A2FF))
    for (i in 0 until 4) {
        val px = cx - tw * 0.28f + i * tw * 0.09f
        val py = cy + tw * 0.25f - i * tw * 0.012f
        dot(Offset(px, py - tw * 0.025f), tw * 0.03f, petals[i % 3])
    }
    // lamp
    drawLampPost(cx - tw * 0.12f, cy + tw * 0.14f, tw, t, phase)
}

private fun DrawScope.drawLampPost(cx: Float, cy: Float, tw: Float, t: Float, phase: Float) {
    // slim post with warm lamp glow
    val h = tw * 0.36f
    polyStroke(Offset(cx, cy), Offset(cx, cy - h), color = Color(0xFF3D4658), width = tw * 0.035f, cap = StrokeCap.Round)
    polyStroke(Offset(cx, cy - h), Offset(cx + tw * 0.09f, cy - h - tw * 0.03f), color = Color(0xFF3D4658), width = tw * 0.028f, cap = StrokeCap.Round)
    val lamp = Offset(cx + tw * 0.095f, cy - h - tw * 0.025f)
    val pulse = 0.75f + 0.25f * sin(t * 2.2f + phase)
    softGlow(lamp, tw * 0.24f, Color(0xFFFFE49A), 0.42f * pulse)
    dot(lamp, tw * 0.045f, Color(0xFFFFF3C4))
    dot(Offset(cx, cy), tw * 0.06f, Color(0xFF2E3647))
}

private fun DrawScope.drawStreetlightArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.04f, tw * 0.34f, 0.2f)
    // base
    isoBox(cx, cy + tw * 0.02f, tw * 0.12f, tw * 0.06f, tw * 0.05f, Color(0xFF5A6478), Color(0xFF434C5E), Color(0xFF333B4B), outlineWidth = 0.7f)
    val h = tw * 0.78f
    // tall post
    poly(Offset(cx - tw * 0.028f, cy - tw * 0.03f), Offset(cx + tw * 0.028f, cy - tw * 0.03f), Offset(cx + tw * 0.020f, cy - h), Offset(cx - tw * 0.020f, cy - h), color = Color(0xFF4B556B))
    poly(Offset(cx, cy - tw * 0.03f), Offset(cx + tw * 0.028f, cy - tw * 0.03f), Offset(cx + tw * 0.020f, cy - h), Offset(cx, cy - h), color = Color(0xFF394254))
    // curved arm
    val arm = Offset(cx + tw * 0.17f, cy - h - tw * 0.02f)
    val path = Path().apply {
        moveTo(cx, cy - h)
        quadraticBezierTo(cx + tw * 0.02f, cy - h - tw * 0.14f, arm.x, arm.y)
    }
    drawPath(path, Color(0xFF4B556B), style = Stroke(width = tw * 0.045f, cap = StrokeCap.Round))
    // lamp head
    val head = Offset(arm.x + tw * 0.02f, arm.y + tw * 0.01f)
    val pulse = 0.8f + 0.2f * sin(t * 1.8f + phase)
    softGlow(head, tw * 0.34f, Color(0xFFFFDE8A), 0.42f * pulse)
    // light cone (subtle)
    val coneAlpha = 0.10f + 0.05f * sin(t * 1.8f + phase)
    poly(head, Offset(head.x - tw * 0.24f, cy + tw * 0.08f), Offset(head.x + tw * 0.22f, cy + tw * 0.10f), color = Color(0xFFFFE9A8).copy(alpha = coneAlpha))
    drawOval(Color(0xFF3A4254), topLeft = Offset(head.x - tw * 0.085f, head.y - tw * 0.045f), size = Size(tw * 0.17f, tw * 0.085f))
    drawOval(Color(0xFFFFF3C4), topLeft = Offset(head.x - tw * 0.06f, head.y - tw * 0.028f), size = Size(tw * 0.12f, tw * 0.056f))
}

private fun DrawScope.drawFlagpoleArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.06f, tw * 0.3f, 0.22f)
    // base
    isoBox(cx, cy + tw * 0.04f, tw * 0.18f, tw * 0.09f, tw * 0.07f, Color(0xFFE0D5C1), Color(0xFFC7B9A1), Color(0xFFAE9E85), outlineWidth = 0.7f)
    val topY = cy - tw * 0.86f
    // pole
    poly(Offset(cx - tw * 0.022f, cy - tw * 0.01f), Offset(cx + tw * 0.022f, cy - tw * 0.01f), Offset(cx + tw * 0.018f, topY), Offset(cx - tw * 0.018f, topY), color = Color(0xFFD7DDE8))
    poly(Offset(cx, cy - tw * 0.01f), Offset(cx + tw * 0.022f, cy - tw * 0.01f), Offset(cx + tw * 0.018f, topY), Offset(cx, topY), color = Color(0xFFB3BCCB))
    dot(Offset(cx, topY - tw * 0.025f), tw * 0.04f, CityPalette.gold)
    // waving flag (green with gold stripe + crescent)
    val wave = { f: Float -> sin(t * 3.2f + f * 5.5f + phase) * tw * 0.055f * f }
    val fw = tw * 0.46f
    val fh = tw * 0.26f
    val x0 = cx + tw * 0.015f
    val y0 = topY + tw * 0.04f
    val steps = 6
    for (i in 0 until steps) {
        val f0 = i / steps.toFloat()
        val f1 = (i + 1) / steps.toFloat()
        val a = Offset(x0 + fw * f0, y0 + wave(f0) - tw * 0.02f * f0)
        val b = Offset(x0 + fw * f1, y0 + wave(f1) - tw * 0.02f * f1)
        val col = if (i % 2 == 0) Color(0xFF2E9E6B) else Color(0xFF37B07A)
        poly(a, b, Offset(b.x, b.y + fh), Offset(a.x, a.y + fh), color = col)
        // gold bottom band
        poly(Offset(a.x, a.y + fh * 0.72f), Offset(b.x, b.y + fh * 0.72f), Offset(b.x, b.y + fh), Offset(a.x, a.y + fh), color = Color(0xFFF2C14E))
        // white highlight shimmer
        polyStroke(a, b, color = Color.White.copy(alpha = 0.22f), width = tw * 0.018f)
    }
    // crescent emblem
    val ex = x0 + fw * 0.36f + wave(0.36f)
    val ey = y0 + fh * 0.36f + wave(0.36f) * 0.4f
    dot(Offset(ex, ey), tw * 0.075f, Color.White.copy(alpha = 0.92f))
    dot(Offset(ex + tw * 0.032f, ey - tw * 0.008f), tw * 0.062f, Color(0xFF33A672))
    dot(Offset(ex + tw * 0.055f, ey - tw * 0.03f), tw * 0.022f, Color(0xFFFFD66B))
}

private fun DrawScope.drawFlowerPotArt(cx: Float, cy: Float, tw: Float, t: Float, phase: Float) {
    groundShadow(cx, cy + tw * 0.05f, tw * 0.42f, 0.2f)
    // pot (terracotta tapered)
    val potTopY = cy - tw * 0.16f
    val potW = tw * 0.26f
    val potWBottom = tw * 0.18f
    poly(Offset(cx - potW / 2f, potTopY), Offset(cx + potW / 2f, potTopY), Offset(cx + potWBottom / 2f, cy + tw * 0.04f), Offset(cx - potWBottom / 2f, cy + tw * 0.04f), color = CityPalette.terracottaShade)
    poly(Offset(cx, potTopY), Offset(cx + potW / 2f, potTopY), Offset(cx + potWBottom / 2f, cy + tw * 0.04f), Offset(cx, cy + tw * 0.06f), color = CityPalette.terracotta.copy(alpha = 0.85f))
    // rim
    isoBox(cx, potTopY, potW * 1.12f, potW * 0.56f, tw * 0.055f, Color(0xFFE88A6C), CityPalette.terracotta, CityPalette.terracottaShade, outlineWidth = 0.7f)
    // foliage + flowers
    val sway = sin(t * 1.9f + phase) * tw * 0.015f
    foliage(cx - tw * 0.08f + sway, potTopY - tw * 0.14f, tw * 0.10f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + tw * 0.08f + sway, potTopY - tw * 0.13f, tw * 0.095f, Color(0xFF459C55), Color(0xFF6CC675))
    foliage(cx + sway, potTopY - tw * 0.20f, tw * 0.11f, Color(0xFF55B25E), Color(0xFF8ADB82))
    dot(Offset(cx - tw * 0.07f + sway, potTopY - tw * 0.23f), tw * 0.04f, Color(0xFFFF8FA3))
    dot(Offset(cx - tw * 0.07f + sway, potTopY - tw * 0.23f), tw * 0.018f, Color(0xFFFFE27A))
    dot(Offset(cx + tw * 0.09f + sway, potTopY - tw * 0.20f), tw * 0.036f, Color(0xFFFFD166))
    dot(Offset(cx + tw * 0.09f + sway, potTopY - tw * 0.20f), tw * 0.016f, Color(0xFFFFF3C4))
    dot(Offset(cx + sway, potTopY - tw * 0.30f), tw * 0.042f, Color(0xFFD7B6FF))
    dot(Offset(cx + sway, potTopY - tw * 0.30f), tw * 0.018f, Color(0xFFF5EAFF))
}

private fun DrawScope.drawBenchArt(cx: Float, cy: Float, tw: Float, th: Float, flip: Boolean) {
    groundShadow(cx, cy + tw * 0.05f, tw * 0.56f, 0.2f)
    val wood = Color(0xFFB07A4C)
    val woodLight = Color(0xFFD09A62)
    val woodDark = Color(0xFF8A5B36)
    val iron = Color(0xFF3E4759)
    // legs
    isoBox(cx - tw * 0.20f, cy + tw * 0.02f, tw * 0.05f, tw * 0.025f, tw * 0.14f, iron.lighten(0.1f), iron, iron.darken(0.2f), outlineWidth = 0.5f)
    isoBox(cx + tw * 0.20f, cy + tw * 0.02f, tw * 0.05f, tw * 0.025f, tw * 0.14f, iron.lighten(0.1f), iron, iron.darken(0.2f), outlineWidth = 0.5f)
    // seat slats
    isoBox(cx, cy + tw * 0.02f, tw * 0.54f, th * 0.54f, tw * 0.075f, woodLight, wood, woodDark, outlineWidth = 0.7f)
    // backrest placed on the back-left/back-right edge depending on [flip]
    val bx = if (flip) cx + tw * 0.13f else cx - tw * 0.13f
    val by = if (flip) cy - tw * 0.08f else cy - tw * 0.02f
    isoBox(bx, by, tw * 0.52f, th * 0.2f, tw * 0.30f, woodLight, wood, woodDark, outlineWidth = 0.7f)
    // horizontal backrest stripes
    polyStroke(
        Offset(bx - tw * 0.20f, by - tw * 0.10f), Offset(bx + tw * 0.10f, by - tw * 0.24f),
        color = Color(0xFF7C5232).copy(alpha = 0.55f), width = tw * 0.016f
    )
    polyStroke(
        Offset(bx - tw * 0.20f, by - tw * 0.17f), Offset(bx + tw * 0.10f, by - tw * 0.31f),
        color = Color(0xFF7C5232).copy(alpha = 0.55f), width = tw * 0.016f
    )
}

private fun DrawScope.drawKioskArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float) {
    groundShadow(cx, cy + tw * 0.08f, tw * 0.66f, 0.22f)
    val w = tw * 0.52f
    val h = th * 0.52f
    val wallH = tw * 0.40f
    isoBox(cx, cy, w, h, wallH, Color(0xFFF3E7CF), Color(0xFFEADBC0), Color(0xFFD6C5A6), outlineWidth = 0.9f)
    // serving window (lit) on left wall
    wallPanel(cx, cy, w, h, wallH, left = true, u0 = 0.16f, u1 = 0.72f, v0 = 0.22f, v1 = 0.72f, color = Color(0xFF3E3428))
    wallPanel(cx, cy, w, h, wallH, left = true, u0 = 0.19f, u1 = 0.69f, v0 = 0.25f, v1 = 0.70f, color = Color(0xFFFFE08A))
    // shelf bottles
    for (i in 0 until 3) {
        val p = wallQuad(cx, cy, w, h, 0f, wallH, left = true, 0.28f + i * 0.14f, 0.28f + i * 0.14f, 0f, 0.10f)[0]
        drawOval(listOf(Color(0xFFE85D5D), Color(0xFF52C41A), Color(0xFFF2B33D))[i], topLeft = Offset(p.x - tw * 0.02f, p.y - tw * 0.09f), size = Size(tw * 0.04f, tw * 0.075f))
    }
    // counter on right wall
    wallPanel(cx, cy, w, h, wallH, left = false, u0 = 0.12f, u1 = 0.86f, v0 = 0.0f, v1 = 0.42f, color = Color(0xFF8A5B36))
    wallPanel(cx, cy, w, h, wallH, left = false, u0 = 0.16f, u1 = 0.82f, v0 = 0.06f, v1 = 0.38f, color = Color(0xFFA87348))
    // striped awning roof
    val roofBase = cy - wallH
    val roofW = w * 1.16f
    val roofH = h * 1.16f
    val l = Offset(cx - roofW / 2f, roofBase)
    val b = Offset(cx, roofBase + roofH / 2f)
    val r = Offset(cx + roofW / 2f, roofBase)
    val tpt = Offset(cx, roofBase - roofH / 2f)
    val apex = Offset(cx, roofBase - tw * 0.16f)
    for (i in 0 until 4) {
        val f0 = i / 4f
        val f1 = (i + 1) / 4f
        val col = if (i % 2 == 0) Color(0xFFE25C4A) else Color(0xFFF6EFE2)
        poly(l + (b - l) * f0, l + (b - l) * f1, apex, color = col)
        poly(b + (r - b) * f0, b + (r - b) * f1, apex, color = col.darken(0.12f))
    }
    polyStroke(l, b, r, tpt, l, color = Color(0x33000000), width = 1f)
    // little flag on top
    val sway = sin(t * 3f) * tw * 0.02f
    polyStroke(apex, Offset(apex.x, apex.y - tw * 0.14f), color = Color(0xFF5A4632), width = tw * 0.018f)
    poly(Offset(apex.x, apex.y - tw * 0.14f), Offset(apex.x + tw * 0.11f, apex.y - tw * 0.105f + sway), Offset(apex.x, apex.y - tw * 0.065f), color = CityPalette.gold)
    // juice crates in front
    isoBox(cx + tw * 0.22f, cy + tw * 0.06f, tw * 0.15f, tw * 0.075f, tw * 0.09f, Color(0xFFE8B26A), Color(0xFFC98F48), Color(0xFFAD7636), outlineWidth = 0.7f)
    dot(Offset(cx + tw * 0.22f, cy - tw * 0.10f), tw * 0.035f, Color(0xFFF08A3C))
}

private fun DrawScope.drawStatueArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float) {
    groundShadow(cx, cy + tw * 0.10f, tw * 0.62f, 0.22f)
    // stepped pedestal
    isoBox(cx, cy + tw * 0.06f, tw * 0.48f, th * 0.48f, tw * 0.09f, Color(0xFFE2D8C6), CityPalette.stoneDark, Color(0xFFA99B84), outlineWidth = 0.9f)
    isoBox(cx, cy - tw * 0.02f, tw * 0.34f, th * 0.34f, tw * 0.26f, Color(0xFFE9DFCB), CityPalette.stone, Color(0xFFB5A78F), outlineWidth = 0.9f)
    // plaque
    wallPanel(cx, cy - tw * 0.02f, tw * 0.34f, th * 0.34f, tw * 0.26f, left = true, 0.2f, 0.8f, 0.3f, 0.62f, CityPalette.gold.copy(alpha = 0.85f))
    val topY = cy - tw * 0.31f
    val gold = CityPalette.gold
    val goldLight = Color(0xFFFFE39A)
    val goldDark = CityPalette.goldDeep
    // glowing figure (abstract standing figure with raised arms)
    val shimmer = 0.5f + 0.5f * sin(t * 2f + cx * 0.02f)
    softGlow(Offset(cx, topY - tw * 0.16f), tw * 0.42f, gold, 0.22f + 0.10f * shimmer)
    // legs (robe)
    poly(Offset(cx - tw * 0.10f, topY), Offset(cx + tw * 0.10f, topY), Offset(cx + tw * 0.065f, topY - tw * 0.22f), Offset(cx - tw * 0.065f, topY - tw * 0.22f), color = goldDark)
    poly(Offset(cx, topY), Offset(cx + tw * 0.10f, topY), Offset(cx + tw * 0.065f, topY - tw * 0.22f), Offset(cx, topY - tw * 0.22f), color = gold)
    // torso
    isoBox(cx, topY - tw * 0.24f, tw * 0.20f, tw * 0.10f, tw * 0.16f, goldLight, gold, goldDark, outlineWidth = 0.7f)
    // raised arms
    polyStroke(Offset(cx - tw * 0.09f, topY - tw * 0.34f), Offset(cx - tw * 0.24f, topY - tw * 0.50f), color = gold, width = tw * 0.05f, cap = StrokeCap.Round)
    polyStroke(Offset(cx + tw * 0.09f, topY - tw * 0.34f), Offset(cx + tw * 0.22f, topY - tw * 0.52f), color = goldDark, width = tw * 0.05f, cap = StrokeCap.Round)
    // head + crown
    dot(Offset(cx, topY - tw * 0.17f - tw * 0.06f), tw * 0.065f, goldLight)
    poly(Offset(cx - tw * 0.055f, topY - tw * 0.30f), Offset(cx - tw * 0.04f, topY - tw * 0.36f), Offset(cx - tw * 0.015f, topY - tw * 0.32f), Offset(cx, topY - tw * 0.38f), Offset(cx + tw * 0.015f, topY - tw * 0.32f), Offset(cx + tw * 0.04f, topY - tw * 0.36f), Offset(cx + tw * 0.055f, topY - tw * 0.30f), color = goldLight)
    // sparkle glints
    val glint = (t * 0.8f) % 1f
    dot(Offset(cx + tw * 0.21f, topY - tw * 0.52f), tw * 0.028f * (1f - glint * 0.5f), Color.White.copy(alpha = 0.9f - glint * 0.5f))
    dot(Offset(cx - tw * 0.22f, topY - tw * 0.49f), tw * 0.022f, Color.White.copy(alpha = 0.75f))
}

// ----------------------------------------------------------------------------
// Diamond helpers
// ----------------------------------------------------------------------------

internal fun DrawScope.drawDiamond(c: Offset, tw: Float, th: Float, color: Color) {
    val hw = tw / 2f; val hh = th / 2f
    poly(Offset(c.x, c.y - hh), Offset(c.x + hw, c.y), Offset(c.x, c.y + hh), Offset(c.x - hw, c.y), color = color)
}

internal fun DrawScope.drawDiamondOutline(c: Offset, tw: Float, th: Float, color: Color, width: Float) {
    val hw = tw / 2f; val hh = th / 2f
    polyStroke(
        Offset(c.x, c.y - hh), Offset(c.x + hw, c.y), Offset(c.x, c.y + hh), Offset(c.x - hw, c.y), Offset(c.x, c.y - hh),
        color = color, width = width
    )
}
