package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        QuizCategoryEntity::class,
        TopicEntity::class,
        CategoryTopicCrossRef::class,
        QuestionEntity::class,
        QuizAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: QuizDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA foreign_keys=OFF")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `colorKey` TEXT NOT NULL,
                        `ownerUserId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`ownerUserId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_categories_ownerUserId` ON `quiz_categories` (`ownerUserId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `topics_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `categoryId` INTEGER,
                        `ownerUserId` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `quiz_categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL,
                        FOREIGN KEY(`ownerUserId`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `topics_new` (`id`, `name`, `iconKey`, `categoryId`, `ownerUserId`, `createdAt`)
                    SELECT `id`, `name`, `iconKey`, NULL, NULL, `createdAt` FROM `topics`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `topics`")
                db.execSQL("ALTER TABLE `topics_new` RENAME TO `topics`")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_topics_name` ON `topics` (`name`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_topics_categoryId` ON `topics` (`categoryId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_topics_ownerUserId` ON `topics` (`ownerUserId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `category_topic_refs` (
                        `categoryId` INTEGER NOT NULL,
                        `topicId` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryId`, `topicId`),
                        FOREIGN KEY(`categoryId`) REFERENCES `quiz_categories`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`topicId`) REFERENCES `topics`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_category_topic_refs_categoryId` ON `category_topic_refs` (`categoryId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_category_topic_refs_topicId` ON `category_topic_refs` (`topicId`)")
                db.execSQL("PRAGMA foreign_keys=ON")
            }
        }

        fun getInstance(context: Context): QuizDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuizDatabase::class.java,
                    "quiz_arena_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
