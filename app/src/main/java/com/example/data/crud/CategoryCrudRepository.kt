package com.example.data.crud

import com.example.core.crud.CrudRepository
import com.example.core.crud.CrudResult
import com.example.data.local.CategoryTopicCrossRef
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.QuizDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class CategoryCrudRepository(
    private val dao: QuizDao
) : CrudRepository<QuizCategoryEntity, Long> {

    override fun observeAll(): Flow<List<QuizCategoryEntity>> = dao.observeCategories()

    fun observeTopicRefs(): Flow<List<CategoryTopicCrossRef>> = dao.observeCategoryTopicRefs()

    override suspend fun getById(id: Long): QuizCategoryEntity? = withContext(Dispatchers.IO) {
        dao.findCategoryById(id)
    }

    override suspend fun create(item: QuizCategoryEntity): CrudResult<QuizCategoryEntity> = withContext(Dispatchers.IO) {
        val trimmedName = item.name.trim()
        if (trimmedName.isEmpty()) {
            return@withContext CrudResult.ValidationError("Vui lòng nhập tên danh mục.")
        }
        val duplicate = findDuplicateInScope(trimmedName, item.ownerUserId)
        if (duplicate != null) {
            return@withContext CrudResult.ValidationError("Tên danh mục đã tồn tại.")
        }
        val normalized = item.copy(
            id = 0L,
            name = trimmedName,
            description = item.description.trim(),
            iconKey = item.iconKey.ifBlank { "general" },
            colorKey = item.colorKey.ifBlank { "indigo" }
        )
        val newId = dao.insertCategory(normalized)
        val label = if (normalized.isPersonal) "Đã tạo danh mục cá nhân." else "Đã thêm danh mục mới."
        CrudResult.Success(normalized.copy(id = newId), label)
    }

    override suspend fun update(item: QuizCategoryEntity): CrudResult<QuizCategoryEntity> = withContext(Dispatchers.IO) {
        val trimmedName = item.name.trim()
        if (trimmedName.isEmpty()) {
            return@withContext CrudResult.ValidationError("Vui lòng nhập tên danh mục.")
        }
        val duplicate = findDuplicateInScope(trimmedName, item.ownerUserId)
        if (duplicate != null && duplicate.id != item.id) {
            return@withContext CrudResult.ValidationError("Tên danh mục đã tồn tại.")
        }
        val normalized = item.copy(
            name = trimmedName,
            description = item.description.trim(),
            iconKey = item.iconKey.ifBlank { "general" },
            colorKey = item.colorKey.ifBlank { "indigo" }
        )
        dao.updateCategory(normalized)
        CrudResult.Success(normalized, "Đã cập nhật danh mục.")
    }

    override suspend fun deleteById(id: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        val existing = dao.findCategoryById(id)
        dao.deleteCategoryById(id)
        val msg = existing?.let { "Đã xóa danh mục “${it.name}”." } ?: "Đã xóa danh mục."
        CrudResult.Success(Unit, msg)
    }

    suspend fun savePersonalCategoryWithTopics(
        category: QuizCategoryEntity,
        selectedTopicIds: Set<Long>
    ): CrudResult<QuizCategoryEntity> = withContext(Dispatchers.IO) {
        val result = if (category.id == 0L) create(category) else update(category)
        if (result is CrudResult.Success) {
            val savedId = result.data.id
            dao.deleteRefsForCategory(savedId)
            if (selectedTopicIds.isNotEmpty()) {
                dao.insertCategoryTopicRefs(
                    selectedTopicIds.map { topicId ->
                        CategoryTopicCrossRef(categoryId = savedId, topicId = topicId)
                    }
                )
            }
        }
        result
    }

    private suspend fun findDuplicateInScope(name: String, ownerUserId: Long?): QuizCategoryEntity? {
        return if (ownerUserId == null) {
            dao.findSystemCategoryByName(name)
        } else {
            dao.findPersonalCategoryByName(ownerUserId, name)
        }
    }
}
