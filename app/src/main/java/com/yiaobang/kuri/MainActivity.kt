package com.yiaobang.kuri

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.ui.KuriApp
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsViewModel
import com.yiaobang.kuri.ui.theme.KuriTheme

// AppCompatActivity (not ComponentActivity): required so AppCompatDelegate
// setApplicationLocales actually recreates the UI when the in-app language changes
// on devices below API 33.
class MainActivity : AppCompatActivity() {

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

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Native splash stays up until the async container init publishes ready;
        // no artificial delay and no second in-app intro screen.
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !AppContainer.ready.value }
        splashScreen.setOnExitAnimationListener { provider ->
            val icon = provider.iconView
            icon.pivotX = icon.width / 2f
            icon.pivotY = icon.height / 2f
            ObjectAnimator.ofPropertyValuesHolder(
                icon,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.12f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.12f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f),
            ).apply {
                duration = 250L
                interpolator = DecelerateInterpolator()
                doOnEnd { provider.remove() }
                start()
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            // Observe the user's appearance preference; applies instantly on change.
            val themeMode by AppContainer.appearanceStore.themeMode
                .collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Keep system bars in sync so status/navigation icons stay legible
            // in both light and dark app themes.
            DisposableEffect(themeMode) {
                val style = SystemBarStyle.auto(
                    lightScrim = android.graphics.Color.TRANSPARENT,
                    darkScrim = android.graphics.Color.TRANSPARENT,
                ) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            KuriTheme(darkTheme = darkTheme) {
                // ViewModel factories touch AppContainer stores, so keep Compose
                // from creating them until init publishes ready. The native
                // splash still covers this frame; nothing is shown in between.
                val ready by AppContainer.ready.collectAsStateWithLifecycle()
                if (ready) {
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
                        onOpenNotificationListenerSettings = {
                            try {
                                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            } catch (_: Exception) {
                                // Device does not offer this settings screen.
                            }
                        },
                    )
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (AppContainer.isReady) homeViewModel.refresh()
    }
}
