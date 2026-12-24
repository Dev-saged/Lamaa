package com.lamma.app.audio

import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/** تحقق وفكّ حزمة الصوت: إمّا أن تُثبَّت كاملة أو لا يتغيّر شيء. */
object VoicePackInstaller {

    private const val MAX_UNPACKED_BYTES = 64L * 1024 * 1024
    private val entryPattern = Regex("(phrases|names)/[a-z0-9_]+\\.mp3")

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun install(archive: File, expectedSha256: String, target: File): Int {
        if (!sha256(archive).equals(expectedSha256, ignoreCase = true)) {
            throw IOException("Voice pack checksum mismatch")
        }
        val staging = File(target.parentFile, "${target.name}.tmp")
        staging.deleteRecursively()
        var clips = 0
        try {
            var remaining = MAX_UNPACKED_BYTES
            ZipInputStream(archive.inputStream().buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    if (entry.isDirectory || !entryPattern.matches(entry.name)) continue
                    val out = File(staging, entry.name)
                    out.parentFile?.mkdirs()
                    out.outputStream().use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = zip.read(buffer)
                            if (read < 0) break
                            remaining -= read
                            if (remaining < 0) throw IOException("Voice pack too large")
                            output.write(buffer, 0, read)
                        }
                    }
                    clips++
                }
            }
            if (clips == 0) throw IOException("Voice pack is empty")
            target.deleteRecursively()
            if (!staging.renameTo(target)) throw IOException("Voice pack could not be saved")
        } finally {
            staging.deleteRecursively()
        }
        return clips
    }
}
