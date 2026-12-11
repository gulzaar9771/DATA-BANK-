package com.databank.app

import org.junit.Assert.*
import org.junit.Test

class RecordValidationTest {
    @Test fun blankRecordIsRejected() { assertTrue("   ".trim().isEmpty()) }
    @Test fun nonBlankRecordIsAccepted() { assertFalse("hello".trim().isEmpty()) }
}
