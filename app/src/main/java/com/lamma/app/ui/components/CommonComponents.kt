package com.lamma.app.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlin.math.abs
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.domain.model.ValidationErrorCode
import com.lamma.app.domain.model.ValidationIssue
import com.lamma.app.ui.theme.LocalLammaColors

@StringRes
fun GameType.titleRes(): Int = when (this) {
    GameType.TRIX_CLASSIC -> R.string.game_trix_classic
    GameType.TRIX_COMPLEX -> R.string.game_trix_complex
    GameType.TRIX_PARTNERSHIP -> R.string.game_trix_partnership
    GameType.TRIX_COMPLEX_PARTNERSHIP -> R.string.game_trix_complex_partnership
    GameType.TARNEEB_CLASSIC -> R.string.game_tarneeb_classic
    GameType.TARNEEB_SYRIAN_41 -> R.string.game_tarneeb_syrian_41
    GameType.TARNEEB_EGYPTIAN -> R.string.game_tarneeb_egyptian
    GameType.TARNEEB_400 -> R.string.game_tarneeb_400
    GameType.TARNEEB_CUSTOM -> R.string.game_tarneeb_custom
}

@StringRes
fun GameType.descRes(): Int = when (this) {
    GameType.TRIX_CLASSIC -> R.string.game_trix_classic_desc
    GameType.TRIX_COMPLEX -> R.string.game_trix_complex_desc
    GameType.TRIX_PARTNERSHIP -> R.string.game_trix_partnership_desc
    GameType.TRIX_COMPLEX_PARTNERSHIP -> R.string.game_trix_complex_partnership_desc
    GameType.TARNEEB_CLASSIC -> R.string.game_tarneeb_classic_desc
    GameType.TARNEEB_SYRIAN_41 -> R.string.game_tarneeb_syrian_41_desc
    GameType.TARNEEB_EGYPTIAN -> R.string.game_tarneeb_egyptian_desc
    GameType.TARNEEB_400 -> R.string.game_tarneeb_400_desc
    GameType.TARNEEB_CUSTOM -> R.string.game_tarneeb_custom_desc
}

@DrawableRes
fun GameType.iconRes(): Int = when (this) {
    GameType.TRIX_CLASSIC -> R.drawable.ic_crown
    GameType.TRIX_COMPLEX -> R.drawable.ic_diamond
    GameType.TRIX_PARTNERSHIP -> R.drawable.ic_players
    GameType.TRIX_COMPLEX_PARTNERSHIP -> R.drawable.ic_double
    GameType.TARNEEB_CLASSIC -> R.drawable.ic_spade
    GameType.TARNEEB_SYRIAN_41 -> R.drawable.ic_club
    GameType.TARNEEB_EGYPTIAN -> R.drawable.ic_heart
    GameType.TARNEEB_400 -> R.drawable.ic_trophy
    GameType.TARNEEB_CUSTOM -> R.drawable.ic_settings
}

@StringRes
fun TrixContract.labelRes(): Int = when (this) {
    TrixContract.KING_OF_HEARTS -> R.string.contract_king_hearts
    TrixContract.DIAMONDS -> R.string.contract_diamonds
    TrixContract.QUEENS -> R.string.contract_queens
    TrixContract.COLLECTIONS -> R.string.contract_collections
    TrixContract.TRIX -> R.string.contract_trix
    TrixContract.COMPLEX -> R.string.contract_complex
}

@Composable
fun ValidationIssue.localizedMessage(): String = when (code) {
    ValidationErrorCode.NEGATIVE_COUNT -> stringResource(R.string.val_err_negative_count)
    ValidationErrorCode.TRICKS_SUM_INVALID -> stringResource(R.string.val_err_tricks_sum, actualValue)
    ValidationErrorCode.DIAMONDS_SUM_INVALID -> stringResource(R.string.val_err_diamonds_sum, actualValue)
    ValidationErrorCode.QUEENS_SUM_INVALID -> stringResource(R.string.val_err_queens_sum, actualValue)
    ValidationErrorCode.COLLECTIONS_SUM_INVALID -> stringResource(R.string.val_err_ltoosh_sum, actualValue)
    ValidationErrorCode.KING_HOLDER_MISSING -> stringResource(R.string.val_err_king_missing)
    ValidationErrorCode.TRIX_ORDER_INVALID -> stringResource(R.string.val_err_trix_order)
    ValidationErrorCode.BID_OUT_OF_RANGE -> stringResource(R.string.val_err_bid_range, actualValue, expectedMin, expectedMax)
    ValidationErrorCode.BID_SUM_TOO_LOW -> stringResource(R.string.val_err_bid_sum_low, actualValue, expectedMin)
    ValidationErrorCode.CONTRACT_ALREADY_USED -> stringResource(R.string.val_err_contract_used)
    ValidationErrorCode.EXPECTED_SUM_MISMATCH -> technicalDetail
}

@Composable
fun LammaIcon(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Icon(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}

@Composable
fun NumberStepperRow(
    label: String,
    value: Int,
    min: Int = 0,
    max: Int = 13,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = { if (value > min) onValueChange(value - 1) },
                modifier = Modifier.size(44.dp)
            ) {
                Text("-", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = number(value),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            FilledTonalIconButton(
                onClick = { if (value < max) onValueChange(value + 1) },
                modifier = Modifier.size(44.dp)
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/** كتابة رقم موقّع مباشرة؛ الإشارة بزر لأن لوحة أرقام أغلب الهواتف بلا سالب. */
@Composable
fun SignedNumberField(label: String, value: Int, max: Int, onValueChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    var digits by remember { mutableStateOf(if (value == 0) "" else abs(value).toString()) }
    var negative by remember { mutableStateOf(value < 0) }
    fun publish() = onValueChange((digits.toIntOrNull() ?: 0) * if (negative) -1 else 1)

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        FilledTonalIconButton(
            onClick = {
                negative = !negative
                publish()
            },
            modifier = Modifier.size(48.dp)
        ) {
            Text(
                text = if (negative) "−" else "+",
                style = MaterialTheme.typography.titleLarge,
                color = if (negative) LocalLammaColors.current.negative else LocalLammaColors.current.positive
            )
        }
        Spacer(Modifier.width(8.dp))
        OutlinedTextField(
            value = digits,
            onValueChange = { raw ->
                val clean = latinDigits(raw).filter { it in '0'..'9' }.take(4)
                if ((clean.toIntOrNull() ?: 0) <= max) {
                    digits = clean
                    publish()
                }
            },
            placeholder = { Text("0") },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.width(96.dp)
        )
    }
}

@Composable
fun ValidationErrorBanner(
    issues: List<ValidationIssue>,
    onManualOverride: (() -> Unit)? = null
) {
    if (issues.isEmpty()) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = LocalLammaColors.current.negative.copy(alpha = 0.16f)),
        border = BorderStroke(1.dp, LocalLammaColors.current.negative)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LammaIcon(R.drawable.ic_warning, null, tint = LocalLammaColors.current.negative)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.val_err_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = LocalLammaColors.current.negative
                )
            }
            issues.forEach { issue ->
                Text(
                    text = "- ${issue.localizedMessage()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (onManualOverride != null) {
                Button(
                    onClick = onManualOverride,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.score_override_save), color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CommentaryBanner(text: String) {
    if (text.isBlank()) return
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LammaIcon(R.drawable.ic_sound_on, null, tint = LocalLammaColors.current.goldAccent)
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
