package com.databank.app.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SimBalance::class], version = 1, exportSchema = false)
abstract class DataBankDatabase : RoomDatabase() {
    abstract fun simBalanceDao(): SimBalanceDao
}
