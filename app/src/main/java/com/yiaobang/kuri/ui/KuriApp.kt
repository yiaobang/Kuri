package com.yiaobang.kuri.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.ui.home.HomeRoute
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsRoute
import com.yiaobang.kuri.ui.settings.SettingsSection
import com.yiaobang.kuri.ui.settings.SettingsViewModel

@Composable
fun KuriApp(
    homeViewModel: HomeViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenNotificationListenerSettings: () -> Unit = {},
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    // 0 = settings home; 1..N = the matching SettingsSection page.
    var settingsPage by rememberSaveable { mutableIntStateOf(0) }
    // Where a settings subpage should return to: 0 = overview, 1 = settings home.
    var settingsReturnTab by rememberSaveable { mutableIntStateOf(1) }
    val settingsSection = SettingsSection.fromPage(settingsPage)
    val isSettingsDetail = selectedTab == 1 && settingsSection != null
    val snackbarHostState = remember { SnackbarHostState() }

    val selectTab: (Int) -> Unit = { tab ->
        selectedTab = tab
        settingsPage = 0
        settingsReturnTab = tab
    }
    val openSettingsSection: (SettingsSection, Int) -> Unit = { section, fromTab ->
        settingsReturnTab = fromTab
        settingsPage = SettingsSection.pageOf(section)
        selectedTab = 1
    }
    val backFromSettings: () -> Unit = {
        val target = settingsReturnTab
        settingsPage = 0
        selectedTab = target
    }

    // A subpage consumes the hardware / gesture back key and returns to its
    // origin: the settings home, or the overview when it was opened from the
    // environment check.
    BackHandler(enabled = isSettingsDetail) {
        backFromSettings()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && !isSettingsDetail
        if (useRail) {
            Row {
                KuriRail(selectedTab, selectTab)
                KuriContent(
                    selectedTab = selectedTab,
                    settingsSection = settingsSection,
                    homeViewModel = homeViewModel,
                    settingsViewModel = settingsViewModel,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.weight(1f),
                    showBottomBar = false,
                    onSelectTab = selectTab,
                    onOpenSettingsSection = { section -> openSettingsSection(section, 1) },
                    onOpenSettingsSectionFromHome = { section -> openSettingsSection(section, 0) },
                    onBackFromSettings = backFromSettings,
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                )
            }
        } else {
            KuriContent(
                selectedTab = selectedTab,
                settingsSection = settingsSection,
                homeViewModel = homeViewModel,
                settingsViewModel = settingsViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.fillMaxSize(),
                showBottomBar = !isSettingsDetail,
                onSelectTab = selectTab,
                onOpenSettingsSection = { section -> openSettingsSection(section, 1) },
                onOpenSettingsSectionFromHome = { section -> openSettingsSection(section, 0) },
                onBackFromSettings = backFromSettings,
                onRequestSmsPermission = onRequestSmsPermission,
                onRequestPhonePermission = onRequestPhonePermission,
                onOpenBatterySettings = onOpenBatterySettings,
                onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
            )
        }
    }
}

@Composable
private fun tabIcon(selectedTab: Int, index: Int): ImageVector = when (index) {
    0 -> if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home
    else -> if (selectedTab == 1) Icons.Filled.Settings else Icons.Outlined.Settings
}

@Composable
private fun KuriRail(selectedTab: Int, onSelect: (Int) -> Unit) {
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
    )
    NavigationRail {
        NavigationRailItem(
            selected = selectedTab == 0,
            onClick = { onSelect(0) },
            icon = { Icon(tabIcon(selectedTab, 0), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = itemColors,
        )
        NavigationRailItem(
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            icon = { Icon(tabIcon(selectedTab, 1), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = itemColors,
        )
    }
}

@Composable
private fun KuriContent(
    selectedTab: Int,
    settingsSection: SettingsSection?,
    homeViewModel: HomeViewModel,
    settingsViewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    showBottomBar: Boolean = true,
    onSelectTab: (Int) -> Unit = {},
    onOpenSettingsSection: (SettingsSection) -> Unit = {},
    onOpenSettingsSectionFromHome: (SettingsSection) -> Unit = {},
    onBackFromSettings: () -> Unit = {},
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onOpenNotificationListenerSettings: () -> Unit = {},
) {
    // Read-only observation for the permission rows; ViewModel state is untouched.
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val isSettingsDetail = selectedTab == 1 && settingsSection != null

    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        if (isSettingsDetail) {
                            IconButton(onClick = onBackFromSettings) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = stringResource(R.string.settings_back),
                                )
                            }
                        }
                    },
                    // No status capsule and no decorative menu here: the overview
                    // already owns the master switch, so the bar stays title-only.
                    title = {
                        if (isSettingsDetail) {
                            Text(
                                text = stringResource(settingsSection!!.titleRes),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        } else if (selectedTab == 0) {
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                                Text(
                                    text = stringResource(R.string.subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.settings_title),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    },
                )
                // Hairline between the title block (app name + subtitle) and the
                // body, matching the flat divider-only language of the pages.
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                val itemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                )
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { onSelectTab(0) },
                        icon = { Icon(tabIcon(selectedTab, 0), contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { onSelectTab(1) },
                        icon = { Icon(tabIcon(selectedTab, 1), contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_settings)) },
                        colors = itemColors,
                    )
                }
            }
        },
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeRoute(
                viewModel = homeViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.padding(innerPadding),
                onRequestSmsPermission = onRequestSmsPermission,
                onRequestPhonePermission = onRequestPhonePermission,
                onOpenBatterySettings = onOpenBatterySettings,
                onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
                onOpenMailService = {
                    // Environment check needs the dedicated mail subpage, and
                    // back must return here rather than to the settings home.
                    onOpenSettingsSectionFromHome(SettingsSection.MAIL)
                },
            )

            else -> SettingsRoute(
                viewModel = settingsViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.padding(innerPadding),
                section = settingsSection,
                smsGranted = homeUiState.smsGranted,
                phoneGranted = homeUiState.phoneGranted,
                batteryExempt = homeUiState.batteryExempt,
                notificationAccessGranted = homeUiState.notificationAccessGranted,
                onOpenSection = onOpenSettingsSection,
                onRequestSmsPermission = onRequestSmsPermission,
                onRequestPhonePermission = onRequestPhonePermission,
                onOpenBatterySettings = onOpenBatterySettings,
                onOpenNotificationListenerSettings = onOpenNotificationListenerSettings,
            )
        }
    }
}
