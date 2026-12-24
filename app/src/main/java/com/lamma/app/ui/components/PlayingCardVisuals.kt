package com.lamma.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.ui.theme.LocalLammaColors

data class PlayingCardSuit(
    val rankSymbol: String,
    @DrawableRes val iconRes: Int,
    val isRed: Boolean
)

val SEAT_SUITS = listOf(
    PlayingCardSuit("A", R.drawable.ic_spade, isRed = false),
    PlayingCardSuit("K", R.drawable.ic_heart, isRed = true),
    PlayingCardSuit("Q", R.drawable.ic_diamond, isRed = true),
    PlayingCardSuit("J", R.drawable.ic_club, isRed = false)
)

@Composable
fun suitTintColor(isRed: Boolean): Color {
    val ext = LocalLammaColors.current
    return if (isRed) ext.suitRed else ext.suitBlack
}

/**
 * Luxury Playing-Card Container with crisp card paper, double inner deck trim,
 * corner rank + suit pip (A/K/Q/J + Spade/Heart/Diamond/Club).
 */
@Composable
fun LuxuryPlayingCard(
    suit: PlayingCardSuit,
    borderColor: Color,
    borderWidthDp: Float = 1.2f,
    elevationDp: Float = 4f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalLammaColors.current

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardFace),
        elevation = CardDefaults.cardElevation(defaultElevation = elevationDp.dp),
        border = BorderStroke(borderWidthDp.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle inner playing-card frame line
            Canvas(modifier = Modifier.matchParentSize()) {
                val inset = 5.dp.toPx()
                drawRoundRect(
                    color = ext.cardInnerBorder.copy(alpha = 0.7f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Main content
            content()
        }
    }
}

/**
 * Small Playing-Card Corner Badge showing Rank (A, K, Q, J) + Authentic Suit Emblem
 */
@Composable
fun CardCornerPip(
    suit: PlayingCardSuit,
    modifier: Modifier = Modifier
) {
    val tint = suitTintColor(suit.isRed)
    val ext = LocalLammaColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = tint.copy(alpha = if (ext.isDark) 0.18f else 0.08f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = suit.rankSymbol,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = tint
            )
            Icon(
                painter = painterResource(id = suit.iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}
