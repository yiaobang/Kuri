package com.yiaobang.kuri.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home as OutlinedHome
import androidx.compose.material.icons.outlined.Settings as OutlinedSettings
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.R
import com.yiaobang.kuri.ui.home.HomeRoute
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsRoute
import com.yiaobang.kuri.ui.settings.SettingsViewModel
import com.yiaobang.kuri.ui.theme.KuriTheme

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
private fun tabIcon(selectedTab: Int, index: Int): ImageVector = when (index) {
    0 -> if (selectedTab == index) Icons.Filled.Home else Icons.Outlined.OutlinedHome
    else -> if (selectedTab == index) Icons.Filled.Settings else Icons.Outlined.OutlinedSettings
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
    // Read-only observation for the top-bar badge; ViewModel state is untouched.
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val listening = homeUiState.enabled

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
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
                },
                actions = {
                    val badgeContainer = if (listening) {
                        KuriTheme.colors.successContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeContent = if (listening) {
                        KuriTheme.colors.onSuccessContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val dotColor = if (listening) {
                        KuriTheme.colors.success
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeContainer,
                        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .background(dotColor, CircleShape),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (listening) R.string.home_status_listening
                                    else R.string.home_status_stopped
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeContent,
                            )
                        }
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
            )

            else -> SettingsRoute(
                viewModel = settingsViewModel,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }
}
