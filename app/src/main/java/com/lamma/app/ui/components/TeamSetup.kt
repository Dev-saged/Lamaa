package com.lamma.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.ui.theme.LocalLammaColors

/** ترتيب التعبئة: لاعبا الفريق الأول ثم لاعبا الثاني. */
val TEAM_SEAT_ORDER = listOf(0, 2, 1, 3)

/** بطاقة لكل فريق فيها الشريكان معاً. */
@Composable
fun TeamSetup(
    names: List<String>,
    partnerOptional: Boolean,
    isError: Boolean,
    onNameChange: (seat: Int, value: String) -> Unit,
    onSeatFocused: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLammaColors.current
    val focus = LocalFocusManager.current
    val requesters = remember { List(4) { FocusRequester() } }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) { side ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.cardFace,
                border = BorderStroke(1.dp, colors.cardInnerBorder),
                shadowElevation = 3.dp
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Emblem(SEAT_SUITS[side].iconRes, suitTintColor(SEAT_SUITS[side].isRed))
                        Text(
                            stringResource(if (side == 0) R.string.team_first else R.string.team_second),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    val field: @Composable (Int, Modifier) -> Unit = { seat, fieldModifier ->
                        val position = TEAM_SEAT_ORDER.indexOf(seat)
                        OutlinedTextField(
                            value = names[seat],
                            onValueChange = { onNameChange(seat, it) },
                            label = {
                                Text(
                                    stringResource(
                                        when {
                                            seat < 2 -> R.string.team_player
                                            partnerOptional -> R.string.team_partner_optional
                                            else -> R.string.team_partner
                                        }
                                    ),
                                    maxLines = 1
                                )
                            },
                            singleLine = true,
                            isError = isError,
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = if (position < 3) ImeAction.Next else ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { requesters[TEAM_SEAT_ORDER[position + 1]].requestFocus() },
                                onDone = { focus.clearFocus() }
                            ),
                            modifier = fieldModifier
                                .focusRequester(requesters[seat])
                                .onFocusChanged { if (it.isFocused) onSeatFocused(seat) }
                        )
                    }
                    if (LocalDensity.current.fontScale > 1.3f) {
                        field(side, Modifier.fillMaxWidth())
                        field(side + 2, Modifier.fillMaxWidth())
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            field(side, Modifier.weight(1f))
                            field(side + 2, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
