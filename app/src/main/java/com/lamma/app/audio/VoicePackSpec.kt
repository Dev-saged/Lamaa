package com.lamma.app.audio

/** بيانات الحزمة المنشورة. أي حزمة جديدة = رقم إصدار جديد مع بصمتها وحجمها. */
object VoicePackSpec {
    const val VERSION = 1
    const val SIZE_BYTES = 2672778L
    const val SHA256 = "28f408f7ee688ec9cf74bfe31ba335df9e84dacf5d24f3f33a53996f7ffa1326"

    fun url(repo: String): String =
        "https://github.com/$repo/releases/download/voice-pack-v$VERSION/lamma-voice-ps-v$VERSION.zip"
}
