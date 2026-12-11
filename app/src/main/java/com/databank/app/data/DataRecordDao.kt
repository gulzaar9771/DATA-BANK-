package com.databank.app.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface DataRecordDao {
    @Query("SELECT * FROM records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DataRecord>>
    @Insert suspend fun insert(record: DataRecord): Long
    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
