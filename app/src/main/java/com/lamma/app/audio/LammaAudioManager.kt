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
    private var sfxPlayer: MediaPlayer? = null
    private var voicePlayer: MediaPlayer? = null

    val audioPacksDir: File by lazy {
        File(context.filesDir, "audio_packs").apply { mkdirs() }
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val preferredLocales = listOf(
                    Locale("ar", "PS"),
                    Locale("ar", "JO"),
                    Locale("ar", "LB"),
                    Locale("ar", "SY"),
                    Locale("ar")
                )
                for (loc in preferredLocales) {
                    val res = tts?.setLanguage(loc)
                    if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                        break
                    }
                }
                runCatching {
                    val bestVoice = tts?.voices
                        ?.filter { it.locale.language == "ar" && !it.isNetworkConnectionRequired }
                        ?.sortedByDescending { it.quality }
                        ?.firstOrNull()
                    if (bestVoice != null) {
                        tts?.voice = bestVoice
                    }
                }
                tts?.setSpeechRate(1.08f)
                tts?.setPitch(1.04f)
                ttsReady = true
            }
        }
    }

    fun playSfx(effect: SoundEffect, volume: Float, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            sfxPlayer?.release()
            sfxPlayer = MediaPlayer.create(context, effect.rawResId)?.apply {
                setVolume(volume, volume)
                setOnCompletionListener { mp -> mp.release() }
                start()
            }
        }
    }

    fun playCommentary(phrase: CommentaryPhrase, volume: Float, enabled: Boolean) {
        if (!enabled) return

        // 1) Custom imported user audio clip in local storage
        val localFile = listOf("mp3", "wav", "ogg")
            .map { File(audioPacksDir, "${phrase.audioKey}.$it") }
            .firstOrNull { it.exists() && it.length() > 0 }

        if (localFile != null) {
            runCatching {
                voicePlayer?.release()
                voicePlayer = MediaPlayer().apply {
                    setDataSource(localFile.absolutePath)
                    setVolume(volume, volume)
                    prepare()
                    setOnCompletionListener { mp -> mp.release() }
                    start()
                }
            }
            return
        }

        // 2) Bundled offline Palestinian/Levantine MP3 voice pack inside assets/palestinian_voices/
        val assetPlayed = runCatching {
            val afd = context.assets.openFd("palestinian_voices/${phrase.audioKey}.mp3")
            voicePlayer?.release()
            voicePlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(volume, volume)
                prepare()
                setOnCompletionListener { mp -> mp.release() }
                start()
            }
            true
        }.getOrDefault(false)

        if (assetPlayed) return

        // 3) Offline device Arabic TTS fallback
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

    fun bundledVoicePackCount(): Int {
        return runCatching {
            context.assets.list("palestinian_voices")?.count { it.endsWith(".mp3") } ?: 0
        }.getOrDefault(0)
    }

    fun release() {
        sfxPlayer?.release()
        sfxPlayer = null
        voicePlayer?.release()
        voicePlayer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
