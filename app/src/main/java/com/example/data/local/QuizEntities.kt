package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object UserRole {
    const val ADMIN = "ADMIN"
    const val PLAYER = "PLAYER"
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val role: String = UserRole.PLAYER,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "quiz_categories",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["ownerUserId"])]
)
data class QuizCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val iconKey: String = "general",
    val colorKey: String = "indigo",
    val ownerUserId: Long? = null, // null = Danh mục hệ thống (Admin), != null = Danh mục cá nhân
    val createdAt: Long = System.currentTimeMillis()
) {
    val isPersonal: Boolean get() = ownerUserId != null
}

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = QuizCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerUserId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["name"], unique = true),
        Index(value = ["categoryId"]),
        Index(value = ["ownerUserId"])
    ]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val categoryId: Long? = null,
    val ownerUserId: Long? = null, // null = Chủ đề hệ thống (Admin), != null = Chủ đề do người chơi tạo
    val createdAt: Long = System.currentTimeMillis()
) {
    val isPersonal: Boolean get() = ownerUserId != null
}

@Entity(
    tableName = "category_topic_refs",
    primaryKeys = ["categoryId", "topicId"],
    foreignKeys = [
        ForeignKey(
            entity = QuizCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["topicId"])
    ]
)
data class CategoryTopicCrossRef(
    val categoryId: Long,
    val topicId: Long
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["topicId"])]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: Long,
    val content: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int // 0=A, 1=B, 2=C, 3=D
) {
    fun options(): List<String> = listOf(optionA, optionB, optionC, optionD)
    fun correctAnswerText(): String = options().getOrElse(correctIndex) { optionA }
}

@Entity(
    tableName = "quiz_attempts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["topicId"])]
)
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val topicId: Long,
    val topicNameSnapshot: String,
    val correctCount: Int,
    val wrongCount: Int,
    val timeoutCount: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val playedAt: Long = System.currentTimeMillis()
)
