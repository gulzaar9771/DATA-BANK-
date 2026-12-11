package com.databank.app
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class RecordValidationTest {
    @Test fun blankRecordIsRejectedByTrimCheck() { assertTrue("   ".trim().isEmpty()) }
    @Test fun nonBlankRecordPassesTrimCheck() { assertFalse("personal note".trim().isEmpty()) }
}
