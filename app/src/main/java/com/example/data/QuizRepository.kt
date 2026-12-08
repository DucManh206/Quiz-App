package com.example.data

import com.example.data.crud.AttemptCrudRepository
import com.example.data.crud.QuestionCrudRepository
import com.example.data.crud.TopicCrudRepository
import com.example.data.crud.UserCrudRepository
import com.example.data.local.QuizDao
import com.example.data.local.QuizDatabase
import com.example.data.local.QuizSeedInitializer

class QuizRepository(
    dao: QuizDao,
    private val seeder: QuizSeedInitializer
) {
    constructor(database: QuizDatabase) : this(
        dao = database.quizDao(),
        seeder = QuizSeedInitializer(database, database.quizDao())
    )

    val topics: TopicCrudRepository = TopicCrudRepository(dao)
    val questions: QuestionCrudRepository = QuestionCrudRepository(dao)
    val users: UserCrudRepository = UserCrudRepository(dao)
    val attempts: AttemptCrudRepository = AttemptCrudRepository(dao)

    suspend fun ensureSeeded() = seeder.ensureSeeded()
}
