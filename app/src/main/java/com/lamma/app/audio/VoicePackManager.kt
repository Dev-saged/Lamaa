package com.lamma.app.audio

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.lamma.app.BuildConfig
import com.lamma.app.domain.commentary.ArabicNameNormalizer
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

    private val _state = MutableStateFlow(if (isInstalled()) VoicePackState.Ready else VoicePackState.Missing)
    val state: StateFlow<VoicePackState> = _state.asStateFlow()

    private fun isInstalled(): Boolean = File(installed, "phrases").isDirectory

    /** يُستدعى عند الإقلاع؛ لا يلمس الشبكة إن كانت الحزمة موجودة. */
    fun ensureInstalled() {
        if (_state.value == VoicePackState.Ready) return
        scope.launch { download() }
    }

    fun retryWhenOnline() {
        if (_state.value == VoicePackState.Ready || watchingNetwork) return
        val connectivity = context.getSystemService(ConnectivityManager::class.java) ?: return
        runCatching {
            connectivity.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (_state.value == VoicePackState.Ready) {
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

    fun clipsFor(phrase: CommentaryPhrase): List<File> {
        if (_state.value != VoicePackState.Ready) return emptyList()
        val line = File(installed, "phrases/${phrase.audioKey}.mp3")
        if (!line.isFile) return emptyList()
        val calls = phrase.targetNames
            .mapNotNull { ArabicNameNormalizer.resolveBundledNameKey(it) }
            .map { File(installed, "names/$it.mp3") }
            .filter { it.isFile }
        return calls + line
    }

    private suspend fun download() {
        if (!lock.tryLock()) return
        try {
            if (isInstalled()) {
                _state.value = VoicePackState.Ready
                return
            }
            _state.value = VoicePackState.Downloading(fraction(partial.length()))
            withContext(Dispatchers.IO) {
                root.mkdirs()
                fetchWithRetry()
                try {
                    VoicePackInstaller.install(partial, VoicePackSpec.SHA256, installed)
                } finally {
                    partial.delete()
                }
                root.listFiles()?.filter { it != installed }?.forEach { it.deleteRecursively() }
            }
            _state.value = VoicePackState.Ready
        } catch (e: CancellationException) {
            _state.value = VoicePackState.Missing
            throw e
        } catch (e: Exception) {
            _state.value = VoicePackState.Failed
        } finally {
            lock.unlock()
        }
    }

    private suspend fun fetchWithRetry() {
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
                        _state.value = VoicePackState.Downloading(fraction(received))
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
    }
}
