package com.lamma.app.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.lamma.app.R
import com.lamma.app.domain.commentary.CommentaryPhrase
import java.io.File
import java.util.Locale

enum class SoundEffect(val rawResId: Int) {
    ROUND_SAVED(R.raw.sfx_round_saved),
    CELEBRATION(R.raw.sfx_celebration),
    KABOOT(R.raw.sfx_kaboot),
    BIG_LOSS(R.raw.sfx_big_loss),
    ERROR(R.raw.sfx_error),
    UNDO(R.raw.sfx_undo)
}

class LammaAudioManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null

    val audioPacksDir: File by lazy {
        File(context.filesDir, "audio_packs").apply { mkdirs() }
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val psResult = tts?.setLanguage(Locale("ar", "PS"))
                if (psResult == TextToSpeech.LANG_MISSING_DATA || psResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("ar"))
                }
                tts?.setSpeechRate(1.02f)
                tts?.setPitch(1.0f)
                ttsReady = true
            }
        }
    }

    fun playSfx(effect: SoundEffect, volume: Float, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(context, effect.rawResId)?.apply {
                setVolume(volume, volume)
                setOnCompletionListener { mp -> mp.release() }
                start()
            }
        }
    }

    fun playCommentary(phrase: CommentaryPhrase, volume: Float, enabled: Boolean) {
        if (!enabled) return
        // First check if a custom local offline audio file exists in audio_packs/<audioKey>.(mp3|wav|ogg)
        val localFile = listOf("mp3", "wav", "ogg")
            .map { File(audioPacksDir, "${phrase.audioKey}.$it") }
            .firstOrNull { it.exists() && it.length() > 0 }

        if (localFile != null) {
            runCatching {
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(localFile.absolutePath)
                    setVolume(volume, volume)
                    prepare()
                    setOnCompletionListener { mp -> mp.release() }
                    start()
                }
            }
            return
        }

        // Offline TTS fallback so every Palestinian phrase speaks aloud immediately with zero internet
        if (ttsReady) {
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
            }
            tts?.speak(phrase.arabicText, TextToSpeech.QUEUE_FLUSH, params, phrase.id)
        }
    }

    fun importLocalAudioClip(uri: Uri, targetFilename: String): Boolean {
        return runCatching {
            val sanitized = targetFilename.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val outFile = File(audioPacksDir, sanitized)
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
            outFile.exists()
        }.getOrDefault(false)
    }

    fun listCustomAudioCount(): Int {
        return audioPacksDir.listFiles()?.count { it.isFile } ?: 0
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
