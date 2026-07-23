package com.example.planora

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.planora.localization.ProvideLocalizedApp
import com.example.planora.data.security.AppLockManager
import com.example.planora.presentation.security.AppLockScreen
import javax.inject.Inject
import com.example.planora.presentation.navigation.PlanoraApp
import com.example.planora.presentation.onboarding.OnboardingRoute
import com.example.planora.presentation.settings.SettingsViewModel
import com.example.planora.ui.theme.PlanoraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @Inject lateinit var appLockManager: AppLockManager
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SettingsViewModel = hiltViewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            LaunchedEffect(settings.notificationsEnabled, settings.onboardingCompleted) {
                if (settings.onboardingCompleted && settings.notificationsEnabled && Build.VERSION.SDK_INT >= 33) {
                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            var unlocked by rememberSaveable { mutableStateOf(!appLockManager.enabled) }
            ProvideLocalizedApp(settings) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * settings.fontScale)) {
                    PlanoraTheme(settings.language, settings.themeMode, settings.palette, settings.highContrast) {
                        if (!unlocked) AppLockScreen(appLockManager) { unlocked = true } else if (settings.onboardingCompleted) PlanoraApp() else OnboardingRoute()
                    }
                }
            }
        }
    }
}
