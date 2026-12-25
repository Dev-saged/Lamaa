package com.lamma.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.domain.model.teamNames
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.LocalLammaColors

@Composable
fun teamTitle(names: List<String>, side: Int): String =
    teamNames(names, side).joinToString(stringResource(R.string.team_join))

/** لوحة الشراكة: فريقان على جوخ واحد، رقم كبير لكل فريق وكم بقي له. */
@Composable
fun TeamBoard(
    names: List<String>,
    teamTotals: List<Int>,
    target: Int,
    modifier: Modifier = Modifier,
    partnerTotals: List<Int>? = null
) {
    val colors = LocalLammaColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .felt(colors, RoundedCornerShape(28.dp), elevation = 10.dp)
            .height(IntrinsicSize.Min)
            .padding(vertical = 20.dp)
    ) {
        repeat(2) { side ->
            if (side == 1) {
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, GoldPrimary.copy(alpha = 0.7f), Color.Transparent)
                            )
                        )
                )
            }
            TeamHalf(
                title = teamTitle(names, side),
                total = teamTotals[side],
                target = target,
                leads = teamTotals[side] > teamTotals[1 - side],
                partners = partnerTotals?.let { points ->
                    listOf(side, side + 2).filter { names[it].isNotBlank() }
                        .joinToString("، ") { "${names[it]} ${number(points[it])}" }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TeamHalf(
    title: String,
    total: Int,
    target: Int,
    leads: Boolean,
    partners: String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalLammaColors.current
    // حجم الرقم ثابت مهما كبر خط الجهاز حتى لا يخرج من نصف اللوحة
    val numberSize = with(LocalDensity.current) { (if (total.toString().length > 4) 42.dp else 58.dp).toSp() }
    val progress by animateFloatAsState(
        if (target > 0) (total.toFloat() / target).coerceIn(0f, 1f) else 0f, label = "team_progress"
    )
    Column(
        modifier = modifier.padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(Modifier.height(24.dp), contentAlignment = Alignment.Center) {
            if (leads) LammaIcon(R.drawable.ic_crown, null, Modifier.size(24.dp), tint = GoldLight)
        }
        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onFelt,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        AnimatedScoreText(
            score = total,
            color = if (leads) GoldLight else colors.onFelt,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = numberSize, lineHeight = numberSize * 1.15f)
        )
        if (partners != null) {
            Text(
                partners,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onFelt,
                textAlign = TextAlign.Center
            )
        }
        if (target > 0) {
            Box(
                Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color.Black.copy(alpha = 0.28f), CircleShape)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(GoldPrimary, GoldLight)), CircleShape)
                )
            }
            Text(
                if (total >= target) stringResource(R.string.team_reached)
                else stringResource(R.string.team_remaining, number(target - total)),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onFelt
            )
        }
    }
}
