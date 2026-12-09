package com.example.data.crud

import com.example.core.crud.CrudRepository
import com.example.core.crud.CrudResult
import com.example.data.local.QuizDao
import com.example.data.local.TopicEntity
import com.example.ui.theme.TopicVisuals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TopicCrudRepository(
    private val dao: QuizDao
) : CrudRepository<TopicEntity, Long> {

    override fun observeAll(): Flow<List<TopicEntity>> = dao.observeTopics()

    override suspend fun getById(id: Long): TopicEntity? = withContext(Dispatchers.IO) {
        dao.findTopicById(id)
    }

    override suspend fun create(item: TopicEntity): CrudResult<TopicEntity> = withContext(Dispatchers.IO) {
        val trimmed = item.name.trim()
        if (trimmed.isEmpty()) {
            return@withContext CrudResult.ValidationError("Vui lòng nhập tên chủ đề.")
        }
        if (dao.findTopicByName(trimmed) != null) {
            return@withContext CrudResult.ValidationError("Tên chủ đề đã tồn tại.")
        }
        val iconKey = item.iconKey.ifBlank { TopicVisuals.inferKeyForName(trimmed) }
        val normalized = item.copy(id = 0L, name = trimmed, iconKey = iconKey)
        val newId = dao.insertTopic(normalized)
        val label = if (normalized.isPersonal) "Đã tạo chủ đề cá nhân mới!" else "Đã thêm chủ đề mới."
        CrudResult.Success(normalized.copy(id = newId), label)
    }

    override suspend fun update(item: TopicEntity): CrudResult<TopicEntity> = withContext(Dispatchers.IO) {
        val trimmed = item.name.trim()
        if (trimmed.isEmpty()) {
            return@withContext CrudResult.ValidationError("Vui lòng nhập tên chủ đề.")
        }
        val duplicate = dao.findTopicByName(trimmed)
        if (duplicate != null && duplicate.id != item.id) {
            return@withContext CrudResult.ValidationError("Tên chủ đề đã tồn tại.")
        }
        val iconKey = item.iconKey.ifBlank { TopicVisuals.inferKeyForName(trimmed) }
        val updated = item.copy(name = trimmed, iconKey = iconKey)
        dao.updateTopic(updated)
        CrudResult.Success(updated, "Đã cập nhật chủ đề.")
    }

    override suspend fun deleteById(id: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        val existing = dao.findTopicById(id)
        dao.deleteTopicById(id)
        val msg = existing?.let { "Đã xóa chủ đề “${it.name}”." } ?: "Đã xóa chủ đề."
        CrudResult.Success(Unit, msg)
    }
}
