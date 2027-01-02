package com.muslim.app.ui.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.muslim.app.data.CityItemEntity
import com.muslim.app.focus.CityCatalog
import com.muslim.app.focus.CityCategory
import com.muslim.app.focus.CityItemDef
import com.muslim.app.focus.FocusOverview
import com.muslim.app.focus.VisualKind
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.Pill
import com.muslim.app.ui.components.SurfaceCard

/**
 * Small isometric preview of any city item, drawn with the same artwork used in the world so the
 * shop stays visually consistent at every screen density. Tall items are scaled so they fit the
 * square, while flat ground pieces (roads, plazas) are enlarged to use the full preview area.
 */
@Composable
fun CityItemThumb(
    def: CityItemDef,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    level: Int = 1,
    time: Float = 0.6f
) {
    val tile = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // soft rounded pedestal behind the item
        drawRoundRect(
            color = tile,
            topLeft = Offset(0f, 0f),
            size = this.size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.22f, w * 0.22f)
        )
        val cx = w / 2f
        val dummy = CityItemEntity(itemId = def.id, gridX = 3, gridY = 3, level = level)
        if (def.visual == VisualKind.ROAD || def.visual == VisualKind.PLAZA) {
            val roads = setOf(3 to 3, 3 to 2, 4 to 3, 3 to 4, 2 to 3)
            val tw = w * 0.56f
            val th = tw * 0.5f
            drawFlatItem(dummy, def, Offset(cx, h * 0.54f), tw, th, roads, time)
        } else {
            // Size by object height so a cottage fills the card while a tower still fits fully.
            val tw = minOf(w * 0.42f, h * 0.84f / (def.heightTiles * 0.88f + 0.55f))
            val th = tw * 0.5f
            val cy = h - th * 0.65f
            drawCityItem(
                item = dummy,
                def = def,
                level = level,
                cx = cx,
                cy = cy,
                tw = tw,
                th = th,
                t = time,
                connected = false,
                rotation = 0,
                alpha = 1f
            )
        }
    }
}

/**
 * City store: a two-column grid of premium product cards with large 3D-style isometric renders,
 * category filters, clear unlock requirements and one-tap buying. Buying an item closes the sheet
 * and immediately enters placement mode in the city.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusShopSheet(
    overview: FocusOverview,
    viewModel: MuslimViewModel,
    arabic: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(CityCategory.NATURE) }
    val items = remember(category) { CityCatalog.itemsIn(category) }
    val placedFull = overview.placedCount >= CityCatalog.MAX_PLACED_ITEMS

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr(arabic, "متجر المدينة", "City shop"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        tr(
                            arabic,
                            "المستوى ${overview.level.level} • مدينة مستوى ${overview.city.level} • ${overview.city.stage.name(arabic)}",
                            "Level ${overview.level.level} • city level ${overview.city.level} • ${overview.city.stage.name(arabic)}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(FocusGold.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Star, contentDescription = null, tint = FocusGold, modifier = Modifier.size(17.dp))
                    Text(
                        "${overview.coins}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FocusGold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = tr(arabic, "إغلاق", "Close"))
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CityCatalog.categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(tr(arabic, cat.ar, cat.en)) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))

            if (placedFull) {
                Text(
                    tr(
                        arabic,
                        "المدينة ممتلئة (${CityCatalog.MAX_PLACED_ITEMS} عنصراً). اختر عنصراً وانقله إلى المخزن لترك مساحة.",
                        "The city is full (${CityCatalog.MAX_PLACED_ITEMS} items). Store an item to free a tile."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = FocusGold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { def ->
                    ShopItemCard(
                        def = def,
                        overview = overview,
                        arabic = arabic,
                        onBuy = {
                            viewModel.buyCityItem(def.id)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    def: CityItemDef,
    overview: FocusOverview,
    arabic: Boolean,
    onBuy: () -> Unit
) {
    val lockReason = overview.lockReason(def, arabic)
    val owned = overview.ownedCount(def.id)
    val limitReached = def.maxOwned > 0 && owned >= def.maxOwned
    val affordable = overview.coins >= def.price
    val locked = lockReason != null
    val canBuy = !locked && !limitReached && affordable && overview.placedCount < CityCatalog.MAX_PLACED_ITEMS
    val accent = when {
        locked -> MaterialTheme.colorScheme.onSurfaceVariant
        def.premium -> FocusGold
        def.category == CityCategory.NATURE -> FocusGreen
        def.category == CityCategory.ROADS -> MaterialTheme.colorScheme.secondary
        def.category == CityCategory.RESIDENTIAL -> MaterialTheme.colorScheme.primary
        def.category == CityCategory.COMMERCIAL -> FocusTeal
        def.category == CityCategory.LANDMARKS -> MaterialTheme.colorScheme.tertiary
        else -> FocusRose
    }

    SurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = when {
            locked -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            def.premium -> FocusGold.copy(alpha = 0.62f)
            else -> accent.copy(alpha = 0.34f)
        }
    ) {
        Column(Modifier.fillMaxWidth()) {
            // ---- Render stage ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accent.copy(alpha = if (locked) 0.05f else 0.20f),
                                accent.copy(alpha = 0.02f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = if (locked) 0.05f else 0.22f),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height * 0.78f),
                            radius = size.width * 0.46f
                        ),
                        radius = size.width * 0.46f,
                        center = Offset(size.width / 2f, size.height * 0.78f)
                    )
                }
                CityItemThumb(
                    def = def,
                    size = 108.dp,
                    modifier = Modifier.alpha(if (locked) 0.42f else 1f)
                )
                if (def.premium) {
                    Pill(
                        text = tr(arabic, "مميز", "Premium"),
                        color = FocusGold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    )
                }
                if (owned > 0 && !locked) {
                    Text(
                        text = if (def.maxOwned > 0) "$owned/${def.maxOwned}" else "×$owned",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (locked) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // ---- Details ----
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).padding(top = 2.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    def.name(arabic),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    def.desc(arabic),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "+${def.xp} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else FocusTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (def.roadBonus) {
                        Text(
                            tr(arabic, "+50% طريق", "+50% road"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else FocusGreen
                        )
                    }
                    if (def.maxLevel > 1) {
                        Text(
                            tr(arabic, "تطوير ${def.maxLevel}", "Lv ${def.maxLevel}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))

                when {
                    locked -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                lockReason ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Outlined.Star, contentDescription = null, tint = FocusGold.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                            Text(
                                "${def.price}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    limitReached -> {
                        PriceRow(def.price, affordable, owned, def.maxOwned, arabic)
                        Text(
                            tr(arabic, "وصلت للحد الأقصى", "Limit reached"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    }
                    else -> {
                        PriceRow(def.price, affordable, owned, def.maxOwned, arabic)
                        Button(
                            onClick = onBuy,
                            enabled = canBuy,
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (affordable) {
                                    tr(arabic, "شراء", "Buy")
                                } else {
                                    tr(
                                        arabic,
                                        "تحتاج ${def.price - overview.coins}",
                                        "Need ${def.price - overview.coins} more"
                                    )
                                },
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceRow(
    price: Int,
    affordable: Boolean,
    owned: Int,
    maxOwned: Int,
    arabic: Boolean
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Outlined.Star,
            contentDescription = null,
            tint = if (affordable) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            "$price",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (affordable) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        if (owned > 0) {
            Text(
                if (maxOwned > 0) {
                    tr(arabic, "لديك $owned/$maxOwned", "$owned/$maxOwned owned")
                } else {
                    tr(arabic, "لديك $owned", "$owned owned")
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
