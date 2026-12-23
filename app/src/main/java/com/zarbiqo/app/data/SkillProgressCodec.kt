package com.zarbiqo.app.data

import com.zarbiqo.app.domain.SkillProgress

/** Strict, versionable local representation; malformed or inconsistent values are ignored. */
object SkillProgressCodec {
    fun encode(progress: SkillProgress): String = listOf(
        progress.attempts,
        progress.correct,
        progress.incorrect,
        progress.hintsUsed,
        progress.reviewBox,
        progress.dueAtMillis,
        progress.lastPracticedAtMillis?.toString() ?: "-",
        progress.successfulSessions,
        progress.lastEvidenceAtMillis?.toString() ?: "-",
    ).joinToString(",")

    fun decode(encoded: String): SkillProgress? {
        val fields = encoded.split(',')
        if (fields.size != 9) return null
        return runCatching {
            SkillProgress(
                attempts = fields[0].toInt(),
                correct = fields[1].toInt(),
                incorrect = fields[2].toInt(),
                hintsUsed = fields[3].toInt(),
                reviewBox = fields[4].toInt(),
                dueAtMillis = fields[5].toLong(),
                lastPracticedAtMillis = fields[6].optionalLong(),
                successfulSessions = fields[7].toInt(),
                lastEvidenceAtMillis = fields[8].optionalLong(),
            )
        }.getOrNull()
    }

    private fun String.optionalLong(): Long? = if (this == "-") null else toLong()
}
