package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    // Users
    @Query("SELECT * FROM users ORDER BY CASE WHEN role = 'ADMIN' THEN 0 ELSE 1 END, username ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findUserByUsername(username: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: Long)

    // Quiz Categories
    @Query("SELECT * FROM quiz_categories ORDER BY CASE WHEN ownerUserId IS NULL THEN 0 ELSE 1 END, id ASC")
    fun observeCategories(): Flow<List<QuizCategoryEntity>>

    @Query("SELECT * FROM quiz_categories WHERE id = :categoryId LIMIT 1")
    suspend fun findCategoryById(categoryId: Long): QuizCategoryEntity?

    @Query("SELECT * FROM quiz_categories WHERE ownerUserId IS NULL AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findSystemCategoryByName(name: String): QuizCategoryEntity?

    @Query("SELECT * FROM quiz_categories WHERE ownerUserId = :ownerUserId AND LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findPersonalCategoryByName(ownerUserId: Long, name: String): QuizCategoryEntity?

    @Query("SELECT COUNT(*) FROM quiz_categories WHERE ownerUserId IS NULL")
    suspend fun getSystemCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategory(category: QuizCategoryEntity): Long

    @Update
    suspend fun updateCategory(category: QuizCategoryEntity)

    @Query("DELETE FROM quiz_categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: Long)

    // Personal Category <-> Topic CrossRefs
    @Query("SELECT * FROM category_topic_refs")
    fun observeCategoryTopicRefs(): Flow<List<CategoryTopicCrossRef>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoryTopicRefs(refs: List<CategoryTopicCrossRef>)

    @Query("DELETE FROM category_topic_refs WHERE categoryId = :categoryId")
    suspend fun deleteRefsForCategory(categoryId: Long)

    // Topics
    @Query("SELECT * FROM topics ORDER BY CASE WHEN ownerUserId IS NULL THEN 0 ELSE 1 END, id ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics")
    suspend fun getAllTopicsOnce(): List<TopicEntity>

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    suspend fun findTopicById(topicId: Long): TopicEntity?

    @Query("SELECT * FROM topics WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findTopicByName(name: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTopic(topic: TopicEntity): Long

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Query("UPDATE topics SET categoryId = :categoryId WHERE id = :topicId")
    suspend fun updateTopicCategory(topicId: Long, categoryId: Long?)

    @Query("DELETE FROM topics WHERE id = :topicId")
    suspend fun deleteTopicById(topicId: Long)

    // Questions
    @Query("SELECT * FROM questions ORDER BY topicId ASC, id ASC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE id = :questionId LIMIT 1")
    suspend fun findQuestionById(questionId: Long): QuestionEntity?

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY id ASC")
    suspend fun getQuestionsByTopic(topicId: Long): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("DELETE FROM questions WHERE id = :questionId")
    suspend fun deleteQuestionById(questionId: Long)

    // Attempts
    @Query("SELECT * FROM quiz_attempts ORDER BY playedAt DESC")
    fun observeAllAttempts(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts WHERE id = :attemptId LIMIT 1")
    suspend fun findAttemptById(attemptId: Long): QuizAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempts(attempts: List<QuizAttemptEntity>)

    @Update
    suspend fun updateAttempt(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts WHERE id = :attemptId")
    suspend fun deleteAttemptById(attemptId: Long)

    @Query("DELETE FROM quiz_attempts WHERE userId = :userId")
    suspend fun deleteAttemptsByUser(userId: Long)
}
