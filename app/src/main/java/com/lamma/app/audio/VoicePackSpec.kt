package com.lamma.app.audio

/**
 * بيانات الحزمة في voice/dist. أي حزمة جديدة = رقم إصدار جديد مع بصمتها وحجمها،
 * ولا يُحذف ملف إصدار سابق لأن النسخ القديمة من التطبيق تنزّله.
 */
object VoicePackSpec {
    const val VERSION = 3
    const val SIZE_BYTES = 5299666L
    const val SHA256 = "d277a2d53b7866d6159a79dee60a1ab1f22ed62fd4134d565a72f366b851c03d"

    fun url(repo: String): String =
        "https://raw.githubusercontent.com/$repo/main/voice/dist/lamma-voice-ps-v$VERSION.zip"
}
