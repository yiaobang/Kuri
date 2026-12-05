package com.yiaobang.kuri

import android.Manifest
import android.animation.ObjectAnimator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yiaobang.kuri.data.ThemeMode
import com.yiaobang.kuri.ui.KuriApp
import com.yiaobang.kuri.ui.brand.BrandIntro
import com.yiaobang.kuri.ui.home.HomeViewModel
import com.yiaobang.kuri.ui.settings.SettingsViewModel
import com.yiaobang.kuri.ui.theme.KuriTheme
import kotlinx.coroutines.delay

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

    override fun onCreate(savedInstanceState: Bundle?) {
        // Stage 1: native SplashScreen; dismiss with a smooth fade into the Compose intro.
        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { provider: SplashScreenViewProvider ->
            ObjectAnimator.ofFloat(provider.view, View.ALPHA, 1f, 0f).apply {
                duration = 200
                interpolator = DecelerateInterpolator()
                doOnEnd { provider.remove() }
                start()
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
                val ready by AppContainer.ready.collectAsStateWithLifecycle()
                var introDone by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(600)
                    introDone = true
                }
                // Stage 2: brand intro runs in parallel with the async config load,
                // then cross-fades into the main UI once both are finished.
                val showIntro = !ready || !introDone
                Crossfade(
                    targetState = showIntro,
                    animationSpec = tween(durationMillis = 300),
                    label = "introGate",
                ) { intro ->
                    if (intro) {
                        BrandIntro()
                    } else {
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
        }
    }

    override fun onResume() {
        super.onResume()
        if (AppContainer.isReady) homeViewModel.refresh()
    }
}
