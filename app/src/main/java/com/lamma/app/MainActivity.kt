package com.lamma.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowCompat
import com.lamma.app.ui.LammaApp
import com.lamma.app.ui.components.SystemBarsFrame
import com.lamma.app.ui.theme.LammaTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"))
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val container = (application as LammaApplication).container

        setContent {
            // لا يُرسم شيء قبل قراءة الإعدادات حتى لا يومض مظهر أو لغة غير المختارة
            val saved by container.preferences.settingsFlow.collectAsState(initial = null)
            val settings = saved ?: return@setContent

            LaunchedEffect(settings.languageCode) {
                val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (currentTags != settings.languageCode) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(settings.languageCode))
                }
            }

            val layoutDirection = if (settings.languageCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                LammaTheme(themePreset = settings.themePreset) {
                    val darkTheme = settings.themePreset.isDark
                    SideEffect {
                        // الحزام العلوي غامق دائماً، والسفلي بلون سطح التطبيق
                        val controller = WindowCompat.getInsetsController(window, window.decorView)
                        controller.isAppearanceLightStatusBars = false
                        controller.isAppearanceLightNavigationBars = !darkTheme
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            window.isNavigationBarContrastEnforced = false
                            window.isStatusBarContrastEnforced = false
                        }
                    }
                    SystemBarsFrame {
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
}
