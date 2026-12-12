package com.databank.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BalanceInputTest {
    @Test fun parsesValidNonNegativeGb() {
        assertEquals(12.5, parseRemainingGb(" 12.5 ")!!, 0.000001)
        assertEquals(0.0, parseRemainingGb("0")!!, 0.000001)
    }

    @Test fun rejectsBlankNegativeAndNonNumericInput() {
        assertNull(parseRemainingGb(""))
        assertNull(parseRemainingGb("   "))
        assertNull(parseRemainingGb("-0.1"))
        assertNull(parseRemainingGb("abc"))
    }

    @Test fun rejectsNanAndInfiniteValues() {
        assertNull(parseRemainingGb("NaN"))
        assertNull(parseRemainingGb("Infinity"))
        assertNull(parseRemainingGb("-Infinity"))
    }
}
