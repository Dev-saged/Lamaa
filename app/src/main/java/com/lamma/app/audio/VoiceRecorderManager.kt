package com.lamma.app.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceRecorderManager(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    var isRecording: Boolean = false
        private set

    private val audioPacksDir: File by lazy {
        File(context.filesDir, "audio_packs").apply { mkdirs() }
    }

    fun startRecording(audioKey: String): Boolean {
        stopRecording()
        return runCatching {
            // التسجيل في ملف مؤقت حتى لا يضيع التسجيل السابق إذا فشل الجديد
            val outFile = File(audioPacksDir, "$audioKey.rec")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(96_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentOutputFile = outFile
            isRecording = true
            true
        }.getOrElse {
            stopRecording()
            false
        }
    }

    fun stopRecording(): File? {
        val file = currentOutputFile
        val finished = runCatching {
            if (isRecording) {
                recorder?.stop()
            }
        }.isSuccess
        runCatching { recorder?.release() }
        recorder = null
        isRecording = false
        currentOutputFile = null
        if (file == null) return null
        if (!finished || file.length() <= LammaAudioManager.MIN_CLIP_BYTES) {
            file.delete()
            return null
        }
        val key = file.nameWithoutExtension
        deleteCustomRecording(key)
        val saved = File(audioPacksDir, "$key.m4a")
        return if (file.renameTo(saved)) saved else null
    }

    fun deleteCustomRecording(audioKey: String): Boolean {
        var deleted = false
        CUSTOM_CLIP_EXTENSIONS.forEach { ext ->
            val f = File(audioPacksDir, "$audioKey.$ext")
            if (f.exists() && f.delete()) deleted = true
        }
        return deleted
    }
}
