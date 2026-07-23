package com.example.planora.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.planora.domain.settings.AppLanguage
import com.example.planora.domain.settings.ThemeMode

@Composable
fun PlanoraTheme(language: AppLanguage, themeMode: ThemeMode, palette:String="INDIGO", highContrast:Boolean=false, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark && highContrast -> darkColorScheme(primary=androidx.compose.ui.graphics.Color.White,onSurface=androidx.compose.ui.graphics.Color.White)
        highContrast -> lightColorScheme(primary=androidx.compose.ui.graphics.Color.Black,onSurface=androidx.compose.ui.graphics.Color.Black)
        dark -> when(palette){"GREEN"->darkColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF77DFA0));"ORANGE"->darkColorScheme(primary=androidx.compose.ui.graphics.Color(0xFFFFB77A));else->darkColorScheme()}
        else -> when(palette){"GREEN"->lightColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF006D3B));"ORANGE"->lightColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF8A4A00));else->lightColorScheme()}
    }
    MaterialTheme(
        colorScheme = colors,
        typography = if (language == AppLanguage.PERSIAN) PersianTypography else EnglishTypography,
        content = content,
    )
}
