package com.muslim.app.ui.focus

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.sin

// ----------------------------------------------------------------------------
// Shared house utility
// ----------------------------------------------------------------------------

internal fun DrawScope.drawSmallHouseArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.74f)
    val baseY = cy + tw * 0.03f
    val w = tw * 0.56f
    val h = th * 0.56f
    val wallH = tw * (0.40f + 0.018f * level)
    val wallTop = CREAM_TOP
    val wallLeft = CREAM_WALL
    val wallRight = CREAM_SHADE

    // chimney behind roof
    val chimX = cx + (if (flip) -1 else 1) * w * 0.24f
    val chimY = baseY - wallH * 0.78f
    isoBox(chimX, chimY, tw * 0.10f, tw * 0.05f, tw * 0.26f, Color(0xFFB98A6C), Color(0xFF9C6E52), Color(0xFF7E573F), outlineWidth = 0.7f)
    smokePuffs(chimX, chimY - tw * 0.26f, tw, t, level * 0.7f)

    // walls
    isoBox(cx, baseY, w, h, wallH, wallTop, wallLeft, wallRight, outlineWidth = 1.0f)

    // stone foundation strip
    wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, 0f, 0.07f, CityPalette.stoneDark.copy(alpha = 0.8f))
    wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, 0f, 0.07f, CityPalette.stoneDark.darken(0.12f).copy(alpha = 0.85f))

    // door + windows
    val doorLeft = !flip
    val lit = { i: Int -> (i + level) % 4 != 0 }
    if (doorLeft) {
        doorOnWall(cx, baseY, w, h, wallH, left = true, 0.38f, 0.62f, Color(0xFF7A4B32))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.08f, 0.26f, 0.36f, 0.68f, lit(1))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.74f, 0.92f, 0.36f, 0.68f, lit(2))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.26f, 0.52f, 0.36f, 0.68f, lit(3))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.62f, 0.86f, 0.36f, 0.68f, lit(4))
    } else {
        doorOnWall(cx, baseY, w, h, wallH, left = false, 0.38f, 0.62f, Color(0xFF7A4B32))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.08f, 0.26f, 0.36f, 0.68f, lit(1))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.74f, 0.92f, 0.36f, 0.68f, lit(2))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.26f, 0.52f, 0.36f, 0.68f, lit(3))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.62f, 0.86f, 0.36f, 0.68f, lit(4))
    }
    // flower boxes under windows at level 2+
    if (level >= 2) {
        wallPanel(cx, baseY, w, h, wallH, left = true, 0.07f, 0.27f, 0.27f, 0.33f, Color(0xFF7A5236))
        wallPanel(cx, baseY, w, h, wallH, left = false, 0.61f, 0.87f, 0.27f, 0.33f, Color(0xFF7A5236))
        for (i in 0 until 3) {
            val p = wallQuad(cx, baseY, w, h, 0f, wallH, left = true, 0.10f + i * 0.06f, 0.10f + i * 0.06f, 0.33f, 0.33f)[0]
            drawCircle(listOf(Color(0xFFFF8FA3), Color(0xFFFFD166), Color(0xFFC7A2FF))[i], radius = tw * 0.022f, center = Offset(p.x, p.y - tw * 0.02f))
        }
    }
    // roof
    val roofH = tw * (0.27f + 0.02f * level)
    gableRoof(cx, baseY, w, h, wallH, roofH, TERRACOTTA.lighten(0.14f), TERRACOTTA_SHADE, overhang = 1.16f)
    // ridge tiles highlight
    polyStroke(Offset(cx - w * 0.30f, baseY - wallH - h * 0.16f - roofH), Offset(cx + w * 0.30f, baseY - wallH + h * 0.16f - roofH), color = Color.White.copy(alpha = 0.22f), width = tw * 0.022f)
    // attic round window
    val attic = Offset(cx, baseY - wallH - roofH * 0.42f)
    drawCircle(Color(0xFF3A3142), radius = tw * 0.055f, center = attic)
    drawCircle(WARM_WINDOW, radius = tw * 0.040f, center = attic)
    drawOval(Color(0xFF3A3142).copy(alpha = 0.5f), topLeft = Offset(attic.x - tw * 0.006f, attic.y - tw * 0.04f), size = Size(tw * 0.012f, tw * 0.08f))
    // level 4: dormer + extra flower
    if (level >= 4) {
        val dx = cx - w * 0.18f
        val dy = baseY - wallH - roofH * 0.50f
        isoBox(dx, dy, tw * 0.14f, tw * 0.07f, tw * 0.12f, CREAM_TOP, CREAM_WALL, CREAM_SHADE, outlineWidth = 0.7f)
        windowOnWall(dx, dy, tw * 0.14f, tw * 0.07f, tw * 0.12f, left = true, 0.25f, 0.75f, 0.2f, 0.7f, true)
        poly(Offset(dx - tw * 0.085f, dy - tw * 0.12f), Offset(dx + tw * 0.085f, dy - tw * 0.12f), Offset(dx, dy - tw * 0.21f), color = TERRACOTTA_SHADE)
    }
    // little bush by the door side
    val bushX = cx + (if (doorLeft) 1 else -1) * tw * 0.34f
    foliage(bushX, baseY + tw * 0.03f, tw * 0.085f, Color(0xFF57B45F), Color(0xFF8ADB82))
    foliage(bushX + tw * 0.07f, baseY + tw * 0.045f, tw * 0.065f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    // path to door
    if (doorLeft) {
        groundStrip(Offset(cx - w * 0.26f, baseY + tw * 0.10f), Offset(cx - w * 0.46f, baseY + tw * 0.26f), tw * 0.075f, CityPalette.stone)
    } else {
        groundStrip(Offset(cx + w * 0.26f, baseY + tw * 0.10f), Offset(cx + w * 0.46f, baseY + tw * 0.26f), tw * 0.075f, CityPalette.stone)
    }
    // smoke curl already drawn behind roof; glow in windows at night
    if (connected) {
        // subtle golden badge sparkle for road-connected houses
        val blink = 0.55f + 0.45f * sin(t * 2.4f + cx * 0.03f)
        softGlow(Offset(cx, baseY - wallH - roofH * 0.6f), tw * 0.16f, CityPalette.gold, 0.16f * blink)
    }
}

internal fun DrawScope.drawFamilyHomeArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.86f)
    val baseY = cy + tw * 0.04f
    val w = tw * 0.62f
    val h = th * 0.62f
    val wallH = tw * (0.60f + 0.035f * (level - 1))
    val roofH = tw * 0.28f
    val chimX = cx + (if (flip) -1 else 1) * w * 0.26f
    isoBox(chimX, baseY - wallH * 0.9f, tw * 0.11f, tw * 0.055f, tw * 0.32f, Color(0xFFB58A70), Color(0xFF9A7057), Color(0xFF7B5843), outlineWidth = 0.7f)
    smokePuffs(chimX, baseY - wallH * 0.9f - tw * 0.32f, tw, t, level * 0.9f)

    // main body
    isoBox(cx, baseY, w, h, wallH, Color(0xFFFBF2E0), SAND_WALL, SAND_SHADE, outlineWidth = 1.0f)
    // floor separation + base
    wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, 0.47f, 0.50f, Color(0xFFBFA982))
    wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, 0.47f, 0.50f, Color(0xFFA9926D))
    wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, 0f, 0.06f, CityPalette.stoneDark)
    wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, 0f, 0.06f, CityPalette.stoneDark.darken(0.12f))
    // corner trims
    polyStroke(wallQuad(cx, baseY, w, h, 0f, wallH, true, 0f, 0f, 0f, 1f)[0], wallQuad(cx, baseY, w, h, 0f, wallH, true, 0f, 0f, 0f, 1f)[1], color = Color(0xFFD9C6A2), width = tw * 0.035f)

    val lit = { c: Int, r: Int -> (c * 3 + r * 2 + level) % 5 != 0 }

    // upper floor windows
    windowRow(cx, baseY, w, h, wallH, left = true, count = 2, v0 = 0.60f, v1 = 0.86f, startU = 0.12f, endU = 0.88f) { lit(it, 1) }
    windowRow(cx, baseY, w, h, wallH, left = false, count = 2, v0 = 0.60f, v1 = 0.86f, startU = 0.12f, endU = 0.88f) { lit(it, 1) }
    // lower floor: door + windows
    if (!flip) {
        doorOnWall(cx, baseY, w, h, wallH, left = true, 0.40f, 0.62f, Color(0xFF6E4530))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.08f, 0.28f, 0.14f, 0.38f, lit(0, 0))
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.72f, 0.92f, 0.14f, 0.38f, lit(1, 0))
        windowRow(cx, baseY, w, h, wallH, left = false, count = 2, v0 = 0.14f, v1 = 0.38f, startU = 0.12f, endU = 0.88f) { lit(it, 0) }
    } else {
        doorOnWall(cx, baseY, w, h, wallH, left = false, 0.40f, 0.62f, Color(0xFF6E4530))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.08f, 0.28f, 0.14f, 0.38f, lit(0, 0))
        windowOnWall(cx, baseY, w, h, wallH, left = false, 0.72f, 0.92f, 0.14f, 0.38f, lit(1, 0))
        windowRow(cx, baseY, w, h, wallH, left = true, count = 2, v0 = 0.14f, v1 = 0.38f, startU = 0.12f, endU = 0.88f) { lit(it, 0) }
    }

    // balcony on the non-door wall side
    val balLeft = flip
    val balU0 = 0.16f
    val balU1 = 0.56f
    val balV = 0.46f
    val p0 = wallQuad(cx, baseY, w, h, 0f, wallH, balLeft, balU0, balU0, balV, balV)[0]
    val p1 = wallQuad(cx, baseY, w, h, 0f, wallH, balLeft, balU1, balU1, balV, balV)[0]
    val out = Offset(if (balLeft) -tw * 0.07f else tw * 0.07f, tw * 0.04f)
    poly(p0, p1, p1 + out, p0 + out, color = Color(0xFFD9C4A0))
    poly(p0, p1, p1 + out * 0.5f + Offset(0f, tw * 0.035f), p0 + out * 0.5f + Offset(0f, tw * 0.035f), color = Color(0xFFEDE0C8))
    // railing
    for (i in 0..3) {
        val f = i / 3f
        val base = p0 + (p1 - p0) * f + out
        polyStroke(base, base + Offset(0f, -tw * 0.15f), color = Color(0xFF6B7280), width = tw * 0.018f)
    }
    polyStroke(p0 + out + Offset(0f, -tw * 0.15f), p1 + out + Offset(0f, -tw * 0.15f), color = Color(0xFF6B7280), width = tw * 0.024f)
    // balcony flower pots
    val pot = p1 + out * 0.6f + Offset(0f, -tw * 0.02f)
    foliage(pot.x, pot.y - tw * 0.06f, tw * 0.05f, Color(0xFF57B45F), Color(0xFF8ADB82))
    drawCircle(Color(0xFFFF8FA3), radius = tw * 0.022f, center = Offset(pot.x, pot.y - tw * 0.10f))

    // roof
    gableRoof(cx, baseY, w, h, wallH, roofH, TERRACOTTA.copy(alpha = 0.96f).lighten(0.12f), TERRACOTTA_SHADE, overhang = 1.14f)
    polyStroke(Offset(cx - w * 0.30f, baseY - wallH - h * 0.16f - roofH), Offset(cx + w * 0.30f, baseY - wallH + h * 0.16f - roofH), color = Color.White.copy(alpha = 0.22f), width = tw * 0.024f)
    // attic window
    val attic = Offset(cx, baseY - wallH - roofH * 0.44f)
    drawCircle(Color(0xFF3A3142), radius = tw * 0.06f, center = attic)
    drawCircle(WARM_WINDOW, radius = tw * 0.044f, center = attic)
    // level 4: solar panels on roof slope at the back
    if (level >= 4) {
        val p = Offset(cx - w * 0.10f, baseY - wallH - roofH * 0.78f)
        poly(p, p + Offset(tw * 0.18f, tw * 0.09f), p + Offset(tw * 0.22f, tw * 0.02f), p + Offset(tw * 0.05f, -tw * 0.06f), color = Color(0xFF2C4A78))
        polyStroke(p, p + Offset(tw * 0.18f, tw * 0.09f), color = Color(0xFF9AD8FF).copy(alpha = 0.6f), width = 1.2f)
    }
    // garden bushes
    foliage(cx + (if (flip) 1 else -1) * tw * 0.38f, baseY + tw * 0.05f, tw * 0.09f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + (if (flip) 1 else -1) * tw * 0.46f, baseY + tw * 0.09f, tw * 0.07f, Color(0xFF57B45F), Color(0xFF8ADB82))
    if (connected) {
        val blink = 0.55f + 0.45f * sin(t * 2.2f + cx * 0.02f)
        softGlow(Offset(cx, baseY - wallH - roofH * 0.6f), tw * 0.18f, CityPalette.gold, 0.14f * blink)
    }
}

internal fun DrawScope.drawApartmentArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.88f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.60f
    val h = th * 0.60f
    val floors = 2 + level
    val floorH = tw * 0.155f
    val wallH = floors * floorH
    val wallL = Color(0xFFE7DCC6)
    val wallR = Color(0xFFCDBFA5)

    isoBox(cx, baseY, w, h, wallH, Color(0xFFF6EDDA), wallL, wallR, outlineWidth = 1.0f)
    // stone base
    wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, 0f, 0.05f, CityPalette.stoneDark)
    wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, 0f, 0.05f, CityPalette.stoneDark.darken(0.12f))
    // horizontal banding per floor
    for (f in 1 until floors) {
        val v = f.toFloat() / floors
        wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, v - 0.015f, v + 0.01f, Color(0xFFB9A888).copy(alpha = 0.8f))
        wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, v - 0.015f, v + 0.01f, Color(0xFFA39276).copy(alpha = 0.8f))
    }
    val lit = { c: Int, r: Int -> (c * 5 + r * 3 + level * 2 + (if (flip) 1 else 0)) % 4 != 0 }
    val cols = 3
    for (f in 0 until floors) {
        val v0 = f / floors.toFloat() + 0.055f
        val v1 = (f + 0.72f) / floors.toFloat()
        val isGround = f == 0
        if (isGround) {
            // ground floor: entrance on left wall + storefront-style windows
            windowOnWall(cx, baseY, w, h, wallH, left = true, 0.06f, 0.30f, v0, v1, lit(0, 0))
            doorOnWall(cx, baseY, w, h, wallH, left = true, 0.40f, 0.60f, Color(0xFF4A5568))
            windowOnWall(cx, baseY, w, h, wallH, left = true, 0.70f, 0.94f, v0, v1, lit(2, 0))
            windowRow(cx, baseY, w, h, wallH, left = false, count = cols, v0 = v0, v1 = v1, startU = 0.08f, endU = 0.92f) { lit(it, 0) }
        } else {
            windowRow(cx, baseY, w, h, wallH, left = true, count = cols, v0 = v0, v1 = v1, startU = 0.08f, endU = 0.92f) { lit(it, f) }
            windowRow(cx, baseY, w, h, wallH, left = false, count = cols, v0 = v0, v1 = v1, startU = 0.08f, endU = 0.92f) { lit(it + 1, f) }
            // balconies on alternating windows
            for (c in 0 until cols) {
                if ((c + f) % 2 == 0) {
                    val step = 0.84f / cols
                    val u0 = 0.08f + c * step + step * 0.10f
                    val u1 = 0.08f + (c + 1) * step - step * 0.10f
                    val a = wallQuad(cx, baseY, w, h, 0f, wallH, left = true, u0, u0, v0 - 0.012f, v0 - 0.012f)[0]
                    val b = wallQuad(cx, baseY, w, h, 0f, wallH, left = true, u1, u1, v0 - 0.012f, v0 - 0.012f)[0]
                    val o = Offset(-tw * 0.045f, tw * 0.028f)
                    poly(a, b, b + o, a + o, color = Color(0xFFE9DFCC))
                    polyStroke(a + o, b + o, color = Color(0xFF6B7280), width = tw * 0.018f)
                    polyStroke(a + o, a + o + Offset(0f, -tw * 0.07f), color = Color(0xFF6B7280), width = tw * 0.016f)
                    polyStroke(b + o, b + o + Offset(0f, -tw * 0.07f), color = Color(0xFF6B7280), width = tw * 0.016f)
                    polyStroke(a + o + Offset(0f, -tw * 0.07f), b + o + Offset(0f, -tw * 0.07f), color = Color(0xFF6B7280), width = tw * 0.018f)
                }
            }
        }
    }
    // cornice and roof parapet
    isoBox(cx, baseY - wallH, w * 1.06f, h * 1.06f, tw * 0.055f, Color(0xFFF8F0E0), Color(0xFFD8C9AE), Color(0xFFBCAD91), outlineWidth = 0.9f)
    // roof: water tank + AC unit + clothesline
    isoBox(cx + w * 0.16f, baseY - wallH - tw * 0.055f, tw * 0.17f, tw * 0.085f, tw * 0.16f, Color(0xFFD7DEE8), Color(0xFFA9B4C4), Color(0xFF8B97A9), outlineWidth = 0.7f)
    isoBox(cx - w * 0.20f, baseY - wallH - tw * 0.055f, tw * 0.14f, tw * 0.07f, tw * 0.07f, Color(0xFFB9C2D0), Color(0xFF8D98AA), Color(0xFF758094), outlineWidth = 0.7f)
    // roof antenna
    polyStroke(Offset(cx - w * 0.03f, baseY - wallH - tw * 0.055f), Offset(cx - w * 0.03f, baseY - wallH - tw * 0.30f), color = Color(0xFF556070), width = tw * 0.018f)
    val blink = 0.4f + 0.6f * sin(t * 2.6f + cx * 0.01f)
    softGlow(Offset(cx - w * 0.03f, baseY - wallH - tw * 0.30f), tw * 0.10f, Color(0xFFFF6B6B), 0.35f * blink)
    drawCircle(Color(0xFFFF7A7A), radius = tw * 0.024f, center = Offset(cx - w * 0.03f, baseY - wallH - tw * 0.30f))

    // entrance canopy + steps
    val doorTop = wallQuad(cx, baseY, w, h, 0f, wallH, left = true, 0.5f, 0.5f, 0.16f, 0.16f)[0]
    poly(Offset(doorTop.x - tw * 0.10f, doorTop.y - tw * 0.01f), Offset(doorTop.x + tw * 0.08f, doorTop.y - tw * 0.01f), Offset(doorTop.x + tw * 0.04f, doorTop.y + tw * 0.05f), Offset(doorTop.x - tw * 0.14f, doorTop.y + tw * 0.05f), color = Color(0xFF8C9BB5))
    groundStrip(Offset(cx - w * 0.26f, baseY + tw * 0.10f), Offset(cx - w * 0.48f, baseY + tw * 0.24f), tw * 0.09f, CityPalette.stone)
    // hedges along the front
    for (i in 0 until 3) {
        foliage(cx + w * 0.10f + i * tw * 0.085f, baseY + tw * 0.115f + i * tw * 0.012f, tw * 0.065f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    }
    if (connected) {
        val pulse = 0.55f + 0.45f * sin(t * 2.0f + cx)
        softGlow(Offset(cx, baseY - wallH * 0.72f), tw * 0.24f, CityPalette.gold, 0.10f * pulse)
    }
}

internal fun DrawScope.drawVillaArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.9f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.64f
    val h = th * 0.64f
    val wallH = tw * 0.36f
    val white = Color(0xFFF7F3EC)
    val left = Color(0xFFEAE4DA)
    val right = Color(0xFFCFC8BB)

    // ground floor
    isoBox(cx, baseY, w, h, wallH, white, left, right, outlineWidth = 1.0f)
    wallPanel(cx, baseY, w, h, wallH, left = true, 0f, 1f, 0f, 0.06f, CityPalette.stoneDark.copy(alpha = 0.7f))
    wallPanel(cx, baseY, w, h, wallH, left = false, 0f, 1f, 0f, 0.06f, CityPalette.stoneDark.darken(0.1f).copy(alpha = 0.7f))
    // floor to ceiling glass on left wall
    for (i in 0 until 3) {
        windowOnWall(cx, baseY, w, h, wallH, left = true, 0.10f + i * 0.19f, 0.27f + i * 0.19f, 0.12f, 0.84f, lit = i != 1 || level >= 2)
    }
    // door + wood slat wall on right
    wallPanel(cx, baseY, w, h, wallH, left = false, 0.08f, 0.34f, 0.05f, 0.82f, Color(0xFF9B6B45))
    for (i in 0 until 4) {
        polyStroke(
            wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f + i * 0.055f, 0.10f + i * 0.055f, 0.06f, 0.80f)[0],
            wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f + i * 0.055f, 0.10f + i * 0.055f, 0.06f, 0.80f)[1],
            color = Color(0xFF7A5236), width = tw * 0.014f
        )
    }
    doorOnWall(cx, baseY, w, h, wallH, left = false, 0.46f, 0.66f, Color(0xFF3E4759))
    windowOnWall(cx, baseY, w, h, wallH, left = false, 0.74f, 0.94f, 0.22f, 0.78f, true)

    // flat roof slab with overhang
    roofSlab(cx, baseY, w * 1.10f, h * 1.10f, wallH, Color(0xFFDCD6CB), tw * 0.055f)
    val slabTop = baseY - wallH - tw * 0.055f

    // upper volume set back (offset toward back corner = up-left/up-right? shift up)
    val uw = w * 0.58f
    val uh = h * 0.58f
    val ux = cx - (if (flip) -1 else 1) * tw * 0.09f
    val uy = slabTop - tw * 0.015f
    val upH = tw * (0.28f + 0.03f * (level - 1))
    isoBox(ux, uy, uw, uh, upH, white, left.lighten(0.06f), right.lighten(0.06f), outlineWidth = 1.0f)
    windowOnWall(ux, uy, uw, uh, upH, left = true, 0.12f, 0.44f, 0.22f, 0.78f, true)
    windowOnWall(ux, uy, uw, uh, upH, left = false, 0.14f, 0.50f, 0.22f, 0.78f, level >= 3)
    roofSlab(ux, uy, uw * 1.12f, uh * 1.12f, upH, Color(0xFFD1CABE), tw * 0.045f)
    // wood cladding accent on upper box
    wallPanel(ux, uy, uw, uh, upH, left = false, 0.62f, 0.94f, 0.08f, 0.92f, Color(0xFFB07A4C))

    // glass railing around terrace
    val rail = Offset(0f, -tw * 0.11f)
    val rl = Offset(cx - w * 0.53f, baseY - wallH - tw * 0.055f)
    val rb = Offset(cx, baseY + h * 0.43f - wallH - tw * 0.055f)
    val rr = Offset(cx + w * 0.53f, baseY - wallH - tw * 0.055f)
    polyStroke(rl, rb, rr, color = Color(0xFF9AD8FF).copy(alpha = 0.55f), width = tw * 0.02f)
    for (i in 0..3) {
        val p = rl + (rb - rl) * (i / 3f)
        polyStroke(p, p + rail, color = Color(0xFFB8C4D6).copy(alpha = 0.75f), width = tw * 0.016f)
        val q = rb + (rr - rb) * (i / 3f)
        polyStroke(q, q + rail, color = Color(0xFFB8C4D6).copy(alpha = 0.75f), width = tw * 0.016f)
    }
    polyStroke(rl + rail, rb + rail, rr + rail, color = Color(0xFFDFE7F2).copy(alpha = 0.8f), width = tw * 0.022f)

    // terrace: parasol tree / potted palm on the side away from upper volume
    val tx = cx + (if (flip) -1 else 1) * tw * 0.26f
    val ty = baseY - wallH - tw * 0.06f + tw * 0.04f
    // pot
    isoBox(tx, ty, tw * 0.10f, tw * 0.05f, tw * 0.09f, Color(0xFFE0D5C1), Color(0xFFC7B9A1), Color(0xFFAE9E85), outlineWidth = 0.6f)
    val sway = sin(t * 1.4f + cx) * tw * 0.03f
    for (i in 0 until 5) {
        val ang = -PI.toFloat() * 0.5f + (i - 2) * 0.55f
        val tip = Offset(tx + kotlin.math.cos(ang) * tw * 0.22f + sway, ty - tw * 0.10f + kotlin.math.sin(ang) * tw * 0.17f)
        polyStroke(Offset(tx, ty - tw * 0.09f), tip, color = if (i % 2 == 0) Color(0xFF3E9B57) else Color(0xFF2F8449), width = tw * 0.045f, cap = StrokeCap.Round)
    }

    // pool on the ground terrace front (only at higher levels)
    if (level >= 2) {
        val pc = Offset(cx + (if (flip) -1 else 1) * tw * 0.20f, baseY + tw * 0.12f)
        drawOval(Color(0xFFE9E2D4), topLeft = Offset(pc.x - tw * 0.24f, pc.y - tw * 0.10f), size = Size(tw * 0.48f, tw * 0.24f))
        drawOval(Color(0xFF4FB1E8), topLeft = Offset(pc.x - tw * 0.20f, pc.y - tw * 0.08f), size = Size(tw * 0.40f, tw * 0.20f))
        drawOval(Color.White.copy(alpha = 0.35f), topLeft = Offset(pc.x - tw * 0.10f, pc.y - tw * 0.055f), size = Size(tw * 0.16f, tw * 0.06f))
    }
    // bushes
    foliage(cx - (if (flip) -1 else 1) * (w * 0.42f), baseY + tw * 0.06f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    if (connected) {
        val pulse = 0.55f + 0.45f * sin(t * 2.2f + cx * 0.02f)
        softGlow(Offset(cx, baseY - wallH * 0.6f), tw * 0.22f, CityPalette.gold, 0.10f * pulse)
    }
}

internal fun DrawScope.drawTowerArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.86f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.54f
    val h = th * 0.54f
    val floors = 4 + level
    val wallH = tw * (0.34f + 0.19f * floors)
    val glassL = Color(0xFF7FB1E8)
    val glassR = Color(0xFF5683C2)
    val frame = Color(0xFFE8EEF8)
    val frameShade = Color(0xFFC3CEDF)

    // podium
    isoBox(cx, baseY, w * 1.18f, h * 1.18f, tw * 0.16f, Color(0xFFDDE5F0), frameShade, frameShade.darken(0.12f), outlineWidth = 0.9f)
    // entrance
    wallPanel(cx, baseY, w * 1.18f, h * 1.18f, tw * 0.16f, left = true, 0.3f, 0.7f, 0.02f, 0.85f, Color(0xFF2F4A72))
    wallPanel(cx, baseY, w * 1.18f, h * 1.18f, tw * 0.16f, left = true, 0.34f, 0.66f, 0.02f, 0.75f, WARM_WINDOW.copy(alpha = 0.92f))
    poly(wallQuad(cx, baseY, w * 1.18f, h * 1.18f, 0f, tw * 0.16f, true, 0.22f, 0.78f, 0.86f, 0.86f)[0], wallQuad(cx, baseY, w * 1.18f, h * 1.18f, 0f, tw * 0.16f, true, 0.22f, 0.78f, 0.86f, 0.86f)[1], Offset(cx - tw * 0.05f, baseY - tw * 0.30f), color = Color(0xFF334A6E))

    val bodyBase = baseY - tw * 0.10f
    // glass body with gradient sheen
    isoBox(cx, bodyBase, w, h, wallH, Color(0xFFA9CCF4), glassL, glassR, outlineWidth = 1.0f)
    // vertical frame lines
    for (side in 0..1) {
        val isLeft = side == 0
        for (i in 0..2) {
            val u = 0.02f + i * 0.47f
            val a = wallQuad(cx, bodyBase, w, h, 0f, wallH, isLeft, u, u, 0f, 1f)
            polyStroke(a[0], a[1], color = if (isLeft) frame else frameShade, width = tw * 0.028f)
        }
        // floor lines + reflective sheen
        for (f in 0..floors) {
            val v = f / floors.toFloat()
            val a = wallQuad(cx, bodyBase, w, h, 0f, wallH, isLeft, 0f, 1f, v.coerceIn(0f, 0.995f), v.coerceIn(0f, 0.995f))
            polyStroke(a[0], a[1], color = if (isLeft) frame.copy(alpha = 0.85f) else frameShade.copy(alpha = 0.85f), width = tw * 0.024f)
        }
        // lit windows scattered per floor
        for (f in 0 until floors) {
            for (c in 0 until 2) {
                val idx = f * 2 + c + side * 3
                if ((idx + level) % 4 != 0) {
                    val u0 = 0.10f + c * 0.47f
                    val u1 = u0 + 0.30f
                    val v0 = f / floors.toFloat() + 0.035f
                    val v1 = (f + 0.72f) / floors.toFloat()
                    wallPanel(cx, bodyBase, w, h, wallH, isLeft, u0, u1, v0, v1, WARM_WINDOW.copy(alpha = if (isLeft) 0.82f else 0.72f))
                }
            }
        }
        // diagonal reflection on left face
        if (isLeft) {
            poly(
                wallQuad(cx, bodyBase, w, h, 0f, wallH, true, 0.14f, 0.14f, 0.05f, 0.95f)[0],
                wallQuad(cx, bodyBase, w, h, 0f, wallH, true, 0.38f, 0.38f, 0.05f, 0.95f)[0],
                wallQuad(cx, bodyBase, w, h, 0f, wallH, true, 0.38f, 0.38f, 0.05f, 0.95f)[1],
                wallQuad(cx, bodyBase, w, h, 0f, wallH, true, 0.14f, 0.14f, 0.05f, 0.95f)[1],
                color = Color.White.copy(alpha = 0.12f)
            )
        }
    }
    // crown / roof
    val roofY = bodyBase - wallH
    isoBox(cx, roofY, w * 1.04f, h * 1.04f, tw * 0.07f, Color(0xFFE9F0FA), frameShade, frameShade.darken(0.15f), outlineWidth = 0.9f)
    // spire + beacon
    val spireTop = roofY - tw * 0.07f - tw * (0.34f + 0.04f * level)
    poly(Offset(cx - tw * 0.055f, roofY - tw * 0.07f), Offset(cx + tw * 0.055f, roofY - tw * 0.07f), Offset(cx, spireTop), color = Color(0xFFB9C6D9))
    poly(Offset(cx, roofY - tw * 0.07f), Offset(cx + tw * 0.055f, roofY - tw * 0.07f), Offset(cx, spireTop), color = Color(0xFF94A3BB))
    val blink = 0.35f + 0.65f * sin(t * 2.2f + cx * 0.02f)
    softGlow(Offset(cx, spireTop), tw * 0.30f, Color(0xFFFF6B6B), 0.5f * blink)
    drawCircle(Color(0xFFFF8585), radius = tw * 0.035f, center = Offset(cx, spireTop))
    if (level >= 4) {
        // sky lounge ring light
        softGlow(Offset(cx, roofY - tw * 0.04f), tw * 0.45f, Color(0xFF8FE3FF), 0.22f)
    }
    if (connected) {
        softGlow(Offset(cx, bodyBase - wallH * 0.5f), tw * 0.30f, CityPalette.gold, 0.08f)
    }
}

// ----------------------------------------------------------------------------
// Commercial
// ----------------------------------------------------------------------------

private fun DrawScope.awning(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    u0: Float, u1: Float, vTop: Float, vDrop: Float, colorA: Color, colorB: Color, stripes: Int = 5
) {
    val outX = if (left) -1 else 1
    val c0 = wallQuad(cx, cy, w, h, 0f, wallH, left, u0, u0, vTop, vTop)[0]
    val c1 = wallQuad(cx, cy, w, h, 0f, wallH, left, u1, u1, vTop, vTop)[0]
    // lower edge, pushed outward (down-slope of the awning)
    val d0 = c0 + Offset(outX * w * 0.10f, w * 0.045f)
    val d1 = c1 + Offset(outX * w * 0.10f, w * 0.045f)
    val span = (u1 - u0) / stripes
    for (i in 0 until stripes) {
        val f0 = i / stripes.toFloat()
        val f1 = (i + 1) / stripes.toFloat()
        val a0 = c0 + (c1 - c0) * f0
        val a1 = c0 + (c1 - c0) * f1
        val b0 = d0 + (d1 - d0) * f0
        val b1 = d0 + (d1 - d0) * f1
        val col = if (i % 2 == 0) colorA else colorB
        poly(a0, a1, b1, b0, color = col)
        // scalloped valance
        val v0 = b0 + Offset(0f, vDrop)
        val v1 = b1 + Offset(0f, vDrop)
        poly(b0, b1, v1, v0, color = col.darken(0.12f))
        val mid = (b0 + b1) / 2f + Offset(0f, vDrop)
        poly(b0, b1, mid, color = col.darken(0.12f))
    }
    polyStroke(c0, d0, d1, c1, color = Color(0x33000000), width = 1f)
}

private fun DrawScope.wallSign(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    u0: Float, u1: Float, v0: Float, v1: Float, bg: Color, accent: Color, t: Float
) {
    wallPanel(cx, cy, w, h, wallH, left, u0, u1, v0, v1, bg.darken(0.25f))
    val a = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 + 0.02f, u0 + 0.02f, v0 + 0.03f, v0 + 0.03f)[0]
    val b = wallQuad(cx, cy, w, h, 0f, wallH, left, u1 - 0.02f, u1 - 0.02f, v0 + 0.03f, v0 + 0.03f)[0]
    val c = wallQuad(cx, cy, w, h, 0f, wallH, left, u1 - 0.02f, u1 - 0.02f, v1 - 0.03f, v1 - 0.03f)[0]
    val d = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 + 0.02f, u0 + 0.02f, v1 - 0.03f, v1 - 0.03f)[0]
    poly(a, b, c, d, color = bg)
    // accent dots along the sign
    for (i in 0 until 3) {
        val f = (i + 0.5f) / 3f
        val p = a + (b - a) * f + (d - a) * 0.5f
        val glow = 0.7f + 0.3f * sin(t * 2.2f + i * 1.1f)
        drawCircle(accent.copy(alpha = 0.9f * glow), radius = (b - a).let { kotlin.math.sqrt(it.x * it.x + it.y * it.y) } * 0.12f, center = p)
    }
}

internal fun DrawScope.drawBakeryArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.82f)
    val baseY = cy + tw * 0.04f
    val w = tw * 0.60f
    val h = th * 0.62f
    val wallH = tw * (0.46f + 0.02f * level)
    val wallTop = Color(0xFFF6E6C8)
    val wallL = Color(0xFFEBD5B0)
    val wallR = Color(0xFFD2B88E)

    // chimney
    val chimX = cx - w * 0.24f
    isoBox(chimX, baseY - wallH * 0.76f, tw * 0.12f, tw * 0.06f, tw * 0.36f, Color(0xFFC59B7C), Color(0xFFA67F62), Color(0xFF87654C), outlineWidth = 0.7f)
    smokePuffs(chimX, baseY - wallH * 0.76f - tw * 0.36f, tw, t, 0.4f)

    isoBox(cx, baseY, w, h, wallH, wallTop, wallL, wallR, outlineWidth = 1.0f)
    // brick base trim
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0f, 0.09f, Color(0xFF9E5E44))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0f, 0.09f, Color(0xFF844A35))

    // big lit display window on left wall with bread
    wallPanel(cx, baseY, w, h, wallH, true, 0.10f, 0.56f, 0.18f, 0.66f, Color(0xFF4A382B))
    wallPanel(cx, baseY, w, h, wallH, true, 0.13f, 0.53f, 0.21f, 0.63f, WARM_WINDOW)
    wallPanel(cx, baseY, w, h, wallH, true, 0.13f, 0.53f, 0.21f, 0.29f, Color(0xFFB98A5C))
    // loaves and pastries
    for (i in 0 until 4) {
        val p = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.19f + i * 0.085f, 0.19f + i * 0.085f, 0.36f, 0.36f)[0]
        drawOval(Color(0xFFC98A4B), topLeft = Offset(p.x - tw * 0.035f, p.y - tw * 0.03f), size = Size(tw * 0.07f, tw * 0.05f))
        drawOval(Color(0xFFE8B26A), topLeft = Offset(p.x - tw * 0.025f, p.y - tw * 0.028f), size = Size(tw * 0.045f, tw * 0.025f))
    }
    // second shelf: croissants
    for (i in 0 until 3) {
        val p = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.25f + i * 0.11f, 0.25f + i * 0.11f, 0.48f, 0.48f)[0]
        drawArc(Color(0xFFE0A050), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(p.x - tw * 0.035f, p.y - tw * 0.025f), size = Size(tw * 0.07f, tw * 0.055f), style = Stroke(width = tw * 0.03f, cap = StrokeCap.Round))
    }
    // door on right wall
    doorOnWall(cx, baseY, w, h, wallH, false, 0.52f, 0.74f, Color(0xFF6E4530))
    windowOnWall(cx, baseY, w, h, wallH, false, 0.14f, 0.38f, 0.18f, 0.64f, true)
    poly(wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f, 0.42f, 0.64f, 0.64f)[0], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f, 0.42f, 0.64f, 0.64f)[1], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f, 0.42f, 0.70f, 0.70f)[1], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.10f, 0.42f, 0.70f, 0.70f)[0], color = Color(0xFF7A5236))

    // sign board
    wallSign(cx, baseY, w, h, wallH, true, 0.62f, 0.92f, 0.34f, 0.64f, Color(0xFF6B3F2A), CityPalette.gold, t)

    // striped awning over display
    awning(cx, baseY, w, h, wallH, left = true, u0 = 0.06f, u1 = 0.60f, vTop = 0.70f, vDrop = 0.045f, colorA = Color(0xFFC25B3E), colorB = Color(0xFFF7E8CE), stripes = 6)

    // roof: terracotta pyramid with gold weathervane
    val roofH = tw * 0.30f
    pyramidRoof(cx, baseY, w, h, wallH, 1.06f, roofH, TERRACOTTA.lighten(0.1f), TERRACOTTA_SHADE, overhang = 1.14f)
    val vy = baseY - wallH - roofH
    polyStroke(Offset(cx, vy), Offset(cx, vy - tw * 0.20f), color = Color(0xFF7A5236), width = tw * 0.022f)
    val sway = sin(t * 2f + 1f) * tw * 0.025f
    poly(Offset(cx, vy - tw * 0.20f), Offset(cx + tw * 0.12f + sway, vy - tw * 0.16f), Offset(cx, vy - tw * 0.12f), color = CityPalette.gold)
    // chalkboard + flour sacks out front
    isoBox(cx - tw * 0.34f, baseY + tw * 0.10f, tw * 0.13f, tw * 0.065f, tw * 0.15f, Color(0xFF4A5568), Color(0xFF364052), Color(0xFF2A3242), outlineWidth = 0.6f)
    isoBox(cx - tw * 0.26f, baseY + tw * 0.14f, tw * 0.11f, tw * 0.055f, tw * 0.08f, Color(0xFFF0E6D2), Color(0xFFD9CDB4), Color(0xFFBFB297), outlineWidth = 0.6f)
    // warm window spill
    softGlow(Offset(cx - w * 0.20f, baseY - wallH * 0.36f), tw * 0.30f, WARM_WINDOW, 0.20f)
    if (connected) softGlow(Offset(cx, baseY - wallH - roofH * 0.5f), tw * 0.16f, CityPalette.gold, 0.12f)
}

internal fun DrawScope.drawCornerShopArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.84f)
    val baseY = cy + tw * 0.04f
    val w = tw * 0.62f
    val h = th * 0.62f
    val wallH = tw * (0.46f + 0.022f * level)
    val wallTop = Color(0xFFF2F4F7)
    val wallL = Color(0xFFE2E7EF)
    val wallR = Color(0xFFC5CEDC)
    val red = Color(0xFFD94F45)
    val cream = Color(0xFFF6EFE2)

    isoBox(cx, baseY, w, h, wallH, wallTop, wallL, wallR, outlineWidth = 1.0f)
    // base tiles
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0f, 0.09f, Color(0xFF5F748E))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0f, 0.09f, Color(0xFF4B5F78))

    // left wall: shop window + door
    wallPanel(cx, baseY, w, h, wallH, true, 0.08f, 0.58f, 0.10f, 0.64f, Color(0xFF3A4252))
    wallPanel(cx, baseY, w, h, wallH, true, 0.11f, 0.55f, 0.13f, 0.61f, Color(0xFFFFE59A))
    wallPanel(cx, baseY, w, h, wallH, true, 0.11f, 0.55f, 0.36f, 0.385f, Color(0xFF8A5B36))
    // goods on shelf
    for (i in 0 until 5) {
        val p = wallQuad(cx, baseY, w, h, 0f, wallH, true, 0.16f + i * 0.075f, 0.16f + i * 0.075f, 0.42f, 0.42f)[0]
        val col = listOf(Color(0xFFE85D5D), Color(0xFF4C8DE8), Color(0xFF52C41A), Color(0xFFF2B33D), Color(0xFFB57BFF))[i]
        drawRect(col, topLeft = Offset(p.x - tw * 0.022f, p.y - tw * 0.07f), size = Size(tw * 0.044f, tw * 0.065f))
        drawRect(col.lighten(0.3f), topLeft = Offset(p.x - tw * 0.022f, p.y - tw * 0.07f), size = Size(tw * 0.044f, tw * 0.018f))
    }
    doorOnWall(cx, baseY, w, h, wallH, true, 0.66f, 0.90f, Color(0xFF2F6FB0))
    // right wall: window + produce crates
    wallPanel(cx, baseY, w, h, wallH, false, 0.12f, 0.62f, 0.12f, 0.58f, Color(0xFF3A4252))
    wallPanel(cx, baseY, w, h, wallH, false, 0.15f, 0.59f, 0.15f, 0.55f, Color(0xFFFFDF8C))
    // promo poster
    wallPanel(cx, baseY, w, h, wallH, false, 0.72f, 0.90f, 0.16f, 0.48f, Color(0xFFD94F45))
    poly(wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.72f, 0.90f, 0.48f, 0.48f)[0], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.72f, 0.90f, 0.48f, 0.48f)[1], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.72f, 0.90f, 0.53f, 0.53f)[1], wallQuad(cx, baseY, w, h, 0f, wallH, false, 0.72f, 0.90f, 0.53f, 0.53f)[0], color = Color(0xFFF6EFE2))

    // awnings
    awning(cx, baseY, w, h, wallH, left = true, u0 = 0.05f, u1 = 0.62f, vTop = 0.68f, vDrop = 0.05f, colorA = red, colorB = cream, stripes = 7)
    awning(cx, baseY, w, h, wallH, left = false, u0 = 0.08f, u1 = 0.66f, vTop = 0.62f, vDrop = 0.05f, colorA = red, colorB = cream, stripes = 7)

    // roof slab + sign
    roofSlab(cx, baseY, w * 1.08f, h * 1.08f, wallH, Color(0xFFD8DEE8), tw * 0.055f)
    val roofTop = baseY - wallH - tw * 0.055f
    // rooftop sign panel
    poly(wallQuad(cx, roofTop, w * 0.7f, h * 0.7f, 0f, tw * 0.12f, true, 0.1f, 0.1f, 0f, 0f), Color(0xFFB33F38))
    wallSign(cx, roofTop + tw * 0.02f, w * 0.7f, h * 0.7f, tw * 0.02f, true, 0.07f, 0.56f, 0.36f, 0.95f, Color(0xFFD94F45), Color.White, t)
    isoBox(cx + w * 0.18f, roofTop, tw * 0.12f, tw * 0.06f, tw * 0.09f, Color(0xFFCAD2DE), Color(0xFFA9B3C2), Color(0xFF8D98A9), outlineWidth = 0.6f)

    // produce crates out front
    val crateCols = listOf(Color(0xFFE85D5D), Color(0xFFF2B33D), Color(0xFF52C41A), Color(0xFFF08A3C))
    for (i in 0 until 3) {
        val cxp = cx - tw * 0.34f + i * tw * 0.12f
        val cyp = baseY + tw * 0.15f - i * tw * 0.025f
        isoBox(cxp, cyp, tw * 0.13f, tw * 0.065f, tw * 0.075f, Color(0xFFC99A62), Color(0xFFA97A46), Color(0xFF8D6337), outlineWidth = 0.6f)
        for (k in 0 until 3) {
            drawCircle(crateCols[(i + k) % 4], radius = tw * 0.026f, center = Offset(cxp - tw * 0.035f + k * tw * 0.035f, cyp - tw * 0.085f - (k % 2) * tw * 0.012f))
        }
    }
    // small striped barrier / bollard
    isoBox(cx + w * 0.46f, baseY + tw * 0.10f, tw * 0.07f, tw * 0.035f, tw * 0.11f, CityPalette.gold, CityPalette.goldDeep, CityPalette.goldDeep.darken(0.2f), outlineWidth = 0.5f)
    softGlow(Offset(cx - w * 0.20f, baseY - wallH * 0.36f), tw * 0.26f, WARM_WINDOW, 0.16f)
    if (flip) {
        // 180° variant: extra bin at the other corner
        isoBox(cx + tw * 0.36f, baseY + tw * 0.12f, tw * 0.10f, tw * 0.05f, tw * 0.10f, Color(0xFF4FA85A), Color(0xFF3D8A49), Color(0xFF2F6E3B), outlineWidth = 0.6f)
    }
    if (connected) softGlow(Offset(cx, roofTop - tw * 0.10f), tw * 0.16f, CityPalette.gold, 0.12f)
}

internal fun DrawScope.drawCafeArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.86f)
    val baseY = cy + tw * 0.04f
    val w = tw * 0.58f
    val h = th * 0.58f
    val wallH = tw * (0.44f + 0.02f * level)
    val top = Color(0xFFF7EAD6)
    val leftC = Color(0xFFEAD8BE)
    val rightC = Color(0xFFCDB896)
    val teal = Color(0xFF2F8F86)
    val tealDark = Color(0xFF237069)

    isoBox(cx, baseY, w, h, wallH, top, leftC, rightC, outlineWidth = 1.0f)
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0f, 0.07f, Color(0xFF7A5236))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0f, 0.07f, Color(0xFF63412A))

    // bi-fold glass front on left wall
    for (i in 0 until 3) {
        windowOnWall(cx, baseY, w, h, wallH, true, 0.08f + i * 0.21f, 0.26f + i * 0.21f, 0.10f, 0.66f, lit = i != 1 || level >= 2)
    }
    // door on the right wall
    doorOnWall(cx, baseY, w, h, wallH, false, 0.56f, 0.80f, Color(0xFF2D6E67))
    windowOnWall(cx, baseY, w, h, wallH, false, 0.14f, 0.44f, 0.20f, 0.64f, true)

    // teal awning with cream stripe
    awning(cx, baseY, w, h, wallH, true, 0.05f, 0.70f, 0.72f, 0.055f, colorA = teal, colorB = Color(0xFFF3E7CF), stripes = 6)
    awning(cx, baseY, w, h, wallH, false, 0.50f, 0.92f, 0.74f, 0.05f, colorA = teal, colorB = Color(0xFFF3E7CF), stripes = 4)

    // roof slab + giant coffee cup sign on top
    roofSlab(cx, baseY, w * 1.08f, h * 1.08f, wallH, Color(0xFFD9C7A6), tw * 0.06f)
    val roofTop = baseY - wallH - tw * 0.06f
    // cup sign
    val cupX = cx - w * 0.10f
    val cupY = roofTop - tw * 0.02f
    val steam = 0.5f + 0.5f * sin(t * 1.8f + cx * 0.01f)
    poly(Offset(cupX - tw * 0.13f, cupY - tw * 0.17f), Offset(cupX + tw * 0.11f, cupY - tw * 0.17f), Offset(cupX + tw * 0.08f, cupY), Offset(cupX - tw * 0.10f, cupY), color = Color(0xFFFDF6EA))
    drawOval(Color(0xFFFDF6EA), topLeft = Offset(cupX - tw * 0.135f, cupY - tw * 0.205f), size = Size(tw * 0.25f, tw * 0.07f))
    drawOval(Color(0xFF6B4226), topLeft = Offset(cupX - tw * 0.105f, cupY - tw * 0.19f), size = Size(tw * 0.19f, tw * 0.045f))
    polyStroke(Offset(cupX + tw * 0.11f, cupY - tw * 0.13f), Offset(cupX + tw * 0.17f, cupY - tw * 0.09f), Offset(cupX + tw * 0.10f, cupY - tw * 0.035f), color = Color(0xFFFDF6EA), width = tw * 0.028f, cap = StrokeCap.Round)
    // steam wisps
    for (i in 0 until 2) {
        val sx = cupX - tw * 0.05f + i * tw * 0.075f
        val path = Path().apply {
            moveTo(sx, cupY - tw * 0.215f)
            quadraticBezierTo(sx + tw * 0.05f, cupY - tw * 0.27f, sx + tw * 0.005f, cupY - tw * 0.33f)
            quadraticBezierTo(sx - tw * 0.04f, cupY - tw * 0.38f - steam * tw * 0.02f, sx + tw * 0.02f, cupY - tw * 0.42f)
        }
        drawPath(path, Color.White.copy(alpha = 0.55f + 0.3f * steam), style = Stroke(width = tw * 0.022f, cap = StrokeCap.Round))
    }
    // small chimney/vent on the roof corner
    isoBox(cx + w * 0.26f, roofTop, tw * 0.11f, tw * 0.055f, tw * 0.12f, Color(0xFFD0B48C), Color(0xFFB89B74), Color(0xFF9C8160), outlineWidth = 0.6f)

    // outdoor seating: umbrella table with two chairs on the right/front
    val tableX = cx + w * 0.46f
    val tableY = baseY + tw * 0.16f
    groundShadow(tableX, tableY, tw * 0.42f, 0.2f)
    polyStroke(Offset(tableX, tableY), Offset(tableX, tableY - tw * 0.42f), color = Color(0xFF6B5A45), width = tw * 0.025f)
    drawOval(Color(0xFFF1E7D4), topLeft = Offset(tableX - tw * 0.13f, tableY - tw * 0.06f), size = Size(tw * 0.26f, tw * 0.11f))
    drawOval(Color(0xFFD8CAB0), topLeft = Offset(tableX - tw * 0.13f, tableY - tw * 0.05f), size = Size(tw * 0.26f, tw * 0.06f))
    // umbrella (teal with cream segments)
    val umTop = Offset(tableX, tableY - tw * 0.48f)
    val umW = tw * 0.46f
    val umH = tw * 0.20f
    for (i in 0 until 4) {
        val f0 = -1f + i * 0.5f
        val f1 = f0 + 0.5f
        val a = Offset(tableX + f0 * umW / 2f, umTop.y + umH * (1f - kotlin.math.abs(f0)) * 0.55f)
        val b = Offset(tableX + f1 * umW / 2f, umTop.y + umH * (1f - kotlin.math.abs(f1)) * 0.55f)
        // edge points of the umbrella rim (front side droops)
        val rimA = Offset(tableX + f0 * umW / 2f, umTop.y + umH * 0.55f + (1f - kotlin.math.abs(f0)) * umH * 0.15f)
        val rimB = Offset(tableX + f1 * umW / 2f, umTop.y + umH * 0.55f + (1f - kotlin.math.abs(f1)) * umH * 0.15f)
        poly(umTop, a, rimA, color = if (i % 2 == 0) teal else Color(0xFFF6EFE2))
        poly(umTop, rimA, rimB, b, color = if (i % 2 == 0) tealDark else Color(0xFFE0D5C0))
    }
    // cup on table
    drawRect(Color(0xFFFDF6EA), topLeft = Offset(tableX - tw * 0.03f, tableY - tw * 0.10f), size = Size(tw * 0.055f, tw * 0.055f))
    // chair silhouettes
    isoBox(tableX - tw * 0.16f, tableY + tw * 0.03f, tw * 0.07f, tw * 0.035f, tw * 0.10f, Color(0xFFB07A4C), Color(0xFF96633B), Color(0xFF7E5231), outlineWidth = 0.5f)
    isoBox(tableX + tw * 0.12f, tableY + tw * 0.06f, tw * 0.07f, tw * 0.035f, tw * 0.10f, Color(0xFFB07A4C), Color(0xFF96633B), Color(0xFF7E5231), outlineWidth = 0.5f)

    // string lights from roof corner to umbrella pole
    val a = Offset(cx - w * 0.40f, baseY - wallH * 0.78f)
    val b = Offset(tableX, tableY - tw * 0.36f)
    stringLights(a, b, 6, tw, t, 0.3f)
    // planter boxes
    foliage(cx - w * 0.36f, baseY + tw * 0.08f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    softGlow(Offset(cx - w * 0.12f, baseY - wallH * 0.38f), tw * 0.30f, WARM_WINDOW, 0.20f)
    if (connected) softGlow(Offset(cx, roofTop - tw * 0.15f), tw * 0.16f, CityPalette.gold, 0.10f)
}

internal fun DrawScope.drawOfficeArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.9f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.60f
    val h = th * 0.60f
    val floors = 3 + level
    val floorH = tw * 0.165f
    val wallH = floors * floorH
    val steel = Color(0xFF46587A)
    val steelDark = Color(0xFF33425F)
    val glassL = Color(0xFF6FA3DD)
    val glassR = Color(0xFF4E7DBD)
    val frame = Color(0xFFDCE6F5)
    val frameShade = Color(0xFFB3C3DC)

    // podium with revolving-door style entrance
    isoBox(cx, baseY, w * 1.14f, h * 1.14f, tw * 0.16f, Color(0xFFE4EAF3), frameShade, frameShade.darken(0.15f), outlineWidth = 0.9f)
    wallPanel(cx, baseY, w * 1.14f, h * 1.14f, tw * 0.16f, true, 0.26f, 0.74f, 0.0f, 0.86f, Color(0xFF2C3E5E))
    wallPanel(cx, baseY, w * 1.14f, h * 1.14f, tw * 0.16f, true, 0.31f, 0.69f, 0.02f, 0.76f, glassL.lighten(0.15f))
    wallPanel(cx, baseY, w * 1.14f, h * 1.14f, tw * 0.16f, true, 0.485f, 0.515f, 0.02f, 0.78f, frame)
    // canopy
    roofSlab(cx, baseY + tw * 0.03f, w * 1.30f, h * 0.62f, tw * 0.34f, Color(0xFF3B4B6B), tw * 0.045f)

    val bodyBase = baseY - tw * 0.09f
    isoBox(cx, bodyBase, w, h, wallH, Color(0xFF8FB6E4), glassL, glassR, outlineWidth = 1.0f)
    // glass curtain wall strips + spandrel bands
    for (side in 0..1) {
        val isLeft = side == 0
        for (f in 0 until floors) {
            val v0 = f / floors.toFloat()
            val v1 = (f + 0.62f) / floors.toFloat()
            // glass strip lighter
            wallPanel(cx, bodyBase, w, h, wallH, isLeft, 0.06f, 0.94f, v0 + 0.04f / floors, v1, if (isLeft) Color(0xFF9CC6F5) else Color(0xFF79A8E2))
            // lit panes
            for (c in 0 until 3) {
                val idx = f * 3 + c + side * 2
                if ((idx + level) % 4 != 0) {
                    val u0 = 0.10f + c * 0.28f
                    wallPanel(cx, bodyBase, w, h, wallH, isLeft, u0, u0 + 0.22f, v0 + 0.08f / floors, v1 - 0.02f / floors, WARM_WINDOW.copy(alpha = if (isLeft) 0.80f else 0.68f))
                }
            }
            // spandrel band (metal)
            val a = wallQuad(cx, bodyBase, w, h, 0f, wallH, isLeft, 0f, 1f, v1, v1)
            polyStroke(a[0], a[1], color = steel, width = tw * 0.03f)
        }
        for (i in 0..2) {
            val u = 0.05f + i * 0.45f
            val a = wallQuad(cx, bodyBase, w, h, 0f, wallH, isLeft, u, u, 0f, 1f)
            polyStroke(a[0], a[1], color = if (isLeft) frame else frameShade, width = tw * 0.03f)
        }
    }
    // roof
    val roofY = bodyBase - wallH
    isoBox(cx, roofY, w * 1.03f, h * 1.03f, tw * 0.07f, Color(0xFFE3EBF6), frameShade, frameShade.darken(0.18f), outlineWidth = 0.9f)
    // rooftop AC units + antenna mast
    isoBox(cx - w * 0.18f, roofY - tw * 0.07f, tw * 0.16f, tw * 0.08f, tw * 0.09f, Color(0xFFCAD5E5), Color(0xFF9FB0C8), Color(0xFF8395AF), outlineWidth = 0.6f)
    isoBox(cx + w * 0.16f, roofY - tw * 0.07f, tw * 0.12f, tw * 0.06f, tw * 0.07f, Color(0xFFCAD5E5), Color(0xFF9FB0C8), Color(0xFF8395AF), outlineWidth = 0.6f)
    polyStroke(Offset(cx, roofY - tw * 0.07f), Offset(cx, roofY - tw * 0.07f - tw * 0.32f), color = Color(0xFF9FB0C8), width = tw * 0.022f, cap = StrokeCap.Round)
    val blink = 0.4f + 0.6f * sin(t * 2.4f + cx * 0.02f)
    softGlow(Offset(cx, roofY - tw * 0.39f), tw * 0.12f, Color(0xFF8FE3FF), 0.45f * blink)
    drawCircle(Color(0xFFA9ECFF), radius = tw * 0.026f, center = Offset(cx, roofY - tw * 0.39f))
    // gold company emblem on the facade
    val e = wallQuad(cx, bodyBase, w, h, 0f, wallH, true, 0.5f, 0.5f, 0.98f, 0.98f)[0]
    val emblem = Offset(cx - w * 0.5f + w * 0.02f, bodyBase - tw * 0.10f)
    softGlow(Offset(cx - w * 0.25f, bodyBase - tw * 0.16f), tw * 0.18f, CityPalette.gold, 0.3f)
    drawCircle(CityPalette.gold, radius = tw * 0.05f, center = Offset(cx - w * 0.25f, bodyBase - tw * 0.155f))
    if (connected) softGlow(Offset(cx, bodyBase - wallH * 0.55f), tw * 0.26f, CityPalette.gold, 0.07f)
}

internal fun DrawScope.drawMallArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.94f)
    val baseY = cy + tw * 0.06f
    val w = tw * 0.74f
    val h = th * 0.74f
    val wallH = tw * (0.40f + 0.02f * level)
    val wallTop = Color(0xFFF1F3F7)
    val wallL = Color(0xFFE2E6EE)
    val wallR = Color(0xFFC6CEDA)

    isoBox(cx, baseY, w, h, wallH, wallTop, wallL, wallR, outlineWidth = 1.0f)
    // base
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0f, 0.08f, Color(0xFF4E5F7A))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0f, 0.08f, Color(0xFF3E4D64))

    // left wall: colorful storefront panels + glass entrance
    val panelCols = listOf(Color(0xFF4FA9E8), Color(0xFFF2B33D), Color(0xFFE85D7A))
    for (i in 0 until 3) {
        val u0 = 0.06f + i * 0.13f
        wallPanel(cx, baseY, w, h, wallH, true, u0, u0 + 0.10f, 0.12f, 0.62f, panelCols[i].copy(alpha = 0.85f))
        wallPanel(cx, baseY, w, h, wallH, true, u0 + 0.015f, u0 + 0.085f, 0.42f, 0.60f, WARM_WINDOW.copy(alpha = 0.9f))
    }
    // grand entrance on left wall (center-left)
    wallPanel(cx, baseY, w, h, wallH, true, 0.47f, 0.74f, 0.02f, 0.64f, CityPalette.gold)
    wallPanel(cx, baseY, w, h, wallH, true, 0.49f, 0.72f, 0.04f, 0.60f, Color(0xFF9FD2F5))
    wallPanel(cx, baseY, w, h, wallH, true, 0.49f, 0.72f, 0.04f, 0.60f, Color(0xFF72B8E8).copy(alpha = 0.55f))
    wallPanel(cx, baseY, w, h, wallH, true, 0.598f, 0.612f, 0.04f, 0.60f, CityPalette.goldDeep)
    // right wall: long lit window bands + big colored banner
    wallPanel(cx, baseY, w, h, wallH, false, 0.08f, 0.44f, 0.18f, 0.58f, WARM_WINDOW.copy(alpha = 0.85f))
    wallPanel(cx, baseY, w, h, wallH, false, 0.50f, 0.86f, 0.18f, 0.58f, Color(0xFF8ED0F2))
    wallPanel(cx, baseY, w, h, wallH, false, 0.60f, 0.80f, 0.20f, 0.56f, panelCols[2].copy(alpha = 0.75f))

    // roof: barrel-vault glass skylight dome
    roofSlab(cx, baseY, w * 1.06f, h * 1.06f, wallH, Color(0xFFD6DDE8), tw * 0.05f)
    val roofTop = baseY - wallH - tw * 0.05f
    val domeW = w * 0.70f
    val domeH = tw * 0.30f
    val domeCenter = Offset(cx, roofTop - tw * 0.01f)
    // dome body (half ellipse approximated by arc)
    drawArc(Color(0xFF7FB6E8), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(domeCenter.x - domeW / 2f, domeCenter.y - domeH), size = Size(domeW, domeH * 2f))
    drawArc(Color(0xFFA9D4F5).copy(alpha = 0.85f), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(domeCenter.x - domeW * 0.30f, domeCenter.y - domeH * 0.95f), size = Size(domeW * 0.34f, domeH * 1.2f))
    // ribs
    for (i in 1..4) {
        val f = i / 5f
        val rx = domeW * (0.5f - f * 0.5f)
        val path = Path().apply {
            moveTo(domeCenter.x - domeW / 2f + domeW * 0.0f + (domeW) * f, domeCenter.y)
            quadraticBezierTo(domeCenter.x + (domeW / 2f) * (0.3f + 0.6f * f) - domeW * f * 0.35f + domeW * f * 0.35f, domeCenter.y - domeH * (1.05f - 0.25f * kotlin.math.abs(f - 0.5f)), domeCenter.x - domeW / 2f + domeW * f, domeCenter.y)
        }
        // simpler vertical ribs at fixed fractions across the dome
        val x = domeCenter.x - domeW / 2f + domeW * f
        val heightAt = domeH * kotlin.math.sqrt((1f - (2f * f - 1f) * (2f * f - 1f)).coerceAtLeast(0f))
        polyStroke(Offset(x, domeCenter.y), Offset(x, domeCenter.y - heightAt), color = Color(0xFFE8F2FB).copy(alpha = 0.5f), width = tw * 0.018f)
        if (rx > 0f) Unit
    }
    drawArc(Color(0xFFDCE9F6), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(domeCenter.x - domeW / 2f, domeCenter.y - domeH), size = Size(domeW, domeH * 2f), style = Stroke(width = tw * 0.028f))
    // golden finial on top of the dome
    drawCircle(CityPalette.gold, radius = tw * 0.045f, center = Offset(domeCenter.x, domeCenter.y - domeH - tw * 0.01f))

    // flags on both front corners
    smallFlag(cx - w * 0.50f, baseY + tw * 0.02f, tw, tw * 0.46f, t, Color(0xFF2F9E6B), CityPalette.gold, 0.2f)
    smallFlag(cx + w * 0.50f, baseY - tw * 0.02f, tw, tw * 0.46f, t, Color(0xFF4FA9E8), Color.White, 1.6f)
    // planters in front of entrance
    foliage(cx - w * 0.34f, baseY + tw * 0.10f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx - w * 0.24f, baseY + tw * 0.13f, tw * 0.07f, Color(0xFF57B45F), Color(0xFF8ADB82))
    softGlow(Offset(cx - w * 0.12f, baseY - wallH * 0.30f), tw * 0.34f, WARM_WINDOW, 0.20f)
    if (connected) softGlow(Offset(cx, roofTop - tw * 0.2f), tw * 0.2f, CityPalette.gold, 0.12f)
}

internal fun DrawScope.drawHotelArt(
    cx: Float, cy: Float, tw: Float, th: Float, t: Float, level: Int, flip: Boolean, connected: Boolean
) {
    buildingShadow(cx, cy, tw, 0.88f)
    val baseY = cy + tw * 0.05f
    val w = tw * 0.58f
    val h = th * 0.58f
    val floors = 5 + level
    val floorH = tw * 0.16f
    val wallH = floors * floorH
    val wallTop = Color(0xFFF4EEE2)
    val wallL = Color(0xFFE8DFCE)
    val wallR = Color(0xFFC9BCA5)
    val gold = CityPalette.gold
    val goldDeep = CityPalette.goldDeep

    isoBox(cx, baseY, w, h, wallH, wallTop, wallL, wallR, outlineWidth = 1.0f)
    // stone base + gold band
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0f, 0.045f, Color(0xFF7A6A55))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0f, 0.045f, Color(0xFF655744))
    wallPanel(cx, baseY, w, h, wallH, true, 0f, 1f, 0.315f, 0.335f, gold.copy(alpha = 0.8f))
    wallPanel(cx, baseY, w, h, wallH, false, 0f, 1f, 0.315f, 0.335f, goldDeep.copy(alpha = 0.8f))

    val lit = { c: Int, r: Int -> (c * 3 + r * 5 + level + (if (flip) 2 else 0)) % 5 != 0 }
    // ground floor: grand entrance
    wallPanel(cx, baseY, w, h, wallH, true, 0.22f, 0.62f, 0.0f, 0.30f, Color(0xFF4A3A2A))
    wallPanel(cx, baseY, w, h, wallH, true, 0.25f, 0.59f, 0.0f, 0.27f, WARM_WINDOW)
    roofSlab(cx - w * 0.08f, baseY + tw * 0.06f, w * 0.66f, h * 0.50f, tw * 0.33f, goldDeep, tw * 0.035f)
    // canopy columns
    polyStroke(Offset(cx - w * 0.36f, baseY - tw * 0.30f), Offset(cx - w * 0.40f, baseY + tw * 0.07f), color = Color(0xFFD9CDB8), width = tw * 0.03f)
    polyStroke(Offset(cx + w * 0.10f, baseY - tw * 0.36f), Offset(cx + w * 0.08f, baseY + tw * 0.01f), color = Color(0xFFC2B49E), width = tw * 0.03f)
    // windows
    for (f in 0 until floors) {
        val v0 = f / floors.toFloat() + 0.045f
        val v1 = (f + 0.66f) / floors.toFloat()
        if (f == 0) {
            windowRow(cx, baseY, w, h, wallH, false, 2, v0, v1, 0.10f, 0.90f) { lit(it, 0) }
            windowOnWall(cx, baseY, w, h, wallH, true, 0.72f, 0.92f, v0, v1, lit(1, 0))
        } else {
            windowRow(cx, baseY, w, h, wallH, true, 3, v0, v1, 0.08f, 0.92f) { lit(it, f) }
            windowRow(cx, baseY, w, h, wallH, false, 3, v0, v1, 0.08f, 0.92f) { lit(it + 1, f) }
        }
    }
    // top gold cornice
    isoBox(cx, baseY - wallH, w * 1.08f, h * 1.08f, tw * 0.07f, Color(0xFFFFE29A), gold, goldDeep, outlineWidth = 0.9f)
    val roofTop = baseY - wallH - tw * 0.07f
    // rooftop glowing sign frame + star
    polyStroke(Offset(cx - w * 0.28f, roofTop), Offset(cx - w * 0.28f, roofTop - tw * 0.26f), color = goldDeep, width = tw * 0.03f)
    polyStroke(Offset(cx + w * 0.10f, roofTop), Offset(cx + w * 0.10f, roofTop - tw * 0.26f), color = goldDeep, width = tw * 0.03f)
    val signGlow = 0.65f + 0.35f * sin(t * 2f + cx * 0.02f)
    softGlow(Offset(cx - w * 0.09f, roofTop - tw * 0.19f), tw * 0.34f, Color(0xFFFFE08A), 0.36f * signGlow)
    drawStar(Offset(cx - w * 0.09f, roofTop - tw * 0.19f), tw * 0.10f, gold, 5)
    // rooftop plunge pool glow + palm
    drawOval(Color(0xFF4FB1E8), topLeft = Offset(cx + w * 0.16f, roofTop - tw * 0.05f), size = Size(w * 0.44f, tw * 0.07f))
    drawOval(Color(0xFF9ADCF7).copy(alpha = 0.7f), topLeft = Offset(cx + w * 0.22f, roofTop - tw * 0.045f), size = Size(w * 0.24f, tw * 0.03f))
    // two small terrace palms
    for (i in 0 until 2) {
        val px = cx + w * (0.20f + i * 0.26f)
        val py = roofTop - tw * 0.02f
        polyStroke(Offset(px, py), Offset(px + sin(t * 1.2f + i) * tw * 0.03f, py - tw * 0.16f), color = Color(0xFF8E6742), width = tw * 0.028f, cap = StrokeCap.Round)
        for (k in 0 until 4) {
            val ang = -PI.toFloat() * 0.5f + (k - 1.5f) * 0.6f
            polyStroke(Offset(px, py - tw * 0.16f), Offset(px + kotlin.math.cos(ang) * tw * 0.13f, py - tw * 0.16f + kotlin.math.sin(ang) * tw * 0.11f), color = if (k % 2 == 0) Color(0xFF3E9B57) else Color(0xFF2F8449), width = tw * 0.036f, cap = StrokeCap.Round)
        }
    }
    // red carpet at entrance
    groundStrip(Offset(cx - w * 0.10f, baseY + tw * 0.14f), Offset(cx - w * 0.30f, baseY + tw * 0.27f), tw * 0.12f, Color(0xFFB33F4A))
    groundStrip(Offset(cx - w * 0.10f, baseY + tw * 0.14f), Offset(cx - w * 0.30f, baseY + tw * 0.27f), tw * 0.035f, gold.copy(alpha = 0.7f))
    // potted plants by the entrance
    foliage(cx - w * 0.54f, baseY + tw * 0.11f, tw * 0.075f, Color(0xFF4FA85A), Color(0xFF7BD17A))
    foliage(cx + w * 0.44f, baseY + tw * 0.12f, tw * 0.065f, Color(0xFF3F9B55), Color(0xFF6FC779))
    softGlow(Offset(cx - w * 0.12f, baseY - wallH * 0.18f), tw * 0.36f, WARM_WINDOW, 0.22f)
    if (connected) softGlow(Offset(cx, baseY - wallH * 0.70f), tw * 0.26f, gold, 0.08f)
}

/** Five-point star polygon. */
internal fun DrawScope.drawStar(center: Offset, radius: Float, color: Color, points: Int = 5) {
    val path = Path()
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val ang = -PI.toFloat() / 2f + i * PI.toFloat() / points
        val x = center.x + kotlin.math.cos(ang) * r
        val y = center.y + kotlin.math.sin(ang) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}
