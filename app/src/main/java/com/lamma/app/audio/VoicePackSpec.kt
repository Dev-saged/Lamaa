package com.lamma.app.audio

/**
 * بيانات الحزمة في voice/dist. أي حزمة جديدة = رقم إصدار جديد مع بصمتها وحجمها،
 * ولا يُحذف ملف إصدار سابق لأن النسخ القديمة من التطبيق تنزّله.
 */
object VoicePackSpec {
    const val VERSION = 4
    const val SIZE_BYTES = 9535540L
    const val SHA256 = "ec2510ad9fa7caca1c1bb1e7e38cc56fc023ef8d93e8a7e807f4742edf0d517d"

    fun url(repo: String): String =
        "https://raw.githubusercontent.com/$repo/main/voice/dist/lamma-voice-ps-v$VERSION.zip"
}
