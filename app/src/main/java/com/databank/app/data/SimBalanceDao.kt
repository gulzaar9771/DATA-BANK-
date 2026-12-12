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

    @Query("SELECT * FROM sim_balances")
    suspend fun getAllOnce(): List<SimBalance>

    @Insert
    suspend fun insert(balance: SimBalance)

    @Insert
    suspend fun insertAll(balances: List<SimBalance>)

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM sim_balances
            WHERE lower(trim(simLabel)) = lower(trim(:simLabel))
              AND lower(trim(operator)) = lower(trim(:operator))
              AND remainingGb = :remainingGb
              AND recordedAt = :recordedAt
        )
    """)
    suspend fun hasExactSnapshot(
        simLabel: String,
        operator: String,
        remainingGb: Double,
        recordedAt: Long
    ): Boolean

    @Update
    suspend fun update(balance: SimBalance)

    @Query("DELETE FROM sim_balances WHERE id = :id")
    suspend fun deleteById(id: Long)
}
