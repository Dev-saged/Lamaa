package com.lamma.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.ui.motion.MotionSpecs
import com.lamma.app.ui.motion.rememberMotionEnabled
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.LocalLammaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** لحظة كبيرة في اللعب. [id] يميّز لحظتين متتاليتين من النوع نفسه. */
data class StampMoment(
    val category: CommentaryCategory,
    val names: String,
    val kingdomNumber: Int = 0,
    val id: Long = System.nanoTime()
)

private fun stampOf(category: CommentaryCategory): Pair<Int, Int>? = when (category) {
    CommentaryCategory.KABOOT -> R.string.moment_kaboot to R.drawable.ic_crown
    CommentaryCategory.COMEBACK_FLIP -> R.string.moment_comeback to R.drawable.ic_double
    CommentaryCategory.STREAK -> R.string.moment_streak to R.drawable.ic_spark
    CommentaryCategory.TRIX_FIRST -> R.string.moment_trix to R.drawable.ic_cards
    CommentaryCategory.FIRST_KINGDOM,
    CommentaryCategory.NEXT_KINGDOM -> R.string.moment_kingdom to R.drawable.ic_crown
    CommentaryCategory.LAST_KINGDOM -> R.string.moment_last_kingdom to R.drawable.ic_crown
    CommentaryCategory.BIG_BID -> R.string.moment_big_bid to R.drawable.ic_trophy
    CommentaryCategory.NEAR_WIN -> R.string.moment_near_win to R.drawable.ic_trophy
    else -> null
}

/** ختم من الجوخ والذهب ينزل على الشاشة مع ضربة الطبلة ثم يختفي وحده، ولا يمنع اللمس تحته. */
@Composable
fun MomentStamp(moment: StampMoment?, modifier: Modifier = Modifier) {
    val (textRes, iconRes) = moment?.let { stampOf(it.category) } ?: return
    val colors = LocalLammaColors.current
    val motion = rememberMotionEnabled()
    var visible by remember(moment.id) { mutableStateOf(true) }
    val scale = remember(moment.id) { Animatable(if (motion) 1.7f else 1f) }
    val alpha = remember(moment.id) { Animatable(if (motion) 0f else 1f) }
    val spin = remember(moment.id) { Animatable(0f) }

    LaunchedEffect(moment.id) {
        if (motion) {
            launch { spin.animateTo(40f, tween(VISIBLE_MS.toInt() + 600, easing = LinearEasing)) }
            launch { alpha.animateTo(1f, tween(MotionSpecs.PressMs)) }
            scale.animateTo(1f, MotionSpecs.enter())
        }
        delay(VISIBLE_MS)
        if (motion) alpha.animateTo(0f, tween(MotionSpecs.MaxMs))
        visible = false
    }
    if (!visible) return

    Box(modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(420.dp)) {
            rotate(spin.value) {
                val radius = size.minDimension / 2
                val glow = Brush.radialGradient(
                    0f to GoldLight.copy(alpha = 0.55f),
                    0.55f to GoldPrimary.copy(alpha = 0.28f),
                    1f to Color.Transparent,
                    radius = radius
                )
                val rays = Path()
                repeat(RAYS) { i ->
                    val from = 2 * PI * i / RAYS
                    val to = from + PI / RAYS
                    rays.moveTo(center.x, center.y)
                    rays.lineTo(center.x + radius * cos(from).toFloat(), center.y + radius * sin(from).toFloat())
                    rays.lineTo(center.x + radius * cos(to).toFloat(), center.y + radius * sin(to).toFloat())
                    rays.close()
                }
                drawPath(rays, glow)
            }
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                .widthIn(min = 220.dp, max = 340.dp)
                .felt(colors, RoundedCornerShape(28.dp), elevation = 18.dp)
                .padding(horizontal = 28.dp, vertical = 22.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LammaIcon(iconRes, null, modifier = Modifier.size(48.dp), tint = GoldLight)
            Text(
                stringResource(textRes, moment.kingdomNumber.toString()),
                style = MaterialTheme.typography.displaySmall,
                color = GoldLight,
                textAlign = TextAlign.Center
            )
            if (moment.names.isNotBlank()) {
                Text(
                    moment.names,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onFelt,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private const val VISIBLE_MS = 2_000L
private const val RAYS = 16
