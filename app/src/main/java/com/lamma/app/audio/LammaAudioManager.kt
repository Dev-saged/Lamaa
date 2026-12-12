package com.lamma.app.audio

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import com.lamma.app.R
import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryPhrase
import java.io.File
import java.util.Locale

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

private sealed class AudioSegment {
    data class AssetClip(val assetPath: String) : AudioSegment()
    data class LocalFileClip(val filePath: String) : AudioSegment()
    data class TtsSpokenText(val text: String) : AudioSegment()
}

class LammaAudioManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var sfxPlayer: MediaPlayer? = null
    private var stingerPlayer: MediaPlayer? = null
    private var activeVoicePlayers = mutableListOf<MediaPlayer>()

    val audioPacksDir: File by lazy {
        File(context.filesDir, "audio_packs").apply { mkdirs() }
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val preferredLocales = listOf(
                    Locale("ar", "JO"),
                    Locale("ar", "PS"),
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
                tts?.setSpeechRate(1.06f)
                tts?.setPitch(1.02f)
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

    private fun playContextStinger(category: CommentaryCategory, volume: Float) {
        val stinger = when (category) {
            CommentaryCategory.LEADER_PRAISE,
            CommentaryCategory.COMEBACK_FLIP,
            CommentaryCategory.NEAR_WIN -> SoundEffect.HYPE_BED
            CommentaryCategory.TRAILER_ROAST,
            CommentaryCategory.BIG_LOSS -> SoundEffect.ROAST_STING
            CommentaryCategory.IDLE_SLEEPY -> SoundEffect.WAKE_UP
            CommentaryCategory.KABOOT -> SoundEffect.KABOOT
            CommentaryCategory.WINNER_ANNOUNCE -> SoundEffect.CELEBRATION
            CommentaryCategory.RANDOM_BANTER -> SoundEffect.HYPE_BED
        }
        val ducked = (volume * 0.36f).coerceIn(0.08f, 0.45f)
        runCatching {
            stingerPlayer?.release()
            stingerPlayer = MediaPlayer.create(context, stinger.rawResId)?.apply {
                setVolume(ducked, ducked)
                setOnCompletionListener { mp -> mp.release() }
                start()
            }
        }
    }

    private fun assetExists(assetPath: String): Boolean {
        return runCatching {
            context.assets.openFd(assetPath).close()
            true
        }.getOrDefault(false)
    }

    private fun stopCurrentVoice() {
        tts?.stop()
        activeVoicePlayers.forEach { runCatching { it.release() } }
        activeVoicePlayers.clear()
    }

    fun playCommentary(
        phrase: CommentaryPhrase,
        volume: Float,
        enabled: Boolean,
        withStinger: Boolean = true
    ) {
        if (!enabled) return
        stopCurrentVoice()

        if (withStinger) {
            playContextStinger(phrase.category, volume)
        }

        // 1) Custom recorded or imported real human voice clip (m4a / mp3 / wav / ogg)
        val customFile = listOf("m4a", "mp3", "wav", "ogg")
            .map { File(audioPacksDir, "${phrase.audioKey}.$it") }
            .firstOrNull { it.exists() && it.length() > 500 }
        if (customFile != null) {
            playSegmentsQueue(listOf(AudioSegment.LocalFileClip(customFile.absolutePath)), volume)
            return
        }

        // 2) Bundled offline studio-mastered Levantine neural segments
        val p1Asset = "palestinian_voices/${phrase.audioKey}_p1.mp3"
        val p2Asset = "palestinian_voices/${phrase.audioKey}_p2.mp3"
        val legacyAsset = "palestinian_voices/${phrase.audioKey}.mp3"

        val segments = mutableListOf<AudioSegment>()
        if (assetExists(p1Asset)) {
            segments += AudioSegment.AssetClip(p1Asset)
            if (phrase.hasNameSlot && phrase.targetNames.isNotEmpty()) {
                phrase.targetNames.forEachIndexed { idx, rawName ->
                    if (idx > 0) {
                        val waAsset = "palestinian_voices/names/connector_wa.mp3"
                        if (assetExists(waAsset)) segments += AudioSegment.AssetClip(waAsset)
                    }
                    val bundledKey = ArabicNameNormalizer.resolveBundledNameKey(rawName)
                    val nameAsset = bundledKey?.let { "palestinian_voices/names/$it.mp3" }
                    if (nameAsset != null && assetExists(nameAsset)) {
                        segments += AudioSegment.AssetClip(nameAsset)
                    } else {
                        segments += AudioSegment.TtsSpokenText(rawName)
                    }
                }
            }
            if (phrase.hasPart2 && assetExists(p2Asset)) {
                segments += AudioSegment.AssetClip(p2Asset)
            }
        } else if (assetExists(legacyAsset)) {
            segments += AudioSegment.AssetClip(legacyAsset)
        }

        if (segments.isNotEmpty()) {
            playSegmentsQueue(segments, volume)
            return
        }

        // 3) Offline TTS fallback only if assets were not bundled
        if (ttsReady) {
            val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
            tts?.speak(phrase.arabicText, TextToSpeech.QUEUE_FLUSH, params, phrase.id)
        }
    }

    private fun playSegmentsQueue(segments: List<AudioSegment>, volume: Float) {
        if (segments.isEmpty()) return

        if (segments.all { it is AudioSegment.AssetClip || it is AudioSegment.LocalFileClip }) {
            val players = mutableListOf<MediaPlayer>()
            for (seg in segments) {
                val mp = createPreparedPlayer(seg, volume) ?: continue
                players += mp
            }
            if (players.isEmpty()) return
            activeVoicePlayers.addAll(players)
            for (i in 0 until players.size - 1) {
                players[i].setNextMediaPlayer(players[i + 1])
                players[i].setOnCompletionListener { finished ->
                    runCatching { finished.release() }
                    activeVoicePlayers.remove(finished)
                }
            }
            players.last().setOnCompletionListener { finished ->
                runCatching { finished.release() }
                activeVoicePlayers.remove(finished)
            }
            runCatching { players.first().start() }
            return
        }

        fun playIndex(idx: Int) {
            if (idx >= segments.size) return
            when (val seg = segments[idx]) {
                is AudioSegment.AssetClip, is AudioSegment.LocalFileClip -> {
                    val mp = createPreparedPlayer(seg, volume)
                    if (mp == null) {
                        playIndex(idx + 1)
                        return
                    }
                    activeVoicePlayers.add(mp)
                    mp.setOnCompletionListener { finished ->
                        runCatching { finished.release() }
                        activeVoicePlayers.remove(finished)
                        playIndex(idx + 1)
                    }
                    runCatching { mp.start() }.onFailure { playIndex(idx + 1) }
                }
                is AudioSegment.TtsSpokenText -> {
                    if (ttsReady) {
                        val uttId = "name_${System.nanoTime()}"
                        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {}
                            override fun onDone(utteranceId: String?) { playIndex(idx + 1) }
                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) { playIndex(idx + 1) }
                        })
                        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
                        tts?.speak(seg.text, TextToSpeech.QUEUE_FLUSH, params, uttId)
                    } else {
                        playIndex(idx + 1)
                    }
                }
            }
        }
        playIndex(0)
    }

    private fun createPreparedPlayer(segment: AudioSegment, volume: Float): MediaPlayer? {
        return runCatching {
            MediaPlayer().apply {
                when (segment) {
                    is AudioSegment.AssetClip -> {
                        val afd = context.assets.openFd(segment.assetPath)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                    is AudioSegment.LocalFileClip -> setDataSource(segment.filePath)
                    is AudioSegment.TtsSpokenText -> error("Not a MediaPlayer segment")
                }
                setVolume(volume, volume)
                prepare()
            }
        }.getOrNull()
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
        val phrases = runCatching {
            context.assets.list("palestinian_voices")?.count { it.endsWith(".mp3") } ?: 0
        }.getOrDefault(0)
        val names = runCatching {
            context.assets.list("palestinian_voices/names")?.count { it.endsWith(".mp3") } ?: 0
        }.getOrDefault(0)
        return phrases + names
    }

    fun bundledEngineName(): String {
        return runCatching {
            val raw = context.assets.open("palestinian_voices/voice_pack_meta.json").bufferedReader().use { it.readText() }
            org.json.JSONObject(raw).optString("engine", "Local TTS")
        }.getOrDefault("Device TTS (Not Bundled)")
    }

    fun release() {
        sfxPlayer?.release()
        sfxPlayer = null
        stingerPlayer?.release()
        stingerPlayer = null
        stopCurrentVoice()
        tts?.shutdown()
        tts = null
    }
}
