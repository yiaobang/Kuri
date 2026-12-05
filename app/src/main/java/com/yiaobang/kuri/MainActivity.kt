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
import com.yiaobang.kuri.ui.logs.LogsViewModel
import com.yiaobang.kuri.ui.settings.SettingsViewModel
import com.yiaobang.kuri.ui.theme.KuriTheme

class MainActivity : ComponentActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.factory(application)
    }
    private val logsViewModel: LogsViewModel by viewModels {
        LogsViewModel.factory(application)
    }

    private val requestSmsPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { settingsViewModel.refreshPermissions() }

    private val requestPhonePermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { settingsViewModel.refreshPermissions() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            KuriTheme {
                KuriApp(
                    settingsViewModel = settingsViewModel,
                    logsViewModel = logsViewModel,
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
                    onOpenNotificationSettings = {
                        try {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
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
        settingsViewModel.refreshPermissions()
        logsViewModel.refresh()
    }
}
