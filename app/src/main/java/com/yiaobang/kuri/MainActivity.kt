package com.yiaobang.kuri

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.yiaobang.kuri.ui.KuriApp
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsViewModel
import com.yiaobang.kuri.ui.theme.KuriTheme

class MainActivity : ComponentActivity() {

    private val homeViewModel: HomeViewModel by viewModels {
        HomeViewModel.factory(application)
    }
    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.factory(application)
    }

    private val requestSmsPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { homeViewModel.refresh() }

    private val requestPhonePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { homeViewModel.refresh() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            KuriTheme {
                KuriApp(
                    homeViewModel = homeViewModel,
                    settingsViewModel = settingsViewModel,
                    onRequestSmsPermission = {
                        requestSmsPermissions.launch(
                            arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
                        )
                    },
                    onRequestPhonePermission = {
                        requestPhonePermission.launch(Manifest.permission.READ_PHONE_STATE)
                    },
                    onOpenBatterySettings = {
                        try {
                            startActivity(
                                Intent(
                                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                    Uri.parse("package:$packageName"),
                                )
                            )
                        } catch (_: Exception) {
                            // Device does not offer this settings screen.
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        homeViewModel.refresh()
    }
}
