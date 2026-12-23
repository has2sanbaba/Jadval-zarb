package com.zarbiqo.app.data

import com.zarbiqo.app.domain.SkillProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkillProgressCodecTest {
    @Test
    fun roundTripsFullSkillEvidenceAndNullableTimes() {
        val progress = SkillProgress(
            attempts = 7,
            correct = 6,
            incorrect = 1,
            hintsUsed = 2,
            reviewBox = 3,
            dueAtMillis = 42_000_000L,
            lastPracticedAtMillis = 41_000_000L,
            successfulSessions = 3,
            lastEvidenceAtMillis = 40_000_000L,
        )
        assertEquals(progress, SkillProgressCodec.decode(SkillProgressCodec.encode(progress)))
        assertEquals(SkillProgress(), SkillProgressCodec.decode(SkillProgressCodec.encode(SkillProgress())))
    }

    @Test
    fun malformedAndInconsistentRecordsAreIgnored() {
        assertNull(SkillProgressCodec.decode(""))
        assertNull(SkillProgressCodec.decode("1,1,0"))
        assertNull(SkillProgressCodec.decode("bad,1,0,0,0,0,-,0,-"))
        assertNull(SkillProgressCodec.decode("1,2,0,0,0,0,-,0,-"))
        assertNull(SkillProgressCodec.decode("1,1,0,-1,0,0,-,0,-"))
        assertNull(SkillProgressCodec.decode("1,1,0,0,9,0,-,0,-"))
    }
}
