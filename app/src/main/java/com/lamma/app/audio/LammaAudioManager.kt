package com.lamma.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import com.lamma.app.R
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryPhrase
import java.io.File

enum class SoundEffect(val rawResId: Int) {
    ROUND_SAVED(R.raw.sfx_round_saved),
    CELEBRATION(R.raw.sfx_celebration),
    KABOOT(R.raw.sfx_kaboot),
    BIG_LOSS(R.raw.sfx_big_loss),
    ERROR(R.raw.sfx_error),
    UNDO(R.raw.sfx_undo),
    HYPE_BED(R.raw.sfx_hype_bed),
    ROAST_STING(R.raw.sfx_roast_sting),
    WAKE_UP(R.raw.sfx_wake_up)
}

val CUSTOM_CLIP_EXTENSIONS = listOf("m4a", "mp3", "wav", "ogg")

/** يشغّل مقاطع مسجّلة فقط: صوت المستخدم أولاً ثم حزمة الصوت. لا نطق آلي في أي حال. */
class LammaAudioManager(private val context: Context, private val voicePack: VoicePackManager) {

    private var sfxPlayer: MediaPlayer? = null
    private var stingerPlayer: MediaPlayer? = null
    private var voicePlayer: MediaPlayer? = null
    private var playbackId = 0

    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val voiceAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(voiceAttributes)
        .setOnAudioFocusChangeListener { change ->
            if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) stopVoice()
        }
        .build()

    val audioPacksDir: File by lazy {
        File(context.filesDir, "audio_packs").apply { mkdirs() }
    }

    fun playSfx(effect: SoundEffect, volume: Float, enabled: Boolean) {
        if (!enabled) return
        sfxPlayer?.release()
        sfxPlayer = startEffect(effect, volume) { sfxPlayer = null }
    }

    private fun startEffect(effect: SoundEffect, volume: Float, onDone: () -> Unit): MediaPlayer? = runCatching {
        MediaPlayer.create(context, effect.rawResId)?.apply {
            setVolume(volume, volume)
            setOnCompletionListener {
                it.release()
                onDone()
            }
            start()
        }
    }.getOrNull()

    private fun playContextStinger(category: CommentaryCategory, volume: Float) {
        val stinger = when (category) {
            CommentaryCategory.LEADER_PRAISE,
            CommentaryCategory.COMEBACK_FLIP,
            CommentaryCategory.NEAR_WIN,
            CommentaryCategory.RANDOM_BANTER -> SoundEffect.HYPE_BED
            CommentaryCategory.TRAILER_ROAST,
            CommentaryCategory.BIG_LOSS -> SoundEffect.ROAST_STING
            CommentaryCategory.IDLE_SLEEPY -> SoundEffect.WAKE_UP
            CommentaryCategory.KABOOT -> SoundEffect.KABOOT
            CommentaryCategory.WINNER_ANNOUNCE -> SoundEffect.CELEBRATION
        }
        stingerPlayer?.release()
        stingerPlayer = startEffect(stinger, volume * 0.22f) { stingerPlayer = null }
    }

    /** يعيد false إن لم يوجد مقطع لتشغيله. */
    fun playCommentary(
        phrase: CommentaryPhrase,
        volume: Float,
        enabled: Boolean,
        withStinger: Boolean = true
    ): Boolean {
        if (!enabled) return false
        val clips = customClip(phrase.audioKey)?.let { listOf(it) } ?: voicePack.clipsFor(phrase)
        stopVoice()
        if (clips.isEmpty()) return false
        if (withStinger) playContextStinger(phrase.category, volume)
        audioManager?.requestAudioFocus(focusRequest)
        playNext(clips, 0, volume, playbackId)
        return true
    }

    private fun playNext(clips: List<File>, index: Int, volume: Float, id: Int) {
        if (id != playbackId) return
        voicePlayer?.release()
        voicePlayer = null
        if (index >= clips.size) {
            audioManager?.abandonAudioFocusRequest(focusRequest)
            return
        }
        val player = MediaPlayer()
        val started = runCatching {
            player.setAudioAttributes(voiceAttributes)
            player.setDataSource(clips[index].absolutePath)
            player.setVolume(volume, volume)
            player.setOnCompletionListener { playNext(clips, index + 1, volume, id) }
            player.setOnErrorListener { _, _, _ ->
                playNext(clips, index + 1, volume, id)
                true
            }
            player.prepare()
            player.start()
        }.isSuccess
        if (started) {
            voicePlayer = player
        } else {
            player.release()
            playNext(clips, index + 1, volume, id)
        }
    }

    fun stopVoice() {
        playbackId++
        voicePlayer?.release()
        voicePlayer = null
        audioManager?.abandonAudioFocusRequest(focusRequest)
    }

    private fun customClip(audioKey: String): File? = CUSTOM_CLIP_EXTENSIONS
        .map { File(audioPacksDir, "$audioKey.$it") }
        .firstOrNull { it.isFile && it.length() > MIN_CLIP_BYTES }

    /** يستورد مقطعاً جاهزاً ليحلّ محل عبارة محددة. */
    fun importClip(uri: Uri, audioKey: String): Boolean {
        val extension = when (context.contentResolver.getType(uri)) {
            "audio/mpeg", "audio/mp3" -> "mp3"
            "audio/mp4", "audio/m4a", "audio/x-m4a", "audio/aac", "audio/mp4a-latm" -> "m4a"
            "audio/wav", "audio/x-wav", "audio/vnd.wave" -> "wav"
            "audio/ogg", "audio/opus", "application/ogg" -> "ogg"
            else -> return false
        }
        val temp = File(audioPacksDir, "$audioKey.import")
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            if (temp.length() <= MIN_CLIP_BYTES) return@runCatching false
            CUSTOM_CLIP_EXTENSIONS.forEach { File(audioPacksDir, "$audioKey.$it").delete() }
            temp.renameTo(File(audioPacksDir, "$audioKey.$extension"))
        }.getOrDefault(false).also { temp.delete() }
    }

    fun customClipKeys(): Set<String> = audioPacksDir.listFiles()
        ?.filter { it.extension in CUSTOM_CLIP_EXTENSIONS && it.length() > MIN_CLIP_BYTES }
        ?.map { it.nameWithoutExtension }
        ?.toSet()
        .orEmpty()

    companion object {
        const val MIN_CLIP_BYTES = 500L
    }
}
