package com.lamma.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.audio.VoicePackState
import com.lamma.app.ui.theme.LocalLammaColors

/** حالة تنزيل صوت المعلّق؛ تختفي نهائياً من الرئيسية بعد أول تنزيل ناجح. */
@Composable
fun VoicePackStatus(state: VoicePackState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val ext = LocalLammaColors.current
    val title = when (state) {
        is VoicePackState.Downloading -> stringResource(R.string.voice_pack_downloading, ltr("${(state.progress * 100).toInt()}%"))
        VoicePackState.Failed -> stringResource(R.string.voice_pack_failed)
        VoicePackState.Missing -> stringResource(R.string.voice_pack_missing)
        VoicePackState.Ready -> stringResource(R.string.voice_pack_ready)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LammaIcon(
                    if (state == VoicePackState.Ready) R.drawable.ic_check else R.drawable.ic_sound_on,
                    null,
                    tint = if (state == VoicePackState.Ready) ext.positive else MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
            if (state == VoicePackState.Failed || state == VoicePackState.Missing) {
                TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(if (state == VoicePackState.Missing) R.string.voice_pack_download else R.string.voice_pack_retry), style = MaterialTheme.typography.labelLarge)
                }
            }
            if (state is VoicePackState.Downloading) {
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    color = ext.goldAccent,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}
