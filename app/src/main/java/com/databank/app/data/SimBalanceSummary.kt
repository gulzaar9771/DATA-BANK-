package com.databank.app.data

/**
 * Each saved balance is a snapshot, not additional transferable data.
 * Keep only the newest snapshot for each operator + user-defined SIM label.
 */
fun latestBalanceSnapshots(records: List<SimBalance>): List<SimBalance> =
    records
        .groupBy { it.operator.trim().lowercase() to it.simLabel.trim().lowercase() }
        .values
        .mapNotNull { snapshots -> snapshots.maxByOrNull { it.recordedAt } }
        .sortedByDescending { it.recordedAt }

fun totalLatestRecordedGb(records: List<SimBalance>): Double =
    latestBalanceSnapshots(records).sumOf { it.remainingGb }
