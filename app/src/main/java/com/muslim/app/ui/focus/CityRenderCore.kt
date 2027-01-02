package com.muslim.app.ui.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.muslim.app.data.CityItemEntity
import com.muslim.app.focus.CityCatalog
import com.muslim.app.focus.CityItemDef
import com.muslim.app.focus.FocusRewards
import com.muslim.app.focus.VisualKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Projection between the 8x8 isometric grid and canvas pixels. */
data class IsoProjection(val originX: Float, val originY: Float, val tileW: Float) {
    val tileH: Float get() = tileW / 2f

    fun center(gx: Int, gy: Int): Offset = Offset(
        originX + (gx - gy) * tileW / 2f,
        originY + (gx + gy) * tileH / 2f
    )

    fun center(gx: Float, gy: Float): Offset = Offset(
        originX + (gx - gy) * tileW / 2f,
        originY + (gx + gy) * tileH / 2f
    )

    fun tileFromScreen(pos: Offset): Pair<Int, Int>? {
        val a = (pos.x - originX) / (tileW / 2f)
        val b = (pos.y - originY) / (tileH / 2f)
        val gx = (a + b) / 2f
        val gy = (b - a) / 2f
        val ix = floor(gx).toInt()
        val iy = floor(gy).toInt()
        return if (ix in 0 until CityCatalog.GRID_SIZE && iy in 0 until CityCatalog.GRID_SIZE) ix to iy else null
    }

    companion object {
        fun forCanvas(width: Float, height: Float): IsoProjection {
            val tileW = minOf(width * 0.108f, height * 0.094f).coerceAtLeast(8f)
            return IsoProjection(originX = width / 2f, originY = height * 0.345f, tileW = tileW)
        }
    }
}

/** Sparkle / placement effect anchored to a tile. */
data class CityEffect(
    val id: Long,
    val x: Int,
    val y: Int,
    val startAt: Long,
    val color: Color = Color(0xFFF6C453),
    val kind: String = "sparkle"
)

object CityPalette {
    val grassLight = Color(0xFF8AD46E)
    val grass = Color(0xFF7BC964)
    val grassDark = Color(0xFF66B557)
    val grassEdgeLeft = Color(0xFF4C9A4F)
    val grassEdgeRight = Color(0xFF3D8546)
    val rockLeft = Color(0xFF7A6350)
    val rockRight = Color(0xFF5C4A3D)
    val rockDeep = Color(0xFF43362E)
    val road = Color(0xFF454E61)
    val roadEdge = Color(0xFF5A6478)
    val roadLine = Color(0xFFF3C969)
    val stone = Color(0xFFD9CFBD)
    val stoneDark = Color(0xFFC0B39D)
    val water = Color(0xFF4FB1E8)
    val waterLight = Color(0xFF8ED6F7)
    val gold = Color(0xFFF6C453)
    val goldDeep = Color(0xFFD99A2B)
    val cream = Color(0xFFF3E7CF)
    val creamShade = Color(0xFFE2D2B4)
    val terracotta = Color(0xFFDD7355)
    val terracottaShade = Color(0xFFC25E44)
    val teal = Color(0xFF34A99C)
    val tealDark = Color(0xFF27877E)
    val windowLit = Color(0xFFFFE08A)
    val windowDark = Color(0xFF8FB3DE)
    val outline = Color(0x33000000)
}

// ----------------------------------------------------------------------------
// Low level primitives
// ----------------------------------------------------------------------------

private fun DrawScope.drawPolyPath(pts: List<Offset>, color: Color) {
    if (pts.size < 3) return
    val path = Path()
    path.moveTo(pts[0].x, pts[0].y)
    for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
    path.close()
    drawPath(path, color)
}

fun DrawScope.poly(a: Offset, b: Offset, c: Offset, color: Color) =
    drawPolyPath(listOf(a, b, c), color)
fun DrawScope.poly(a: Offset, b: Offset, c: Offset, d: Offset, color: Color) =
    drawPolyPath(listOf(a, b, c, d), color)
fun DrawScope.poly(a: Offset, b: Offset, c: Offset, d: Offset, e: Offset, color: Color) =
    drawPolyPath(listOf(a, b, c, d, e), color)
fun DrawScope.poly(a: Offset, b: Offset, c: Offset, d: Offset, e: Offset, f: Offset, color: Color) =
    drawPolyPath(listOf(a, b, c, d, e, f), color)
fun DrawScope.poly(a: Offset, b: Offset, c: Offset, d: Offset, e: Offset, f: Offset, g: Offset, color: Color) =
    drawPolyPath(listOf(a, b, c, d, e, f, g), color)
fun DrawScope.poly(pts: Array<Offset>, color: Color) = drawPolyPath(pts.toList(), color)
fun DrawScope.poly(pts: List<Offset>, color: Color) = drawPolyPath(pts, color)

private fun DrawScope.drawPolyLine(pts: List<Offset>, color: Color, width: Float, cap: StrokeCap) {
    if (pts.size < 2) return
    val path = Path()
    path.moveTo(pts[0].x, pts[0].y)
    for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
    drawPath(path, color, style = Stroke(width = width, cap = cap, join = androidx.compose.ui.graphics.StrokeJoin.Round))
}

fun DrawScope.polyStroke(a: Offset, b: Offset, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(listOf(a, b), color, width, cap)
fun DrawScope.polyStroke(a: Offset, b: Offset, c: Offset, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(listOf(a, b, c), color, width, cap)
fun DrawScope.polyStroke(a: Offset, b: Offset, c: Offset, d: Offset, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(listOf(a, b, c, d), color, width, cap)
fun DrawScope.polyStroke(a: Offset, b: Offset, c: Offset, d: Offset, e: Offset, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(listOf(a, b, c, d, e), color, width, cap)
fun DrawScope.polyStroke(pts: Array<Offset>, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(pts.toList(), color, width, cap)
fun DrawScope.polyStroke(pts: List<Offset>, color: Color, width: Float, cap: StrokeCap = StrokeCap.Round) =
    drawPolyLine(pts, color, width, cap)

/** Vertical ellipse shadow on the ground. */
fun DrawScope.groundShadow(cx: Float, cy: Float, tileW: Float, alpha: Float = 0.20f) {
    drawOval(
        color = Color(0x00000000).copy(alpha = alpha),
        topLeft = Offset(cx - tileW * 0.42f, cy - tileW * 0.11f),
        size = Size(tileW * 0.84f, tileW * 0.30f)
    )
}

/**
 * Draws an isometric cuboid whose base diamond is centred at (cx, cy) with footprint width [w]
 * and height [h], extruded upward by [height].
 */
fun DrawScope.isoBox(
    cx: Float, cy: Float, w: Float, h: Float, height: Float,
    top: Color, left: Color, right: Color,
    outlineColor: Color = CityPalette.outline,
    outlineWidth: Float = 1.1f
) {
    val l = Offset(cx - w / 2f, cy)
    val b = Offset(cx, cy + h / 2f)
    val r = Offset(cx + w / 2f, cy)
    val t = Offset(cx, cy - h / 2f)
    val lt = Offset(l.x, l.y - height)
    val bt = Offset(b.x, b.y - height)
    val rt = Offset(r.x, r.y - height)
    val tt = Offset(t.x, t.y - height)
    poly(l, lt, bt, b, color = left)
    poly(b, bt, rt, r, color = right)
    poly(tt, rt, bt, lt, color = top)
    if (outlineWidth > 0f) {
        polyStroke(l, lt, tt, rt, r, color = outlineColor, width = outlineWidth)
        polyStroke(l, b, r, color = outlineColor, width = outlineWidth)
        polyStroke(l, lt, bt, rt, color = outlineColor.copy(alpha = outlineColor.alpha * 0.6f), width = outlineWidth * 0.8f)
        polyStroke(b, bt, color = outlineColor.copy(alpha = outlineColor.alpha * 0.6f), width = outlineWidth * 0.8f)
    }
}

/** Points of a quad on a box wall. [u] runs from the outer edge (0) to the front corner (1), [v] up. */
fun wallQuad(cx: Float, cy: Float, w: Float, h: Float, baseHeight: Float, totalHeight: Float, left: Boolean, u0: Float, u1: Float, v0: Float, v1: Float): Array<Offset> {
    fun point(u: Float, v: Float): Offset {
        val x = if (left) cx - w / 2f + u * w / 2f else cx + w / 2f - u * w / 2f
        val edgeY = cy + u * h / 2f
        return Offset(x, edgeY - baseHeight - v * totalHeight)
    }
    return arrayOf(point(u0, v0), point(u1, v0), point(u1, v1), point(u0, v1))
}

fun DrawScope.wallPanel(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    u0: Float, u1: Float, v0: Float, v1: Float, color: Color
) {
    val q = wallQuad(cx, cy, w, h, 0f, wallH, left, u0, u1, v0, v1)
    poly(q, color = color)
}

/** Window with warm light (or dark glass) plus frame. */
fun DrawScope.windowOnWall(
    cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean,
    u0: Float, u1: Float, v0: Float, v1: Float, lit: Boolean, scale: Float = 1f
) {
    val frame = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 - 0.02f, u1 + 0.02f, v0 - 0.03f, v1 + 0.03f)
    poly(frame, color = Color(0xFF3A3142).copy(alpha = 0.75f))
    val glass = wallQuad(cx, cy, w, h, 0f, wallH, left, u0, u1, v0, v1)
    val color = if (lit) CityPalette.windowLit else CityPalette.windowDark
    poly(glass, color = color)
    if (lit) {
        // soft highlight stripe
        val shine = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 + 0.015f, u0 + (u1 - u0) * 0.4f, v0 + 0.02f, v1 - 0.02f)
        poly(shine, color = Color.White.copy(alpha = 0.28f))
    }
    val mid = wallQuad(cx, cy, w, h, 0f, wallH, left, (u0 + u1) / 2f - 0.008f, (u0 + u1) / 2f + 0.008f, v0, v1)
    poly(mid, color = Color(0xFF3A3142).copy(alpha = 0.45f * scale))
}

/** Door on a wall face. */
fun DrawScope.doorOnWall(cx: Float, cy: Float, w: Float, h: Float, wallH: Float, left: Boolean, u0: Float, u1: Float, color: Color = Color(0xFF6B4630)) {
    val q = wallQuad(cx, cy, w, h, 0f, wallH, left, u0, u1, 0f, 0.42f)
    poly(q, color = color)
    val inner = wallQuad(cx, cy, w, h, 0f, wallH, left, u0 + 0.035f, u1 - 0.035f, 0.04f, 0.37f)
    poly(inner, color = color.copy(alpha = 0.75f))
    // knob
    val p = wallQuad(cx, cy, w, h, 0f, wallH, left, (u0 + u1) / 2f, (u0 + u1) / 2f, 0.2f, 0.2f)[0]
    drawCircle(CityPalette.gold, radius = w * 0.018f + 0.8f, center = Offset(p.x + if (left) -2.2f else 2.2f, p.y))
}

/** Pyramid (4 sided) roof with only the two front faces visible. */
fun DrawScope.pyramidRoof(
    cx: Float, cy: Float, w: Float, h: Float, baseHeight: Float, footprintScale: Float, roofH: Float,
    leftColor: Color, rightColor: Color, overhang: Float = 1.14f
) {
    val rw = w * footprintScale * overhang
    val rh = h * footprintScale * overhang
    val baseY = cy - baseHeight
    val lt = Offset(cx - rw / 2f, baseY)
    val bt = Offset(cx, baseY + rh / 2f)
    val rt = Offset(cx + rw / 2f, baseY)
    val tt = Offset(cx, baseY - rh / 2f)
    val apex = Offset(cx, baseY - roofH)
    poly(lt, bt, apex, color = leftColor)
    poly(bt, rt, apex, color = rightColor)
    polyStroke(lt, apex, color = Color(0x33000000), width = 1f)
    polyStroke(bt, apex, color = Color(0x33000000), width = 1f)
    polyStroke(lt, bt, rt, tt, color = Color(0x26000000), width = 1f)
    // ridge highlight
    polyStroke(tt, apex, color = Color.White.copy(alpha = 0.14f), width = 1.4f)
}

/** Gable roof along the front-right axis. */
fun DrawScope.gableRoof(
    cx: Float, cy: Float, w: Float, h: Float, baseHeight: Float, roofH: Float,
    leftColor: Color, rightColor: Color, overhang: Float = 1.12f
) {
    val rw = w * overhang
    val rh = h * overhang
    val baseY = cy - baseHeight
    val l = Offset(cx - rw / 2f, baseY)
    val b = Offset(cx, baseY + rh / 2f)
    val r = Offset(cx + rw / 2f, baseY)
    val t = Offset(cx, baseY - rh / 2f)
    val ridgeBack = Offset(cx - rw / 4f, baseY - rh / 4f - roofH)
    val ridgeFront = Offset(cx + rw / 4f, baseY + rh / 4f - roofH)
    // left slope
    poly(l, ridgeBack, ridgeFront, b, color = leftColor)
    // right slope
    poly(b, ridgeFront, ridgeBack, r, color = rightColor)
    // back gable
    poly(t, ridgeBack, r, color = rightColor.copy(alpha = 0.92f))
    polyStroke(l, ridgeBack, ridgeFront, b, color = Color(0x33000000), width = 1f)
    polyStroke(b, ridgeFront, ridgeBack, r, color = Color(0x33000000), width = 1f)
    polyStroke(ridgeBack, ridgeFront, color = Color.White.copy(alpha = 0.18f), width = 1.6f)
}

fun DrawScope.softGlow(center: Offset, radius: Float, color: Color, alpha: Float = 0.5f) {
    if (radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.35f), color.copy(alpha = 0f)),
            center = center, radius = radius
        ),
        radius = radius,
        center = center
    )
}

/** Deterministic pseudo random in [0,1) from integer seeds. */
fun seeded(seed: Int): Float {
    var x = seed
    x = (x xor 61) xor (x ushr 16)
    x += x shl 3
    x = x xor (x ushr 4)
    x *= 0x27d4eb2d
    x = x xor (x ushr 15)
    return ((x and 0x7fffffff).toFloat() / 0x7fffffff.toFloat())
}

private fun hash(gx: Int, gy: Int, salt: Int): Int = gx * 73856093 xor gy * 19349663 xor salt * 83492791

// ----------------------------------------------------------------------------
// Composable city world
// ----------------------------------------------------------------------------

@Composable
fun CityWorldCanvas(
    items: List<CityItemEntity>,
    stage: Int,
    cityLevel: Int,
    selectedId: Long?,
    placingDef: CityItemDef?,
    placingLevel: Int,
    placingRotation: Int,
    placingExistingId: Long?,
    ghostTile: Pair<Int, Int>?,
    darkBackdrop: Boolean,
    effects: List<CityEffect>,
    onTileTap: (Int, Int) -> Unit,
    onItemTap: (CityItemEntity) -> Unit,
    onBackgroundTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanosCompat()
        while (true) {
            val now = withFrameNanosCompat()
            time.floatValue = (now - start) / 1_000_000_000f
        }
    }
    val itemsState = rememberUpdatedState(items)
    val selectedState = rememberUpdatedState(selectedId)
    val placingState = rememberUpdatedState(placingDef)
    val placingExistingState = rememberUpdatedState(placingExistingId)
    val onTileState = rememberUpdatedState(onTileTap)
    val onItemState = rememberUpdatedState(onItemTap)
    val onBackgroundState = rememberUpdatedState(onBackgroundTap)

    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { pos ->
                val proj = IsoProjection.forCanvas(size.width.toFloat(), size.height.toFloat())
                val placing = placingState.value
                if (placing != null) {
                    val tile = proj.tileFromScreen(pos)
                    if (tile != null) onTileState.value(tile.first, tile.second)
                    return@detectTapGestures
                }
                val placed = itemsState.value.filter { it.isPlaced }
                // 1) tall items first, front-most first
                val tallHits = placed
                    .filter { CityCatalog.item(it.itemId)?.let { def -> def.visual !in FLAT_KINDS } == true }
                    .sortedWith(compareByDescending<CityItemEntity> { it.gridX + it.gridY }.thenByDescending { it.gridX })
                for (item in tallHits) {
                    val def = CityCatalog.item(item.itemId) ?: continue
                    val c = proj.center(item.gridX, item.gridY)
                    val halfW = proj.tileW * 0.40f
                    val top = c.y - proj.tileH * 0.55f - def.heightTiles * proj.tileW * 0.88f
                    val bottom = c.y + proj.tileH * 0.55f
                    if (pos.x in (c.x - halfW)..(c.x + halfW) && pos.y in top..bottom) {
                        onItemState.value(item)
                        return@detectTapGestures
                    }
                }
                // 2) flat items / tile lookup
                val tile = proj.tileFromScreen(pos)
                if (tile != null) {
                    val hit = placed.firstOrNull { it.gridX == tile.first && it.gridY == tile.second }
                    if (hit != null) {
                        onItemState.value(hit)
                        return@detectTapGestures
                    }
                }
                onBackgroundState.value()
            }
        }
    ) {
        val proj = IsoProjection.forCanvas(size.width, size.height)
        val t = time.floatValue
        drawBackdrop(proj, size.width, size.height, stage, darkBackdrop, t)
        val placed = items.filter { it.isPlaced }
        val occupied = placed.associateBy { it.gridX to it.gridY }
        val roadTiles = placed.filter { CityCatalog.item(it.itemId)?.visual == VisualKind.ROAD }.map { it.gridX to it.gridY }.toSet()
        val placingActive = placingDef != null
        drawIsland(proj, occupied, roadTiles, stage, t)

        // placement highlights
        if (placingActive) {
            for (gy in 0 until CityCatalog.GRID_SIZE) {
                for (gx in 0 until CityCatalog.GRID_SIZE) {
                    val free = FocusRewards.canPlaceAt(placed, gx, gy, ignoreId = placingExistingState.value)
                    val pulse = 0.10f + 0.10f * (0.5f + 0.5f * sin(t * 4f + (gx + gy) * 0.6f))
                    drawTileDiamond(
                        proj.center(gx, gy), proj.tileW, proj.tileH,
                        if (free) Color(0xFF8EF0B0).copy(alpha = if (ghostTile == (gx to gy)) 0.55f else pulse) else Color(0xFFFF6B6B).copy(alpha = 0.07f)
                    )
                }
            }
        }

        // selection tile ring
        selectedId?.let { id ->
            placed.firstOrNull { it.id == id }?.let { item ->
                val c = proj.center(item.gridX, item.gridY)
                val pulse = 0.55f + 0.35f * (0.5f + 0.5f * sin(t * 5f))
                drawTileOutline(c, proj.tileW * 1.02f, proj.tileH * 1.02f, CityPalette.gold.copy(alpha = pulse), proj.tileW * 0.055f)
            }
        }

        // depth sorted objects: flat tiles + buildings + moving cars interleaved by depth
        val renderList = placed
            .filter { it.id != placingExistingId }
            .sortedWith(compareBy<CityItemEntity> { it.gridX + it.gridY }.thenBy { it.gridX })
        val cars = buildCars(roadTiles, t)
        var carIndex = 0
        fun flushCarsBefore(depthLimit: Float) {
            while (carIndex < cars.size && cars[carIndex].depth <= depthLimit) {
                drawMovingCar(cars[carIndex], proj)
                carIndex++
            }
        }
        for (item in renderList) {
            flushCarsBefore((item.gridX + item.gridY + 0.01f))
            val def = CityCatalog.item(item.itemId) ?: continue
            val c = proj.center(item.gridX, item.gridY)
            if (def.visual == VisualKind.ROAD || def.visual == VisualKind.PLAZA) {
                drawFlatItem(item, def, c, proj.tileW, proj.tileH, roadTiles, t)
            } else {
                drawCityItem(item, def, item.level.coerceIn(1, def.maxLevel), c.x, c.y, proj.tileW, proj.tileH, t, connected = false, rotation = item.rotation, alpha = 1f)
            }
        }
        flushCarsBefore(Float.MAX_VALUE)

        // ghost preview while placing / moving
        if (placingDef != null) {
            val tile = ghostTile ?: FocusRewards.nextFreeTile(placed)?.let { it }
            if (tile != null) {
                val valid = FocusRewards.canPlaceAt(placed, tile.first, tile.second, ignoreId = placingExistingState.value)
                val c = proj.center(tile.first, tile.second)
                val bob = sin(t * 3f) * proj.tileW * 0.03f
                drawCityItem(
                    CityItemEntity(itemId = placingDef.id, gridX = tile.first, gridY = tile.second, level = placingLevel, rotation = placingRotation),
                    placingDef, placingLevel, c.x, c.y + bob, proj.tileW, proj.tileH, t, connected = false,
                    rotation = placingRotation, alpha = if (valid) 0.82f else 0.35f
                )
                if (!valid) {
                    drawTileOutline(c, proj.tileW, proj.tileH, Color(0xFFFF6B6B).copy(alpha = 0.7f), proj.tileW * 0.05f)
                }
            }
        }

        // sparkle effects
        val nowMs = System.currentTimeMillis()
        for (effect in effects) {
            val age = (nowMs - effect.startAt) / 1000f
            if (age in 0f..1.1f) drawEffect(proj, effect, age)
        }

        // ambient foreground: butterflies & fireflies
        drawAmbient(proj, stage, darkBackdrop, t, size.width, size.height)
    }
}

private suspend fun withFrameNanosCompat(): Long = androidx.compose.runtime.withFrameNanos { it }

private val FLAT_KINDS = setOf(VisualKind.ROAD, VisualKind.PLAZA)

/** A car driving along a connected road chain, in grid coordinates (fractional). */
private data class MovingCar(
    val gx: Float,
    val gy: Float,
    val dirX: Float,
    val dirY: Float,
    val colorIndex: Int,
    val depth: Float
)

/**
 * Builds deterministic cars along the largest path of each road component. Each component is
 * walked with a DFS that prefers unvisited neighbours so consecutive tiles are always adjacent.
 */
private fun buildCars(roadTiles: Set<Pair<Int, Int>>, time: Float): List<MovingCar> {
    if (roadTiles.size < 2) return emptyList()
    val visited = mutableSetOf<Pair<Int, Int>>()
    val result = mutableListOf<MovingCar>()
    var carSeed = 0
    for (tile in roadTiles.sortedWith(compareBy<Pair<Int, Int>> { it.first + it.second }.thenBy { it.first })) {
        if (tile in visited) continue
        val component = mutableListOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(tile)
        visited.add(tile)
        while (queue.isNotEmpty()) {
            val (x, y) = queue.removeFirst()
            component.add(x to y)
            for (n in listOf(x + 1 to y, x - 1 to y, x to y + 1, x to y - 1)) {
                if (n in roadTiles && visited.add(n)) queue.add(n)
            }
        }
        if (component.size < 2) continue
        val ordered = roadPath(component)
        if (ordered.size < 2) continue
        val carCount = min(3, max(1, ordered.size / 2))
        val segmentCount = ordered.size - 1
        for (i in 0 until carCount) {
            val speed = 0.13f + 0.045f * i
            val phase = (time * speed + i * 0.41f + carSeed * 0.17f) % 2f
            val forward = phase < 1f
            val p = if (forward) phase else 2f - phase
            val scaled = p.coerceIn(0f, 0.9999f) * segmentCount
            val index = scaled.toInt().coerceIn(0, segmentCount - 1)
            val frac = scaled - index
            val a = ordered[index]
            val b = ordered[index + 1]
            val dx = (b.first - a.first).toFloat() * (if (forward) 1f else -1f)
            val dy = (b.second - a.second).toFloat() * (if (forward) 1f else -1f)
            val fx = a.first + (b.first - a.first) * frac
            val fy = a.second + (b.second - a.second) * frac
            // small lateral offset so opposite-direction cars use separate "lanes"
            val lane = 0.13f
            val perpX = -dy * lane
            val perpY = dx * lane
            result.add(MovingCar(fx + perpX, fy + perpY, dx, dy, (carSeed + i) % 4, fx + fy + perpX + perpY + 0.05f))
        }
        carSeed += 7
    }
    return result.sortedBy { it.depth }
}

/** Depth-first walk of a connected tile set producing a chain of adjacent tiles. */
private fun roadPath(component: List<Pair<Int, Int>>): List<Pair<Int, Int>> {
    val remaining = component.toMutableSet()
    val start = component.minWithOrNull(compareBy<Pair<Int, Int>> { it.first + it.second }.thenBy { it.first }) ?: return emptyList()
    val path = mutableListOf(start)
    remaining.remove(start)
    var current = start
    while (true) {
        val last = path.lastOrNull()
        val next = listOf(
            current.first + 1 to current.second,
            current.first to current.second + 1,
            current.first - 1 to current.second,
            current.first to current.second - 1
        ).firstOrNull { it in remaining && it != last }
        if (next == null) break
        remaining.remove(next)
        path.add(next)
        current = next
    }
    return path
}

private fun DrawScope.drawMovingCar(car: MovingCar, proj: IsoProjection) {
    val c = proj.center(car.gx + 0.5f, car.gy + 0.5f)
    val tw = proj.tileW
    val colors = listOf(Color(0xFFE85D5D), Color(0xFF4C8DE8), Color(0xFFF2B33D), Color(0xFF52C41A))
    val body = colors[car.colorIndex % colors.size]
    groundShadow(c.x, c.y + tw * 0.06f, tw * 0.42f, 0.25f)
    isoBox(
        c.x, c.y, tw * 0.30f, tw * 0.15f, tw * 0.13f,
        body.lighten(0.20f), body.darken(0.12f), body.darken(0.28f), outlineWidth = 0.9f
    )
    // cabin
    isoBox(
        c.x, c.y - tw * 0.115f, tw * 0.18f, tw * 0.09f, tw * 0.085f,
        Color(0xFFDCEBFF), Color(0xFF9FC1EA), Color(0xFF86ACD9), outlineWidth = 0.8f
    )
    // headlights on the leading side
    val lead = if (car.dirX > 0f || car.dirY > 0f) 1f else -1f
    drawCircle(Color(0xFFFFF3B0), radius = tw * 0.02f + 0.8f, center = Offset(c.x + lead * tw * 0.09f, c.y + tw * 0.03f))
    drawCircle(Color(0xFFFFF3B0).copy(alpha = 0.85f), radius = tw * 0.016f + 0.6f, center = Offset(c.x + lead * tw * 0.03f, c.y + tw * 0.07f))
}

// ----------------------------------------------------------------------------
// Backdrop, floating island and tile grid
// ----------------------------------------------------------------------------

private fun DrawScope.drawBackdrop(proj: IsoProjection, w: Float, h: Float, stage: Int, dark: Boolean, t: Float) {
    val topColor: Color
    val midColor: Color
    val horizonColor: Color
    if (dark) {
        topColor = Color(0xFF070B1C); midColor = Color(0xFF141B44); horizonColor = Color(0xFF33296B)
    } else {
        topColor = Color(0xFF9CD1FF); midColor = Color(0xFFCBE7FF); horizonColor = Color(0xFFFFE8C2)
    }
    drawRect(brush = Brush.verticalGradient(listOf(topColor, midColor, horizonColor), startY = 0f, endY = h * 0.92f))

    if (dark) {
        // stars
        for (i in 0 until 46) {
            val x = seeded(i * 91 + 7) * w
            val y = seeded(i * 53 + 11) * h * 0.55f
            val twinkle = 0.35f + 0.45f * (0.5f + 0.5f * sin(t * (0.7f + seeded(i) * 1.5f) + i))
            drawCircle(Color.White.copy(alpha = twinkle * 0.8f), radius = 0.8f + seeded(i * 3) * 1.3f, center = Offset(x, y))
        }
        // moon
        val moon = Offset(w * 0.82f, h * 0.15f)
        softGlow(moon, w * 0.20f, Color(0xFFBFD4FF), 0.22f)
        drawCircle(Color(0xFFF2F5FF), radius = w * 0.048f, center = moon)
        drawCircle(Color(0xFFDCE5FA), radius = w * 0.038f, center = Offset(moon.x + w * 0.012f, moon.y - w * 0.010f))
        drawCircle(midColor.copy(alpha = 0.9f), radius = w * 0.034f, center = Offset(moon.x + w * 0.028f, moon.y - w * 0.018f))
    } else {
        val sun = Offset(w * 0.84f, h * 0.13f)
        softGlow(sun, w * 0.24f, Color(0xFFFFE7A8), 0.55f)
        drawCircle(Color(0xFFFFF3CC), radius = w * 0.055f, center = sun)
        drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.036f, center = sun)
    }

    // drifting clouds behind
    val cloudColor = if (dark) Color(0xFF5B66A8) else Color.White
    val cloudAlpha = if (dark) 0.22f else 0.72f
    for (i in 0 until 5) {
        val speed = 4f + i * 1.6f
        val baseX = seeded(i * 31 + 5) * w
        val x = ((baseX + t * speed) % (w + 180f)) - 90f
        val y = h * (0.10f + 0.10f * i)
        drawCloud(Offset(x, y), w * (0.11f + 0.035f * (i % 3)), cloudColor.copy(alpha = cloudAlpha * (0.7f + 0.1f * (i % 3))))
    }

    // Distant cloud-city silhouettes that grow with the stage
    if (stage >= 3) {
        val baseY = h * 0.565f
        val skylineColor = if (dark) Color(0xFF2B346E) else Color(0xFFB9D4E8)
        val alpha = if (dark) 0.55f else 0.6f
        // cloud bank
        drawOval(skylineColor.copy(alpha = alpha * 0.55f), topLeft = Offset(-w * 0.1f, baseY - h * 0.035f), size = Size(w * 1.2f, h * 0.11f))
        val count = if (stage >= 4) 13 else 8
        for (i in 0 until count) {
            val bw = w * (0.035f + seeded(i * 17 + 3) * 0.035f)
            val bh = h * (0.035f + seeded(i * 23 + 9) * (if (stage >= 4) 0.09f else 0.055f))
            val bx = w * 0.06f + i * (w * 0.072f) + seeded(i * 5) * w * 0.02f
            val top = baseY - bh
            drawRect(skylineColor.copy(alpha = alpha), topLeft = Offset(bx, top), size = Size(bw, bh + h * 0.02f))
            if (stage >= 4 && i % 3 == 0) {
                // tiny dome / spire silhouette
                if (stage >= 5 && i == 4) {
                    drawCircle(skylineColor.copy(alpha = alpha), radius = bw * 0.55f, center = Offset(bx + bw / 2f, top))
                    drawRect(skylineColor.copy(alpha = alpha), topLeft = Offset(bx + bw * 0.78f, top - bh * 0.85f), size = Size(bw * 0.07f, bh * 0.85f))
                } else {
                    drawRect(skylineColor.copy(alpha = alpha), topLeft = Offset(bx + bw * 0.42f, top - bh * 0.35f), size = Size(bw * 0.16f, bh * 0.35f))
                }
            }
        }
    }

    // birds (stage 2+)
    if (stage >= 2) {
        val birdCount = if (stage >= 4) 6 else 4
        for (i in 0 until birdCount) {
            val progress = ((t * (0.025f + i * 0.004f) + i * 0.19f) % 1f)
            val bx = w * (-0.05f + progress * 1.15f)
            val by = h * (0.14f + 0.07f * (i % 3)) + sin(t * 1.2f + i) * h * 0.012f
            val flap = sin(t * 7f + i * 1.7f) * w * 0.012f
            val birdColor = if (dark) Color(0xFFCBD5FF).copy(alpha = 0.55f) else Color(0xFF4A5878).copy(alpha = 0.5f)
            val sw = w * 0.017f
            polyStroke(Offset(bx - sw, by + flap), Offset(bx, by), Offset(bx + sw, by + flap), color = birdColor, width = 1.5f)
        }
    }

    // soft clouds floating in front of the lower area
    for (i in 0 until 4) {
        val speed = 7f + i * 2.5f
        val baseX = seeded(i * 47 + 13) * w
        val x = ((baseX - t * speed) % (w + 160f) + (w + 160f)) % (w + 160f) - 80f
        val y = h * (0.80f + 0.045f * i)
        drawCloud(Offset(x, y), w * (0.13f + 0.03f * (i % 2)), if (dark) Color(0xFF3B4682).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.62f))
    }
}

private fun DrawScope.drawCloud(center: Offset, size: Float, color: Color) {
    val r = size * 0.32f
    drawOval(color, topLeft = Offset(center.x - size, center.y - r * 0.55f), size = Size(size * 2f, r * 1.5f))
    drawCircle(color, r * 0.72f, Offset(center.x - size * 0.42f, center.y - r * 0.25f))
    drawCircle(color, r * 0.95f, Offset(center.x - size * 0.05f, center.y - r * 0.55f))
    drawCircle(color, r * 0.68f, Offset(center.x + size * 0.42f, center.y - r * 0.2f))
}

private fun DrawScope.drawTileDiamond(c: Offset, tw: Float, th: Float, color: Color) {
    val hw = tw / 2f; val hh = th / 2f
    poly(Offset(c.x, c.y - hh), Offset(c.x + hw, c.y), Offset(c.x, c.y + hh), Offset(c.x - hw, c.y), color = color)
}

private fun DrawScope.drawTileOutline(c: Offset, tw: Float, th: Float, color: Color, width: Float) {
    val hw = tw / 2f; val hh = th / 2f
    polyStroke(
        Offset(c.x, c.y - hh), Offset(c.x + hw, c.y), Offset(c.x, c.y + hh), Offset(c.x - hw, c.y), Offset(c.x, c.y - hh),
        color = color, width = width
    )
}

private fun DrawScope.drawIsland(
    proj: IsoProjection,
    occupied: Map<Pair<Int, Int>, CityItemEntity>,
    roadTiles: Set<Pair<Int, Int>>,
    stage: Int,
    t: Float
) {
    val tw = proj.tileW
    val th = proj.tileH
    val back = Offset(proj.center(0, 0).x, proj.center(0, 0).y - th / 2f)
    val right = Offset(proj.center(7, 0).x + tw / 2f, proj.center(7, 0).y)
    val front = Offset(proj.center(7, 7).x, proj.center(7, 7).y + th / 2f)
    val left = Offset(proj.center(0, 7).x - tw / 2f, proj.center(0, 7).y)
    val depth = th * 2.5f

    // soft floating shadow / cloud glow beneath the island
    drawOval(Color(0x33000000).copy(alpha = if (stage >= 4) 0.16f else 0.22f), topLeft = Offset(left.x + tw * 0.2f, front.y + depth * 0.75f), size = Size(right.x - left.x - tw * 0.4f, depth * 1.5f))

    // underside rock faces
    poly(left, front, Offset(front.x, front.y + depth), Offset(left.x, left.y + depth), color = CityPalette.rockLeft)
    poly(front, right, Offset(right.x, right.y + depth), Offset(front.x, front.y + depth), color = CityPalette.rockRight)
    // darker lower strata
    poly(Offset(left.x, left.y + depth * 0.62f), Offset(front.x, front.y + depth * 0.62f), Offset(front.x, front.y + depth), Offset(left.x, left.y + depth), color = Color(0xFF5E4B3D))
    poly(Offset(front.x, front.y + depth * 0.62f), Offset(right.x, right.y + depth * 0.62f), Offset(right.x, right.y + depth), Offset(front.x, front.y + depth), color = CityPalette.rockDeep)

    // rock texture lines + hanging stalactites
    val leftLen = front.x - left.x
    val rightLen = right.x - front.x
    for (i in 1..5) {
        val f = i / 6f
        val pTop = Offset(left.x + leftLen * f, left.y + (front.y - left.y) * f)
        val len = depth * (0.28f + 0.25f * seeded(i * 13 + 3))
        poly(Offset(pTop.x - tw * 0.10f, pTop.y + depth * 0.55f), Offset(pTop.x + tw * 0.10f, pTop.y + depth * 0.55f), Offset(pTop.x + tw * 0.01f, pTop.y + depth * 0.55f + len), color = CityPalette.rockDeep.copy(alpha = 0.55f))
        val qTop = Offset(front.x + rightLen * f, front.y + (right.y - front.y) * f)
        val qLen = depth * (0.28f + 0.25f * seeded(i * 29 + 7))
        poly(Offset(qTop.x - tw * 0.10f, qTop.y + depth * 0.55f), Offset(qTop.x + tw * 0.10f, qTop.y + depth * 0.55f), Offset(qTop.x - tw * 0.01f, qTop.y + depth * 0.55f + qLen), color = CityPalette.rockDeep.copy(alpha = 0.5f))
    }
    // vines and glowing crystals appear with higher stages
    if (stage >= 2) {
        for (i in 0 until 7) {
            val f = 0.08f + 0.84f * seeded(i * 41 + 19)
            val onLeft = i % 2 == 0
            val px = if (onLeft) left.x + leftLen * f else front.x + rightLen * f
            val py = if (onLeft) left.y + (front.y - left.y) * f else front.y + (right.y - front.y) * f
            val vineLen = depth * (0.35f + 0.3f * seeded(i * 7 + 1))
            polyStroke(Offset(px, py + th * 0.4f), Offset(px + sin(t * 0.8f + i) * tw * 0.04f, py + th * 0.4f + vineLen), color = Color(0xFF3F8F4E), width = tw * 0.035f)
            drawCircle(Color(0xFF67C26B), radius = tw * 0.05f, center = Offset(px + tw * 0.02f, py + th * 0.4f + vineLen * 0.55f))
        }
    }
    if (stage >= 4) {
        for (i in 0 until 5) {
            val f = 0.12f + 0.76f * seeded(i * 53 + 5)
            val onLeft = i % 2 == 0
            val px = if (onLeft) left.x + leftLen * f else front.x + rightLen * f
            val py = (if (onLeft) left.y + (front.y - left.y) * f else front.y + (right.y - front.y) * f) + depth * 0.45f
            val glow = 0.5f + 0.4f * sin(t * 2f + i)
            softGlow(Offset(px, py), tw * 0.38f, Color(0xFF6FE7E0), 0.30f * glow)
            poly(Offset(px, py - tw * 0.13f), Offset(px + tw * 0.07f, py), Offset(px, py + tw * 0.15f), Offset(px - tw * 0.07f, py), color = Color(0xFF9BF3EC).copy(alpha = 0.85f))
        }
    }
    // floating debris rocks under the island
    for (i in 0 until 5) {
        val f = 0.15f + 0.7f * seeded(i * 61 + 9)
        val bx = left.x + (right.x - left.x) * f
        val bob = sin(t * 0.9f + i * 1.4f) * th * 0.25f
        val by = front.y + depth * 0.85f + (i % 3) * th * 0.55f + bob
        val r = tw * (0.09f + 0.05f * seeded(i * 3 + 2))
        poly(Offset(bx, by - r), Offset(bx + r, by), Offset(bx, by + r), Offset(bx - r, by), color = CityPalette.rockRight)
        poly(Offset(bx - r, by), Offset(bx, by + r), Offset(bx, by + r * 0.4f), color = CityPalette.rockDeep)
    }

    // grass lip around the top surface
    val lip = th * 0.55f
    poly(left, front, Offset(front.x, front.y + lip), Offset(left.x, left.y + lip), color = CityPalette.grassEdgeLeft)
    poly(front, right, Offset(right.x, right.y + lip), Offset(front.x, front.y + lip), color = CityPalette.grassEdgeRight)
    // top grass surface
    poly(back, right, front, left, color = CityPalette.grass)
    // soft light gradient across the top (back brighter)
    poly(back, right, Offset(proj.center(7, 7).x, proj.center(7, 7).y), Offset(proj.center(0, 7).x, proj.center(0, 7).y), color = Color.White.copy(alpha = 0.05f))

    // tiles
    for (gy in 0 until CityCatalog.GRID_SIZE) {
        for (gx in 0 until CityCatalog.GRID_SIZE) {
            val c = proj.center(gx, gy)
            val even = (gx + gy) % 2 == 0
            val baseColor = if (even) CityPalette.grass else Color(0xFF76C560)
            val hasOccupant = occupied.containsKey(gx to gy)
            val specialFlat = hasOccupant && occupied[gx to gy]?.let { CityCatalog.item(it.itemId)?.visual } in setOf(VisualKind.ROAD, VisualKind.PLAZA, VisualKind.POND)
            // tile diamond (slightly inset so grass seams show)
            if (!specialFlat) {
                drawTileDiamond(c, tw * 0.985f, th * 0.985f, baseColor)
                drawTileOutline(c, tw * 0.985f, th * 0.985f, Color(0xFF4E9A4A).copy(alpha = 0.28f), 1f)
            }
            if (!hasOccupant && !specialFlat) {
                drawTileDecorations(c, tw, th, gx, gy, stage, t)
            }
        }
    }
    // subtle rim highlight
    polyStroke(back, right, front, left, back, color = Color.White.copy(alpha = 0.22f), width = 1.4f)
}

private fun DrawScope.drawTileDecorations(c: Offset, tw: Float, th: Float, gx: Int, gy: Int, stage: Int, t: Float) {
    val salt = gx * 17 + gy * 31
    val count = if (stage >= 2) 3 else 1
    for (i in 0 until count) {
        val r1 = seeded(salt + i * 7)
        val r2 = seeded(salt + i * 13 + 3)
        val px = c.x + (r1 - 0.5f) * tw * 0.56f
        val py = c.y + (r2 - 0.5f) * th * 0.52f
        when ((salt + i) % (if (stage >= 2) 5 else 3)) {
            0, 1 -> {
                // grass tuft
                val sway = sin(t * 1.6f + salt) * tw * 0.015f
                val col = Color(0xFF4B9E4E).copy(alpha = 0.7f)
                polyStroke(Offset(px, py), Offset(px - tw * 0.018f + sway, py - tw * 0.055f), color = col, width = 1.3f)
                polyStroke(Offset(px, py), Offset(px + tw * 0.004f + sway, py - tw * 0.07f), color = col, width = 1.3f)
                polyStroke(Offset(px, py), Offset(px + tw * 0.022f + sway, py - tw * 0.05f), color = col, width = 1.3f)
            }
            2 -> if (stage >= 2) {
                // tiny flower
                val petal = listOf(Color(0xFFFFF2A8), Color(0xFFFF9DB5), Color(0xFFFFFFFF), Color(0xFFC8B6FF))[(salt + i) % 4]
                drawCircle(Color(0xFF4B9E4E).copy(alpha = 0.75f), radius = tw * 0.016f, center = Offset(px, py + tw * 0.012f))
                for (k in 0 until 4) {
                    val ang = k * PI / 2
                    drawCircle(petal, radius = tw * 0.022f, center = Offset(px + cos(ang).toFloat() * tw * 0.022f, py + sin(ang).toFloat() * tw * 0.022f - tw * 0.012f))
                }
                drawCircle(CityPalette.gold, radius = tw * 0.014f, center = Offset(px, py - tw * 0.012f))
            }
            3 -> if (stage >= 3) {
                // pebble
                drawOval(Color(0xFFB9B2A0).copy(alpha = 0.8f), topLeft = Offset(px - tw * 0.045f, py - tw * 0.02f), size = Size(tw * 0.09f, tw * 0.045f))
            }
            else -> if (stage >= 4) {
                // clover patch
                drawCircle(Color(0xFF5DB85F).copy(alpha = 0.75f), radius = tw * 0.035f, center = Offset(px, py))
                drawCircle(Color(0xFF8AD46E), radius = tw * 0.022f, center = Offset(px + tw * 0.03f, py - tw * 0.012f))
            }
        }
    }
}

private fun DrawScope.drawEffect(proj: IsoProjection, effect: CityEffect, age: Float) {
    val c = proj.center(effect.x, effect.y)
    val tw = proj.tileW
    val progress = (age / 1.1f).coerceIn(0f, 1f)
    val alpha = (1f - progress)
    // expanding ring
    val ringScale = 0.6f + progress * 0.7f
    drawTileOutline(c, tw * ringScale, proj.tileH * ringScale, effect.color.copy(alpha = alpha * 0.8f), tw * 0.045f)
    // rising sparkles
    val count = 14
    for (i in 0 until count) {
        val angle = (i.toFloat() / count) * 2f * PI.toFloat() + seeded(i * 7 + effect.id.toInt()) * 0.5f
        val radius = tw * (0.15f + 0.75f * progress) * (0.6f + 0.6f * seeded(i * 11 + 3))
        val px = c.x + cos(angle) * radius
        val py = c.y - tw * 0.25f - progress * tw * (0.5f + 0.9f * seeded(i * 5 + 1)) + sin(angle) * radius * 0.35f
        val r = tw * 0.035f * (0.6f + 0.8f * seeded(i * 3 + 2)) * (1f - progress * 0.5f)
        val col = if (i % 3 == 0) Color.White.copy(alpha = alpha) else effect.color.copy(alpha = alpha)
        drawCircle(col, radius = r, center = Offset(px, py))
    }
}

private fun DrawScope.drawAmbient(proj: IsoProjection, stage: Int, dark: Boolean, t: Float, w: Float, h: Float) {
    if (stage >= 2) {
        // butterflies fluttering around the island
        val count = if (stage >= 4) 4 else 2
        for (i in 0 until count) {
            val period = 14f + i * 3f
            val p = ((t + i * 4.3f) % period) / period
            val ang = p * 2f * PI.toFloat() * (if (i % 2 == 0) 1f else -1f)
            val bx = w * 0.5f + cos(ang) * w * (0.26f + 0.04f * i)
            val by = h * 0.46f + sin(ang * 1.4f) * h * 0.10f + sin(t * 5f + i) * 4f
            val flap = 0.35f + 0.65f * kotlin.math.abs(sin(t * 14f + i * 1.9f))
            val col = listOf(Color(0xFFFFD36E), Color(0xFFFF9EC4), Color(0xFF9AD8FF), Color(0xFFB9F6CA))[i % 4]
            val size = proj.tileW * 0.085f
            drawOval(col.copy(alpha = 0.95f), topLeft = Offset(bx - size * flap, by - size * 0.6f), size = Size(size * flap, size * 1.1f))
            drawOval(col.copy(alpha = 0.75f), topLeft = Offset(bx, by - size * 0.6f), size = Size(size * flap, size * 1.1f))
        }
    }
    if (stage >= 4) {
        // fireflies / golden dust
        val count = if (dark) 16 else 9
        for (i in 0 until count) {
            val r1 = seeded(i * 37 + 11)
            val r2 = seeded(i * 59 + 7)
            val fx = w * (0.12f + 0.76f * r1) + sin(t * 0.5f + i) * w * 0.03f
            val fy = h * (0.30f + 0.48f * r2) + cos(t * 0.7f + i * 2) * h * 0.02f
            val blink = 0.4f + 0.6f * kotlin.math.abs(sin(t * 1.6f + i * 1.3f))
            val glowCol = if (dark) Color(0xFFF6E27A) else Color(0xFFFFF2B8)
            softGlow(Offset(fx, fy), proj.tileW * 0.30f, glowCol, 0.28f * blink)
            drawCircle(glowCol.copy(alpha = 0.85f * blink), radius = proj.tileW * 0.028f, center = Offset(fx, fy))
        }
    }
    if (stage >= 5) {
        // gentle light rays from the top corner for a thriving city
        val rayColor = if (dark) Color(0xFFB9A8FF).copy(alpha = 0.06f) else Color(0xFFFFF1B8).copy(alpha = 0.15f)
        val sway = sin(t * 0.4f) * 0.06f
        for (i in 0 until 4) {
            val x0 = w * (0.1f + i * 0.16f)
            poly(Offset(x0, 0f), Offset(x0 + w * 0.07f, 0f), Offset(x0 + w * 0.03f + sway * w, h * 0.75f), Offset(x0 - w * 0.08f + sway * w, h * 0.75f), color = rayColor)
        }
    }
}

fun Color.darken(factor: Float): Color = Color(
    red = (red * (1f - factor)).coerceIn(0f, 1f),
    green = (green * (1f - factor)).coerceIn(0f, 1f),
    blue = (blue * (1f - factor)).coerceIn(0f, 1f),
    alpha = alpha
)

fun Color.lighten(factor: Float): Color = Color(
    red = (red + (1f - red) * factor).coerceIn(0f, 1f),
    green = (green + (1f - green) * factor).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * factor).coerceIn(0f, 1f),
    alpha = alpha
)
