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
 * corner rank + suit pip (A/K/Q/J + Spade/Heart/Diamond/Club), and subtle suit watermark.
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
    val tint = suitTintColor(suit.isRed)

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

            // Large soft suit watermark in the bottom-end corner
            Icon(
                painter = painterResource(id = suit.iconRes),
                contentDescription = null,
                tint = tint.copy(alpha = ext.watermarkAlpha),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(54.dp)
            )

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

/**
 * Luxury Fanned Playing-Card Hero Header for Home Screen
 */
@Composable
fun PlayingCardHeroHeader(
    appName: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ext.cardFace),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.3.dp, ext.goldAccent.copy(alpha = 0.75f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Decorative Fanned Playing Cards Emblem on the trailing side
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(width = 112.dp, height = 74.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cardW = size.width * 0.44f
                    val cardH = size.height * 0.88f
                    val radius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

                    // Back-left card (Black Spade card)
                    rotate(degrees = -14f, pivot = Offset(size.width * 0.45f, size.height * 0.8f)) {
                        drawRoundRect(
                            color = Color(0xFFFAF6ED),
                            topLeft = Offset(size.width * 0.10f, size.height * 0.12f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = ext.suitBlack.copy(alpha = 0.55f),
                            topLeft = Offset(size.width * 0.10f, size.height * 0.12f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }

                    // Middle card (Gold Crown Royal Card)
                    rotate(degrees = 0f, pivot = Offset(size.width * 0.5f, size.height * 0.8f)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.28f, size.height * 0.05f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = ext.goldAccent,
                            topLeft = Offset(size.width * 0.28f, size.height * 0.05f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                    }

                    // Front-right card (Crimson Heart Card)
                    rotate(degrees = 14f, pivot = Offset(size.width * 0.55f, size.height * 0.8f)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.46f, size.height * 0.12f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius
                        )
                        drawRoundRect(
                            color = ext.suitRed.copy(alpha = 0.85f),
                            topLeft = Offset(size.width * 0.46f, size.height * 0.12f),
                            size = Size(cardW, cardH),
                            cornerRadius = radius,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
                // Crisp Suit Icons inside the fanned cards
                Icon(
                    painter = painterResource(id = R.drawable.ic_spade),
                    contentDescription = null,
                    tint = ext.suitBlack,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp, top = 4.dp).size(18.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_crown),
                    contentDescription = null,
                    tint = ext.goldAccent,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp).size(18.dp)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_heart),
                    contentDescription = null,
                    tint = ext.suitRed,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 16.dp, top = 4.dp).size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(end = 116.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_spade), null, tint = ext.suitBlack, modifier = Modifier.size(14.dp))
                    Icon(painterResource(R.drawable.ic_heart), null, tint = ext.suitRed, modifier = Modifier.size(14.dp))
                    Icon(painterResource(R.drawable.ic_diamond), null, tint = ext.suitRed, modifier = Modifier.size(14.dp))
                    Icon(painterResource(R.drawable.ic_club), null, tint = ext.suitBlack, modifier = Modifier.size(14.dp))
                }
                Text(
                    text = appName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
