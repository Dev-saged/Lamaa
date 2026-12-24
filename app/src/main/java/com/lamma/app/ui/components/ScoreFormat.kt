package com.lamma.app.ui.components

/** عزل الأرقام من اليسار لليمين حتى تبقى الإشارة قبل الرقم داخل النص العربي. */
fun ltr(text: String): String = "\u2066$text\u2069"

/** الأرقام لاتينية في كل الشاشات مهما كانت لغة الجهاز. */
fun latinDigits(text: String): String = buildString(text.length) {
    text.forEach { append(if (it in '\u0660'..'\u0669') '0' + (it - '\u0660') else it) }
}

fun number(value: Int): String = ltr(value.toString())

fun signed(value: Int): String = ltr(if (value > 0) "+$value" else value.toString())
