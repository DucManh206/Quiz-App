package com.example.data.crud

import com.example.core.TextNormalizer
import com.example.core.crud.CrudResult
import com.example.data.local.QuizDao
import com.example.data.local.TopicEntity
import com.example.data.local.TopicIconKeys
import kotlinx.coroutines.flow.Flow

class TopicCrudRepository(
    private val dao: QuizDao
) {
    fun observeAll(): Flow<List<TopicEntity>> = dao.observeTopics()

    suspend fun create(item: TopicEntity): CrudResult<TopicEntity> =
        runCrudBoundary(conflictMessage = "Tên chủ đề đã tồn tại.") {
            val normalizedName = TextNormalizer.normalizeText(item.name)
            if (normalizedName.isEmpty()) {
                return@runCrudBoundary CrudResult.ValidationError("Vui lòng nhập tên chủ đề.")
            }
            if (hasDuplicateName(normalizedName, excludeTopicId = null)) {
                return@runCrudBoundary CrudResult.ValidationError("Tên chủ đề đã tồn tại.")
            }
            val iconKey = item.iconKey.ifBlank { TopicIconKeys.inferFromName(normalizedName) }
            val normalized = item.copy(id = 0L, name = normalizedName, iconKey = iconKey)
            val newId = dao.insertTopic(normalized)
            CrudResult.Success(normalized.copy(id = newId), "Đã thêm chủ đề mới.")
        }

    suspend fun update(item: TopicEntity): CrudResult<TopicEntity> =
        runCrudBoundary(conflictMessage = "Tên chủ đề đã tồn tại.") {
            val normalizedName = TextNormalizer.normalizeText(item.name)
            if (normalizedName.isEmpty()) {
                return@runCrudBoundary CrudResult.ValidationError("Vui lòng nhập tên chủ đề.")
            }
            if (hasDuplicateName(normalizedName, excludeTopicId = item.id)) {
                return@runCrudBoundary CrudResult.ValidationError("Tên chủ đề đã tồn tại.")
            }
            val inferredIcon = TopicIconKeys.inferFromName(normalizedName)
            val resolvedIcon = if (inferredIcon != TopicIconKeys.CUSTOM || item.iconKey.isBlank()) inferredIcon else item.iconKey
            val updated = item.copy(name = normalizedName, iconKey = resolvedIcon)
            dao.updateTopic(updated)
            CrudResult.Success(updated, "Đã cập nhật chủ đề.")
        }

    suspend fun deleteById(id: Long): CrudResult<Unit> =
        runCrudBoundary(failureMessage = "Không thể xóa chủ đề.") {
            val existing = dao.findTopicById(id)
            dao.deleteTopicById(id)
            val msg = existing?.let { "Đã xóa chủ đề “${it.name}”." } ?: "Đã xóa chủ đề."
            CrudResult.Success(Unit, msg)
        }

    private suspend fun hasDuplicateName(name: String, excludeTopicId: Long?): Boolean {
        val targetKey = TextNormalizer.normalizeKey(name)
        return dao.getAllTopics().any { existing ->
            existing.id != excludeTopicId && TextNormalizer.normalizeKey(existing.name) == targetKey
        }
    }
}
