package com.databank.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SimBalanceDao {
    @Query("SELECT * FROM sim_balances ORDER BY recordedAt DESC")
    fun observeAll(): Flow<List<SimBalance>>

    @Insert
    suspend fun insert(balance: SimBalance)

    @Insert
    suspend fun insertAll(balances: List<SimBalance>)

    @Update
    suspend fun update(balance: SimBalance)

    @Query("DELETE FROM sim_balances WHERE id = :id")
    suspend fun deleteById(id: Long)
}
