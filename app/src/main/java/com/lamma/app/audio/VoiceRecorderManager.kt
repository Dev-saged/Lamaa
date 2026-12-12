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
            val outFile = File(audioPacksDir, "$audioKey.m4a")
            if (outFile.exists()) outFile.delete()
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
        runCatching {
            if (isRecording) {
                recorder?.stop()
            }
        }
        runCatching { recorder?.release() }
        recorder = null
        isRecording = false
        currentOutputFile = null
        return if (file != null && file.exists() && file.length() > 500) file else null
    }

    fun hasCustomRecording(audioKey: String): Boolean {
        return listOf("m4a", "mp3", "wav", "ogg").any {
            val f = File(audioPacksDir, "$audioKey.$it")
            f.exists() && f.length() > 500
        }
    }

    fun deleteCustomRecording(audioKey: String): Boolean {
        var deleted = false
        listOf("m4a", "mp3", "wav", "ogg").forEach { ext ->
            val f = File(audioPacksDir, "$audioKey.$ext")
            if (f.exists() && f.delete()) deleted = true
        }
        return deleted
    }
}
