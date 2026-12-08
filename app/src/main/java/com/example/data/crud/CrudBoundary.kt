package com.example.data.crud

import android.database.sqlite.SQLiteConstraintException
import com.example.core.crud.CrudResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend inline fun <T> runCrudBoundary(
    conflictMessage: String = "Dữ liệu bị trùng hoặc vi phạm ràng buộc.",
    failureMessage: String = "Không thể lưu dữ liệu cục bộ. Vui lòng thử lại.",
    crossinline block: suspend () -> CrudResult<T>
): CrudResult<T> = withContext(Dispatchers.IO) {
    try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (constraint: SQLiteConstraintException) {
        CrudResult.Failure(conflictMessage, constraint)
    } catch (error: Exception) {
        CrudResult.Failure(failureMessage, error)
    }
}
