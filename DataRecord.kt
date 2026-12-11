package com.databank.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class DataRecord(@PrimaryKey(autoGenerate = true) val id: Long = 0, val title: String, val createdAt: Long = System.currentTimeMillis())
