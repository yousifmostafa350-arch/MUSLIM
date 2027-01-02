package com.muslim.app.ui.focus

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ----------------------------------------------------------------------------
// Entertainment
// ----------------------------------------------------------------------------

internal fun DrawScope.drawPlaygroundArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, phase: Float) {
    // sand base
    drawDiamond(Offset(cx, cy + tw * 0.05f), tw * 0.90f, th * 0.90f, Color(0xFFE2C38A))
    drawDiamond(Offset(cx, cy + tw * 0.05f), tw * 0.80f, th * 0.80f, Color(0xFFF0D7A4))
    // grassy corner
    drawDiamond(Offset(cx - tw * 0.20f, cy - tw * 0.06f), tw * 0.29f, th * 0.29f, Color(0xFF8AD46E))

    // swing set (back left)
    val sx0 = cx - tw * 0.30f
    val sx1 = cx + tw * 0.02f
    val sy = cy - tw * 0.06f
    val barY = sy - tw * 0.34f
    val blue = Color(0xFF4C7DE0)
    polyStroke(Offset(sx0, sy), Offset(sx0 + tw * 0.03f, barY), color = blue, width = tw * 0.045f, cap = StrokeCap.Round)
    polyStroke(Offset(sx0 + tw * 0.06f, sy + tw * 0.03f), Offset(sx0 + tw * 0.03f, barY), color = blue.darken(0.15f), width = tw * 0.045f, cap = StrokeCap.Round)
    polyStroke(Offset(sx1, sy - tw * 0.03f), Offset(sx1 - tw * 0.03f, barY), color = blue, width = tw * 0.045f, cap = StrokeCap.Round)
    polyStroke(Offset(sx1 - tw * 0.06f, sy + tw * 0.01f), Offset(sx1 - tw * 0.03f, barY), color = blue.darken(0.15f), width = tw * 0.045f, cap = StrokeCap.Round)
    polyStroke(Offset(sx0 + tw * 0.02f, barY), Offset(sx1 - tw * 0.02f, barY), color = blue.lighten(0.15f), width = tw * 0.05f, cap = StrokeCap.Round)
    for (i in 0 until 2) {
        val topX = sx0 + tw * (0.10f + i * 0.16f)
        val ang = sin(t * 2.1f + i * 1.7f + phase) * 0.30f
        val len = tw * 0.26f
        val seatX = topX + sin(ang) * len
        val seatY = barY + cos(ang) * len
        polyStroke(Offset(topX, barY), Offset(seatX - tw * 0.022f, seatY), color = Color(0xFF6B5A45), width = tw * 0.018f)
        polyStroke(Offset(topX, barY), Offset(seatX + tw * 0.022f, seatY), color = Color(0xFF6B5A45), width = tw * 0.018f)
        // seat
        poly(Offset(seatX - tw * 0.06f, seatY - tw * 0.015f), Offset(seatX + tw * 0.06f, seatY - tw * 0.015f), Offset(seatX + tw * 0.07f, seatY + tw * 0.02f), Offset(seatX - tw * 0.07f, seatY + tw * 0.02f), color = if (i == 0) Color(0xFFE85D5D) else Color(0xFFF2B33D))
    }

    // slide (right)
    val lx = cx + tw * 0.16f
    val ly = cy - tw * 0.10f
    val topY = ly - tw * 0.36f
    // ladder rails
    polyStroke(Offset(lx, ly), Offset(lx, topY), color = Color(0xFF8A94A8), width = tw * 0.03f, cap = StrokeCap.Round)
    polyStroke(Offset(lx + tw * 0.08f, ly + tw * 0.02f), Offset(lx + tw * 0.08f, topY), color = Color(0xFF8A94A8), width = tw * 0.03f, cap = StrokeCap.Round)
    for (i in 1..3) {
        val yy = ly - (ly - topY) * i / 4f
        polyStroke(Offset(lx, yy), Offset(lx + tw * 0.08f, yy + tw * 0.02f), color = Color(0xFF6C768A), width = tw * 0.022f)
    }
    // platform
    poly(Offset(lx - tw * 0.05f, topY), Offset(lx + tw * 0.14f, topY - tw * 0.03f), Offset(lx + tw * 0.18f, topY), Offset(lx - tw * 0.01f, topY + tw * 0.03f), color = Color(0xFF4C7DE0))
    // slide chute (curved ribbon)
    val s0 = Offset(lx + tw * 0.14f, topY)
    val s1 = Offset(cx + tw * 0.36f, cy + tw * 0.10f)
    val ctrl = Offset(cx + tw * 0.44f, topY + tw * 0.04f)
    val path = Path().apply { moveTo(s0.x, s0.y); quadraticBezierTo(ctrl.x, ctrl.y, s1.x, s1.y) }
    drawPath(path, Color(0xFFE85D5D), style = Stroke(width = tw * 0.09f, cap = StrokeCap.Round))
    drawPath(path, Color(0xFFF58A8A), style = Stroke(width = tw * 0.028f, cap = StrokeCap.Round))
    polyStroke(Offset(lx + tw * 0.14f, topY - tw * 0.01f), Offset(cx + tw * 0.37f, cy + tw * 0.06f), color = Color(0xFFB33F45), width = tw * 0.022f)
    // ball & spring toy
    val bounce = kotlin.math.abs(sin(t * 2.6f + phase)) * tw * 0.09f
    drawCircle(Color(0xFFF2B33D), radius = tw * 0.055f, center = Offset(cx - tw * 0.04f, cy + tw * 0.14f - bounce))
    drawCircle(Color(0xFFE85D5D), radius = tw * 0.018f, center = Offset(cx - tw * 0.055f, cy + tw * 0.125f - bounce))
    // little tree
    miniTree(cx + tw * 0.30f, cy - tw * 0.14f, tw * 0.62f, t, phase)
}

internal fun DrawScope.drawLibraryArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.90f)
    val baseY = cy + tw * 0.06f
    val w = tw * 0.62f
    val h = th * 0.62f
    val wallH = tw * (0.40f + 0.02f * level)
    val stone = Color(0xFFF3EAD8)
    val stoneL = Color(0xFFE6DAC4)
    val stoneR = Color(0xFFCBBCA1)
    val gold = CityPalette.gold

    // steps
    isoBox(cx, baseY + tw * 0.02f, w * 1.16f, h * 1.16f, tw * 0.06f, Color(0xFFEFE6D4), Color(0xFFD9CCB4), Color(0xFFC0B197), outlineWidth = 0.8f)
    // main body
    isoBox(cx, baseY - tw * 0.02f, w, h, wallH, stone, stoneL, stoneR, outlineWidth = 1.0f)

    // columns and tall windows on both walls
    val cols = 4
    for (side in 0..1) {
        val isLeft = side == 0
        val lit = { i: Int -> (i + level + side) % 3 != 0 }
        for (i in 0 until cols) {
            val center = 0.10f + i * 0.265f
            // tall window between columns
            if (i < cols - 1) {
                windowOnWall(cx, baseY - tw * 0.02f, w, h, wallH, isLeft, center + 0.07f, center + 0.20f, 0.24f, 0.72f, lit(i))
            }
            // column base/shaft/capital (drawn as light vertical ribbons)
            polyStroke(
                wallQuad(cx, baseY - tw * 0.02f, w, h, 0f, wallH, isLeft, center, center, 0.02f, 0.86f)[0],
                wallQuad(cx, baseY - tw * 0.02f, w, h, 0f, wallH, isLeft, center, center, 0.02f, 0.86f)[1],
                color = if (isLeft) Color(0xFFFBF4E6) else Color(0xFFE2D7C2), width = tw * 0.06f
            )
            wallPanel(cx, baseY - tw * 0.02f, w, h, wallH, isLeft, center - 0.035f, center + 0.035f, 0.86f, 0.90f, if (isLeft) Color(0xFFE9DFC9) else Color(0xFFCFC3AA))
            wallPanel(cx, baseY - tw * 0.02f, w, h, wallH, isLeft, center - 0.04f, center + 0.04f, 0.02f, 0.06f, if (isLeft) Color(0xFFE9DFC9) else Color(0xFFCFC3AA))
        }
    }
    // grand arched door on right wall + steps
    val doorLeft = flip
    if (!doorLeft) {
        archedOpening(cx, baseY - tw * 0.02f, w, h, wallH, false, 0.40f, 0.58f, 0.0f, 0.42f, Color(0xFF6B4630), frame = gold.copy(alpha = 0.85f), glow = true)
    } else {
        // flip door into the left wall: draw over windows by opening in the centre
        archedOpening(cx, baseY - tw * 0.02f, w, h, wallH, true, 0.40f, 0.58f, 0.0f, 0.42f, Color(0xFF6B4630), frame = gold.copy(alpha = 0.85f), glow = true)
    }
    // entablature
    isoBox(cx, baseY - tw * 0.02f - wallH, w * 1.08f, h * 1.08f, tw * 0.075f, Color(0xFFFFF7E8), Color(0xFFE9DEC9), Color(0xFFCFC1A6), outlineWidth = 0.9f)
    val roofTop = baseY - tw * 0.02f - wallH - tw * 0.075f
    // drum + golden dome
    isoBox(cx, roofTop, w * 0.50f, h * 0.50f, tw * 0.09f, Color(0xFFF6EEDD), Color(0xFFE2D7C2), Color(0xFFC4B79E), outlineWidth = 0.8f)
    val domeC = Offset(cx, roofTop - tw * 0.09f - tw * 0.02f)
    val dr = tw * (0.21f + 0.015f * level)
    // dome shaded: base ring, body, highlight
    drawOval(Color(0xFFD6A43C), topLeft = Offset(domeC.x - dr, domeC.y - dr * 0.35f), size = Size(dr * 2f, dr * 0.95f))
    drawCircle(Color(0xFFDBA83F), radius = dr, center = Offset(domeC.x, domeC.y - dr * 0.10f))
    drawCircle(Color(0xFFF2C75C), radius = dr * 0.82f, center = Offset(domeC.x - dr * 0.22f, domeC.y - dr * 0.36f))
    drawArc(Color(0xFFFFE7A0), startAngle = 200f, sweepAngle = 70f, useCenter = false, topLeft = Offset(domeC.x - dr * 0.72f, domeC.y - dr * 0.86f), size = Size(dr * 1.1f, dr * 1.0f), style = Stroke(width = tw * 0.022f, cap = StrokeCap.Round))
    // ribs
    for (i in 0 until 3) {
        val f = (i - 1) * 0.36f
        val path = Path().apply {
            moveTo(domeC.x + f * dr, domeC.y - dr * 0.10f)
            quadraticBezierTo(domeC.x + f * dr * 0.45f, domeC.y - dr * 1.15f, domeC.x, domeC.y - dr * 1.06f)
        }
        drawPath(path, Color(0xFFB8862A).copy(alpha = 0.55f), style = Stroke(width = tw * 0.018f))
    }
    // finial
    polyStroke(Offset(domeC.x, domeC.y - dr * 1.06f), Offset(domeC.x, domeC.y - dr * 1.42f), color = gold, width = tw * 0.028f, cap = StrokeCap.Round)
    drawCircle(gold.lighten(0.2f), radius = tw * 0.04f, center = Offset(domeC.x, domeC.y - dr * 1.44f))
    // wings / book symbol on the left wall
    wallPanel(cx, baseY - tw * 0.02f, w, h, wallH, true, 0.70f, 0.92f, 0.44f, 0.66f, Color(0xFF3F5C8C))
    val bookP = wallQuad(cx, baseY - tw * 0.02f, w, h, 0f, wallH, true, 0.81f, 0.81f, 0.55f, 0.55f)[0]
    drawOval(Color(0xFFF3E7CF), topLeft = Offset(bookP.x - tw * 0.055f, bookP.y - tw * 0.04f), size = Size(tw * 0.11f, tw * 0.08f))
    polyStroke(Offset(bookP.x, bookP.y - tw * 0.04f), Offset(bookP.x, bookP.y + tw * 0.04f), color = Color(0xFF8A6A4A), width = tw * 0.014f)
    // soft warm glow from the door + connected shimmer
    softGlow(Offset(cx + w * (if (doorLeft) -0.28f else 0.28f), baseY - wallH * 0.25f), tw * 0.34f, WARM_WINDOW, 0.22f)
    if (connected) softGlow(domeC, tw * 0.30f, gold, 0.10f)
}

internal fun DrawScope.drawSportsCourtArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean) {
    groundShadow(cx, cy + tw * 0.10f, tw * 0.94f, 0.20f)
    val c = Offset(cx, cy + tw * 0.04f)
    val rw = tw * 0.86f
    val rh = th * 0.86f
    // green court slab
    isoBox(c.x, c.y, rw, rh, tw * 0.05f, Color(0xFF3E9E62), Color(0xFF2F7E4E), Color(0xFF256840), outlineWidth = 0.9f)
    val topY = c.y - tw * 0.05f
    val cc = Offset(c.x, topY)
    // map (u along +x-ish edge, v along +y-ish edge) to the court top diamond
    val hw = rw / 2f * 0.96f
    val hh = rh / 2f * 0.96f
    val a = Offset(cc.x, cc.y - hh)
    val b = Offset(cc.x + hw, cc.y)
    val d = Offset(cc.x, cc.y + hh)
    fun pt(u: Float, v: Float): Offset = Offset(
        a.x + (b.x - a.x) * u + (d.x - a.x) * v,
        a.y + (b.y - a.y) * u + (d.y - a.y) * v
    )
    // alternating mowing stripes
    for (i in 0 until 4) {
        val u0 = i / 4f
        val u1 = (i + 0.5f) / 4f
        poly(pt(u0, 0f), pt(u1, 0f), pt(u1, 1f), pt(u0, 1f), color = Color(0xFF52B678).copy(alpha = 0.35f))
    }
    val white = Color.White.copy(alpha = 0.9f)
    // boundary
    polyStroke(pt(0.04f, 0.06f), pt(0.96f, 0.06f), pt(0.96f, 0.94f), pt(0.04f, 0.94f), pt(0.04f, 0.06f), color = white, width = tw * 0.022f)
    // halfway line
    polyStroke(pt(0.5f, 0.06f), pt(0.5f, 0.94f), color = white, width = tw * 0.022f)
    // centre circle
    val centerP = pt(0.5f, 0.5f)
    drawOval(white, topLeft = Offset(centerP.x - tw * 0.11f, centerP.y - tw * 0.11f * (th / tw) * 1.1f), size = Size(tw * 0.22f, tw * 0.22f * (th / tw) * 1.1f), style = Stroke(width = tw * 0.02f))
    // key areas (near u=0 and u=1 ends)
    polyStroke(pt(0.04f, 0.30f), pt(0.22f, 0.30f), pt(0.22f, 0.70f), pt(0.04f, 0.70f), color = white, width = tw * 0.018f)
    polyStroke(pt(0.96f, 0.30f), pt(0.78f, 0.30f), pt(0.78f, 0.70f), pt(0.96f, 0.70f), color = white, width = tw * 0.018f)
    drawOval(white, topLeft = Offset(pt(0.22f, 0.5f).x - tw * 0.05f, pt(0.22f, 0.5f).y - tw * 0.035f), size = Size(tw * 0.10f, tw * 0.07f), style = Stroke(width = tw * 0.018f))
    drawOval(white, topLeft = Offset(pt(0.78f, 0.5f).x - tw * 0.05f, pt(0.78f, 0.5f).y - tw * 0.035f), size = Size(tw * 0.10f, tw * 0.07f), style = Stroke(width = tw * 0.018f))
    // hoops at both ends: pole, backboard, orange rim
    for ((end, u) in listOf(0 to 0.04f, 1 to 0.96f)) {
        val base = pt(u, 0.5f)
        val poleTop = Offset(base.x + (if (end == 0) -tw * 0.05f else tw * 0.05f), base.y - tw * 0.34f - level * tw * 0.015f)
        polyStroke(base, poleTop, color = Color(0xFF44506A), width = tw * 0.035f, cap = StrokeCap.Round)
        val dir = if (end == 0) 1f else -1f
        val boardC = Offset(poleTop.x + dir * tw * 0.05f, poleTop.y - tw * 0.02f)
        poly(Offset(boardC.x - tw * 0.02f, boardC.y - tw * 0.11f), Offset(boardC.x + tw * 0.02f, boardC.y - tw * 0.09f), Offset(boardC.x + tw * 0.02f, boardC.y + tw * 0.05f), Offset(boardC.x - tw * 0.02f, boardC.y + tw * 0.03f), color = Color(0xFFF3F5F8))
        polyStroke(Offset(boardC.x - tw * 0.02f, boardC.y - tw * 0.11f), Offset(boardC.x + tw * 0.02f, boardC.y - tw * 0.09f), Offset(boardC.x + tw * 0.02f, boardC.y + tw * 0.05f), Offset(boardC.x - tw * 0.02f, boardC.y + tw * 0.03f), color = Color(0xFFB8C0CE), width = 1.2f)
        val rimC = Offset(boardC.x + dir * tw * 0.07f, boardC.y + tw * 0.02f)
        polyStroke(Offset(boardC.x, boardC.y + tw * 0.0f), rimC, color = Color(0xFFE8622C), width = tw * 0.025f)
        drawOval(Color(0xFFE8622C), topLeft = Offset(rimC.x - tw * 0.055f, rimC.y - tw * 0.03f), size = Size(tw * 0.11f, tw * 0.06f), style = Stroke(width = tw * 0.024f))
        drawOval(Color.White.copy(alpha = 0.7f), topLeft = Offset(rimC.x - tw * 0.05f, rimC.y), size = Size(tw * 0.10f, tw * 0.05f), style = Stroke(width = tw * 0.012f))
    }
    // team benches on the back edge + tiny ball
    isoBox(cx - tw * 0.18f, topY - th * 0.32f, tw * 0.16f, tw * 0.05f, tw * 0.06f, Color(0xFFE8B26A), Color(0xFFC98F48), Color(0xFFAD7636), outlineWidth = 0.5f)
    drawCircle(Color(0xFFF08A3C), radius = tw * 0.045f, center = Offset(cc.x + tw * 0.02f, cc.y + tw * 0.06f - kotlin.math.abs(sin(t * 2.4f)) * tw * 0.06f))
    polyStroke(Offset(cc.x - tw * 0.04f, cc.y + tw * 0.06f), Offset(cc.x + tw * 0.04f, cc.y + tw * 0.06f), color = Color(0x33000000), width = tw * 0.016f)
    // level 2+: two floodlights on the corners
    if (level >= 2) {
        for (i in 0 until 2) {
            val px = cx + (if (i == 0) -1 else 1) * tw * 0.42f
            val py = cy - tw * 0.06f
            polyStroke(Offset(px, py + tw * 0.06f), Offset(px, py - tw * 0.48f), color = Color(0xFF44506A), width = tw * 0.03f, cap = StrokeCap.Round)
            floodlight(px, py - tw * 0.50f, tw, t, i * 1.4f, 0.9f)
        }
    }
}

internal fun DrawScope.drawCinemaArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.90f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.64f
    val h = th * 0.64f
    val wallH = tw * (0.52f + 0.025f * level)
    val dark = Color(0xFF3B3158)
    val darkL = Color(0xFF322949)
    val darkR = Color(0xFF231C36)
    val gold = CityPalette.gold
    val red = Color(0xFFD94F5C)

    isoBox(cx, baseY, w, h, wallH, Color(0xFF4A3F6B), darkL, darkR, outlineWidth = 1.0f)

    // left wall: marquee + entrance
    wallPanel(cx, baseY, w, h, wallH, true, 0.10f, 0.86f, 0.56f, 0.86f, gold.copy(alpha = 0.9f))
    wallPanel(cx, baseY, w, h, wallH, true, 0.13f, 0.83f, 0.59f, 0.83f, Color(0xFF2A2138))
    // marquee text bars (stylised)
    for (i in 0 until 3) {
        val a = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.20f + i * 0.19f, 0.20f + i * 0.19f, 0.66f, 0.66f)[0]
        val b = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.32f + i * 0.19f, 0.32f + i * 0.19f, 0.66f, 0.66f)[0]
        polyStroke(a, b, color = Color(0xFFFFE08A), width = tw * 0.035f, cap = StrokeCap.Round)
    }
    // marquee bulbs around the frame
    for (i in 0 until 14) {
        val f = i / 13f
        val top = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.11f + 0.74f * f, 0.11f + 0.74f * f, 0.865f, 0.865f)[0]
        val bottomP = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.11f + 0.74f * f, 0.11f + 0.74f * f, 0.555f, 0.555f)[0]
        val on = ((i + (t * 5f).toInt()) % 3) != 0
        val col = if (on) Color(0xFFFFF2B0) else Color(0xFF8A7A4A)
        drawCircle(col, radius = tw * 0.024f, center = top)
        drawCircle(col, radius = tw * 0.024f, center = bottomP)
        if (on && i % 2 == 0) softGlow(top, tw * 0.09f, col, 0.5f)
    }
    // entrance: dark arch + warm glow
    wallPanel(cx, baseY, w, h, wallH, true, 0.24f, 0.70f, 0.0f, 0.40f, Color(0xFF141024))
    wallPanel(cx, baseY, w, h, wallH, true, 0.27f, 0.67f, 0.0f, 0.36f, Color(0xFF4A2E3E))
    wallPanel(cx, baseY, w, h, wallH, true, 0.31f, 0.63f, 0.0f, 0.30f, Color(0xFF7A3C46))
    // glowing doorway spill
    softGlow(Offset(cx - w * 0.13f, baseY - wallH * 0.18f), tw * 0.34f, Color(0xFFFFB870), 0.26f)
    // red carpet
    groundStrip(Offset(cx - w * 0.20f, baseY + tw * 0.08f), Offset(cx - w * 0.46f, baseY + tw * 0.26f), tw * 0.13f, red)
    groundStrip(Offset(cx - w * 0.20f, baseY + tw * 0.08f), Offset(cx - w * 0.46f, baseY + tw * 0.26f), tw * 0.03f, gold.copy(alpha = 0.75f))

    // right wall: colourful posters
    val posters = listOf(
        Triple(Color(0xFFD94F5C), Color(0xFFFFD166), Color(0xFF2A2138)),
        Triple(Color(0xFF3D8BD9), Color(0xFF8FE3FF), Color(0xFFFFD166)),
        Triple(Color(0xFF7A4FC9), Color(0xFFF49BB9), Color(0xFF8FE3FF))
    )
    for (i in 0 until 3) {
        val u0 = 0.10f + i * 0.28f
        wallPanel(cx, baseY, w, h, wallH, false, u0, u0 + 0.22f, 0.22f, 0.62f, posters[i].third)
        wallPanel(cx, baseY, w, h, wallH, false, u0 + 0.025f, u0 + 0.195f, 0.25f, 0.59f, posters[i].first)
        // simple poster art
        val p = wallQuad(cx, baseY, w, h, 0f, wallH, false, u0 + 0.11f, u0 + 0.11f, 0.46f, 0.46f)[0]
        drawCircle(posters[i].second, radius = tw * 0.055f, center = Offset(p.x, p.y))
        wallPanel(cx, baseY, w, h, wallH, false, u0 + 0.05f, u0 + 0.17f, 0.28f, 0.33f, posters[i].second.copy(alpha = 0.85f))
    }
    // a spotlight beam sweeping across the sky
    val sweep = sin(t * 0.6f + 0.5f) * 0.35f
    val beamTop = Offset(cx + w * 0.10f, baseY - wallH - tw * 0.9f)
    poly(
        Offset(cx - w * 0.22f, baseY - wallH - tw * 0.06f), Offset(cx + w * 0.05f, baseY - wallH - tw * 0.06f),
        Offset(beamTop.x + sweep * tw + tw * 0.16f, beamTop.y), Offset(beamTop.x + sweep * tw - tw * 0.10f, beamTop.y),
        color = Color(0xFFFFE9A8).copy(alpha = 0.13f)
    )

    // roof: film reel + stars sign
    isoBox(cx, baseY - wallH, w * 1.06f, h * 1.06f, tw * 0.06f, Color(0xFF4A3F6B), Color(0xFF352B4F), Color(0xFF231C36), outlineWidth = 0.9f)
    val roofTop = baseY - wallH - tw * 0.06f
    val reel = Offset(cx + w * 0.14f, roofTop - tw * 0.17f)
    drawCircle(Color(0xFFC9C4D8), radius = tw * 0.17f, center = reel)
    drawCircle(Color(0xFF2A2138), radius = tw * 0.04f, center = reel)
    for (i in 0 until 5) {
        val ang = t * 0.8f + i * 2f * PI.toFloat() / 5f
        drawCircle(Color(0xFF2A2138), radius = tw * 0.05f, center = Offset(reel.x + cos(ang) * tw * 0.095f, reel.y + sin(ang) * tw * 0.095f))
    }
    drawStar(Offset(cx - w * 0.16f, roofTop - tw * 0.16f), tw * 0.11f, gold, 5)
    softGlow(Offset(cx - w * 0.16f, roofTop - tw * 0.16f), tw * 0.24f, gold, 0.32f)
    // vertical neon blade sign on the corner
    polyStroke(Offset(cx + w * 0.50f, baseY + tw * 0.02f), Offset(cx + w * 0.50f, baseY + tw * 0.02f - tw * 0.02f), color = darkR, width = tw * 0.02f)

    // stanchions + velvet rope near the carpet
    val px = cx - w * 0.50f
    for (i in 0 until 2) {
        val x = px - i * tw * 0.19f
        val y = baseY + tw * (0.13f + i * 0.09f)
        polyStroke(Offset(x, y), Offset(x, y - tw * 0.16f), color = gold, width = tw * 0.025f, cap = StrokeCap.Round)
        drawCircle(gold.lighten(0.2f), radius = tw * 0.03f, center = Offset(x, y - tw * 0.17f))
    }
    // popcorn stand tiny detail
    isoBox(cx + w * 0.36f, baseY + tw * 0.13f, tw * 0.12f, tw * 0.06f, tw * 0.12f, Color(0xFFF6EFE2), red, red.darken(0.2f), outlineWidth = 0.5f)
    if (connected) softGlow(Offset(cx, roofTop - tw * 0.1f), tw * 0.2f, gold, 0.10f)
}

internal fun DrawScope.drawFerrisWheelArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int) {
    groundShadow(cx, cy + tw * 0.10f, tw * 0.84f, 0.24f)
    // platform
    val baseY = cy + tw * 0.06f
    isoBox(cx, baseY, tw * 0.66f, th * 0.66f, tw * 0.08f, Color(0xFFD9D2C4), Color(0xFFBDB4A3), Color(0xFF9E9685), outlineWidth = 0.9f)
    val hub = Offset(cx, cy - tw * (0.78f + 0.03f * level))
    val r = tw * (0.56f + 0.02f * level)
    // support legs (A-frame)
    val legColor = Color(0xFF4E5D7A)
    polyStroke(Offset(cx - tw * 0.26f, cy + tw * 0.04f), hub, color = legColor, width = tw * 0.055f, cap = StrokeCap.Round)
    polyStroke(Offset(cx + tw * 0.26f, cy + tw * 0.04f), hub, color = legColor.darken(0.12f), width = tw * 0.055f, cap = StrokeCap.Round)
    polyStroke(Offset(cx - tw * 0.12f, cy + tw * 0.04f), hub, color = legColor.lighten(0.12f), width = tw * 0.035f, cap = StrokeCap.Round)
    polyStroke(Offset(cx + tw * 0.12f, cy + tw * 0.04f), hub, color = legColor, width = tw * 0.035f, cap = StrokeCap.Round)
    polyStroke(Offset(cx - tw * 0.15f, cy - tw * 0.26f), Offset(cx + tw * 0.15f, cy - tw * 0.26f), color = legColor.darken(0.2f), width = tw * 0.035f, cap = StrokeCap.Round)

    // rotating spokes
    val angle = t * 0.42f
    val cols = listOf(Color(0xFFE85D5D), Color(0xFFF2B33D), Color(0xFF4FA9E8), Color(0xFF52C47A), Color(0xFFB57BFF), Color(0xFFFF8FA3))
    val spokeCount = 12
    for (i in 0 until spokeCount) {
        val a = angle + i * 2f * PI.toFloat() / spokeCount
        val end = Offset(hub.x + cos(a) * r, hub.y + sin(a) * r)
        polyStroke(hub, end, color = Color(0xFFBFD0E8).copy(alpha = 0.75f), width = tw * 0.018f)
    }
    // rim: outer + inner ring
    drawCircle(Color(0xFFF3F6FB), radius = r, center = hub, style = Stroke(width = tw * 0.055f))
    drawCircle(Color(0xFFCFE0F5), radius = r, center = hub, style = Stroke(width = tw * 0.022f))
    drawCircle(Color(0xFF7F9BC9), radius = r * 0.86f, center = hub, style = Stroke(width = tw * 0.018f))
    // rim bulbs
    for (i in 0 until 18) {
        val a = angle * 0.6f + i * 2f * PI.toFloat() / 18f
        val p = Offset(hub.x + cos(a) * r, hub.y + sin(a) * r)
        val on = ((i + (t * 4f).toInt()) % 2) == 0
        val col = if (on) Color(0xFFFFF2B0) else Color(0xFF9FB4D4)
        drawCircle(col, radius = tw * 0.032f, center = p)
        if (on) softGlow(p, tw * 0.11f, col, 0.45f)
    }
    // gondolas
    for (i in 0 until 10) {
        val a = angle + i * 2f * PI.toFloat() / 10f
        val px = hub.x + cos(a) * r
        val py = hub.y + sin(a) * r
        val col = cols[i % cols.size]
        // hanger
        polyStroke(Offset(px, py), Offset(px, py + tw * 0.075f), color = Color(0xFF6B7A96), width = tw * 0.022f)
        // cabin
        val cW = tw * 0.165f
        val cH = tw * 0.135f
        val topY = py + tw * 0.065f
        // roof
        poly(Offset(px - cW * 0.58f, topY + cH * 0.12f), Offset(px, topY - cH * 0.18f), Offset(px + cW * 0.58f, topY + cH * 0.12f), Offset(px, topY + cH * 0.40f), color = col.darken(0.25f))
        // body
        poly(Offset(px - cW * 0.5f, topY + cH * 0.28f), Offset(px, topY + cH * 0.55f), Offset(px, topY + cH), Offset(px - cW * 0.42f, topY + cH * 0.78f), color = col)
        poly(Offset(px, topY + cH * 0.55f), Offset(px + cW * 0.5f, topY + cH * 0.28f), Offset(px + cW * 0.42f, topY + cH * 0.78f), Offset(px, topY + cH), color = col.darken(0.18f))
        // window
        poly(Offset(px - cW * 0.30f, topY + cH * 0.42f), Offset(px, topY + cH * 0.60f), Offset(px + cW * 0.30f, topY + cH * 0.42f), Offset(px + cW * 0.24f, topY + cH * 0.68f), Offset(px, topY + cH * 0.82f), Offset(px - cW * 0.24f, topY + cH * 0.68f), color = Color(0xFFFFF3C4))
        // light
        softGlow(Offset(px, topY + cH * 0.6f), tw * 0.12f, Color(0xFFFFF0B0), 0.22f)
    }
    // hub cap
    drawCircle(CityPalette.gold, radius = tw * 0.10f, center = hub)
    drawCircle(CityPalette.gold.lighten(0.25f), radius = tw * 0.055f, center = Offset(hub.x - tw * 0.02f, hub.y - tw * 0.02f))
    drawStar(hub, tw * 0.065f, Color(0xFF7A4B12), 5)
    // ticket booth & fence in front
    isoBox(cx + tw * 0.34f, cy + tw * 0.10f, tw * 0.14f, tw * 0.07f, tw * 0.18f, Color(0xFFF6EFE2), Color(0xFFE85D5D), Color(0xFFC4454F), outlineWidth = 0.6f)
    poly(Offset(cx + tw * 0.27f, cy + tw * 0.09f - tw * 0.19f), Offset(cx + tw * 0.41f, cy + tw * 0.10f - tw * 0.22f), Offset(cx + tw * 0.34f, cy + tw * 0.10f - tw * 0.34f), color = Color(0xFFE85D5D))
    for (i in 0 until 5) {
        val fx = cx - tw * 0.40f + i * tw * 0.075f
        polyStroke(Offset(fx, cy + tw * 0.18f - i * tw * 0.032f), Offset(fx, cy + tw * 0.27f - i * tw * 0.032f), color = Color(0xFFE9DFCB), width = tw * 0.022f, cap = StrokeCap.Round)
    }
    // level 3: little flags on top gondolas
    if (level >= 3) {
        val top = Offset(hub.x, hub.y - r - tw * 0.22f)
        drawStar(top, tw * 0.08f, CityPalette.gold, 5)
    }
}

internal fun DrawScope.drawStadiumArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean
) {
    groundShadow(cx, cy + tw * 0.12f, tw * 0.98f, 0.22f)
    val c = Offset(cx, cy + tw * 0.06f)
    val ow = tw * 0.90f
    val oh = th * 0.86f
    // outer bowl (extruded oval)
    val wall = tw * (0.16f + 0.025f * level)
    drawOval(Color(0xFF6E7A92), topLeft = Offset(c.x - ow / 2f, c.y - oh / 2f + wall), size = Size(ow, oh))
    drawOval(Color(0xFF4E5970), topLeft = Offset(c.x - ow / 2f + 2f, c.y - oh / 2f + wall * 0.45f), size = Size(ow, oh))
    drawOval(Color(0xFF9AA7BF), topLeft = Offset(c.x - ow / 2f, c.y - oh / 2f), size = Size(ow, oh))
    // stands tiers
    drawOval(Color(0xFF7E8AA2), topLeft = Offset(c.x - ow * 0.44f, c.y - oh * 0.42f), size = Size(ow * 0.88f, oh * 0.84f))
    drawOval(Color(0xFF64708A), topLeft = Offset(c.x - ow * 0.38f, c.y - oh * 0.36f), size = Size(ow * 0.76f, oh * 0.72f))
    // crowd speckles
    for (i in 0 until 26) {
        val a = (i / 26f) * 2f * PI.toFloat()
        val rr = 0.82f + 0.10f * seeded(i * 7 + 3)
        val px = c.x + cos(a) * ow * 0.44f * rr
        val py = c.y + sin(a) * oh * 0.42f * rr
        val col = listOf(Color(0xFFE85D5D), Color(0xFFF2B33D), Color(0xFF4FA9E8), Color(0xFFF6EFE2), Color(0xFF52C47A))[i % 5]
        drawCircle(col.copy(alpha = 0.85f), radius = tw * 0.022f, center = Offset(px, py))
    }
    // pitch
    val pw = ow * 0.60f
    val ph = oh * 0.54f
    drawOval(Color(0xFF3E9E5C), topLeft = Offset(c.x - pw / 2f, c.y - ph / 2f), size = Size(pw, ph))
    // mowing stripes
    for (i in 0 until 4) {
        val x0 = c.x - pw / 2f + pw * i / 4f
        drawOval(Color(0xFF57B978).copy(alpha = 0.45f), topLeft = Offset(x0, c.y - ph / 2f), size = Size(pw / 8f, ph))
    }
    // pitch markings
    val white = Color.White.copy(alpha = 0.85f)
    drawOval(white, topLeft = Offset(c.x - pw * 0.44f, c.y - ph * 0.40f), size = Size(pw * 0.88f, ph * 0.80f), style = Stroke(width = tw * 0.018f))
    polyStroke(Offset(c.x, c.y - ph * 0.40f), Offset(c.x, c.y + ph * 0.40f), color = white, width = tw * 0.018f)
    drawOval(white, topLeft = Offset(c.x - pw * 0.11f, c.y - ph * 0.13f), size = Size(pw * 0.22f, ph * 0.26f), style = Stroke(width = tw * 0.018f))
    drawOval(white, topLeft = Offset(c.x - pw * 0.40f, c.y - ph * 0.20f), size = Size(pw * 0.10f, ph * 0.40f), style = Stroke(width = tw * 0.016f))
    drawOval(white, topLeft = Offset(c.x + pw * 0.30f, c.y - ph * 0.20f), size = Size(pw * 0.10f, ph * 0.40f), style = Stroke(width = tw * 0.016f))
    // floodlight towers at 4 points
    val poleH = tw * (0.62f + 0.04f * level)
    val corners = listOf(
        Offset(c.x - ow * 0.38f, c.y - oh * 0.34f),
        Offset(c.x + ow * 0.38f, c.y - oh * 0.34f),
        Offset(c.x - ow * 0.44f, c.y + oh * 0.18f),
        Offset(c.x + ow * 0.44f, c.y + oh * 0.18f)
    )
    corners.forEachIndexed { i, base ->
        val topY = c.y - oh * 0.5f - poleH + i * tw * 0.02f
        val top = Offset(base.x, topY)
        polyStroke(base, top, color = Color(0xFF44506A), width = tw * 0.04f, cap = StrokeCap.Round)
        // lamp head
        poly(Offset(top.x - tw * 0.10f, top.y - tw * 0.03f), Offset(top.x + tw * 0.10f, top.y - tw * 0.05f), Offset(top.x + tw * 0.09f, top.y + tw * 0.04f), Offset(top.x - tw * 0.09f, top.y + tw * 0.05f), color = Color(0xFF44506A))
        floodlight(top.x, top.y - tw * 0.01f, tw, t, i * 1.3f, 1f)
    }
    // little flags on the rim
    smallFlag(c.x - ow * 0.28f, c.y - oh * 0.5f + tw * 0.02f, tw * 0.8f, tw * 0.3f, t, Color(0xFFE85D5D), Color.White, 0.5f)
    smallFlag(c.x + ow * 0.28f, c.y - oh * 0.5f + tw * 0.02f, tw * 0.8f, tw * 0.3f, t, Color(0xFF4FA9E8), Color.White, 1.5f)
    if (level >= 3) {
        val glow = 0.35f + 0.2f * sin(t * 2f)
        drawOval(Color(0xFFFFF2C4).copy(alpha = glow * 0.35f), topLeft = Offset(c.x - ow * 0.5f, c.y - oh * 0.52f), size = Size(ow, oh), style = Stroke(width = tw * 0.06f))
    }
}

// ----------------------------------------------------------------------------
// Landmarks
// ----------------------------------------------------------------------------

internal fun DrawScope.drawCityGateArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean
) {
    buildingShadow(cx, cy, tw, 0.92f)
    val baseY = cy + tw * 0.06f
    val stone = Color(0xFFE9DCC4)
    val stoneL = Color(0xFFD9CAB0)
    val stoneR = Color(0xFFBCAB8E)
    val gold = CityPalette.gold
    val towerH = tw * (0.64f + 0.06f * level)
    val bridgeH = tw * (0.44f + 0.03f * level)
    val towerW = tw * 0.24f
    val towerHdim = th * 0.24f
    val leftX = cx - tw * 0.27f
    val rightX = cx + tw * 0.27f

    // back connecting wall (bridge)
    isoBox(cx, baseY - tw * 0.02f, tw * 0.34f, th * 0.34f, bridgeH, Color(0xFFE2D4BA), stoneL, stoneR, outlineWidth = 0.9f)
    // main arch opening in the bridge face (drawn toward the viewer)
    val archW = tw * 0.16f
    val archBaseY = baseY + tw * 0.03f
    val archTopY = archBaseY - bridgeH + tw * 0.08f
    val arch = Path().apply {
        moveTo(cx - archW / 2f, archBaseY)
        lineTo(cx - archW / 2f, archTopY + archW * 0.42f)
        quadraticBezierTo(cx - archW / 2f, archTopY, cx, archTopY - tw * 0.012f)
        quadraticBezierTo(cx + archW / 2f, archTopY, cx + archW / 2f, archTopY + archW * 0.42f)
        lineTo(cx + archW / 2f, archBaseY)
        close()
    }
    drawPath(arch, Color(0xFF1B2238))
    // golden gate bars inside the arch
    for (i in 0 until 3) {
        val x = cx - archW * 0.28f + i * archW * 0.28f
        polyStroke(Offset(x, archBaseY), Offset(x, archTopY + tw * 0.05f), color = gold.copy(alpha = 0.55f), width = tw * 0.018f)
    }
    // stone arch border
    drawPath(arch, Color(0xFF8C7B62), style = Stroke(width = tw * 0.03f))

    // crenellations along the top of the bridge
    for (i in 0 until 4) {
        val f = (i - 1.5f) * 0.085f
        val bx = cx + f * tw * 1.0f
        val by = baseY - tw * 0.02f - bridgeH - tw * 0.045f + kotlin.math.abs(i - 1.5f) * tw * 0.042f
        isoBox(bx, by, tw * 0.10f, tw * 0.05f, tw * 0.075f, Color(0xFFE9DCC4), stoneL, stoneR, outlineWidth = 0.6f)
    }

    fun tower(x: Float, mirror: Boolean) {
        isoBox(x, baseY, towerW, towerHdim, towerH, Color(0xFFEFE3CD), stoneL, stoneR, outlineWidth = 1.0f)
        // stone block lines
        for (f in 1..3) {
            val v = f / 4f
            wallPanel(x, baseY, towerW, towerHdim, towerH, true, 0f, 1f, v - 0.014f, v + 0.008f, Color(0xFFB8A585).copy(alpha = 0.55f))
            wallPanel(x, baseY, towerW, towerHdim, towerH, false, 0f, 1f, v - 0.014f, v + 0.008f, Color(0xFF9E8C6E).copy(alpha = 0.55f))
        }
        // gold trim band
        wallPanel(x, baseY, towerW, towerHdim, towerH, true, 0f, 1f, 0.80f, 0.845f, gold.copy(alpha = 0.9f))
        wallPanel(x, baseY, towerW, towerHdim, towerH, false, 0f, 1f, 0.80f, 0.845f, CityPalette.goldDeep.copy(alpha = 0.9f))
        // arrow slit window (lit) + banner
        val u0 = 0.40f; val u1 = 0.60f
        wallPanel(x, baseY, towerW, towerHdim, towerH, true, u0, u1, 0.50f, 0.70f, WARM_WINDOW.copy(alpha = 0.95f))
        polyStroke(wallQuad(x, baseY, towerW, towerHdim, 0f, towerH, true, 0.50f, 0.50f, 0.50f, 0.70f)[0], wallQuad(x, baseY, towerW, towerHdim, 0f, towerH, true, 0.50f, 0.50f, 0.50f, 0.70f)[1], color = Color(0xFF3A3142).copy(alpha = 0.6f), width = tw * 0.014f)
        // vertical banner on the other wall
        val bannerCol = if (mirror) Color(0xFF2F8F86) else Color(0xFFB33F4A)
        wallPanel(x, baseY, towerW, towerHdim, towerH, false, 0.34f, 0.66f, 0.44f, 0.78f, bannerCol)
        val bp = wallQuad(x, baseY, towerW, towerHdim, 0f, towerH, false, 0.50f, 0.50f, 0.58f, 0.58f)[0]
        drawStar(Offset(bp.x, bp.y), tw * 0.035f, gold, 4)
        // base plinth
        isoBox(x, baseY + tw * 0.015f, towerW * 1.2f, towerHdim * 1.2f, tw * 0.075f, Color(0xFFE2D4BA), stoneL.darken(0.05f), stoneR.darken(0.05f), outlineWidth = 0.8f)
        // top cornice + crenellations
        isoBox(x, baseY - towerH, towerW * 1.12f, towerHdim * 1.12f, tw * 0.055f, Color(0xFFF5EAD6), stoneL, stoneR, outlineWidth = 0.8f)
        val topY = baseY - towerH - tw * 0.055f
        for (i in 0 until 2) {
            for (j in 0 until 2) {
                val bx = x + (i - j) * towerW * 0.36f
                val by = topY + (i + j - 1f) * towerHdim * 0.34f
                isoBox(bx, by, tw * 0.10f, tw * 0.05f, tw * 0.075f, Color(0xFFF5EAD6), stoneL, stoneR, outlineWidth = 0.6f)
            }
        }
        // flag
        smallFlag(x, topY - tw * 0.05f, tw, tw * (0.22f + 0.02f * level), t, if (mirror) Color(0xFF2F8F86) else Color(0xFFB33F4A), gold, if (mirror) 0.8f else 0.1f)
        // warm glow from the arrow slit
        softGlow(wallQuad(x, baseY, towerW, towerHdim, 0f, towerH, true, 0.5f, 0.5f, 0.6f, 0.6f)[0], tw * 0.12f, WARM_WINDOW, 0.3f)
    }
    tower(leftX, false)
    tower(rightX, true)

    // lanterns hanging by the gate
    for (i in 0 until 2) {
        val lx = cx + (if (i == 0) -1 else 1) * archW * 0.95f
        val ly = archTopY + tw * 0.02f
        polyStroke(Offset(lx, baseY - bridgeH * 0.72f), Offset(lx, ly), color = Color(0xFF5A4632), width = tw * 0.016f)
        val pulse = 0.7f + 0.3f * sin(t * 2.2f + i * 1.8f)
        softGlow(Offset(lx, ly + tw * 0.035f), tw * 0.2f, Color(0xFFFFD98A), 0.45f * pulse)
        drawRect(Color(0xFFFFE9A8), topLeft = Offset(lx - tw * 0.028f, ly + tw * 0.01f), size = Size(tw * 0.056f, tw * 0.065f))
        drawRect(gold, topLeft = Offset(lx - tw * 0.034f, ly), size = Size(tw * 0.068f, tw * 0.016f))
    }
    // paved road leading through the gate
    groundStrip(Offset(cx - tw * 0.10f, archBaseY + tw * 0.02f), Offset(cx - tw * 0.34f, archBaseY + tw * 0.22f), tw * 0.20f, Color(0xFFC9BFA9))
    groundStrip(Offset(cx - tw * 0.10f, archBaseY + tw * 0.02f), Offset(cx - tw * 0.34f, archBaseY + tw * 0.22f), tw * 0.035f, gold.copy(alpha = 0.55f))
}

internal fun DrawScope.drawClockTowerArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean
) {
    buildingShadow(cx, cy, tw, 0.72f)
    val baseY = cy + tw * 0.06f
    val w = tw * 0.38f
    val h = th * 0.38f
    val bodyH = tw * (0.76f + 0.08f * level)
    val stone = Color(0xFFEADFC8)
    val stoneL = Color(0xFFDACDB4)
    val stoneR = Color(0xFFBFB093)
    val gold = CityPalette.gold
    val goldDeep = CityPalette.goldDeep

    // base plinth
    isoBox(cx, baseY + tw * 0.02f, w * 1.34f, h * 1.34f, tw * 0.10f, Color(0xFFF1E7D4), stoneL, stoneR, outlineWidth = 0.9f)
    val bodyBase = baseY - tw * 0.07f
    isoBox(cx, bodyBase, w, h, bodyH, Color(0xFFF4EAD6), stoneL, stoneR, outlineWidth = 1.0f)
    // stone bands
    for (f in 1..4) {
        val v = f / 5f
        wallPanel(cx, bodyBase, w, h, bodyH, true, 0f, 1f, v - 0.008f, v + 0.006f, Color(0xFFB5A383).copy(alpha = 0.6f))
        wallPanel(cx, bodyBase, w, h, bodyH, false, 0f, 1f, v - 0.008f, v + 0.006f, Color(0xFF9C8B6D).copy(alpha = 0.6f))
    }
    // gold corner pilasters
    for (isLeft in listOf(true, false)) {
        val u0 = if (isLeft) 0.0f else 0.90f
        wallPanel(cx, bodyBase, w, h, bodyH, isLeft, u0, u0 + 0.10f, 0.02f, 0.98f, gold.copy(alpha = 0.65f))
    }
    // narrow lit windows up the tower
    for (f in 0 until 3) {
        val v0 = 0.12f + f * 0.15f
        val v1 = v0 + 0.085f
        wallPanel(cx, bodyBase, w, h, bodyH, true, 0.42f, 0.58f, v0, v1, WARM_WINDOW.copy(alpha = 0.95f))
        wallPanel(cx, bodyBase, w, h, bodyH, false, 0.42f, 0.58f, v0, v1, WARM_WINDOW.copy(alpha = 0.85f))
        val hp = wallQuad(cx, bodyBase, w, h, 0f, bodyH, true, 0.5f, 0.5f, (v0 + v1) / 2f, (v0 + v1) / 2f)[0]
        softGlow(hp, tw * 0.10f, WARM_WINDOW, 0.22f)
    }
    // clock faces on both walls near the top
    val cal = Calendar.getInstance()
    val minuteAngle = cal.get(Calendar.MINUTE) * 6f + cal.get(Calendar.SECOND) * 0.1f
    val hourAngle = (cal.get(Calendar.HOUR) * 30f + cal.get(Calendar.MINUTE) * 0.5f)
    for (isLeft in listOf(true, false)) {
        val c = wallQuad(cx, bodyBase, w, h, 0f, bodyH, isLeft, 0.5f, 0.5f, 0.82f, 0.82f)[0]
        val rx = w * 0.26f
        val ry = rx * 0.92f
        // gold rim
        drawOval(goldDeep, topLeft = Offset(c.x - rx - tw * 0.025f, c.y - ry - tw * 0.025f), size = Size((rx + tw * 0.025f) * 2f, (ry + tw * 0.025f) * 2f))
        drawOval(Color(0xFFFFF7E4), topLeft = Offset(c.x - rx, c.y - ry), size = Size(rx * 2f, ry * 2f))
        // hour ticks
        for (k in 0 until 12) {
            val a = k * 30f * PI.toFloat() / 180f
            val dx = cos(a); val dy = sin(a)
            polyStroke(Offset(c.x + dx * rx * 0.78f, c.y + dy * ry * 0.78f), Offset(c.x + dx * rx * 0.92f, c.y + dy * ry * 0.92f), color = Color(0xFF5A4632), width = tw * 0.018f)
        }
        fun hand(angleDeg: Float, length: Float, width: Float, col: Color) {
            val a = (angleDeg - 90f) * PI.toFloat() / 180f
            polyStroke(c, Offset(c.x + cos(a) * rx * length, c.y + sin(a) * ry * length), color = col, width = width, cap = StrokeCap.Round)
        }
        hand(hourAngle, 0.55f, tw * 0.03f, Color(0xFF2E2A3A))
        hand(minuteAngle + (t * 0f), 0.80f, tw * 0.02f, Color(0xFF2E2A3A))
        drawCircle(goldDeep, radius = tw * 0.026f, center = c)
        // glass shine
        polyStroke(Offset(c.x - rx * 0.55f, c.y - ry * 0.35f), Offset(c.x - rx * 0.15f, c.y - ry * 0.78f), color = Color.White.copy(alpha = 0.55f), width = tw * 0.02f, cap = StrokeCap.Round)
        softGlow(c, tw * 0.16f, gold, 0.12f)
    }
    // cornice and spire
    val topY = bodyBase - bodyH
    isoBox(cx, topY, w * 1.22f, h * 1.22f, tw * 0.075f, Color(0xFFFFF5E2), Color(0xFFE8DCC6), Color(0xFFCBBCA0), outlineWidth = 0.9f)
    val spireBase = topY - tw * 0.075f
    val spireH = tw * (0.50f + 0.04f * level)
    coneRoof(cx, spireBase, w * 1.12f, h * 1.22f, spireH, Color(0xFF4E7A8C), Color(0xFF355A6C))
    // roof tile highlights
    for (i in 0 until 3) {
        val f = 0.25f + i * 0.22f
        polyStroke(
            Offset(cx - w * 0.5f * (1f - f), spireBase - spireH * f),
            Offset(cx, spireBase + h * 0.56f * (1f - f) - spireH * f),
            Offset(cx + w * 0.5f * (1f - f), spireBase - spireH * f),
            color = Color(0xFF7FB3C4).copy(alpha = 0.45f), width = tw * 0.018f
        )
    }
    // gold finial + beacon
    val tip = Offset(cx, spireBase - spireH)
    polyStroke(tip, Offset(cx, tip.y - tw * 0.20f), color = gold, width = tw * 0.028f, cap = StrokeCap.Round)
    drawCircle(gold.lighten(0.25f), radius = tw * 0.05f, center = Offset(cx, tip.y - tw * 0.21f))
    softGlow(Offset(cx, tip.y - tw * 0.21f), tw * 0.16f, gold, 0.35f)
    // weather vane arrow
    poly(Offset(cx - tw * 0.10f, tip.y - tw * 0.10f), Offset(cx + tw * 0.08f, tip.y - tw * 0.10f), Offset(cx + tw * 0.04f, tip.y - tw * 0.135f), color = goldDeep)
    poly(Offset(cx + tw * 0.02f, tip.y - tw * 0.10f), Offset(cx + tw * 0.12f, tip.y - tw * 0.10f), Offset(cx + tw * 0.06f, tip.y - tw * 0.065f), color = gold)
    // small shrubs at the base
    foliage(cx - w * 0.78f, baseY + tw * 0.08f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + w * 0.80f, baseY + tw * 0.06f, tw * 0.07f, Color(0xFF57B45F), Color(0xFF8ADB82))
    if (flip) {
        // 180° variant: hanging flower basket accent
        drawCircle(Color(0xFFE85D7A), radius = tw * 0.035f, center = Offset(cx + w * 0.46f, baseY + tw * 0.04f))
    }
}

internal fun DrawScope.drawMonumentArt(cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int) {
    buildingShadow(cx, cy, tw, 0.8f)
    val baseY = cy + tw * 0.07f
    val stone = Color(0xFFE9E0CE)
    val stoneL = Color(0xFFD9CEB8)
    val stoneR = Color(0xFFBFB198)
    val gold = CityPalette.gold
    val goldDeep = CityPalette.goldDeep

    // stepped base
    isoBox(cx, baseY, tw * 0.66f, th * 0.66f, tw * 0.075f, Color(0xFFF2EADB), stoneL, stoneR, outlineWidth = 0.9f)
    isoBox(cx, baseY - tw * 0.075f, tw * 0.48f, th * 0.48f, tw * 0.08f, Color(0xFFF6EFE2), stone, stoneR, outlineWidth = 0.9f)
    val shaftBase = baseY - tw * 0.155f
    // gold plaque
    wallPanel(cx, baseY - tw * 0.075f, tw * 0.48f, th * 0.48f, tw * 0.08f, true, 0.26f, 0.74f, 0.22f, 0.78f, gold.copy(alpha = 0.85f))
    // tall obelisk shaft
    val shaftH = tw * (0.66f + 0.08f * level)
    val sw = tw * 0.24f
    val sh = th * 0.24f
    isoBox(cx, shaftBase, sw, sh, shaftH, Color(0xFFF4EBD9), Color(0xFFE2D6BE), Color(0xFFC4B69A), outlineWidth = 1.0f)
    // engraved gold band
    wallPanel(cx, shaftBase, sw, sh, shaftH, true, 0.06f, 0.94f, 0.52f, 0.58f, gold.copy(alpha = 0.85f))
    wallPanel(cx, shaftBase, sw, sh, shaftH, false, 0.06f, 0.94f, 0.52f, 0.58f, goldDeep.copy(alpha = 0.85f))
    // pyramid cap
    val capBase = shaftBase - shaftH
    val apex = Offset(cx, capBase - tw * (0.24f + 0.02f * level))
    val l = Offset(cx - sw / 2f, capBase)
    val b = Offset(cx, capBase + sh / 2f)
    val r = Offset(cx + sw / 2f, capBase)
    poly(l, b, apex, color = gold)
    poly(b, r, apex, color = goldDeep)
    polyStroke(l, apex, r, color = Color(0xFF8A5F14).copy(alpha = 0.6f), width = 1.2f)
    // glowing star on top + halo
    val pulse = 0.6f + 0.4f * sin(t * 2.0f + 0.4f)
    softGlow(apex, tw * 0.42f, Color(0xFFFFE08A), 0.34f + 0.18f * pulse)
    drawStar(apex, tw * 0.095f, Color(0xFFFFF1C2), 5)
    // orbiting sparkles
    for (i in 0 until 4) {
        val a = t * 0.9f + i * PI.toFloat() / 2f
        val px = apex.x + cos(a) * tw * 0.22f
        val py = apex.y + sin(a) * tw * 0.10f - tw * 0.05f
        val tw1 = 0.4f + 0.6f * kotlin.math.abs(sin(t * 2.6f + i))
        drawCircle(Color(0xFFFFF3C4).copy(alpha = tw1), radius = tw * 0.022f, center = Offset(px, py))
    }
    // small golden rays behind the apex
    for (i in 0 until 6) {
        val a = -PI.toFloat() / 2f + (i - 2.5f) * 0.34f
        polyStroke(apex, Offset(apex.x + cos(a) * tw * 0.26f, apex.y + sin(a) * tw * 0.26f), color = Color(0xFFFFE08A).copy(alpha = 0.22f + 0.12f * pulse), width = tw * 0.022f, cap = StrokeCap.Round)
    }
    // shrubs + lamp posts at the base corners
    foliage(cx - tw * 0.36f, baseY + tw * 0.08f, tw * 0.085f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + tw * 0.36f, baseY + tw * 0.07f, tw * 0.08f, Color(0xFF57B45F), Color(0xFF8ADB82))
    for (i in 0 until 2) {
        val lx = cx + (if (i == 0) -1 else 1) * tw * 0.24f
        val ly = baseY + tw * (0.14f - i * 0.02f)
        polyStroke(Offset(lx, ly), Offset(lx, ly - tw * 0.2f), color = Color(0xFF4A5265), width = tw * 0.022f, cap = StrokeCap.Round)
        val pul = 0.75f + 0.25f * sin(t * 2.4f + i * 2f)
        softGlow(Offset(lx, ly - tw * 0.22f), tw * 0.15f, Color(0xFFFFE49A), 0.42f * pul)
        drawCircle(Color(0xFFFFF3C4), radius = tw * 0.032f, center = Offset(lx, ly - tw * 0.22f))
    }
}

internal fun DrawScope.drawGrandMosqueArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.96f)
    val baseY = cy + tw * 0.07f
    val w = tw * 0.60f
    val h = th * 0.60f
    val wallH = tw * (0.40f + 0.02f * level)
    val wall = Color(0xFFF7F1E4)
    val wallL = Color(0xFFEAE1D0)
    val wallR = Color(0xFFCFC3AC)
    val gold = CityPalette.gold
    val goldLight = Color(0xFFFFE08A)
    val goldDeep = CityPalette.goldDeep
    val teal = Color(0xFF2F8F86)

    // marble courtyard platform
    isoBox(cx, baseY + tw * 0.03f, w * 1.34f, h * 1.34f, tw * 0.07f, Color(0xFFF3ECDD), Color(0xFFE0D6C2), Color(0xFFC7BAA2), outlineWidth = 0.9f)
    // courtyard water basin in front
    val poolC = Offset(cx - tw * 0.08f, baseY + tw * 0.13f)
    drawOval(Color(0xFFD9CFBB), topLeft = Offset(poolC.x - tw * 0.24f, poolC.y - tw * 0.10f), size = Size(tw * 0.48f, tw * 0.20f))
    drawOval(Color(0xFF5BB6E8), topLeft = Offset(poolC.x - tw * 0.19f, poolC.y - tw * 0.075f), size = Size(tw * 0.38f, tw * 0.15f))
    drawOval(Color(0xFFA9DCF5).copy(alpha = 0.7f), topLeft = Offset(poolC.x - tw * 0.10f, poolC.y - tw * 0.05f), size = Size(tw * 0.16f, tw * 0.06f))

    val bodyBase = baseY - tw * 0.03f
    isoBox(cx, bodyBase, w, h, wallH, Color(0xFFFBF6EC), wallL, wallR, outlineWidth = 1.0f)
    // base trim
    wallPanel(cx, bodyBase, w, h, wallH, true, 0f, 1f, 0f, 0.06f, Color(0xFFB8A88C))
    wallPanel(cx, bodyBase, w, h, wallH, false, 0f, 1f, 0f, 0.06f, Color(0xFF9E8E72))
    // calligraphy frieze band (stylised gold marks) near top
    wallPanel(cx, bodyBase, w, h, wallH, true, 0.03f, 0.97f, 0.80f, 0.88f, teal.copy(alpha = 0.85f))
    wallPanel(cx, bodyBase, w, h, wallH, false, 0.03f, 0.97f, 0.80f, 0.88f, teal.darken(0.15f).copy(alpha = 0.85f))
    for (i in 0 until 7) {
        val u = 0.09f + i * 0.128f
        val p = wallQuad(cx, bodyBase, w, h, 0f, wallH, true, u, u, 0.82f, 0.82f)[0]
        val q = wallQuad(cx, bodyBase, w, h, 0f, wallH, true, u + 0.05f, u + 0.05f, 0.86f, 0.86f)[0]
        polyStroke(p, q, color = goldLight.copy(alpha = 0.85f), width = tw * 0.02f, cap = StrokeCap.Round)
        val p2 = wallQuad(cx, bodyBase, w, h, 0f, wallH, false, u, u, 0.82f, 0.82f)[0]
        val q2 = wallQuad(cx, bodyBase, w, h, 0f, wallH, false, u + 0.05f, u + 0.05f, 0.86f, 0.86f)[0]
        polyStroke(p2, q2, color = goldLight.copy(alpha = 0.75f), width = tw * 0.02f, cap = StrokeCap.Round)
    }

    // arched windows (lit) on the left wall + arched door on the right
    val lit = { i: Int -> (i + level) % 4 != 0 }
    for (i in 0 until 4) {
        val u0 = 0.08f + i * 0.225f
        archedOpening(cx, bodyBase, w, h, wallH, true, u0, u0 + 0.13f, 0.22f, 0.58f, if (lit(i)) WARM_WINDOW else Color(0xFF5A6E8C), frame = gold.copy(alpha = 0.7f), glow = lit(i))
    }
    // door on right wall
    archedOpening(cx, bodyBase, w, h, wallH, false, 0.24f, 0.44f, 0.0f, 0.46f, Color(0xFF2F7A74), frame = gold, glow = false)
    // second pair of windows on the right wall
    archedOpening(cx, bodyBase, w, h, wallH, false, 0.54f, 0.67f, 0.22f, 0.58f, WARM_WINDOW, frame = gold.copy(alpha = 0.7f), glow = true)
    archedOpening(cx, bodyBase, w, h, wallH, false, 0.76f, 0.89f, 0.22f, 0.58f, WARM_WINDOW, frame = gold.copy(alpha = 0.7f), glow = true)
    // crystal chandelier glow seen through the door
    softGlow(Offset(cx + w * 0.16f, bodyBase - wallH * 0.24f), tw * 0.2f, goldLight, 0.35f)

    // roof parapet + small domes at corners
    isoBox(cx, bodyBase - wallH, w * 1.06f, h * 1.06f, tw * 0.055f, Color(0xFFF8F2E7), wallL, wallR, outlineWidth = 0.9f)
    val roofTop = bodyBase - wallH - tw * 0.055f
    for ((dx, dy) in listOf(Offset(-w * 0.42f, -h * 0.12f), Offset(w * 0.42f, h * 0.12f))) {
        val c = Offset(cx + dx, roofTop + dy - tw * 0.06f)
        drawCircle(goldDeep, radius = tw * 0.085f, center = c)
        drawCircle(gold, radius = tw * 0.075f, center = Offset(c.x, c.y - tw * 0.012f))
        drawCircle(goldLight.copy(alpha = 0.6f), radius = tw * 0.03f, center = Offset(c.x - tw * 0.025f, c.y - tw * 0.04f))
        polyStroke(Offset(c.x, c.y - tw * 0.085f), Offset(c.x, c.y - tw * 0.16f), color = gold, width = tw * 0.018f, cap = StrokeCap.Round)
    }
    // drum + grand dome
    val domeBaseY = roofTop - tw * 0.02f
    isoBox(cx, domeBaseY, w * 0.52f, h * 0.52f, tw * 0.11f, Color(0xFFF8F2E7), wallL, wallR, outlineWidth = 0.9f)
    // drum arched windows
    for (i in 0 until 3) {
        wallPanel(cx, domeBaseY, w * 0.52f, h * 0.52f, tw * 0.11f, true, 0.16f + i * 0.26f, 0.30f + i * 0.26f, 0.20f, 0.75f, Color(0xFF5A6E8C))
        wallPanel(cx, domeBaseY, w * 0.52f, h * 0.52f, tw * 0.11f, false, 0.16f + i * 0.26f, 0.30f + i * 0.26f, 0.20f, 0.75f, Color(0xFF4E607C))
    }
    val domeTopY = domeBaseY - tw * 0.11f
    val dr = tw * (0.255f + 0.018f * level)
    val domeCenter = Offset(cx, domeTopY - dr * 0.30f)
    // base ring of dome
    drawOval(goldDeep, topLeft = Offset(domeCenter.x - dr * 1.04f, domeCenter.y - dr * 0.26f), size = Size(dr * 2.08f, dr * 0.72f))
    // dome body
    drawCircle(goldDeep, radius = dr, center = Offset(domeCenter.x, domeCenter.y - dr * 0.10f))
    drawCircle(gold, radius = dr * 0.97f, center = Offset(domeCenter.x, domeCenter.y - dr * 0.20f))
    // shading on the right
    drawArc(goldDeep.copy(alpha = 0.55f), startAngle = -30f, sweepAngle = 110f, useCenter = true, topLeft = Offset(domeCenter.x - dr * 0.97f, domeCenter.y - dr * 0.20f - dr * 0.97f), size = Size(dr * 1.94f, dr * 1.94f))
    // highlight crescent on upper-left
    drawArc(goldLight.copy(alpha = 0.85f), startAngle = 195f, sweepAngle = 80f, useCenter = false, topLeft = Offset(domeCenter.x - dr * 0.86f, domeCenter.y - dr * 0.20f - dr * 0.86f), size = Size(dr * 1.6f, dr * 1.6f), style = Stroke(width = tw * 0.035f, cap = StrokeCap.Round))
    // ribs
    for (i in 0 until 4) {
        val f = (i - 1.5f) * 0.36f
        val path = Path().apply {
            moveTo(domeCenter.x + f * dr * 0.9f, domeCenter.y - dr * 0.20f + dr * 0.10f)
            quadraticBezierTo(domeCenter.x + f * dr * 0.42f, domeCenter.y - dr * 1.34f, domeCenter.x, domeCenter.y - dr * 1.17f)
        }
        drawPath(path, goldDeep.copy(alpha = 0.30f), style = Stroke(width = tw * 0.02f))
    }
    softGlow(Offset(domeCenter.x, domeCenter.y - dr * 0.6f), dr * 2.1f, goldLight, 0.20f + 0.06f * sin(t * 1.4f))
    // spire + crescent
    val domeApex = Offset(domeCenter.x, domeCenter.y - dr * 1.17f)
    polyStroke(domeApex, Offset(domeApex.x, domeApex.y - tw * 0.26f), color = gold, width = tw * 0.03f, cap = StrokeCap.Round)
    drawCrescent(Offset(domeApex.x, domeApex.y - tw * 0.28f), tw * 0.085f, goldLight)
    drawCircle(goldLight, radius = tw * 0.022f, center = Offset(domeApex.x + tw * 0.095f, domeApex.y - tw * 0.32f))

    // minarets (two flanking, third appears at level 3+ behind)
    fun minaret(x: Float, baseYy: Float, heightFactor: Float) {
        val mw = tw * 0.105f
        val mh = th * 0.105f
        val mHeight = tw * heightFactor
        // square base (octagonal look via two boxes)
        isoBox(x, baseYy, mw, mh, mHeight, Color(0xFFF8F2E7), wallL, wallR, outlineWidth = 0.9f)
        // balcony at 72%
        val balY = baseYy - mHeight * 0.72f
        isoBox(x, balY, mw * 1.55f, mh * 1.55f, tw * 0.045f, Color(0xFFFFF7E8), Color(0xFFE4D9C5), Color(0xFFC8BBA3), outlineWidth = 0.7f)
        // railing dots
        for (i in 0 until 3) {
            val p = wallQuad(x, balY, mw * 1.55f, mh * 1.55f, 0f, tw * 0.045f, true, 0.15f + i * 0.32f, 0.15f + i * 0.32f, 0f, 0.5f)[0]
            drawCircle(wallR, radius = tw * 0.014f, center = p)
        }
        // bulb / lantern glow at the balcony
        softGlow(Offset(x, balY), tw * 0.18f, goldLight, 0.35f + 0.1f * sin(t * 2f + x * 0.05f))
        // upper shaft
        isoBox(x, balY - tw * 0.045f, mw * 0.82f, mh * 0.82f, tw * 0.20f, Color(0xFFF8F2E7), wallL, wallR, outlineWidth = 0.8f)
        // green conical cap
        val capY = balY - tw * 0.045f - tw * 0.20f
        coneRoof(x, capY, mw * 1.05f, mh * 1.05f, tw * 0.22f, teal.lighten(0.12f), teal.darken(0.15f))
        polyStroke(Offset(x, capY - tw * 0.22f), Offset(x, capY - tw * 0.34f), color = gold, width = tw * 0.022f, cap = StrokeCap.Round)
        drawCircle(goldLight, radius = tw * 0.032f, center = Offset(x, capY - tw * 0.35f))
    }
    minaret(cx - tw * 0.35f, baseY + tw * 0.01f, 0.78f + 0.07f * level)
    minaret(cx + tw * 0.35f, baseY - tw * 0.01f, 0.78f + 0.07f * level)
    if (level >= 3) {
        minaret(cx + tw * 0.05f, roofTop - tw * 0.06f, 0.52f)
    }

    // courtyard lanterns + shrubs
    for (i in 0 until 2) {
        val lx = cx + (if (i == 0) -1 else 1) * tw * 0.38f
        val ly = baseY + tw * (0.15f - i * 0.01f)
        polyStroke(Offset(lx, ly), Offset(lx, ly - tw * 0.17f), color = Color(0xFF5A4632), width = tw * 0.02f, cap = StrokeCap.Round)
        softGlow(Offset(lx, ly - tw * 0.19f), tw * 0.13f, goldLight, 0.45f)
        drawRect(goldLight, topLeft = Offset(lx - tw * 0.026f, ly - tw * 0.21f), size = Size(tw * 0.052f, tw * 0.06f))
    }
    foliage(cx + tw * 0.36f, baseY + tw * 0.13f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx - tw * 0.38f, baseY + tw * 0.12f, tw * 0.065f, Color(0xFF57B45F), Color(0xFF8ADB82))
    // tiny birds circling the dome
    for (i in 0 until 2) {
        val a = t * 0.6f + i * PI.toFloat()
        val bx = domeCenter.x + cos(a) * tw * 0.50f
        val by = domeCenter.y - dr * 0.9f + sin(a * 1.3f) * tw * 0.08f
        val flap = sin(t * 6f + i) * tw * 0.018f
        polyStroke(Offset(bx - tw * 0.035f, by + flap), Offset(bx, by), Offset(bx + tw * 0.035f, by + flap), color = Color(0xFF6B7790).copy(alpha = 0.7f), width = 1.6f)
    }
    if (connected) softGlow(domeCenter, dr * 1.9f, goldLight, 0.10f)
}

/** Crescent moon: outer arc of radius [r] with a thinner inner arc cut. */
internal fun DrawScope.drawCrescent(center: Offset, r: Float, color: Color) {
    val path = Path()
    val rect = Rect(center.x - r, center.y - r, center.x + r, center.y + r)
    path.arcTo(rect, 70f, 220f, true)
    // inner arc back from ~290° to ~70° (control point lies inside the outer arc)
    val p1 = Offset(center.x + cos((290f * PI / 180f).toFloat()) * r, center.y + sin((290f * PI / 180f).toFloat()) * r)
    val p2 = Offset(center.x + cos((70f * PI / 180f).toFloat()) * r, center.y + sin((70f * PI / 180f).toFloat()) * r)
    val ctrl = Offset(center.x - r * 0.05f, center.y)
    // approximate inner arc with two quadratics meeting at the innermost point
    val innermost = Offset(center.x - r * 0.28f, center.y)
    path.quadraticBezierTo(ctrl.x, (p1.y + center.y) / 2f, innermost.x, innermost.y)
    path.quadraticBezierTo(ctrl.x, (p2.y + center.y) / 2f, p2.x, p2.y)
    path.close()
    drawPath(path, color)
}
