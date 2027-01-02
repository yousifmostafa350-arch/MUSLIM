package com.muslim.app.ui.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muslim.app.data.CityItemEntity
import com.muslim.app.focus.CityCatalog
import com.muslim.app.focus.CityItemDef
import com.muslim.app.focus.FocusOverview
import com.muslim.app.focus.FocusRewards
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ProgressBar
import com.muslim.app.ui.components.SurfaceCard
import kotlinx.coroutines.delay

/**
 * The living isometric city. The world itself is drawn by [CityWorldCanvas]; this screen adds
 * the HUD, placement flow, selection action bar, storage and the shop entry point.
 */
@Composable
fun FocusCityTab(
    overview: FocusOverview,
    viewModel: MuslimViewModel,
    arabic: Boolean,
    placingItemId: Long?,
    shopRequested: Boolean,
    onShopRequestConsumed: () -> Unit
) {
    val placed = remember(overview.cityItems) { overview.placedItems() }
    val stored = remember(overview.cityItems) { overview.storedItems() }

    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showShop by remember { mutableStateOf(false) }
    var showStorage by remember { mutableStateOf(false) }
    var effects by remember { mutableStateOf<List<CityEffect>>(emptyList()) }
    var effectCounter by remember { mutableLongStateOf(1L) }
    var lastPlacedCount by remember { mutableIntStateOf(placed.size) }
    var upgradeWatch by remember { mutableStateOf<Pair<Long, Int>?>(null) }

    val darkBackdrop = MaterialTheme.colorScheme.background.luminance() < 0.45f || isSystemInDarkTheme()
    val placingEntity: CityItemEntity? = placingItemId?.let { id -> overview.cityItems.firstOrNull { it.id == id } }
    val placingDef: CityItemDef? = placingEntity?.let { CityCatalog.item(it.itemId) }
    val placingExistingId: Long? = placingEntity?.takeIf { it.isPlaced }?.id
    val selectedEntity: CityItemEntity? = selectedId?.let { id -> placed.firstOrNull { it.id == id } }
    val selectedDef: CityItemDef? = selectedEntity?.let { CityCatalog.item(it.itemId) }

    fun sparkleAt(x: Int, y: Int, color: Color = FocusGold) {
        effectCounter += 1
        val effect = CityEffect(id = effectCounter, x = x, y = y, startAt = System.currentTimeMillis(), color = color)
        effects = (effects + effect).takeLast(10)
    }

    // Open the shop when the celebration dialog asked for it.
    LaunchedEffect(shopRequested) {
        if (shopRequested) {
            showShop = true
            onShopRequestConsumed()
        }
    }

    // Selection no longer valid when its item is stored or moved away.
    LaunchedEffect(placed) {
        if (selectedId != null && placed.none { it.id == selectedId }) selectedId = null
    }

    // Sparkle when a new item appears in the city.
    LaunchedEffect(placed.size) {
        if (placed.size > lastPlacedCount) {
            val newest = placed.maxByOrNull { it.purchasedAt }
            if (newest != null) sparkleAt(newest.gridX, newest.gridY)
        }
        if (placed.size < lastPlacedCount && placingItemId == null) selectedId = null
        lastPlacedCount = placed.size
    }

    // Sparkle when an upgrade completes.
    LaunchedEffect(overview.cityItems) {
        val watch = upgradeWatch ?: return@LaunchedEffect
        val item = overview.cityItems.firstOrNull { it.id == watch.first }
        if (item != null && item.level > watch.second) {
            sparkleAt(item.gridX, item.gridY, FocusTeal)
            upgradeWatch = null
        }
    }

    // Retire finished sparkles.
    LaunchedEffect(effects) {
        if (effects.isNotEmpty()) {
            delay(1400)
            val cutoff = System.currentTimeMillis() - 1200
            effects = effects.filter { it.startAt > cutoff }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---------------- HUD ----------------
        SurfaceCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(
                        icon = Icons.Outlined.Home,
                        tint = if (darkBackdrop) FocusTeal else MaterialTheme.colorScheme.tertiary,
                        size = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            overview.city.stage.name(arabic),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            tr(
                                arabic,
                                "المرحلة ${overview.city.stage.index} من ${CityCatalog.stages.size} • مستوى المدينة ${overview.city.level}",
                                "Stage ${overview.city.stage.index} of ${CityCatalog.stages.size} • city level ${overview.city.level}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Star, contentDescription = null, tint = FocusGold, modifier = Modifier.size(19.dp))
                        Text(
                            "${overview.coins}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FocusGold
                        )
                    }
                }
                ProgressBar(overview.city.fraction, color = FocusTeal)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        tr(
                            arabic,
                            "${overview.city.xp} XP • ${overview.city.intoLevel}/${overview.city.span} للمستوى ${overview.city.level + 1}",
                            "${overview.city.xp} XP • ${overview.city.intoLevel}/${overview.city.span} to level ${overview.city.level + 1}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val next = overview.city.nextStage
                    Text(
                        if (next != null) tr(arabic, "المرحلة ${next.index}: مستوى ${next.requiredLevel}", "Stage ${next.index}: level ${next.requiredLevel}")
                        else tr(arabic, "أعلى مرحلة", "Top stage"),
                        style = MaterialTheme.typography.labelSmall,
                        color = FocusTeal
                    )
                }
                val breakdown = overview.cityBreakdown
                if (breakdown.placedCount > 0 || breakdown.focusXp > 0) {
                    Text(
                        tr(
                            arabic,
                            "مباني ${breakdown.baseXp} + طرق ${breakdown.connectionBonus} + تركيز ${breakdown.focusXp} XP • ${breakdown.connectedBuildings} مبنى متصل • ${breakdown.roadTiles} طريق",
                            "Buildings ${breakdown.baseXp} + roads ${breakdown.connectionBonus} + focus ${breakdown.focusXp} XP • ${breakdown.connectedBuildings} connected • ${breakdown.roadTiles} road tiles"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------------- The world ----------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.02f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (darkBackdrop) Color(0xFF0B1226)
                    else Color(0xFFDCEBFF)
                )
        ) {
            CityWorldCanvas(
                items = overview.cityItems,
                stage = overview.city.stage.index,
                cityLevel = overview.city.level,
                selectedId = selectedId,
                placingDef = placingDef,
                placingLevel = placingEntity?.level ?: 1,
                placingRotation = placingEntity?.rotation ?: 0,
                placingExistingId = placingExistingId,
                ghostTile = null,
                darkBackdrop = darkBackdrop,
                effects = effects,
                onTileTap = { x, y ->
                    val entity = placingEntity
                    if (entity != null) viewModel.placeCityItem(entity.id, x, y)
                },
                onItemTap = { item -> selectedId = item.id },
                onBackgroundTap = { selectedId = null },
                modifier = Modifier.fillMaxSize()
            )

            // Stage chip in the corner of the world
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xCC0B1226),
                contentColor = Color.White
            ) {
                Text(
                    tr(
                        arabic,
                        "المرحلة ${overview.city.stage.index} • ${overview.city.stage.name(arabic)}",
                        "Stage ${overview.city.stage.index} • ${overview.city.stage.name(arabic)}"
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (placingDef != null && placingEntity != null) {
                val moving = placingEntity.isPlaced
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(10.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (moving) {
                                    tr(arabic, "انقل ${placingDef.name(arabic)}", "Move ${placingDef.name(arabic)}")
                                } else {
                                    tr(arabic, "ضع ${placingDef.name(arabic)}", "Place ${placingDef.name(arabic)}")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (placingExistingId != null) {
                                    tr(arabic, "اضغط على بلاطة خضراء فارغة للنقل", "Tap a free green tile to move it")
                                } else {
                                    tr(arabic, "اضغط على بلاطة خضراء فارغة للوضع", "Tap a free green tile to place it")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { viewModel.cancelPlacement() }) {
                            Text(tr(arabic, "إلغاء", "Cancel"))
                        }
                    }
                }
            }
        }

        // ---------------- Selected item actions ----------------
        if (selectedEntity != null && selectedDef != null) {
            val def = selectedDef
            val level = selectedEntity.level.coerceIn(1, def.maxLevel)
            val isMax = level >= def.maxLevel
            val cost = FocusRewards.upgradeCost(def, level)
            val connected = def.roadBonus && FocusRewards.hasAdjacentRoad(selectedEntity.gridX, selectedEntity.gridY, overview.cityItems)
            SurfaceCard(Modifier.fillMaxWidth(), borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FocusBadge(
                            icon = Icons.Outlined.Bolt,
                            tint = if (def.premium) FocusGold else MaterialTheme.colorScheme.primary,
                            size = 36.dp,
                            iconSize = 18.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                def.name(arabic) + if (def.maxLevel > 1) tr(arabic, " • مستوى $level", " • level $level") else "",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                tr(
                                    arabic,
                                    "الموقع (${selectedEntity.gridX + 1}، ${selectedEntity.gridY + 1}) • +${def.xp * level} XP${if (connected) " (+50% جوار طريق)" else ""}",
                                    "Tile (${selectedEntity.gridX + 1}, ${selectedEntity.gridY + 1}) • +${def.xp * level} XP${if (connected) " (+50% road bonus)" else ""}"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (connected) FocusGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { selectedId = null }) {
                            Icon(Icons.Outlined.Close, contentDescription = tr(arabic, "إلغاء التحديد", "Deselect"))
                        }
                    }
                    if (def.upgradeable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (isMax) tr(arabic, "أعلى مستوى تطوير", "Maximum level reached")
                                    else tr(arabic, "الترقية إلى المستوى ${level + 1}", "Upgrade to level ${level + 1}"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    if (isMax) tr(arabic, "هذا المبنى في قمته", "This building is at its peak")
                                    else tr(arabic, "التكلفة: $cost عملة • +${def.xp} XP", "Cost: $cost coins • +${def.xp} XP"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!isMax && overview.coins >= cost) FocusGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!isMax) {
                                Button(
                                    onClick = {
                                        upgradeWatch = selectedEntity.id to level
                                        viewModel.upgradeCityItem(selectedEntity.id)
                                    },
                                    enabled = overview.coins >= cost,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(tr(arabic, "ترقية", "Upgrade"))
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (def.supportsRotation) {
                            OutlinedButton(
                                onClick = { viewModel.rotateCityItem(selectedEntity.id) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr(arabic, "تدوير", "Rotate"), maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { viewModel.beginPlacingItem(selectedEntity.id) },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(arabic, "نقل", "Move"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.storeCityItem(selectedEntity.id)
                                selectedId = null
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.Inbox, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(arabic, "مخزن", "Store"), maxLines = 1)
                        }
                    }
                }
            }
        }

        // ---------------- Shop & storage entry points ----------------
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { showShop = true },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr(arabic, "متجر المدينة", "City shop"), maxLines = 1)
            }
            OutlinedButton(
                onClick = { showStorage = true },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.Inbox, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr(arabic, "المخزن (${stored.size})", "Storage (${stored.size})"), maxLines = 1)
            }
        }

        // ---------------- Stage guidance ----------------
        if (overview.placedCount == 0 && placingDef == null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    FocusBadge(Icons.Outlined.Info, FocusTeal)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr(arabic, "مدينتك تنتظر أول عنصر", "Your city is waiting for its first item"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr(
                                arabic,
                                "افتح المتجر، اشترِ عنصراً، ثم اضغط على بلاطة فارغة لوضعه. الأشجار والأزهار رخيصة وتمنح XP فوراً، والبيوت المجاورة للطرق تكسب XP إضافياً.",
                                "Open the shop, buy an item, then tap a free tile to place it. Trees and flowers are cheap and give XP right away, and homes next to roads earn bonus XP."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (selectedEntity == null && placingDef == null) {
            Text(
                tr(
                    arabic,
                    "اضغط على أي عنصر في المدينة لترقيته أو تدويره أو نقله أو نقله للمخزن. اضغط على البلاطة الخضراء أثناء الوضع لإلغاء التحديد.",
                    "Tap any item in the city to upgrade, rotate, move or store it. Tap empty ground to deselect."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(2.dp))
    }

    if (showShop) {
        FocusShopSheet(
            overview = overview,
            viewModel = viewModel,
            arabic = arabic,
            onDismiss = { showShop = false }
        )
    }

    if (showStorage) {
        CityStorageSheet(
            stored = stored,
            overview = overview,
            arabic = arabic,
            onDismiss = { showStorage = false },
            onPlace = { id ->
                showStorage = false
                viewModel.beginPlacingItem(id)
            }
        )
    }
}

/** Bottom sheet listing items kept in storage, ready to be placed again. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CityStorageSheet(
    stored: List<CityItemEntity>,
    overview: FocusOverview,
    arabic: Boolean,
    onDismiss: () -> Unit,
    onPlace: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val full = overview.placedCount >= CityCatalog.MAX_PLACED_ITEMS
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FocusBadge(Icons.Outlined.Inbox, MaterialTheme.colorScheme.primary, size = 40.dp, iconSize = 20.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(tr(arabic, "المخزن", "Storage"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        tr(
                            arabic,
                            "${stored.size} عنصر في المخزن • ${overview.placedCount}/${CityCatalog.MAX_PLACED_ITEMS} في المدينة",
                            "${stored.size} stored items • ${overview.placedCount}/${CityCatalog.MAX_PLACED_ITEMS} in the city"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = tr(arabic, "إغلاق", "Close"))
                }
            }
            if (full) {
                Text(
                    tr(arabic, "المدينة ممتلئة. انقل عنصراً من المدينة إلى المخزن أولاً.", "The city is full. Move an item from the city to storage first."),
                    style = MaterialTheme.typography.bodySmall,
                    color = FocusGold
                )
            }
            if (stored.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tr(arabic, "المخزن فارغ. العناصر التي تنقلها من المدينة ستظهر هنا.", "Storage is empty. Items you move out of the city will appear here."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stored, key = { it.id }) { item ->
                        val def = CityCatalog.item(item.itemId)
                        if (def != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CityItemThumb(def = def, size = 62.dp, level = item.level)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(def.name(arabic), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (def.maxLevel > 1) tr(arabic, "المستوى ${item.level} • +${def.xp * item.level} XP", "Level ${item.level} • +${def.xp * item.level} XP")
                                            else tr(arabic, "+${def.xp} XP", "+${def.xp} XP"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onPlace(item.id) },
                                        enabled = !full,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Outlined.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr(arabic, "وضع", "Place"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
