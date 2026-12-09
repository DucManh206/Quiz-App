package com.example.core.crud

import kotlinx.coroutines.flow.Flow

sealed interface CrudResult<out T> {
    data class Success<T>(
        val data: T,
        val message: String? = null
    ) : CrudResult<T>

    data class ValidationError(val message: String) : CrudResult<Nothing>

    data class Failure(
        val message: String,
        val cause: Throwable? = null
    ) : CrudResult<Nothing>
}

interface CrudRepository<T, ID> {
    fun observeAll(): Flow<List<T>>
    suspend fun getById(id: ID): T?
    suspend fun create(item: T): CrudResult<T>
    suspend fun update(item: T): CrudResult<T>
    suspend fun deleteById(id: ID): CrudResult<Unit>
}

sealed interface CrudEditorMode<out T> {
    data object Closed : CrudEditorMode<Nothing>
    data object Create : CrudEditorMode<Nothing>
    data class Edit<T>(val item: T) : CrudEditorMode<T>

    val isOpen: Boolean get() = this !is Closed
    val isEditing: Boolean get() = this is Edit
    val editingItemOrNull: T? get() = (this as? Edit)?.item
}

sealed interface CrudDeleteRequest {
    val dialogTitle: String
    val dialogMessage: String
    val confirmButtonText: String

    data class DeleteCategory(
        val categoryId: Long,
        val categoryName: String,
        val topicCount: Int,
        val isPersonal: Boolean
    ) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa danh mục “$categoryName”?"
        override val dialogMessage: String = if (isPersonal) {
            "Danh mục cá nhân này sẽ bị xóa. Các chủ đề bên trong vẫn được giữ nguyên trên hệ thống."
        } else {
            "Danh mục hệ thống này đang có $topicCount chủ đề. Khi xóa, các chủ đề sẽ chuyển về trạng thái chưa phân loại và không mất câu hỏi."
        }
        override val confirmButtonText: String = "Xóa"
    }

    data class DeleteTopic(
        val topicId: Long,
        val topicName: String,
        val questionCount: Int
    ) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa chủ đề “$topicName”?"
        override val dialogMessage: String =
            "Thao tác này sẽ xóa luôn $questionCount câu hỏi đang gắn với chủ đề này và không thể hoàn tác."
        override val confirmButtonText: String = "Xóa"
    }

    data class DeleteQuestion(
        val questionId: Long,
        val contentPreview: String
    ) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa câu hỏi?"
        override val dialogMessage: String = "Bạn có chắc muốn xóa câu hỏi “$contentPreview”?"
        override val confirmButtonText: String = "Xóa"
    }

    data class DeleteUser(
        val userId: Long,
        val username: String
    ) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa tài khoản “$username”?"
        override val dialogMessage: String =
            "Toàn bộ thông tin và lịch sử làm bài của tài khoản này sẽ bị xóa vĩnh viễn."
        override val confirmButtonText: String = "Xóa"
    }

    data class DeleteAttempt(val attemptId: Long) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa kết quả này?"
        override val dialogMessage: String = "Lượt làm bài đã chọn sẽ bị xóa khỏi lịch sử."
        override val confirmButtonText: String = "Xóa"
    }

    data class DeleteAllUserAttempts(val userId: Long) : CrudDeleteRequest {
        override val dialogTitle: String = "Xóa toàn bộ lịch sử?"
        override val dialogMessage: String =
            "Tất cả lượt làm bài của tài khoản này sẽ bị xóa vĩnh viễn khỏi thiết bị."
        override val confirmButtonText: String = "Xóa tất cả"
    }
}
