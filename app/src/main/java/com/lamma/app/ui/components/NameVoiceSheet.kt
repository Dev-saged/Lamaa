package com.lamma.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.NameVoice
import com.lamma.app.audio.VoiceRecorderManager
import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.ui.theme.LocalLammaColors

/** كيف ينادي المعلّق كل لاعب: اسمعه، أو سجّل النداء بصوتك إن لم يعرف الاسم. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NameVoiceSheet(
    names: List<String>,
    volume: Float,
    audioManager: LammaAudioManager,
    recorder: VoiceRecorderManager,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalLammaColors.current
    var recording by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    // يتغير بعد كل تسجيل أو حذف لإعادة قراءة حالة الأسماء
    var revision by remember { mutableIntStateOf(0) }
    val micDenied = stringResource(R.string.voice_studio_mic_denied)
    val recordFailed = stringResource(R.string.voice_studio_record_failed)

    fun start(name: String) {
        message = null
        audioManager.stopVoice()
        if (recorder.startRecording(ArabicNameNormalizer.customClipKey(name))) recording = name else message = recordFailed
    }

    var pending by remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val name = pending
        pending = null
        if (granted && name != null) start(name) else message = micDenied
    }

    fun toggle(name: String) {
        val current = recording
        if (current != null) {
            if (recorder.stopRecording() == null) message = recordFailed
            recording = null
            revision++
            if (current == name) return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            start(name)
        } else {
            pending = name
            permission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.stopRecording()
            audioManager.stopVoice()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(stringResource(R.string.name_voice_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(if (names.isEmpty()) R.string.name_voice_empty else R.string.name_voice_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = colors.negative) }
            LazyColumn {
                items(names, key = { it }) { name ->
                    val voice = remember(name, revision) { audioManager.nameVoice(name) }
                    val isRecording = recording == name
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(
                                    when {
                                        isRecording -> R.string.name_voice_say
                                        voice == NameVoice.RECORDED -> R.string.name_voice_recorded
                                        voice == NameVoice.KNOWN -> R.string.name_voice_known
                                        else -> R.string.name_voice_unknown
                                    }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = when {
                                    isRecording || voice == NameVoice.UNKNOWN -> colors.negative
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        if (voice != NameVoice.UNKNOWN && !isRecording) {
                            IconButton(onClick = { audioManager.playName(name, volume) }, enabled = recording == null) {
                                LammaIcon(R.drawable.ic_play, stringResource(R.string.voice_studio_play), tint = colors.goldAccent)
                            }
                        }
                        if (voice == NameVoice.RECORDED && !isRecording) {
                            IconButton(onClick = {
                                recorder.deleteCustomRecording(ArabicNameNormalizer.customClipKey(name))
                                revision++
                            }) {
                                LammaIcon(
                                    R.drawable.ic_delete,
                                    stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { toggle(name) }) {
                            LammaIcon(
                                if (isRecording) R.drawable.ic_stop else R.drawable.ic_mic,
                                stringResource(if (isRecording) R.string.voice_studio_stop else R.string.voice_studio_rec),
                                tint = if (isRecording || voice == NameVoice.UNKNOWN) colors.negative
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                }
            }
        }
    }
}
