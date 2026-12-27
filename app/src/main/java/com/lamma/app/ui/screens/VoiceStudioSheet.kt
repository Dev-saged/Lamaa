package com.lamma.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.VoicePackState
import com.lamma.app.audio.VoiceRecorderManager
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryPhrase
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.VoicePackStatus
import com.lamma.app.ui.theme.LocalLammaColors

@StringRes
private fun CommentaryCategory.titleRes(): Int = when (this) {
    CommentaryCategory.LEADER_PRAISE -> R.string.voice_cat_praise
    CommentaryCategory.TRAILER_ROAST -> R.string.voice_cat_roast
    CommentaryCategory.BIG_LOSS -> R.string.voice_cat_loss
    CommentaryCategory.COMEBACK_FLIP -> R.string.voice_cat_comeback
    CommentaryCategory.NEAR_WIN -> R.string.voice_cat_near_win
    CommentaryCategory.KABOOT -> R.string.voice_cat_kaboot
    CommentaryCategory.WINNER_ANNOUNCE -> R.string.voice_cat_winner
    CommentaryCategory.RANDOM_BANTER -> R.string.voice_cat_banter
    CommentaryCategory.IDLE_SLEEPY -> R.string.voice_cat_idle
    CommentaryCategory.GAME_START -> R.string.voice_cat_start
    CommentaryCategory.STREAK -> R.string.voice_cat_streak
    CommentaryCategory.CLOSE_RACE -> R.string.voice_cat_close
    CommentaryCategory.TRIX_FIRST -> R.string.voice_cat_trix
    CommentaryCategory.LAST_KINGDOM -> R.string.voice_cat_last_kingdom
    CommentaryCategory.BIG_BID -> R.string.voice_cat_big_bid
    CommentaryCategory.BID_FAIL -> R.string.voice_cat_bid_fail
    CommentaryCategory.FIRST_KINGDOM -> R.string.voice_cat_first_kingdom
    CommentaryCategory.NEXT_KINGDOM -> R.string.voice_cat_next_kingdom
    CommentaryCategory.ROLL_CALL -> R.string.voice_cat_roll_call
    CommentaryCategory.TIME_WARNING -> R.string.voice_cat_time_warning
    CommentaryCategory.TIME_UP -> R.string.voice_cat_time_up
    CommentaryCategory.RIVAL_JAB -> R.string.voice_cat_rival
    CommentaryCategory.WINNER_CHANT -> R.string.voice_cat_chant
    CommentaryCategory.SCORE_FIX -> R.string.voice_cat_score_fix
    CommentaryCategory.SCORE_ERROR -> R.string.voice_cat_score_error
}

/** كل عبارات المعلّق: اسمعها، أو سجّلها بصوتك، أو استورد لها مقطعاً جاهزاً. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceStudioSheet(
    catalog: List<CommentaryPhrase>,
    voicePackState: VoicePackState,
    volume: Float,
    audioManager: LammaAudioManager,
    recorder: VoiceRecorderManager,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }
    val onMessage: (String) -> Unit = { message = it }
    var recordingKey by remember { mutableStateOf<String?>(null) }
    var customKeys by remember { mutableStateOf(audioManager.customClipKeys()) }
    var importKey by rememberSaveable { mutableStateOf<String?>(null) }
    val grouped = remember(catalog) { catalog.groupBy { it.category }.toList() }

    val micDenied = stringResource(R.string.voice_studio_mic_denied)
    val importFailed = stringResource(R.string.voice_studio_import_failed)
    val recordFailed = stringResource(R.string.voice_studio_record_failed)

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) onMessage(micDenied)
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val key = importKey
        importKey = null
        if (uri != null && key != null) {
            if (!audioManager.importClip(uri, key)) onMessage(importFailed)
            customKeys = audioManager.customClipKeys()
        }
    }

    fun toggleRecording(key: String) {
        if (recordingKey != null) {
            val saved = recorder.stopRecording()
            val stoppedSame = recordingKey == key
            recordingKey = null
            customKeys = audioManager.customClipKeys()
            if (saved == null) onMessage(recordFailed)
            if (stoppedSame) return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            micPermission.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        message = null
        audioManager.stopVoice()
        if (recorder.startRecording(key)) recordingKey = key else onMessage(recordFailed)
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
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalLammaColors.current.negative,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
            )
        }
        LazyColumn(
            modifier = Modifier.navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 12.dp, bottom = 24.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(end = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.voice_studio_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = stringResource(R.string.voice_studio_record_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (voicePackState != VoicePackState.Ready) VoicePackStatus(voicePackState, onDownload)
                }
            }
            grouped.forEach { (category, phrases) ->
                item(key = category.name) {
                    Text(
                        text = stringResource(category.titleRes()),
                        style = MaterialTheme.typography.titleSmall,
                        color = LocalLammaColors.current.goldAccent,
                        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
                    )
                }
                items(phrases, key = { it.id }) { phrase ->
                    PhraseRow(
                        phrase = phrase,
                        isRecording = recordingKey == phrase.audioKey,
                        isCustom = phrase.audioKey in customKeys,
                        canPlay = recordingKey == null &&
                            (phrase.audioKey in customKeys || voicePackState == VoicePackState.Ready),
                        onPlay = { audioManager.playCommentary(phrase, volume, enabled = true, withMusic = false) },
                        onRecord = { toggleRecording(phrase.audioKey) },
                        onImport = {
                            importKey = phrase.audioKey
                            importer.launch(arrayOf("audio/*"))
                        },
                        onDelete = {
                            recorder.deleteCustomRecording(phrase.audioKey)
                            customKeys = audioManager.customClipKeys()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhraseRow(
    phrase: CommentaryPhrase,
    isRecording: Boolean,
    isCustom: Boolean,
    canPlay: Boolean,
    onPlay: () -> Unit,
    onRecord: () -> Unit,
    onImport: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalLammaColors.current
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(phrase.arabicText, style = MaterialTheme.typography.bodyMedium)
                if (isRecording || isCustom) {
                    Text(
                        text = stringResource(if (isRecording) R.string.voice_studio_recording else R.string.voice_studio_custom_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isRecording) ext.negative else ext.positive
                    )
                }
            }
            IconButton(onClick = onPlay, enabled = canPlay) {
                LammaIcon(
                    R.drawable.ic_play,
                    stringResource(R.string.voice_studio_play),
                    tint = if (canPlay) ext.goldAccent else quiet.copy(alpha = 0.4f)
                )
            }
            IconButton(onClick = onRecord) {
                LammaIcon(
                    if (isRecording) R.drawable.ic_stop else R.drawable.ic_mic,
                    stringResource(if (isRecording) R.string.voice_studio_stop else R.string.voice_studio_rec),
                    tint = if (isRecording) ext.negative else quiet
                )
            }
            if (isCustom && !isRecording) {
                IconButton(onClick = onDelete) {
                    LammaIcon(R.drawable.ic_delete, stringResource(R.string.action_delete), tint = quiet)
                }
            } else {
                IconButton(onClick = onImport, enabled = !isRecording) {
                    LammaIcon(R.drawable.ic_restore, stringResource(R.string.settings_import_audio), tint = quiet)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    }
}
