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
    tableName = "topics",
    indices = [Index(value = ["name"], unique = true)]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String,
    val createdAt: Long = System.currentTimeMillis()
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
