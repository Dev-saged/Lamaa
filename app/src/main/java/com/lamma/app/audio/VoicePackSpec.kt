package com.lamma.app.audio

/** بيانات الحزمة المنشورة. أي حزمة جديدة = رقم إصدار جديد مع بصمتها وحجمها. */
object VoicePackSpec {
    const val VERSION = 1
    const val SIZE_BYTES = 0L
    const val SHA256 = ""

    fun url(repo: String): String =
        "https://github.com/$repo/releases/download/voice-pack-v$VERSION/lamma-voice-ps-v$VERSION.zip"
}
