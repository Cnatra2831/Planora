package com.example.planora.localization

import android.content.res.Configuration
import android.view.ContextThemeWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.LayoutDirection.Ltr
import androidx.compose.ui.unit.LayoutDirection.Rtl
import com.example.planora.domain.settings.AppLanguage
import com.example.planora.domain.settings.AppSettings
import java.util.Locale

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

@Composable
fun ProvideLocalizedApp(
    settings: AppSettings,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val locale = remember(settings.language) {
        Locale.forLanguageTag(settings.language.languageTag)
    }
    val configuration = remember(baseConfiguration, locale) {
        Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    /*
     * Hilt's Compose ViewModel factory walks LocalContext's ContextWrapper chain
     * to find the hosting Activity. createConfigurationContext() returns a bare
     * ContextImpl, which removes that Activity from the chain and crashes every
     * hiltViewModel() below this provider. ContextThemeWrapper applies the same
     * locale override while retaining the Activity as its base context.
     */
    val localizedContext = remember(baseContext, configuration) {
        ContextThemeWrapper(baseContext, baseContext.theme).apply {
            applyOverrideConfiguration(configuration)
        }
    }
    val direction: LayoutDirection =
        if (settings.language == AppLanguage.PERSIAN) Rtl else Ltr

    CompositionLocalProvider(
        LocalAppSettings provides settings,
        LocalContext provides localizedContext,
        LocalConfiguration provides configuration,
        LocalLayoutDirection provides direction,
        content = content,
    )
}
