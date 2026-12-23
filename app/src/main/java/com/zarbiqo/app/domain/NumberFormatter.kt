package com.zarbiqo.app.domain

enum class NumberStyle {
    AUTOMATIC,
    LATIN,
    PERSIAN,
}

object NumberFormatter {
    fun format(value: Int, languageCode: String, style: NumberStyle): String =
        format(value.toLong(), languageCode, style)

    fun format(value: Long, languageCode: String, style: NumberStyle): String {
        val usePersian = when (style) {
            NumberStyle.AUTOMATIC -> languageCode == "fa"
            NumberStyle.LATIN -> false
            NumberStyle.PERSIAN -> true
        }
        val text = value.toString()
        if (!usePersian) return text
        return buildString(text.length) {
            text.forEach { character ->
                append(if (character in '0'..'9') ('۰'.code + character.code - '0'.code).toChar() else character)
            }
        }
    }
}
