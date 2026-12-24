package com.lamma.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.LammaExtendedColors
import com.lamma.app.ui.theme.LocalLammaColors

/** جوخ الطاولة بإضاءة من الأعلى وحافة نحاسية: سطح كل ما هو مهم في التطبيق. */
fun Modifier.felt(colors: LammaExtendedColors, shape: Shape, elevation: Dp = 6.dp): Modifier = this
    .shadow(elevation, shape, clip = false, ambientColor = colors.felt, spotColor = colors.felt)
    .border(1.2.dp, Brush.verticalGradient(listOf(GoldLight, GoldPrimary.copy(alpha = 0.45f))), shape)
    .background(colors.felt, shape)
    .drawBehind {
        val radius = maxOf(size.width, size.height) * 0.85f
        val outline = shape.createOutline(size, layoutDirection, this)
        val light = Brush.radialGradient(
            listOf(lerp(colors.felt, Color.White, 0.09f), colors.felt, lerp(colors.felt, Color.Black, 0.28f)),
            center = Offset(size.width * 0.5f, 0f),
            radius = radius
        )
        when (outline) {
            is Outline.Rounded ->
                drawPath(Path().apply { addRoundRect(outline.roundRect) }, light)
            is Outline.Generic -> drawPath(outline.path, light)
            is Outline.Rectangle -> drawRect(light)
        }
    }

/** رمز اللعبة أو البند داخل مربع ناعم بلون الرمز نفسه. */
@Composable
fun Emblem(iconRes: Int, tint: Color, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    val dark = LocalLammaColors.current.isDark
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.verticalGradient(
                    listOf(tint.copy(alpha = if (dark) 0.26f else 0.15f), tint.copy(alpha = if (dark) 0.12f else 0.06f))
                ),
                RoundedCornerShape(size * 0.32f)
            )
            .border(1.dp, tint.copy(alpha = 0.22f), RoundedCornerShape(size * 0.32f)),
        contentAlignment = Alignment.Center
    ) {
        LammaIcon(iconRes, null, tint = tint, modifier = Modifier.size(size * 0.54f))
    }
}
