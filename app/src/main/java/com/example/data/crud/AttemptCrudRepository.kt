package com.example.data.crud

import com.example.core.crud.CrudResult
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizDao
import kotlinx.coroutines.flow.Flow

class AttemptCrudRepository(
    private val dao: QuizDao
) {
    fun observeAll(): Flow<List<QuizAttemptEntity>> = dao.observeAllAttempts()

    suspend fun create(item: QuizAttemptEntity): CrudResult<QuizAttemptEntity> =
        runCrudBoundary(failureMessage = "Không thể lưu kết quả làm bài.") {
            val newId = dao.insertAttempt(item.copy(id = 0L))
            CrudResult.Success(item.copy(id = newId), "Đã lưu kết quả làm bài.")
        }

    suspend fun deleteById(id: Long): CrudResult<Unit> =
        runCrudBoundary(failureMessage = "Không thể xóa kết quả làm bài.") {
            dao.deleteAttemptById(id)
            CrudResult.Success(Unit, "Đã xóa kết quả làm bài.")
        }

    suspend fun deleteAllByUser(userId: Long): CrudResult<Unit> =
        runCrudBoundary(failureMessage = "Không thể xóa toàn bộ lịch sử làm bài.") {
            dao.deleteAttemptsByUser(userId)
            CrudResult.Success(Unit, "Đã xóa toàn bộ lịch sử làm bài.")
        }
}
