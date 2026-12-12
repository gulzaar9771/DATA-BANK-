package com.databank.app.data

import java.io.InputStream
import java.io.InputStreamReader

/**
 * Portable, versioned CSV backup for SIM balance history.
 * Imported rows receive fresh Room IDs; original timestamps are preserved.
 */
object BalanceBackupCsv {
    private const val HEADER = "databank_backup_v1,simLabel,operator,remainingGb,recordedAt"
    private const val MAX_BACKUP_CHARS = 5_000_000

    fun encode(records: List<SimBalance>): String = buildString {
        appendLine(HEADER)
        records.forEach { record ->
            append(csv(record.simLabel)).append(',')
            append(csv(record.operator)).append(',')
            append(record.remainingGb).append(',')
            append(record.recordedAt).append('\n')
        }
    }

    /** Reads a backup with a hard limit before allocating the complete file in memory. */
    fun decode(input: InputStream): List<SimBalance> {
        val content = StringBuilder()
        InputStreamReader(input, Charsets.UTF_8).use { reader ->
            val buffer = CharArray(8192)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                require(content.length + count <= MAX_BACKUP_CHARS) { "Backup file is too large." }
                content.append(buffer, 0, count)
            }
        }
        return decode(content.toString())
    }

    fun decode(content: String): List<SimBalance> {
        require(content.length <= MAX_BACKUP_CHARS) { "Backup file is too large." }
        val rows = parseRows(content)
        require(rows.isNotEmpty() && rows.first() == listOf(
            "databank_backup_v1", "simLabel", "operator", "remainingGb", "recordedAt"
        )) { "This is not a supported DataBank backup file." }
        require(rows.size <= 100_001) { "Backup contains too many records." }
        return rows.drop(1).filter { it.isNotEmpty() }.map { row ->
            require(row.size == 4) { "A backup row has an invalid number of columns." }
            val label = row[0].trim()
            val operator = row[1].trim()
            val gb = row[2].toDoubleOrNull()
            val timestamp = row[3].toLongOrNull()
            require(label.isNotEmpty() && operator.isNotEmpty()) { "A record is missing its SIM label or operator." }
            require(gb != null && gb.isFinite() && gb >= 0.0) { "A record contains an invalid GB value." }
            require(timestamp != null && timestamp >= 0L) { "A record contains an invalid timestamp." }
            SimBalance(simLabel = label, operator = operator, remainingGb = gb, recordedAt = timestamp)
        }
    }

    private fun csv(value: String): String =
        "\"" + value.replace("\"", "\"\"") + "\""

    private fun parseRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var afterQuote = false
        var atFieldStart = true

        fun finishField() {
            row.add(field.toString())
            field.setLength(0)
            atFieldStart = true
            afterQuote = false
        }

        fun finishRow() {
            finishField()
            if (row.any { it.isNotEmpty() }) rows.add(row)
            row = mutableListOf()
        }

        var i = 0
        while (i < input.length) {
            val c = input[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < input.length && input[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                        afterQuote = true
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    ',' -> finishField()
                    '\n', '\r' -> {
                        finishRow()
                        if (c == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
                    }
                    '"' -> {
                        require(atFieldStart && !afterQuote) { "Backup file contains an unexpected quote." }
                        inQuotes = true
                        atFieldStart = false
                    }
                    else -> {
                        require(!afterQuote) { "Unexpected text after a quoted CSV field." }
                        field.append(c)
                        atFieldStart = false
                    }
                }
            }
            i++
        }

        require(!inQuotes) { "Backup file has an unfinished quoted field." }
        if (afterQuote || field.isNotEmpty() || row.isNotEmpty()) finishRow()
        return rows
    }
}


/** Returns only snapshots not already present, including duplicates within the imported file. */
fun recordsToRestore(existing: List<SimBalance>, imported: List<SimBalance>): List<SimBalance> {
    data class SnapshotKey(
        val label: String,
        val operator: String,
        val remainingGb: Double,
        val recordedAt: Long
    )
    fun SimBalance.key() = SnapshotKey(
        simLabel.trim().lowercase(),
        operator.trim().lowercase(),
        remainingGb,
        recordedAt
    )

    val known = existing.mapTo(mutableSetOf()) { it.key() }
    return imported.filter { record -> known.add(record.key()) }
}
