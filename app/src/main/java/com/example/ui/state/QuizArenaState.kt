package com.example.ui.state

import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserEntity

enum class AppScreen(val indexNumber: Int, val label: String, val isAdmin: Boolean) {
    Login(1, "Đăng nhập", false),
    Register(2, "Đăng ký", false),
    ListQuiz(3, "Trang chủ", false),
    QuizDetail(4, "Chi tiết chủ đề", false),
    QuizPlay(5, "Chơi trắc nghiệm", false),
    QuizResult(6, "Kết quả", false),
    History(7, "Lịch sử", false),
    AdminDashboard(8, "Tổng quan", true),
    AdminTopics(9, "Chủ đề", true),
    AdminQuestions(10, "Câu hỏi", true),
    AdminUsers(11, "Người dùng", true)
}

enum class SaveResultStatus {
    SAVING,
    SAVED,
    ERROR
}

enum class AnswerOutcome {
    CORRECT,
    WRONG,
    TIMEOUT
}

data class TopicWithStats(
    val topic: TopicEntity,
    val questionCount: Int,
    val bestScorePercent: Int?,
    val totalPlays: Int,
    val averageScorePercent: Int
)

data class UserWithStats(
    val user: UserEntity,
    val attemptCount: Int,
    val averageScorePercent: Int
)

data class RecentAttemptItem(
    val attempt: QuizAttemptEntity,
    val username: String
)

data class QuizAnswerRecord(
    val question: QuestionEntity,
    val selectedIndex: Int?, // null if timeout
    val outcome: AnswerOutcome
)

data class QuizPlayState(
    val topicId: Long = 0,
    val topicName: String = "",
    val topicIconKey: String = "general",
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val remainingSeconds: Int = 20,
    val selectedOptionIndex: Int? = null,
    val isTimedOut: Boolean = false,
    val isPaused: Boolean = false,
    val records: List<QuizAnswerRecord> = emptyList()
) {
    val currentQuestion: QuestionEntity? get() = questions.getOrNull(currentIndex)
    val isLocked: Boolean get() = selectedOptionIndex != null || isTimedOut
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    val totalQuestions: Int get() = questions.size
}

data class QuizResultState(
    val topicId: Long = 0,
    val topicName: String = "",
    val topicIconKey: String = "general",
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val timeoutCount: Int = 0,
    val totalQuestions: Int = 0,
    val scorePercent: Int = 0,
    val records: List<QuizAnswerRecord> = emptyList(),
    val saveStatus: SaveResultStatus = SaveResultStatus.SAVED
)

data class QuestionEditorState(
    val isOpen: Boolean = false,
    val editingQuestionId: Long = 0L,
    val topicId: Long = 0L,
    val content: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Int? = null,
    val errorMessage: String? = null
)

data class QuizArenaUiState(
    val isReady: Boolean = false,
    val isDarkTheme: Boolean = false,
    val currentScreen: AppScreen = AppScreen.Login,
    val currentUser: UserEntity? = null,

    // Raw DB mirrors
    val users: List<UserEntity> = emptyList(),
    val topics: List<TopicEntity> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val attempts: List<QuizAttemptEntity> = emptyList(),

    // Login & Register state
    val loginUsername: String = "",
    val loginPassword: String = "",
    val loginError: String? = null,
    val isLoggingIn: Boolean = false,
    val showRegisterSuccessBanner: Boolean = false,

    val regUsername: String = "",
    val regPassword: String = "",
    val regConfirmPassword: String = "",
    val regUsernameError: String? = null,
    val regPasswordError: String? = null,
    val regConfirmError: String? = null,
    val isRegistering: Boolean = false,

    // Player screens state
    val topicSearchQuery: String = "",
    val simulateTopicsLoadError: Boolean = false,
    val selectedTopicId: Long? = null,
    val quizPlay: QuizPlayState = QuizPlayState(),
    val quizResult: QuizResultState? = null,
    val simulateSaveError: Boolean = false,
    val forceEmptyHistoryPreview: Boolean = false,

    // Admin filters & modals (dùng chung CRUD state)
    val adminTopicSearch: String = "",
    val adminQuestionSearch: String = "",
    val adminSelectedTopicFilterId: Long? = null,
    val adminUserSearch: String = "",
    val adminUserRoleFilter: String? = null, // null=All, ADMIN, PLAYER
    val topicEditor: com.example.core.crud.CrudEditorMode<TopicEntity> = com.example.core.crud.CrudEditorMode.Closed,
    val questionEditor: QuestionEditorState = QuestionEditorState(),
    val viewingUserHistoryId: Long? = null,

    // Dialog triggers
    val showLogoutDialog: Boolean = false,
    val showExitQuizDialog: Boolean = false,
    val showUnsavedResultDialog: Boolean = false,
    val pendingLeaveResultAction: (() -> Unit)? = null,
    val pendingDelete: com.example.core.crud.CrudDeleteRequest? = null,

    // Feedback snackbar message
    val toastMessage: String? = null
) {
    val isCurrentUserAdmin: Boolean
        get() = currentUser?.role == com.example.data.local.UserRole.ADMIN

    val topicsWithStats: List<TopicWithStats>
        get() {
            val uid = currentUser?.id
            return topics.map { topic ->
                val topicQuestions = questions.count { it.topicId == topic.id }
                val topicAttempts = attempts.filter { it.topicId == topic.id }
                val userBest = if (uid != null) {
                    topicAttempts.filter { it.userId == uid }.maxOfOrNull { it.scorePercent }
                } else null
                val avg = if (topicAttempts.isNotEmpty()) {
                    kotlin.math.round(topicAttempts.map { it.scorePercent }.average()).toInt()
                } else 0
                TopicWithStats(
                    topic = topic,
                    questionCount = topicQuestions,
                    bestScorePercent = userBest,
                    totalPlays = topicAttempts.size,
                    averageScorePercent = avg
                )
            }
        }

    val currentUserAttempts: List<QuizAttemptEntity>
        get() {
            if (forceEmptyHistoryPreview) return emptyList()
            val uid = currentUser?.id ?: return emptyList()
            return attempts.filter { it.userId == uid }.sortedByDescending { it.playedAt }
        }

    val usersWithStats: List<UserWithStats>
        get() = users.map { user ->
            val userAttempts = attempts.filter { it.userId == user.id }
            val avg = if (userAttempts.isNotEmpty()) {
                kotlin.math.round(userAttempts.map { it.scorePercent }.average()).toInt()
            } else 0
            UserWithStats(
                user = user,
                attemptCount = userAttempts.size,
                averageScorePercent = avg
            )
        }

    val recentAttempts: List<RecentAttemptItem>
        get() {
            val userMap = users.associateBy { it.id }
            return attempts.sortedByDescending { it.playedAt }.take(4).map { attempt ->
                RecentAttemptItem(
                    attempt = attempt,
                    username = userMap[attempt.userId]?.username ?: "Ẩn danh"
                )
            }
        }
}
