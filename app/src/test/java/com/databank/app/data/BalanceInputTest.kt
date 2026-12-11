package com.databank.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BalanceInputTest {
    @Test fun acceptsValidNonNegativeValues() {
        assertEquals(2.5, parseRemainingGb("2.5")!!, 0.000001)
        assertEquals(0.0, parseRemainingGb(" 0 ")!!, 0.000001)
    }

    @Test fun rejectsInvalidValues() {
        listOf("", "abc", "-1", "NaN", "Infinity", "-Infinity").forEach {
            assertNull("Expected rejection for '$it'", parseRemainingGb(it))
        }
    }
}
