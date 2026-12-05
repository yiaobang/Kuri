package com.yiaobang.kuri.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yiaobang.kuri.R
import com.yiaobang.kuri.ui.home.HomeRoute
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsRoute
import com.yiaobang.kuri.ui.settings.SettingsViewModel

@Composable
fun KuriApp(
    homeViewModel: HomeViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        if (useRail) {
            Row {
                KuriRail(selectedTab) { selectedTab = it }
                KuriContent(
                    selectedTab = selectedTab,
                    homeViewModel = homeViewModel,
                    settingsViewModel = settingsViewModel,
                    snackbarHostState = snackbarHostState,
                    modifier = Modifier.weight(1f),
                    showBottomBar = false,
                    onSelectTab = { selectedTab = it },
                    onRequestSmsPermission = onRequestSmsPermission,
                    onRequestPhonePermission = onRequestPhonePermission,
                    onOpenBatterySettings = onOpenBatterySettings,
                )
            }
        } else {
            KuriContent(
                selectedTab = selectedTab,
                homeViewModel = homeViewModel,
                settingsViewModel = settingsViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.fillMaxSize(),
                showBottomBar = true,
                onSelectTab = { selectedTab = it },
                onRequestSmsPermission = onRequestSmsPermission,
                onRequestPhonePermission = onRequestPhonePermission,
                onOpenBatterySettings = onOpenBatterySettings,
            )
        }
    }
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
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_home)) },
            colors = itemColors,
        )
        NavigationRailItem(
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_settings)) },
            colors = itemColors,
        )
    }
}

@Composable
private fun KuriContent(
    selectedTab: Int,
    homeViewModel: HomeViewModel,
    settingsViewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    showBottomBar: Boolean = true,
    onSelectTab: (Int) -> Unit = {},
    onRequestSmsPermission: () -> Unit = {},
    onRequestPhonePermission: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name))
                        Text(
                            stringResource(R.string.subtitle),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
            )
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
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) },
                        colors = itemColors,
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { onSelectTab(1) },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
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
            )

            else -> SettingsRoute(
                viewModel = settingsViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
