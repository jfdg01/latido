package com.nikashitsa.polar_alert_android.lib

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberEntryTest {
    private val age = 18..100

    @Test
    fun aNumberThatCanStillBeValidIsWrongOnlyAfterLeaving() {
        assertFalse(isWrongNumber("1", age, editing = true))
        assertTrue(isWrongNumber("1", age, editing = false))
    }

    @Test
    fun aHopelessNumberIsWrongAtOnce() {
        listOf("0", "17", "101", "250", "-5", "5,5").forEach {
            assertTrue(it, isWrongNumber(it, age, editing = true))
        }
    }

    @Test
    fun validAndEmptyTextsAreNotWrong() {
        listOf("", "18", "55", "100").forEach { assertFalse(it, isWrongNumber(it, age, editing = false)) }
        assertEquals(18, numberIn(age, "18"))
        assertEquals(null, numberIn(age, "17"))
    }
}
