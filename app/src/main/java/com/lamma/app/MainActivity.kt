package com.lamma.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.ui.LammaApp
import com.lamma.app.ui.theme.LammaTheme
import androidx.compose.material3.MaterialTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
        }

        val container = (application as LammaApplication).container

        setContent {
            val settings by container.preferences.settingsFlow.collectAsState(initial = UserSettings())

            LaunchedEffect(settings.languageCode) {
                val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (currentTags != settings.languageCode) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(settings.languageCode))
                }
            }

            val layoutDirection = if (settings.languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                LammaTheme(themePreset = settings.themePreset) {
                    val bgArgb = MaterialTheme.colorScheme.background.toArgb()
                    val useDarkIcons = !settings.themePreset.isDark
                    SideEffect {
                        window.statusBarColor = bgArgb
                        window.navigationBarColor = bgArgb
                        val controller = WindowCompat.getInsetsController(window, window.decorView)
                        controller.isAppearanceLightStatusBars = useDarkIcons
                        controller.isAppearanceLightNavigationBars = useDarkIcons
                    }
                    LammaApp(
                        container = container,
                        settings = settings,
                        onLanguageChanged = { lang ->
                            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
                        }
                    )
                }
            }
        }
    }
}
