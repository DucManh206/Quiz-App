package com.example.data.crud

import com.example.core.crud.CrudRepository
import com.example.core.crud.CrudResult
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AttemptCrudRepository(
    private val dao: QuizDao
) : CrudRepository<QuizAttemptEntity, Long> {

    override fun observeAll(): Flow<List<QuizAttemptEntity>> = dao.observeAllAttempts()

    override suspend fun getById(id: Long): QuizAttemptEntity? = withContext(Dispatchers.IO) {
        dao.findAttemptById(id)
    }

    override suspend fun create(item: QuizAttemptEntity): CrudResult<QuizAttemptEntity> = withContext(Dispatchers.IO) {
        val newId = dao.insertAttempt(item.copy(id = 0L))
        CrudResult.Success(item.copy(id = newId), "Đã lưu kết quả làm bài.")
    }

    override suspend fun update(item: QuizAttemptEntity): CrudResult<QuizAttemptEntity> = withContext(Dispatchers.IO) {
        dao.updateAttempt(item)
        CrudResult.Success(item, "Đã cập nhật kết quả làm bài.")
    }

    override suspend fun deleteById(id: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        dao.deleteAttemptById(id)
        CrudResult.Success(Unit, "Đã xóa kết quả làm bài.")
    }

    suspend fun deleteAllByUser(userId: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        dao.deleteAttemptsByUser(userId)
        CrudResult.Success(Unit, "Đã xóa toàn bộ lịch sử làm bài.")
    }
}
