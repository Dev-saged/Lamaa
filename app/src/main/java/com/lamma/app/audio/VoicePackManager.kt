package com.lamma.app.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.lamma.app.BuildConfig
import com.lamma.app.domain.commentary.CommentaryPhrase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

sealed interface VoicePackState {
    data object Missing : VoicePackState
    data class Downloading(val progress: Float) : VoicePackState
    data object Failed : VoicePackState
    data object Ready : VoicePackState
}

/**
 * حزمة الصوت الفلسطيني: تُنزَّل مرة واحدة عند أول استخدام ثم تعمل من التخزين الداخلي بلا إنترنت.
 * التنزيل المقطوع يُكمَل من حيث توقف.
 */
class VoicePackManager(private val context: Context, private val scope: CoroutineScope) {

    private val root = File(context.filesDir, "voice_pack")
    private val installed = File(root, "v${VoicePackSpec.VERSION}")
    private val partial = File(root, "v${VoicePackSpec.VERSION}.part")
    private val lock = Mutex()
    private var watchingNetwork = false

    /** رجع الاتصال أثناء محاولة عالقة على شبكة قديمة: تُعاد المحاولة فور انتهائها. */
    @Volatile
    private var networkReturned = false

    /** حزمة إصدار سابق تبقى تتكلم إلى أن تجهز الجديدة. */
    @Volatile
    private var active: File? = if (isInstalled()) installed else olderPack()

    private val _state = MutableStateFlow(if (active != null) VoicePackState.Ready else VoicePackState.Missing)
    val state: StateFlow<VoicePackState> = _state.asStateFlow()

    private fun isInstalled(): Boolean = File(installed, "phrases").isDirectory

    private fun olderPack(): File? = root.listFiles()
        ?.filter { it.name.matches(Regex("v\\d+")) && File(it, "phrases").isDirectory }
        ?.maxByOrNull { it.name.drop(1).toInt() }

    private fun report(state: VoicePackState) {
        _state.value = if (active != null) VoicePackState.Ready else state
    }

    /** يُستدعى عند الإقلاع؛ لا يلمس الشبكة إن كانت الحزمة موجودة. */
    fun ensureInstalled() {
        if (active == installed) return
        scope.launch { download() }
    }

    fun retryWhenOnline() {
        if (BuildConfig.FOR_PLAY || active == installed || watchingNetwork) return
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return
        runCatching {
            connectivity.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (active == installed) {
                        runCatching { connectivity.unregisterNetworkCallback(this) }
                    } else {
                        networkReturned = true
                        ensureInstalled()
                    }
                }
            })
            watchingNetwork = true
        }
    }

    fun lineClip(phrase: CommentaryPhrase): File? = clip("phrases/${phrase.audioKey}.mp3")

    fun nameClip(key: String): File? = clip("names/$key.mp3")

    private fun clip(path: String): File? = active?.let { File(it, path) }?.takeIf { it.isFile }

    private suspend fun download() {
        if (!lock.tryLock()) return
        try {
            if (isInstalled()) {
                active = installed
                report(VoicePackState.Ready)
                return
            }
            report(VoicePackState.Downloading(fraction(partial.length())))
            withContext(Dispatchers.IO) {
                root.mkdirs()
                fetchWithRetry()
                try {
                    VoicePackInstaller.install(partial, VoicePackSpec.SHA256, installed)
                } finally {
                    partial.delete()
                }
                active = installed
                root.listFiles()?.filter { it != installed }?.forEach { it.deleteRecursively() }
            }
            report(VoicePackState.Ready)
        } catch (e: CancellationException) {
            report(VoicePackState.Missing)
            throw e
        } catch (e: Exception) {
            report(VoicePackState.Failed)
        } finally {
            lock.unlock()
        }
    }

    private suspend fun fetchWithRetry() {
        if (BuildConfig.FOR_PLAY) {
            // نسخة المتجر تحمل الصوت معها، فلا تلمس الشبكة أبداً
            context.assets.open(BUNDLED_PACK).use { input -> partial.outputStream().use { input.copyTo(it) } }
            return
        }
        var failures = 0
        while (partial.length() != VoicePackSpec.SIZE_BYTES) {
            networkReturned = false
            try {
                fetch()
            } catch (e: IOException) {
                failures++
                if (failures >= MAX_ATTEMPTS && !networkReturned) throw e
                if (!networkReturned) delay(failures * 3_000L)
            }
        }
    }

    private suspend fun fetch() {
        if (partial.length() > VoicePackSpec.SIZE_BYTES) partial.delete()
        val resumeFrom = partial.length()
        val conn = (URL(VoicePackSpec.url(BuildConfig.GITHUB_REPO)).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "Lamma-Android-App")
            if (resumeFrom > 0) setRequestProperty("Range", "bytes=$resumeFrom-")
        }
        try {
            val append = when (conn.responseCode) {
                HttpURLConnection.HTTP_PARTIAL -> true
                HttpURLConnection.HTTP_OK -> false
                else -> throw IOException("Voice pack HTTP ${conn.responseCode}")
            }
            var received = if (append) resumeFrom else 0L
            conn.inputStream.use { input ->
                java.io.FileOutputStream(partial, append).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        received += read
                        if (received > VoicePackSpec.SIZE_BYTES) throw IOException("Voice pack larger than expected")
                        output.write(buffer, 0, read)
                        report(VoicePackState.Downloading(fraction(received)))
                    }
                }
            }
            if (received != VoicePackSpec.SIZE_BYTES) throw IOException("Voice pack download interrupted")
        } finally {
            conn.disconnect()
        }
    }

    private fun fraction(bytes: Long): Float =
        (bytes.toFloat() / VoicePackSpec.SIZE_BYTES).coerceIn(0f, 1f)

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val BUNDLED_PACK = "voice_pack.zip"
    }
}
