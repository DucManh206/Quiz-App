package com.example.data.crud

import com.example.core.TextNormalizer
import com.example.core.crud.CrudResult
import com.example.data.local.QuizDao
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class UserCrudRepository(
    private val dao: QuizDao
) {
    fun observeAll(): Flow<List<UserEntity>> = dao.observeUsers()

    suspend fun findByUsername(username: String): UserEntity? = withContext(Dispatchers.IO) {
        val targetKey = TextNormalizer.normalizeKey(username)
        dao.getAllUsers().firstOrNull { TextNormalizer.normalizeKey(it.username) == targetKey }
    }

    suspend fun authenticate(username: String, password: String): UserEntity? = withContext(Dispatchers.IO) {
        val user = findByUsername(username) ?: return@withContext null
        if (!PasswordHasher.verify(password, user.passwordHash)) return@withContext null

        if (PasswordHasher.needsRehash(user.passwordHash)) {
            val upgraded = user.copy(passwordHash = PasswordHasher.hash(password))
            dao.updateUser(upgraded)
            return@withContext upgraded
        }
        user
    }

    suspend fun register(username: String, rawPassword: String): CrudResult<UserEntity> =
        runCrudBoundary(conflictMessage = "Tên đăng nhập đã tồn tại.") {
            val normalizedName = TextNormalizer.normalizeText(username)
            if (normalizedName.isEmpty()) {
                return@runCrudBoundary CrudResult.ValidationError("Vui lòng nhập tên đăng nhập.")
            }
            if (findByUsername(normalizedName) != null) {
                return@runCrudBoundary CrudResult.ValidationError("Tên đăng nhập đã tồn tại.")
            }
            val entity = UserEntity(
                username = normalizedName,
                passwordHash = PasswordHasher.hash(rawPassword),
                role = UserRole.PLAYER
            )
            val newId = dao.insertUser(entity)
            CrudResult.Success(entity.copy(id = newId), "Tạo tài khoản thành công!")
        }

    suspend fun deleteById(id: Long): CrudResult<Unit> =
        runCrudBoundary(failureMessage = "Không thể xóa tài khoản.") {
            val existing = dao.findUserById(id)
            dao.deleteUserById(id)
            val msg = existing?.let { "Đã xóa tài khoản ${it.username}." } ?: "Đã xóa tài khoản."
            CrudResult.Success(Unit, msg)
        }
}
