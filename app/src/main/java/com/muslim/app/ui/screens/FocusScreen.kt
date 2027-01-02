package com.muslim.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muslim.app.ui.MuslimViewModel
import com.muslim.app.ui.components.ScreenHeader
import com.muslim.app.ui.focus.CityEventDialog
import com.muslim.app.ui.focus.FocusCelebrationDialog
import com.muslim.app.ui.focus.FocusCityTab
import com.muslim.app.ui.focus.FocusHomeTab
import com.muslim.app.ui.focus.FocusOnboardingDialog
import com.muslim.app.ui.focus.FocusSessionView
import com.muslim.app.ui.focus.FocusSettingsSheet
import com.muslim.app.ui.focus.FocusStatsTab
import com.muslim.app.ui.focus.tr
import com.muslim.app.ui.theme.LocalMuslimPalette
import com.muslim.app.ui.theme.glassSurface
import kotlinx.coroutines.delay

/**
 * Focus hub: hosts the setup screen, the active session view and the three tabs
 * (Focus, City, Stats) plus global dialogs for rewards, city milestones and onboarding.
 */
@Composable
fun FocusScreen(viewModel: MuslimViewModel, arabic: Boolean) {
    val overview by viewModel.focusOverview.collectAsState()
    val rewardEvents by viewModel.focusRewardEvents.collectAsState()
    val settings by viewModel.focusSettings.collectAsState()
    val session by viewModel.activeSession.collectAsState()
    val celebration by viewModel.celebration.collectAsState()
    val cityEvent by viewModel.cityEvent.collectAsState()
    val placingItemId by viewModel.placingItemId.collectAsState()
    val requestCityShop by viewModel.requestCityShop.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(false) }
    var onboardingChecked by remember { mutableStateOf(false) }

    // Keep the snapshot (remaining time, progress, guard state) fresh. Fast while a session
    // is active, slow otherwise so the screen costs almost nothing when idle.
    val sessionActive = session != null
    LaunchedEffect(sessionActive) {
        while (true) {
            viewModel.refreshFocusState()
            // While the screen is visible, finish an expired phase right away instead of
            // waiting for the alarm, so the timer never sits at 00:00.
            val current = viewModel.activeSession.value
            if (current != null && current.running && current.remainingMillis <= 0L) {
                viewModel.onAppForeground()
            }
            delay(if (sessionActive) 400 else 2_000)
        }
    }

    // First launch: explain how focus and the city work.
    LaunchedEffect(settings.onboardingSeen) {
        if (!settings.onboardingSeen && !onboardingChecked) {
            onboardingChecked = true
            showOnboarding = true
        }
    }

    // The celebration dialog can jump straight to the city shop.
    LaunchedEffect(requestCityShop) {
        if (requestCityShop) tab = 1
    }

    if (session != null) {
        FocusSessionView(snapshot = session!!, viewModel = viewModel, arabic = arabic)
    } else {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(
                title = tr(arabic, "التركيز", "Focus"),
                subtitle = tr(arabic, "ركّز بصدق، وابنِ مدينتك", "Focus honestly, grow your city"),
                actions = {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .glassSurface(shape = CircleShape, elevation = 4.dp)
                            .clickable { showSettings = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = tr(arabic, "الإعدادات", "Settings"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            )
            FocusTabBar(current = tab, arabic = arabic, onSelect = { tab = it })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    0 -> FocusHomeTab(
                        overview = overview,
                        settings = settings,
                        viewModel = viewModel,
                        arabic = arabic,
                        onOpenSettings = { showSettings = true }
                    )
                    1 -> FocusCityTab(
                        overview = overview,
                        viewModel = viewModel,
                        arabic = arabic,
                        placingItemId = placingItemId,
                        shopRequested = requestCityShop,
                        onShopRequestConsumed = { viewModel.consumeCityShopRequest() }
                    )
                    else -> FocusStatsTab(overview = overview, rewardEvents = rewardEvents, arabic = arabic)
                }
            }
        }
    }

    if (showSettings) {
        FocusSettingsSheet(
            settings = settings,
            viewModel = viewModel,
            arabic = arabic,
            onDismiss = { showSettings = false },
            onShowOnboarding = { showOnboarding = true }
        )
    }

    if (showOnboarding) {
        FocusOnboardingDialog(
            arabic = arabic,
            onDismiss = {
                showOnboarding = false
                viewModel.markFocusOnboardingSeen()
            }
        )
    }

    val pendingCelebration = celebration
    if (pendingCelebration != null && session == null) {
        FocusCelebrationDialog(
            data = pendingCelebration,
            arabic = arabic,
            onDismiss = { viewModel.dismissCelebration() },
            onOpenShop = { viewModel.openCityShopFromCelebration() }
        )
    }

    val event = cityEvent
    if (event != null) {
        CityEventDialog(
            event = event,
            arabic = arabic,
            onDismiss = { viewModel.consumeCityEvent() }
        )
    }
}

@Composable
private fun FocusTabBar(current: Int, arabic: Boolean, onSelect: (Int) -> Unit) {
    val p = LocalMuslimPalette.current
    val tabs: List<Triple<ImageVector, String, String>> = listOf(
        Triple(Icons.Outlined.SelfImprovement, "التركيز", "Focus"),
        Triple(Icons.Outlined.Home, "المدينة", "City"),
        Triple(Icons.Outlined.Bolt, "الإحصاءات", "Stats")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .glassSurface(shape = RoundedCornerShape(20.dp), elevation = 6.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, (icon, ar, en) ->
            val selected = current == index
            val shape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier
                                .shadow(
                                    elevation = 8.dp,
                                    shape = shape,
                                    ambientColor = p.violet.copy(alpha = 0.7f),
                                    spotColor = p.blue.copy(alpha = 0.5f)
                                )
                                .clip(shape)
                                .background(Brush.horizontalGradient(listOf(p.violet, p.blue)))
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.44f), Color.White.copy(alpha = 0.08f))),
                                    shape
                                )
                        } else {
                            Modifier
                                .clip(shape)
                                .background(Color.Transparent)
                        }
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    tr(arabic, ar, en),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
