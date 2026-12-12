package com.databank.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import java.io.ByteArrayInputStream
import org.junit.Test

class BalanceBackupCsvTest {
    @Test
    fun roundTripPreservesHistoryAndQuotedLabels() {
        val input = listOf(
            SimBalance(simLabel = "Main, \"work\" SIM", operator = "Jio", remainingGb = 1.75, recordedAt = 123456L),
            SimBalance(simLabel = "Second\nSIM", operator = "Airtel", remainingGb = 0.0, recordedAt = 987654L)
        )
        val restored = BalanceBackupCsv.decode(BalanceBackupCsv.encode(input))
        assertEquals(input.map { it.simLabel }, restored.map { it.simLabel })
        assertEquals(input.map { it.operator }, restored.map { it.operator })
        assertEquals(input.map { it.remainingGb }, restored.map { it.remainingGb })
        assertEquals(input.map { it.recordedAt }, restored.map { it.recordedAt })
        assertEquals(listOf(0L, 0L), restored.map { it.id })
    }

    @Test
    fun rejectsUnsupportedOrInvalidBackup() {
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode("not-a-databank-backup")
        }
        val invalid = "databank_backup_v1,simLabel,operator,remainingGb,recordedAt\nSIM,Jio,-2,100"
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode(invalid)
        }
    }

    @Test
    fun rejectsMalformedCsvQuoting() {
        val header = "databank_backup_v1,simLabel,operator,remainingGb,recordedAt\n"
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode(header + "SI\"M,Jio,1.0,10")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode(header + "\"SIM\"extra,Jio,1.0,10")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode(header + "\"SIM,Jio,1.0,10")
        }
    }

    @Test
    fun rejectsOversizedInputWhileReadingStream() {
        val oversized = ByteArrayInputStream(ByteArray(5_000_001) { 'x'.code.toByte() })
        assertThrows(IllegalArgumentException::class.java) {
            BalanceBackupCsv.decode(oversized)
        }
    }

    @Test
    fun acceptsHeaderOnlyEmptyBackup() {
        val restored = BalanceBackupCsv.decode(
            "databank_backup_v1,simLabel,operator,remainingGb,recordedAt\n"
        )
        assertEquals(emptyList<SimBalance>(), restored)
    }
}
