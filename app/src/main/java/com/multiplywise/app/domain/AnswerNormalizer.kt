package com.multiplywise.app.domain

/** Converts Latin, Persian, and Arabic-Indic digits to their ASCII equivalents. */
object AnswerNormalizer {
    fun normalizeDigits(input: String): String = buildString(input.length) {
        input.forEach { character ->
            val digit = when (character) {
                in '۰'..'۹' -> character.code - '۰'.code
                in '٠'..'٩' -> character.code - '٠'.code
                in '0'..'9' -> character.code - '0'.code
                else -> -1
            }
            if (digit >= 0) append(('0'.code + digit).toChar()) else append(character)
        }
    }

    fun parseNonNegativeInt(input: String): Int? {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { !it.isSupportedDigit() }) return null
        return normalizeDigits(trimmed).toIntOrNull()
    }

    private fun Char.isSupportedDigit(): Boolean =
        this in '۰'..'۹' || this in '٠'..'٩' || this in '0'..'9'
}
