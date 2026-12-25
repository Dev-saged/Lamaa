package com.lamma.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.Multiplier
import com.lamma.app.domain.model.RoundCalculationResult
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.ui.theme.LocalLammaColors

private const val TRICKS = 13

/** جولة طرنيب شراكة: مين طلب، كم طلب، جابها أو لا، وكم لمّة. */
@Composable
fun TeamBidEntry(
    gameType: GameType,
    rules: GameRulesConfig,
    names: List<String>,
    teamTotals: List<Int>,
    initial: TarneebRoundInput?,
    onEditByHand: (() -> Unit)?,
    onSave: (TarneebRoundInput, RoundCalculationResult) -> Unit
) {
    val firstMade = initial == null || initial.bidderTricks >= initial.teamBid
    var bidder by rememberSaveable { mutableIntStateOf(initial?.biddingTeam ?: -1) }
    var bid by rememberSaveable { mutableIntStateOf(initial?.teamBid ?: rules.minBid) }
    var made by rememberSaveable { mutableStateOf(firstMade) }
    // لمّات الطالب إن نجح، ولمّات الخصم إن خسر الطالب
    var tricks by rememberSaveable {
        mutableIntStateOf(
            when {
                initial == null -> rules.minBid
                firstMade -> initial.bidderTricks
                else -> TRICKS - initial.bidderTricks
            }
        )
    }
    var multiplier by rememberSaveable { mutableStateOf(initial?.multiplier ?: Multiplier.NORMAL) }

    // أقل ما يثبت النتيجة: قيمة الطلب للناجح، وما يكسر الطلب للخصم
    fun least(forBid: Int, success: Boolean) = if (success) forBid else TRICKS - forBid + 1

    val bidderTricks = if (made) tricks else TRICKS - tricks
    val side = bidder.coerceAtLeast(0)
    val input = TarneebRoundInput(
        biddingTeam = side,
        teamBid = bid,
        teamATricks = if (side == 0) bidderTricks else TRICKS - bidderTricks,
        teamBTricks = if (side == 1) bidderTricks else TRICKS - bidderTricks,
        multiplier = multiplier,
        kabootDeclared = bid == TRICKS
    )
    val result = TarneebEngine.calculateRound(gameType, input, rules)
    val chosen = bidder >= 0

    Text(
        stringResource(if (initial == null) R.string.score_add_round else R.string.score_edit_round),
        style = MaterialTheme.typography.titleLarge
    )

    Step(stringResource(R.string.team_who_bid)) {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(2) { team ->
                Choice(
                    selected = bidder == team,
                    onClick = { bidder = team },
                    modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = 68.dp)
                ) { color ->
                    Text(
                        teamTitle(names, team),
                        style = MaterialTheme.typography.titleMedium,
                        color = color,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }

    Step(stringResource(if (bid == TRICKS) R.string.team_how_much_kaboot else R.string.team_how_much)) {
        NumberChoices((rules.minBid..rules.maxBid).toList(), bid) {
            bid = it
            tricks = least(it, made)
        }
    }

    Step(stringResource(R.string.team_result)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(true to R.string.team_made, false to R.string.team_failed).forEach { (success, label) ->
                Choice(
                    selected = made == success,
                    onClick = {
                        made = success
                        tricks = least(bid, success)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { color ->
                    Text(stringResource(label), style = MaterialTheme.typography.titleMedium, color = color)
                }
            }
        }
    }

    Step(stringResource(if (made) R.string.team_bidder_tricks else R.string.team_other_tricks)) {
        NumberChoices((least(bid, made)..TRICKS).toList(), tricks) { tricks = it }
    }

    if (gameType != GameType.TARNEEB_CLASSIC && rules.allowDoubling) {
        UniformSegmentedControl(
            options = listOf(
                Multiplier.NORMAL to stringResource(R.string.label_mult_normal),
                Multiplier.DOUBLE to stringResource(R.string.label_mult_double),
                Multiplier.REDOUBLE to stringResource(R.string.label_mult_redouble)
            ),
            selected = multiplier,
            onSelect = { multiplier = it }
        )
    }

    if (chosen) {
        OutcomePreview(names, teamTotals, listOf(result.teamADelta, result.teamBDelta), result.isKaboot)
    }

    Button(
        enabled = chosen && result.isValid,
        onClick = { onSave(input, result) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        if (chosen) {
            LammaIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            stringResource(if (chosen) R.string.score_save_round else R.string.team_pick_first),
            style = MaterialTheme.typography.titleMedium
        )
    }
    if (onEditByHand != null) {
        TextButton(onClick = onEditByHand, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.team_edit_by_hand))
        }
    }
}

private val TarneebRoundInput.bidderTricks: Int
    get() = if (biddingTeam == 0) teamATricks else teamBTricks

@Composable
private fun Step(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
private fun Choice(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Color) -> Unit
) {
    val colors = LocalLammaColors.current
    val shape = RoundedCornerShape(18.dp)
    val look = if (selected) {
        Modifier.felt(colors, shape, elevation = 4.dp)
    } else {
        Modifier.background(colors.cardFace, shape).border(BorderStroke(1.dp, colors.cardInnerBorder), shape)
    }
    Box(
        modifier = modifier
            .bouncyClickable(onClick = onClick)
            .semantics { this.selected = selected }
            .then(look),
        contentAlignment = Alignment.Center
    ) { content(if (selected) colors.onFelt else MaterialTheme.colorScheme.onSurface) }
}

/** أرقام في صفوف من سبعة، بنفس عرض الخانة في كل الصفوف. */
@Composable
private fun NumberChoices(values: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        values.chunked(7).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { value ->
                    Choice(
                        selected = value == selected,
                        onClick = { onSelect(value) },
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) { color ->
                        Text(value.toString(), style = MaterialTheme.typography.titleMedium, color = color, maxLines = 1)
                    }
                }
                repeat(7 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun OutcomePreview(names: List<String>, totals: List<Int>, deltas: List<Int>, isKaboot: Boolean) {
    val colors = LocalLammaColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.cardFace,
        border = BorderStroke(1.dp, colors.goldAccent.copy(alpha = 0.6f))
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (isKaboot) {
                Text(
                    stringResource(R.string.moment_kaboot),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.goldAccent
                )
            }
            Row {
                repeat(2) { side ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            teamTitle(names, side),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            signed(deltas[side]),
                            style = MaterialTheme.typography.displaySmall,
                            color = when {
                                deltas[side] > 0 -> colors.positive
                                deltas[side] < 0 -> colors.negative
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            stringResource(R.string.team_new_total, number(totals[side] + deltas[side])),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
