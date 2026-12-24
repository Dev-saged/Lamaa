package com.lamma.app.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.lamma.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class GitHubReleaseAsset(
    val name: String = "",
    @SerialName("browser_download_url") val downloadUrl: String = "",
    val size: Long = 0L
)

@Serializable
data class GitHubReleaseResponse(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    val assets: List<GitHubReleaseAsset> = emptyList()
)

data class AppUpdateInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val remoteBuildNumber: Int,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long
)

object UpdateVersionParser {
    private val buildRegex = Regex("-b(\\d+)")

    fun extractBuildNumber(tagName: String): Int {
        val match = buildRegex.find(tagName)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    fun isNewer(tagName: String, currentVersionName: String, currentBuildNumber: Int): Boolean {
        val remoteBuild = extractBuildNumber(tagName)
        if (remoteBuild > 0 && currentBuildNumber > 0) {
            return remoteBuild > currentBuildNumber
        }
        val cleanRemote = tagName.removePrefix("v").substringBefore("-")
        return compareSemver(cleanRemote, currentVersionName) > 0
    }

    private fun compareSemver(a: String, b: String): Int {
        val pa = a.split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.split(".").map { it.toIntOrNull() ?: 0 }
        val len = maxOf(pa.size, pb.size)
        for (i in 0 until len) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}

class UpdateManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdate(): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val repo = BuildConfig.GITHUB_REPO
            val endpoint = "https://api.github.com/repos/$repo/releases/latest"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Lamma-Android-App")
            }
            val status = conn.responseCode
            if (status != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                error("Releases HTTP $status")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val release = json.decodeFromString<GitHubReleaseResponse>(body)
            val isNewer = UpdateVersionParser.isNewer(
                tagName = release.tagName,
                currentVersionName = BuildConfig.VERSION_NAME,
                currentBuildNumber = BuildConfig.BUILD_NUMBER
            )
            if (!isNewer) return@runCatching null

            val apkAsset = release.assets.firstOrNull { it.name.endsWith("-latest.apk") }
                ?: release.assets.firstOrNull { it.name.endsWith(".apk") }
                ?: return@runCatching null

            AppUpdateInfo(
                tagName = release.tagName,
                title = release.name.ifBlank { release.tagName },
                notes = release.body,
                remoteBuildNumber = UpdateVersionParser.extractBuildNumber(release.tagName),
                apkDownloadUrl = apkAsset.downloadUrl,
                apkSizeBytes = apkAsset.size
            )
        }
    }

    suspend fun downloadApk(
        info: AppUpdateInfo,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "lamma-b${info.remoteBuildNumber}.apk")
            if (info.apkSizeBytes > 0 && outFile.length() == info.apkSizeBytes) {
                onProgress(1f)
                return@runCatching outFile
            }
            clearDownloads()
            updatesDir.mkdirs()

            val conn = (URL(info.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("User-Agent", "Lamma-Android-App")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) error("Update HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong.coerceAtLeast(1L)
            var downloaded = 0L
            conn.inputStream.use { input ->
                outFile.outputStream().use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            conn.disconnect()
            if (info.apkSizeBytes > 0 && downloaded != info.apkSizeBytes) {
                outFile.delete()
                error("Update download interrupted")
            }
            onProgress(1f)
            outFile
        }
    }

    /** يُستدعى عندما لا يوجد إصدار أحدث: ملف التثبيت السابق لم يعد لازماً. */
    fun clearDownloads() {
        File(context.cacheDir, "updates").deleteRecursively()
    }

    fun launchInstaller(apkFile: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
