package com.example.data

import com.example.data.crud.AttemptCrudRepository
import com.example.data.crud.CategoryCrudRepository
import com.example.data.crud.QuestionCrudRepository
import com.example.data.crud.TopicCrudRepository
import com.example.data.crud.UserCrudRepository
import com.example.data.local.QuizDao
import com.example.data.local.QuizSeedInitializer

/**
 * Facade tập trung các CRUD Repository theo từng thực thể.
 * Mọi màn hình và ViewModel truy cập thống nhất qua:
 *  - repository.categories (CategoryCrudRepository)
 *  - repository.topics     (TopicCrudRepository)
 *  - repository.questions  (QuestionCrudRepository)
 *  - repository.users      (UserCrudRepository)
 *  - repository.attempts   (AttemptCrudRepository)
 */
class QuizRepository(dao: QuizDao) {
    private val seeder = QuizSeedInitializer(dao)

    val categories: CategoryCrudRepository = CategoryCrudRepository(dao)
    val topics: TopicCrudRepository = TopicCrudRepository(dao)
    val questions: QuestionCrudRepository = QuestionCrudRepository(dao)
    val users: UserCrudRepository = UserCrudRepository(dao)
    val attempts: AttemptCrudRepository = AttemptCrudRepository(dao)

    suspend fun ensureSeeded() = seeder.ensureSeeded()
}
