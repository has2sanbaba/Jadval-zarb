package com.multiplywise.app.data

import com.multiplywise.app.domain.FactProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FactProgressCodecTest {
    @Test
    fun encodeAndDecodeRoundTripsAllProgressEvidence() {
        val progress = FactProgress(
            attempts = 8,
            correct = 6,
            incorrect = 2,
            hintsUsed = 3,
            reviewBox = 2,
            dueAtMillis = 900_000L,
            lastPracticedAtMillis = 750_000L,
            successfulSessions = 4,
            lastEvidenceAtMillis = 700_000L,
        )
        assertEquals(progress, FactProgressCodec.decode(FactProgressCodec.encode(progress)))
    }

    @Test
    fun malformedAndInconsistentRecordsAreIgnored() {
        assertNull(FactProgressCodec.decode(""))
        assertNull(FactProgressCodec.decode("1,1,0"))
        assertNull(FactProgressCodec.decode("1,2,0,0,0,0,-,0,-"))
        assertNull(FactProgressCodec.decode("bad,1,0,0,0,0,-,0,-"))
        assertNull(FactProgressCodec.decode("1,1,0,-1,0,0,-,0,-"))
    }

    @Test
    fun emptyHistoryRetainsOptionalTimestampNulls() {
        val empty = FactProgress()
        assertEquals(empty, FactProgressCodec.decode(FactProgressCodec.encode(empty)))
    }
}
