package com.example.data.crud

import com.example.core.crud.CrudRepository
import com.example.core.crud.CrudResult
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuestionCrudRepository(
    private val dao: QuizDao
) : CrudRepository<QuestionEntity, Long> {

    override fun observeAll(): Flow<List<QuestionEntity>> = dao.observeAllQuestions()

    override suspend fun getById(id: Long): QuestionEntity? = withContext(Dispatchers.IO) {
        dao.findQuestionById(id)
    }

    suspend fun getByTopic(topicId: Long): List<QuestionEntity> = withContext(Dispatchers.IO) {
        dao.getQuestionsByTopic(topicId)
    }

    override suspend fun create(item: QuestionEntity): CrudResult<QuestionEntity> = withContext(Dispatchers.IO) {
        validate(item)?.let { return@withContext it }
        val normalized = normalize(item).copy(id = 0L)
        val newId = dao.insertQuestion(normalized)
        CrudResult.Success(normalized.copy(id = newId), "Đã thêm câu hỏi mới.")
    }

    override suspend fun update(item: QuestionEntity): CrudResult<QuestionEntity> = withContext(Dispatchers.IO) {
        validate(item)?.let { return@withContext it }
        val normalized = normalize(item)
        dao.updateQuestion(normalized)
        CrudResult.Success(normalized, "Đã lưu thay đổi câu hỏi.")
    }

    override suspend fun deleteById(id: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        dao.deleteQuestionById(id)
        CrudResult.Success(Unit, "Đã xóa câu hỏi.")
    }

    private fun validate(item: QuestionEntity): CrudResult.ValidationError? {
        return when {
            item.topicId <= 0L -> CrudResult.ValidationError("Vui lòng chọn chủ đề.")
            item.content.trim().isEmpty() -> CrudResult.ValidationError("Vui lòng nhập nội dung câu hỏi.")
            item.optionA.trim().isEmpty() ||
                item.optionB.trim().isEmpty() ||
                item.optionC.trim().isEmpty() ||
                item.optionD.trim().isEmpty() -> CrudResult.ValidationError("Vui lòng nhập đầy đủ cả 4 đáp án A, B, C, D.")
            item.correctIndex !in 0..3 -> CrudResult.ValidationError("Vui lòng chọn 1 đáp án đúng.")
            else -> null
        }
    }

    private fun normalize(item: QuestionEntity): QuestionEntity = item.copy(
        content = item.content.trim(),
        optionA = item.optionA.trim(),
        optionB = item.optionB.trim(),
        optionC = item.optionC.trim(),
        optionD = item.optionD.trim()
    )
}
