package com.lamma.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.ui.theme.LocalLammaColors

/** الطاولة كما يجلس حولها اللاعبون: الشريكان متقابلان والدور يمشي لليمين. */
@Composable
fun SeatTable(
    names: List<String>,
    selectedSeat: Int,
    startingSeat: Int,
    isPartnership: Boolean,
    onSelectSeat: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    val seatAlignment = listOf(
        Alignment.BottomCenter,
        AbsoluteAlignment.CenterRight,
        Alignment.TopCenter,
        AbsoluteAlignment.CenterLeft
    )
    Box(modifier = modifier.fillMaxWidth().heightIn(min = 252.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.6f))) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 40.dp, vertical = 28.dp)
                .background(Brush.verticalGradient(listOf(ext.feltEdge, lerp(ext.feltEdge, Color.Black, 0.35f))), RoundedCornerShape(72.dp))
                .padding(8.dp)
                .felt(ext, RoundedCornerShape(64.dp), elevation = 0.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(if (isPartnership) R.string.setup_table_partners else R.string.setup_table_solo),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.onFelt,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(100.dp)
            )
        }
        names.forEachIndexed { seat, name ->
            Seat(
                name = name,
                seat = seat,
                selected = seat == selectedSeat,
                starts = seat == startingSeat,
                onClick = { onSelectSeat(seat) },
                modifier = Modifier.align(seatAlignment[seat])
            )
        }
    }
}

@Composable
private fun Seat(
    name: String,
    seat: Int,
    selected: Boolean,
    starts: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    val border by animateColorAsState(
        if (selected) ext.goldAccent else MaterialTheme.colorScheme.outline,
        label = "seat_border"
    )
    val filled = name.isNotBlank()
    Surface(
        modifier = modifier
            .width(116.dp)
            .heightIn(min = 60.dp)
            .semantics { this.selected = selected }
            .bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = ext.cardFace,
        shadowElevation = if (selected) 6.dp else 2.dp,
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                LammaIcon(
                    SEAT_SUITS[seat].iconRes,
                    null,
                    tint = suitTintColor(SEAT_SUITS[seat].isRed),
                    modifier = Modifier.size(16.dp)
                )
                if (starts) {
                    Text(
                        text = stringResource(R.string.setup_starts_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.goldAccent
                    )
                }
            }
            Text(
                text = if (filled) name else stringResource(R.string.setup_seat_empty, seat + 1),
                style = MaterialTheme.typography.titleSmall,
                color = if (filled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
