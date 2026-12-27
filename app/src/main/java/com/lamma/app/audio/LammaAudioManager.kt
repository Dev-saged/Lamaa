package com.lamma.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.lamma.app.R
import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryPhrase
import java.io.File

/** [voiceCueMs] اللحظة التي يدخل عندها المعلّق بعد ضربة المؤثر. */
enum class SoundEffect(val rawResId: Int, val voiceCueMs: Long = 0L) {
    ROUND_SAVED(R.raw.sfx_round_saved, 800L),
    CELEBRATION(R.raw.sfx_celebration, 2_300L),
    KABOOT(R.raw.sfx_kaboot, 2_100L),
    COMEBACK(R.raw.sfx_comeback, 1_900L),
    BIG_LOSS(R.raw.sfx_big_loss, 1_700L),
    GAME_START(R.raw.sfx_game_start, 3_300L),
    KINGDOM(R.raw.sfx_kingdom, 1_700L),
    ERROR(R.raw.sfx_error),
    UNDO(R.raw.sfx_undo),
    ROAST_STING(R.raw.sfx_roast_sting),
    WAKE_UP(R.raw.sfx_wake_up, 1_050L)
}

/** هل يعرف المعلّق نداء هذا اللاعب، ومن أين. */
enum class NameVoice { RECORDED, KNOWN, UNKNOWN }

val CUSTOM_CLIP_EXTENSIONS = listOf("m4a", "mp3", "wav", "ogg")

/** يشغّل مقاطع مسجّلة فقط: صوت المستخدم أولاً ثم حزمة الصوت. لا نطق آلي في أي حال. */
class LammaAudioManager(private val context: Context, private val voicePack: VoicePackManager) {

    private var sfxPlayer: MediaPlayer? = null
    private var sfxVolume = 0f
    private var bedPlayer: MediaPlayer? = null
    private val main = Handler(Looper.getMainLooper())
    private var voicePlayer: MediaPlayer? = null
    private var playbackId = 0
    private var onVoiceDone: ((Boolean) -> Unit)? = null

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
        sfxVolume = volume * SFX_LEVEL
        sfxPlayer = startEffect(effect.rawResId, sfxVolume) { sfxPlayer = null }
    }

    private fun startEffect(resId: Int, level: Float, looping: Boolean = false, onDone: () -> Unit = {}): MediaPlayer? =
        runCatching {
            MediaPlayer.create(context, resId)?.apply {
                setVolume(level, level)
                isLooping = looping
                setOnCompletionListener {
                    it.release()
                    onDone()
                }
                start()
            }
        }.getOrNull()

    /** إيقاع تحت المعلّق: دبكة للحماس، ونبض للتوتر. النكتة تبقى بلا إيقاع لأن ضربتها في آخرها. */
    private fun bedFor(category: CommentaryCategory): Int? = when (category) {
        CommentaryCategory.LEADER_PRAISE,
        CommentaryCategory.COMEBACK_FLIP,
        CommentaryCategory.STREAK,
        CommentaryCategory.TRIX_FIRST,
        CommentaryCategory.BIG_BID,
        CommentaryCategory.FIRST_KINGDOM,
        CommentaryCategory.NEXT_KINGDOM,
        CommentaryCategory.KABOOT,
        CommentaryCategory.ROLL_CALL,
        CommentaryCategory.WINNER_CHANT,
        CommentaryCategory.GAME_START -> R.raw.sfx_hype_bed
        CommentaryCategory.NEAR_WIN,
        CommentaryCategory.CLOSE_RACE,
        CommentaryCategory.TIME_WARNING,
        CommentaryCategory.LAST_KINGDOM -> R.raw.sfx_tension_bed
        else -> null
    }

    private fun endsWithSting(category: CommentaryCategory) = category in setOf(
        CommentaryCategory.TRAILER_ROAST,
        CommentaryCategory.BID_FAIL,
        CommentaryCategory.RANDOM_BANTER,
        CommentaryCategory.TIME_UP,
        CommentaryCategory.RIVAL_JAB,
        CommentaryCategory.IDLE_SLEEPY
    )

    fun hasClip(phrase: CommentaryPhrase): Boolean =
        customClip(phrase.audioKey) != null || voicePack.lineClip(phrase) != null

    /** نداء كل لاعب ثم الجملة، ويُعاد النداء بعدها في اللحظات الكبيرة. */
    private fun clipsFor(phrase: CommentaryPhrase): List<File> {
        val line = customClip(phrase.audioKey) ?: voicePack.lineClip(phrase) ?: return emptyList()
        val calls = callsFor(phrase.targetNames)
        return if (phrase.callsTwice) calls + line + calls else calls + line
    }

    /** النداء المسجّل بصوت المستخدم أولاً، ثم حزمة الصوت، ثم نداء عام واحد لمن لا يُعرف اسمه. */
    private fun callsFor(names: List<String>): List<File> {
        val calls = names.map { name ->
            customClip(ArabicNameNormalizer.customClipKey(name))
                ?: ArabicNameNormalizer.resolveBundledNameKey(name)?.let(voicePack::nameClip)
        }
        val known = calls.filterNotNull()
        if (known.size == calls.size) return known
        val generic = ArabicNameNormalizer.genericCallKeys.shuffled().firstNotNullOfOrNull(voicePack::nameClip)
        return known + listOfNotNull(generic)
    }

    fun nameVoice(name: String): NameVoice = when {
        customClip(ArabicNameNormalizer.customClipKey(name)) != null -> NameVoice.RECORDED
        ArabicNameNormalizer.resolveBundledNameKey(name) != null -> NameVoice.KNOWN
        else -> NameVoice.UNKNOWN
    }

    fun playName(name: String, volume: Float) {
        stopVoice()
        playNext(callsFor(listOf(name)), 0, volume, playbackId) { finishVoice(true) }
    }

    /** يعيد false إن لم يوجد مقطع لتشغيله. [onDone] يصله true إن اكتمل الكلام و false إن قُطع. */
    fun playCommentary(
        phrase: CommentaryPhrase,
        volume: Float,
        enabled: Boolean,
        withMusic: Boolean = true,
        onDone: ((Boolean) -> Unit)? = null
    ): Boolean {
        if (!enabled) return false
        val clips = clipsFor(phrase)
        stopVoice()
        if (clips.isEmpty()) return false
        onVoiceDone = onDone
        duckSfx(true)
        if (withMusic) {
            bedPlayer = bedFor(phrase.category)?.let { startEffect(it, volume * BED_LEVEL, looping = true) }
        }
        audioManager?.requestAudioFocus(focusRequest)
        playNext(clips, 0, volume, playbackId) {
            fadeOutBed(volume * BED_LEVEL)
            duckSfx(false)
            if (withMusic && endsWithSting(phrase.category)) playSfx(SoundEffect.ROAST_STING, volume * STING_LEVEL, true)
            finishVoice(true)
        }
        return true
    }

    private fun duckSfx(ducked: Boolean) {
        val level = if (ducked) sfxVolume * DUCK_LEVEL else sfxVolume
        runCatching { sfxPlayer?.setVolume(level, level) }
    }

    private fun fadeOutBed(from: Float) {
        val bed = bedPlayer ?: return
        bedPlayer = null
        for (step in 1..FADE_STEPS) {
            main.postDelayed({
                val level = from * (1f - step.toFloat() / FADE_STEPS)
                runCatching { bed.setVolume(level, level) }
                if (step == FADE_STEPS) bed.release()
            }, step * FADE_STEP_MS)
        }
    }

    private fun playNext(clips: List<File>, index: Int, volume: Float, id: Int, onEnd: () -> Unit) {
        if (id != playbackId) return
        voicePlayer?.release()
        voicePlayer = null
        if (index >= clips.size) {
            audioManager?.abandonAudioFocusRequest(focusRequest)
            onEnd()
            return
        }
        val player = MediaPlayer()
        val started = runCatching {
            player.setAudioAttributes(voiceAttributes)
            player.setDataSource(clips[index].absolutePath)
            player.setVolume(volume, volume)
            player.setOnCompletionListener { playNext(clips, index + 1, volume, id, onEnd) }
            player.setOnErrorListener { _, _, _ ->
                playNext(clips, index + 1, volume, id, onEnd)
                true
            }
            player.prepare()
            player.start()
        }.isSuccess
        if (started) {
            voicePlayer = player
        } else {
            player.release()
            playNext(clips, index + 1, volume, id, onEnd)
        }
    }

    private fun finishVoice(completed: Boolean) {
        val done = onVoiceDone
        onVoiceDone = null
        done?.invoke(completed)
    }

    fun stopVoice() {
        playbackId++
        finishVoice(false)
        voicePlayer?.release()
        voicePlayer = null
        bedPlayer?.release()
        bedPlayer = null
        duckSfx(false)
        audioManager?.abandonAudioFocusRequest(focusRequest)
    }

    /** عند مغادرة التطبيق: لا يبقى صوت ولا إيقاع خلف المستخدم. */
    fun stopAll() {
        stopVoice()
        sfxPlayer?.release()
        sfxPlayer = null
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
        private const val SFX_LEVEL = 0.8f
        private const val DUCK_LEVEL = 0.3f
        private const val BED_LEVEL = 0.26f
        private const val STING_LEVEL = 0.7f
        private const val FADE_STEPS = 12
        private const val FADE_STEP_MS = 60L
    }
}
