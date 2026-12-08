package com.example.data.crud

import com.example.core.TextNormalizer
import com.example.core.crud.CrudResult
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuestionCrudRepository(
    private val dao: QuizDao
) {
    fun observeAll(): Flow<List<QuestionEntity>> = dao.observeAllQuestions()

    suspend fun getByTopic(topicId: Long): List<QuestionEntity> = withContext(Dispatchers.IO) {
        dao.getQuestionsByTopic(topicId)
    }

    suspend fun create(item: QuestionEntity): CrudResult<QuestionEntity> =
        runCrudBoundary(failureMessage = "Không thể thêm câu hỏi mới.") {
            val normalized = normalize(item).copy(id = 0L)
            validate(normalized)?.let { return@runCrudBoundary it }
            val newId = dao.insertQuestion(normalized)
            CrudResult.Success(normalized.copy(id = newId), "Đã thêm câu hỏi mới.")
        }

    suspend fun update(item: QuestionEntity): CrudResult<QuestionEntity> =
        runCrudBoundary(failureMessage = "Không thể cập nhật câu hỏi.") {
            val normalized = normalize(item)
            validate(normalized)?.let { return@runCrudBoundary it }
            dao.updateQuestion(normalized)
            CrudResult.Success(normalized, "Đã lưu thay đổi câu hỏi.")
        }

    suspend fun deleteById(id: Long): CrudResult<Unit> =
        runCrudBoundary(failureMessage = "Không thể xóa câu hỏi.") {
            dao.deleteQuestionById(id)
            CrudResult.Success(Unit, "Đã xóa câu hỏi.")
        }

    private suspend fun validate(item: QuestionEntity): CrudResult.ValidationError? {
        if (item.topicId <= 0L) {
            return CrudResult.ValidationError("Vui lòng chọn chủ đề.")
        }
        if (dao.findTopicById(item.topicId) == null) {
            return CrudResult.ValidationError("Chủ đề đã chọn không còn tồn tại.")
        }
        if (item.content.isEmpty()) {
            return CrudResult.ValidationError("Vui lòng nhập nội dung câu hỏi.")
        }
        val options = item.options()
        if (options.any { it.isEmpty() }) {
            return CrudResult.ValidationError("Vui lòng nhập đầy đủ cả 4 đáp án A, B, C, D.")
        }
        val distinctKeys = options.map { TextNormalizer.normalizeKey(it) }.toSet()
        if (distinctKeys.size < options.size) {
            return CrudResult.ValidationError("4 đáp án A, B, C, D không được trùng nhau.")
        }
        if (item.correctIndex !in 0..3) {
            return CrudResult.ValidationError("Vui lòng chọn 1 đáp án đúng.")
        }
        return null
    }

    private fun normalize(item: QuestionEntity): QuestionEntity = item.copy(
        content = TextNormalizer.normalizeText(item.content),
        optionA = TextNormalizer.normalizeText(item.optionA),
        optionB = TextNormalizer.normalizeText(item.optionB),
        optionC = TextNormalizer.normalizeText(item.optionC),
        optionD = TextNormalizer.normalizeText(item.optionD)
    )
}
