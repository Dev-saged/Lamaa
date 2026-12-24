package com.lamma.app.audio

/**
 * بيانات الحزمة في voice/dist. أي حزمة جديدة = رقم إصدار جديد مع بصمتها وحجمها،
 * ولا يُحذف ملف إصدار سابق لأن النسخ القديمة من التطبيق تنزّله.
 */
object VoicePackSpec {
    const val VERSION = 2
    const val SIZE_BYTES = 3976756L
    const val SHA256 = "15e06e60e2c91ace8e9f88272c95778ccc09f0a42bdcf735b5e94d10d872ca74"

    fun url(repo: String): String =
        "https://raw.githubusercontent.com/$repo/main/voice/dist/lamma-voice-ps-v$VERSION.zip"
}
