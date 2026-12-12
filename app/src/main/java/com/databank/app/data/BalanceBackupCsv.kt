package com.databank.app.data

/**
 * Portable, versioned CSV backup for SIM balance history.
 * Imported rows receive fresh Room IDs; original timestamps are preserved.
 */
object BalanceBackupCsv {
    private const val HEADER = "databank_backup_v1,simLabel,operator,remainingGb,recordedAt"

    fun encode(records: List<SimBalance>): String = buildString {
        appendLine(HEADER)
        records.forEach { record ->
            append(csv(record.simLabel)).append(',')
            append(csv(record.operator)).append(',')
            append(record.remainingGb).append(',')
            append(record.recordedAt).append('\n')
        }
    }

    fun decode(content: String): List<SimBalance> {
        require(content.length <= 5_000_000) { "Backup file is too large." }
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
        var quoted = false
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                quoted && c == '"' && i + 1 < input.length && input[i + 1] == '"' -> {
                    field.append('"'); i++
                }
                c == '"' -> quoted = !quoted
                !quoted && c == ',' -> { row.add(field.toString()); field.setLength(0) }
                !quoted && (c == '\n' || c == '\r') -> {
                    row.add(field.toString()); field.setLength(0)
                    if (row.any { it.isNotEmpty() }) rows.add(row)
                    row = mutableListOf()
                    if (c == '\r' && i + 1 < input.length && input[i + 1] == '\n') i++
                }
                else -> field.append(c)
            }
            i++
        }
        require(!quoted) { "Backup file has an unfinished quoted field." }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            if (row.any { it.isNotEmpty() }) rows.add(row)
        }
        return rows
    }
}
