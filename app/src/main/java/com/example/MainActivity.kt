package com.example

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AccessibilityDisclosureDialog
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.theme.CaptainFilterTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            CaptainFilterTheme(themePreference = uiState.config.themePreference) {
                CaptainFilterRoot(
                    viewModel = viewModel,
                    onOpenAccessibilitySettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        } catch (_: Exception) {
                            startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshServiceStatus()
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.RULES, R.string.nav_rules, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_rules"),
    NavDestination(AppTab.APPS, R.string.nav_apps, Icons.Rounded.Apps, Icons.Outlined.Apps, "nav_apps"),
    NavDestination(AppTab.HISTORY, R.string.nav_history, Icons.Rounded.History, Icons.Outlined.History, "nav_history")
)

@Composable
private fun CaptainFilterRoot(
    viewModel: MainViewModel,
    onOpenAccessibilitySettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showSimulator by remember { mutableStateOf(false) }
    var showDisclosure by remember { mutableStateOf(false) }

    val serviceReady = uiState.isServiceConnected || uiState.isServiceEnabledInSettings

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!showSimulator) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    NAV_DESTINATIONS.forEach { dest ->
                        val selected = currentTab == dest.tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = dest.tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showSimulator) {
                SimulatorScreen(
                    apps = uiState.apps,
                    config = uiState.config,
                    onSaveResult = viewModel::saveSimulatedDecision,
                    onBack = { showSimulator = false }
                )
            } else {
                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        uiState = uiState,
                        onToggleMaster = viewModel::setMasterEnabled,
                        onSelectMode = viewModel::setMode,
                        onToggleApp = viewModel::toggleAppEnabled,
                        onOpenDisclosure = { showDisclosure = true },
                        onOpenSimulator = { showSimulator = true },
                        onOpenRules = { currentTab = AppTab.RULES },
                        onOpenHistory = { currentTab = AppTab.HISTORY }
                    )
                    AppTab.RULES -> RulesScreen(
                        config = uiState.config,
                        onMinPriceChange = viewModel::setMinPriceJod,
                        onUseMaxPriceChange = viewModel::setUseMaxPrice,
                        onMaxPriceChange = viewModel::setMaxPriceJod,
                        onMaxEtaChange = viewModel::setMaxPickupMinutes,
                        onUseMinRateChange = viewModel::setUseMinJodPerMinute,
                        onMinRateChange = viewModel::setMinJodPerMinute,
                        onModeChange = viewModel::setMode,
                        onDelayChange = viewModel::setActionDelayMs,
                        onVibrateChange = viewModel::setVibrateOnDecision,
                        onNotifyChange = viewModel::setNotifyOnDecision,
                        onThemeChange = viewModel::setThemePreference
                    )
                    AppTab.APPS -> AppsScreen(
                        apps = uiState.apps,
                        config = uiState.config,
                        isServiceReady = serviceReady,
                        onToggleApp = viewModel::toggleAppEnabled,
                        onSaveApp = viewModel::saveApp,
                        onDeleteCustomApp = viewModel::deleteCustomApp,
                        onOpenDisclosure = { showDisclosure = true }
                    )
                    AppTab.HISTORY -> HistoryScreen(
                        decisions = uiState.decisions,
                        stats = uiState.stats,
                        onDeleteDecision = viewModel::deleteDecision,
                        onClearAll = viewModel::clearHistory,
                        onOpenSimulator = { showSimulator = true }
                    )
                }
            }
        }
    }

    if (showDisclosure) {
        AccessibilityDisclosureDialog(
            onConfirm = {
                showDisclosure = false
                onOpenAccessibilitySettings()
            },
            onDismiss = { showDisclosure = false }
        )
    }
}
