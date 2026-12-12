package com.databank.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SimBalanceSummaryTest {
    @Test fun usesNewestSnapshotPerSimInsteadOfAddingHistory() {
        val rows = listOf(
            SimBalance(id = 1, simLabel = "My Jio", operator = "Jio", remainingGb = 8.0, recordedAt = 100),
            SimBalance(id = 2, simLabel = "My Jio", operator = "Jio", remainingGb = 5.0, recordedAt = 200),
            SimBalance(id = 3, simLabel = "Work Airtel", operator = "Airtel", remainingGb = 3.0, recordedAt = 150)
        )
        assertEquals(2, latestBalanceSnapshots(rows).size)
        assertEquals(8.0, totalLatestRecordedGb(rows), 0.000001)
    }

    @Test fun treatsLabelsAndOperatorsCaseInsensitively() {
        val rows = listOf(
            SimBalance(id = 1, simLabel = "Personal", operator = "Jio", remainingGb = 4.0, recordedAt = 10),
            SimBalance(id = 2, simLabel = "personal", operator = "JIO", remainingGb = 2.0, recordedAt = 20)
        )
        assertEquals(2.0, totalLatestRecordedGb(rows), 0.000001)
    }

    @Test fun trimsWhitespaceWhenMatchingSimIdentity() {
        val rows = listOf(
            SimBalance(id = 1, simLabel = " Personal ", operator = " Jio ", remainingGb = 6.0, recordedAt = 10),
            SimBalance(id = 2, simLabel = "personal", operator = "jio", remainingGb = 1.5, recordedAt = 20)
        )
        assertEquals(1, latestBalanceSnapshots(rows).size)
        assertEquals(1.5, totalLatestRecordedGb(rows), 0.000001)
    }

    @Test fun sameLabelOnDifferentOperatorsRemainsSeparate() {
        val rows = listOf(
            SimBalance(id = 1, simLabel = "Primary", operator = "Jio", remainingGb = 4.0, recordedAt = 10),
            SimBalance(id = 2, simLabel = "Primary", operator = "Airtel", remainingGb = 3.0, recordedAt = 20)
        )
        assertEquals(2, latestBalanceSnapshots(rows).size)
        assertEquals(7.0, totalLatestRecordedGb(rows), 0.000001)
    }

    @Test fun emptyHistoryTotalsZero() {
        assertEquals(0.0, totalLatestRecordedGb(emptyList()), 0.000001)
    }
}
