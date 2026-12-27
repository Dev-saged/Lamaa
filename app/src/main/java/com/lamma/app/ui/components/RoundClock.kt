package com.lamma.app.ui.components

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.ui.theme.LocalLammaColors
import kotlinx.coroutines.delay

const val MIN_ROUND_MINUTES = 1
const val MAX_ROUND_MINUTES = 30

/** وقت الجولة الحالية. يعدّ والشاشة مطفأة، ويمكن إيقافه وتكميله. */
@Stable
class RoundClock(startedAt: Long = SystemClock.elapsedRealtime(), pausedAt: Long = 0L) {
    private var startedAt by mutableLongStateOf(startedAt)
    private var pausedAt by mutableLongStateOf(pausedAt)

    val isPaused: Boolean get() = pausedAt > 0

    fun elapsed(): Long =
        ((if (isPaused) pausedAt else SystemClock.elapsedRealtime()) - startedAt).coerceAtLeast(0)

    fun toggle() {
        if (isPaused) {
            startedAt += SystemClock.elapsedRealtime() - pausedAt
            pausedAt = 0L
        } else {
            pausedAt = SystemClock.elapsedRealtime()
        }
    }

    fun restart() {
        startedAt = SystemClock.elapsedRealtime()
        pausedAt = 0L
    }

    companion object {
        val Saver = listSaver<RoundClock, Long>(
            save = { listOf(it.startedAt, it.pausedAt) },
            restore = { RoundClock(it[0], it[1]) }
        )
    }
}

private fun clockText(millis: Long): String {
    val seconds = millis / 1000
    return ltr("%d:%02d".format(java.util.Locale.ROOT, seconds / 60, seconds % 60))
}

/** المتبقي من المهلة، ثم الزائد عليها بالأحمر. الضغط يفتح ضبطها. */
@Composable
fun RoundClockChip(clock: RoundClock, limitMs: Long, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalLammaColors.current
    var elapsed by remember(clock) { mutableLongStateOf(clock.elapsed()) }
    LaunchedEffect(clock, clock.isPaused) {
        while (true) {
            elapsed = clock.elapsed()
            if (clock.isPaused) break
            delay(1_000L - elapsed % 1_000L)
        }
    }
    val late = elapsed >= limitMs
    val ink = when {
        clock.isPaused -> MaterialTheme.colorScheme.onSurfaceVariant
        late -> colors.negative
        else -> MaterialTheme.colorScheme.onSurface
    }
    val text = if (late) "+${clockText(elapsed - limitMs)}" else clockText(limitMs - elapsed + 999)
    val description = stringResource(R.string.clock_open)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.cardFace,
        border = BorderStroke(1.dp, if (late) colors.negative else colors.cardInnerBorder),
        modifier = modifier.heightIn(min = 48.dp).semantics { contentDescription = description }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LammaIcon(R.drawable.ic_clock, null, Modifier.size(20.dp), tint = ink)
            Text(
                if (clock.isPaused) stringResource(R.string.clock_paused) else ltr(text),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = ink,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoundClockSheet(clock: RoundClock, minutes: Int, onMinutes: (Int) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(contentWindowInsets = { sheetWindowInsets() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.settings_round_limit), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.settings_round_limit_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RoundLimitStepper(minutes, onMinutes)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                OutlinedButton(
                    onClick = {
                        clock.restart()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text(stringResource(R.string.clock_restart)) }
                Button(
                    onClick = {
                        clock.toggle()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text(stringResource(if (clock.isPaused) R.string.clock_resume else R.string.clock_pause)) }
            }
        }
    }
}

@Composable
fun RoundLimitStepper(minutes: Int, onMinutes: (Int) -> Unit) {
    NumberStepperRow(
        label = stringResource(R.string.settings_round_minutes),
        value = minutes,
        min = MIN_ROUND_MINUTES,
        max = MAX_ROUND_MINUTES,
        onValueChange = onMinutes
    )
}
