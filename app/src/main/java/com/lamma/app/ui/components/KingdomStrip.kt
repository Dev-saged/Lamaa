package com.lamma.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.domain.engine.KingdomStatus
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.theme.LocalLammaColors

/** الممالك الأربع بترتيب اللعب من اللاعب البادئ، ولكل مملكة نقطة عن كل جولة فيها. */
@Composable
fun KingdomStrip(
    status: KingdomStatus,
    startingSeat: Int,
    names: List<String>,
    finished: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalLammaColors.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { step ->
            val current = !finished && step == status.passed
            val played = when {
                finished || step < status.passed -> status.rounds
                current -> status.round - 1
                else -> 0
            }
            val shape = RoundedCornerShape(16.dp)
            val ink = if (current) colors.onFelt else MaterialTheme.colorScheme.onSurface
            val name = names[(startingSeat + step) % 4]
            val description = stringResource(R.string.kingdom_cell_desc, name, played.toString(), status.rounds.toString())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (current) Modifier.felt(colors, shape, elevation = 4.dp)
                        else Modifier.background(colors.cardFace, shape).border(BorderStroke(1.dp, colors.cardInnerBorder), shape)
                    )
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.labelLarge,
                    color = ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    val gold = if (current) GoldLight else colors.goldAccent
                    repeat(status.rounds) { round ->
                        Box(
                            Modifier.size(8.dp).then(
                                if (round < played) Modifier.background(gold, CircleShape)
                                else Modifier.border(1.5.dp, gold.copy(alpha = if (current) 1f else 0.55f), CircleShape)
                            )
                        )
                    }
                }
            }
        }
    }
}
