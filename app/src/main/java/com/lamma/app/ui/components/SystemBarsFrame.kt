package com.lamma.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lamma.app.ui.theme.LocalLammaColors

/**
 * حدود النظام: حزام صلب تحت شريط الحالة وآخر تحت شريط التنقل، والمحتوى بينهما فقط.
 * يستهلك كل الهوامش (ومعها لوحة المفاتيح) حتى لا تتضاعف في الشاشات.
 */
@Composable
fun SystemBarsFrame(content: @Composable () -> Unit) {
    val bars = WindowInsets(
        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    )
    val navBand = MaterialTheme.colorScheme.background
    val sides = WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    val bottom = WindowInsets.navigationBars.union(WindowInsets.ime)
    val ext = LocalLammaColors.current
    Column(Modifier.fillMaxSize().background(navBand)) {
        Spacer(
            Modifier.fillMaxWidth()
                .background(ext.statusBand)
                .windowInsetsTopHeight(WindowInsets.statusBars.union(WindowInsets.displayCutout))
        )
        // في الوضع الداكن الحزام قريب من لون الرأس، فخط ذهبي رفيع يفصلهما
        if (ext.isDark) HorizontalDivider(thickness = 1.dp, color = ext.goldAccent.copy(alpha = 0.35f))
        Box(
            Modifier.weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(sides)
                .consumeWindowInsets(WindowInsets.systemBars.union(WindowInsets.displayCutout).union(WindowInsets.ime))
        ) { CompositionLocalProvider(LocalFrameBars provides bars) { content() } }
        Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(bottom))
    }
}

/** ارتفاع أشرطة النظام كما قيس في النافذة الرئيسية، لتستعمله النوافذ المنفصلة (الأوراق السفلية). */
val LocalFrameBars = staticCompositionLocalOf { WindowInsets(0, 0, 0, 0) }

/** هوامش محتوى الورقة السفلية: فوق شريط التنقل ولوحة المفاتيح وتحت شريط الحالة، دون تضاعف. */
@Composable
fun sheetWindowInsets(): WindowInsets =
    WindowInsets.systemBars.only(WindowInsetsSides.Vertical)
        .union(WindowInsets.ime)
        .union(LocalFrameBars.current)
