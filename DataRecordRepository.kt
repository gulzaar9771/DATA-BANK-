package com.databank.app.data

class DataRecordRepository(private val dao: DataRecordDao) {
    fun observeAll() = dao.observeAll()
    suspend fun add(title: String): Result<Long> {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Record cannot be empty"))
        return runCatching { dao.insert(DataRecord(title = cleaned)) }
    }
    suspend fun delete(id: Long) = dao.deleteById(id)
}
