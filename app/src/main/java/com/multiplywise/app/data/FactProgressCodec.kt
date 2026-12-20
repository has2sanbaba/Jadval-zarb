package com.multiplywise.app.data

import com.multiplywise.app.domain.FactProgress

/** Small, versioned field codec for the private SharedPreferences store. */
object FactProgressCodec {
    private const val FIELD_COUNT = 9

    fun encode(progress: FactProgress): String = listOf(
        progress.attempts.toString(),
        progress.correct.toString(),
        progress.incorrect.toString(),
        progress.hintsUsed.toString(),
        progress.reviewBox.toString(),
        progress.dueAtMillis.toString(),
        progress.lastPracticedAtMillis?.toString() ?: "-",
        progress.successfulSessions.toString(),
        progress.lastEvidenceAtMillis?.toString() ?: "-",
    ).joinToString(",")

    fun decode(encoded: String): FactProgress? = runCatching {
        val fields = encoded.split(',')
        require(fields.size == FIELD_COUNT)
        val attempts = fields[0].toInt()
        val correct = fields[1].toInt()
        val incorrect = fields[2].toInt()
        val hints = fields[3].toInt()
        val box = fields[4].toInt()
        val due = fields[5].toLong()
        val lastPracticed = fields[6].toOptionalLong()
        val sessions = fields[7].toInt()
        val lastEvidence = fields[8].toOptionalLong()
        require(attempts == correct + incorrect)
        FactProgress(
            attempts = attempts,
            correct = correct,
            incorrect = incorrect,
            hintsUsed = hints,
            reviewBox = box,
            dueAtMillis = due,
            lastPracticedAtMillis = lastPracticed,
            successfulSessions = sessions,
            lastEvidenceAtMillis = lastEvidence,
        )
    }.getOrNull()

    private fun String.toOptionalLong(): Long? = if (this == "-") null else toLong()
}
