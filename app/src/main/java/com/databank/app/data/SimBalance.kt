package com.databank.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sim_balances")
data class SimBalance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val simLabel: String,
    val operator: String,
    val remainingGb: Double,
    val recordedAt: Long = System.currentTimeMillis()
)
