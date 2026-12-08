package com.example.data.crud

import com.example.core.crud.CrudRepository
import com.example.core.crud.CrudResult
import com.example.data.local.QuizDao
import com.example.data.local.QuizSeedInitializer
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class UserCrudRepository(
    private val dao: QuizDao
) : CrudRepository<UserEntity, Long> {

    override fun observeAll(): Flow<List<UserEntity>> = dao.observeUsers()

    override suspend fun getById(id: Long): UserEntity? = withContext(Dispatchers.IO) {
        dao.findUserById(id)
    }

    suspend fun findByUsername(username: String): UserEntity? = withContext(Dispatchers.IO) {
        dao.findUserByUsername(username.trim())
    }

    suspend fun authenticate(username: String, password: String): UserEntity? = withContext(Dispatchers.IO) {
        val user = dao.findUserByUsername(username.trim()) ?: return@withContext null
        if (user.passwordHash == QuizSeedInitializer.hashPassword(password)) user else null
    }

    suspend fun register(username: String, rawPassword: String): CrudResult<UserEntity> {
        val trimmed = username.trim()
        val entity = UserEntity(
            username = trimmed,
            passwordHash = QuizSeedInitializer.hashPassword(rawPassword),
            role = UserRole.PLAYER
        )
        return create(entity)
    }

    override suspend fun create(item: UserEntity): CrudResult<UserEntity> = withContext(Dispatchers.IO) {
        val trimmed = item.username.trim()
        if (trimmed.isEmpty()) {
            return@withContext CrudResult.ValidationError("Vui lòng nhập tên đăng nhập.")
        }
        if (dao.findUserByUsername(trimmed) != null) {
            return@withContext CrudResult.ValidationError("Tên đăng nhập đã tồn tại.")
        }
        val normalized = item.copy(id = 0L, username = trimmed)
        val newId = dao.insertUser(normalized)
        CrudResult.Success(normalized.copy(id = newId), "Tạo tài khoản thành công!")
    }

    override suspend fun update(item: UserEntity): CrudResult<UserEntity> = withContext(Dispatchers.IO) {
        val trimmed = item.username.trim()
        if (trimmed.isEmpty()) {
            return@withContext CrudResult.ValidationError("Tên đăng nhập không được để trống.")
        }
        val duplicate = dao.findUserByUsername(trimmed)
        if (duplicate != null && duplicate.id != item.id) {
            return@withContext CrudResult.ValidationError("Tên đăng nhập đã tồn tại.")
        }
        val updated = item.copy(username = trimmed)
        dao.updateUser(updated)
        CrudResult.Success(updated, "Đã cập nhật tài khoản.")
    }

    override suspend fun deleteById(id: Long): CrudResult<Unit> = withContext(Dispatchers.IO) {
        val existing = dao.findUserById(id)
        dao.deleteUserById(id)
        val msg = existing?.let { "Đã xóa tài khoản ${it.username}." } ?: "Đã xóa tài khoản."
        CrudResult.Success(Unit, msg)
    }
}
