package com.example.ui.state

import com.example.core.QuizConstants
import com.example.core.crud.CrudDeleteRequest
import com.example.core.crud.CrudEditorMode
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.TopicEntity
import com.example.data.local.TopicIconKeys
import com.example.data.local.UserEntity
import com.example.data.local.UserRole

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

sealed interface PendingResultDestination {
    data object Home : PendingResultDestination
    data object History : PendingResultDestination
    data class PlayAgain(val topicId: Long) : PendingResultDestination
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
    val selectedIndex: Int?,
    val outcome: AnswerOutcome
)

data class QuizPlayState(
    val topicId: Long = 0,
    val topicName: String = "",
    val topicIconKey: String = TopicIconKeys.GENERAL,
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val remainingSeconds: Int = QuizConstants.QUESTION_TIME_LIMIT_SECONDS,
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
    val topicIconKey: String = TopicIconKeys.GENERAL,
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
    val darkThemeOverride: Boolean? = null,
    val currentScreen: AppScreen = AppScreen.Login,
    val currentUser: UserEntity? = null,

    // Raw DB mirrors
    val users: List<UserEntity> = emptyList(),
    val topics: List<TopicEntity> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val attempts: List<QuizAttemptEntity> = emptyList(),

    // Precomputed view projections updated only when DB data or currentUser changes
    val topicsWithStats: List<TopicWithStats> = emptyList(),
    val currentUserAttempts: List<QuizAttemptEntity> = emptyList(),
    val usersWithStats: List<UserWithStats> = emptyList(),
    val recentAttempts: List<RecentAttemptItem> = emptyList(),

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
    val quizResult: QuizResultState? = null,
    val simulateSaveError: Boolean = false,
    val forceEmptyHistoryPreview: Boolean = false,

    // Admin filters & modals
    val adminTopicSearch: String = "",
    val adminQuestionSearch: String = "",
    val adminSelectedTopicFilterId: Long? = null,
    val adminUserSearch: String = "",
    val adminUserRoleFilter: String? = null,
    val topicEditor: CrudEditorMode<TopicEntity> = CrudEditorMode.Closed,
    val questionEditor: QuestionEditorState = QuestionEditorState(),
    val viewingUserHistoryId: Long? = null,

    // Dialog triggers
    val showLogoutDialog: Boolean = false,
    val showExitQuizDialog: Boolean = false,
    val showUnsavedResultDialog: Boolean = false,
    val pendingResultDestination: PendingResultDestination? = null,
    val pendingDelete: CrudDeleteRequest? = null,

    // Feedback snackbar message
    val toastMessage: String? = null
) {
    val isCurrentUserAdmin: Boolean
        get() = currentUser?.role == UserRole.ADMIN

    fun resolveDarkTheme(systemDark: Boolean): Boolean = darkThemeOverride ?: systemDark
}
