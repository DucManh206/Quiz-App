package com.example.ui.state

import com.example.core.crud.CrudDeleteRequest
import com.example.core.crud.CrudEditorMode
import com.example.data.local.CategoryTopicCrossRef
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole

enum class PlayerTab(val label: String) {
    Explore("Khám phá"),
    Categories("Danh mục"),
    Library("Của tôi"),
    Profile("Hồ sơ")
}

enum class AppScreen(val indexNumber: Int, val label: String, val isAdmin: Boolean) {
    Login(1, "Đăng nhập", false),
    Register(2, "Đăng ký", false),
    ListQuiz(3, "Trang chủ", false),
    QuizDetail(4, "Chi tiết chủ đề", false),
    QuizPlay(5, "Chơi trắc nghiệm", false),
    QuizResult(6, "Kết quả", false),
    History(7, "Lịch sử", false),
    AdminDashboard(8, "Tổng quan", true),
    AdminCategories(9, "Danh mục", true),
    AdminTopics(10, "Chủ đề", true),
    AdminQuestions(11, "Câu hỏi", true),
    AdminUsers(12, "Người dùng", true)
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

data class CategoryWithStats(
    val category: QuizCategoryEntity,
    val topicIds: Set<Long>,
    val topicCount: Int
)

data class TopicWithStats(
    val topic: TopicEntity,
    val categoryName: String?,
    val categoryColorKey: String?,
    val questionCount: Int,
    val bestScorePercent: Int?,
    val totalPlays: Int,
    val averageScorePercent: Int,
    val canCurrentUserEdit: Boolean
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

data class QuestionDraftSnapshot(
    val content: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Int? = null
) {
    val hasContent: Boolean
        get() = content.isNotBlank() ||
            optionA.isNotBlank() ||
            optionB.isNotBlank() ||
            optionC.isNotBlank() ||
            optionD.isNotBlank() ||
            correctIndex != null

    fun matches(question: QuestionEntity): Boolean =
        content == question.content &&
            optionA == question.optionA &&
            optionB == question.optionB &&
            optionC == question.optionC &&
            optionD == question.optionD &&
            correctIndex == question.correctIndex
}

data class QuestionEditorState(
    val isOpen: Boolean = false,
    val editingQuestionId: Long = 0L,
    val topicId: Long = 0L,
    val lockTopicSelection: Boolean = false,
    val content: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Int? = null,
    val errorMessage: String? = null,
    val showSavedNextBanner: Boolean = false,
    val lastSavedWasUpdate: Boolean = false,
    val createdCountInSession: Int = 0,
    val isSaving: Boolean = false,
    val newQuestionDraft: QuestionDraftSnapshot? = null,
    val editedDrafts: Map<Long, QuestionDraftSnapshot> = emptyMap()
) {
    val isEditingExisting: Boolean get() = editingQuestionId > 0L

    fun toSnapshot(): QuestionDraftSnapshot = QuestionDraftSnapshot(
        content = content,
        optionA = optionA,
        optionB = optionB,
        optionC = optionC,
        optionD = optionD,
        correctIndex = correctIndex
    )

    fun isCurrentDirty(allQuestions: List<QuestionEntity>): Boolean {
        val current = toSnapshot()
        return if (editingQuestionId == 0L) {
            current.hasContent
        } else {
            val existing = allQuestions.find { it.id == editingQuestionId }
            existing != null && !current.matches(existing)
        }
    }

    fun hasAnyUnsavedDrafts(allQuestions: List<QuestionEntity>): Boolean {
        if (isCurrentDirty(allQuestions)) return true
        if (editingQuestionId != 0L && newQuestionDraft?.hasContent == true) return true
        return editedDrafts.any { (qid, draft) ->
            if (qid == editingQuestionId) false
            else {
                val existing = allQuestions.find { it.id == qid }
                existing != null && !draft.matches(existing)
            }
        }
    }

    val hasUnsavedInput: Boolean
        get() = toSnapshot().hasContent
}

data class QuizArenaUiState(
    val isReady: Boolean = false,
    val isDarkTheme: Boolean = false,
    val currentScreen: AppScreen = AppScreen.Login,
    val currentUser: UserEntity? = null,

    // Raw DB mirrors
    val users: List<UserEntity> = emptyList(),
    val categories: List<QuizCategoryEntity> = emptyList(),
    val categoryTopicRefs: List<CategoryTopicCrossRef> = emptyList(),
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
    val activePlayerTab: PlayerTab = PlayerTab.Explore,
    val homeTopicScope: Int = 0, // 0 = Tất cả, 1 = Hệ thống, 2 = Của bạn
    val categoryTabScope: Int = 0, // 0 = Tất cả, 1 = Hệ thống, 2 = Cá nhân
    val selectedHomeCategoryId: Long? = null,
    val topicSearchQuery: String = "",
    val simulateTopicsLoadError: Boolean = false,
    val selectedTopicId: Long? = null,
    val showPlayerCategoriesSheet: Boolean = false,
    val quizPlay: QuizPlayState = QuizPlayState(),
    val quizResult: QuizResultState? = null,
    val simulateSaveError: Boolean = false,
    val forceEmptyHistoryPreview: Boolean = false,

    // Shared CRUD Editors & Admin filters
    val adminTopicTabMode: Int = 0, // 0 = Danh mục, 1 = Chủ đề
    val adminCategorySearch: String = "",
    val adminTopicSearch: String = "",
    val adminTopicCategoryFilterId: Long? = null,
    val adminQuestionSearch: String = "",
    val adminSelectedTopicFilterId: Long? = null,
    val adminUserSearch: String = "",
    val adminUserRoleFilter: String? = null,
    val categoryEditor: CrudEditorMode<QuizCategoryEntity> = CrudEditorMode.Closed,
    val categoryEditorIsPersonal: Boolean = false,
    val topicEditor: CrudEditorMode<TopicEntity> = CrudEditorMode.Closed,
    val topicEditorIsPersonal: Boolean = false,
    val topicEditorDefaultCategoryId: Long? = null,
    val questionEditor: QuestionEditorState = QuestionEditorState(),
    val viewingUserHistoryId: Long? = null,

    // Dialog triggers
    val showLogoutDialog: Boolean = false,
    val showExitQuizDialog: Boolean = false,
    val showUnsavedResultDialog: Boolean = false,
    val pendingLeaveResultAction: (() -> Unit)? = null,
    val pendingDelete: CrudDeleteRequest? = null,

    // Feedback snackbar message
    val toastMessage: String? = null
) {
    val isCurrentUserAdmin: Boolean
        get() = currentUser?.role == UserRole.ADMIN

    val systemCategories: List<QuizCategoryEntity>
        get() = categories.filter { !it.isPersonal }

    val personalCategories: List<QuizCategoryEntity>
        get() {
            val uid = currentUser?.id ?: return emptyList()
            return categories.filter { it.ownerUserId == uid }
        }

    val visibleTopicsForPlayer: List<TopicEntity>
        get() {
            val uid = currentUser?.id
            return topics.filter { it.ownerUserId == null || it.ownerUserId == uid }
        }

    private fun buildCategoryStats(list: List<QuizCategoryEntity>, candidateTopics: List<TopicEntity>): List<CategoryWithStats> {
        val candidateIds = candidateTopics.map { it.id }.toSet()
        return list.map { cat ->
            val linkedTopicIds = if (cat.isPersonal) {
                val fromRefs = categoryTopicRefs
                    .filter { it.categoryId == cat.id && it.topicId in candidateIds }
                    .map { it.topicId }
                    .toSet()
                val directOwned = candidateTopics
                    .filter { it.categoryId == cat.id }
                    .map { it.id }
                    .toSet()
                fromRefs + directOwned
            } else {
                candidateTopics
                    .filter { it.categoryId == cat.id }
                    .map { it.id }
                    .toSet()
            }
            CategoryWithStats(
                category = cat,
                topicIds = linkedTopicIds,
                topicCount = linkedTopicIds.size
            )
        }
    }

    val visibleCategoriesWithStats: List<CategoryWithStats>
        get() = buildCategoryStats(systemCategories + personalCategories, visibleTopicsForPlayer)

    val systemCategoriesWithStats: List<CategoryWithStats>
        get() = buildCategoryStats(systemCategories, topics)

    val personalCategoriesWithStats: List<CategoryWithStats>
        get() = buildCategoryStats(personalCategories, visibleTopicsForPlayer)

    private fun buildTopicStats(list: List<TopicEntity>): List<TopicWithStats> {
        val uid = currentUser?.id
        val isAdmin = isCurrentUserAdmin
        val catMap = categories.associateBy { it.id }
        return list.map { topic ->
            val topicQuestions = questions.count { it.topicId == topic.id }
            val topicAttempts = attempts.filter { it.topicId == topic.id }
            val userBest = if (uid != null) {
                topicAttempts.filter { it.userId == uid }.maxOfOrNull { it.scorePercent }
            } else null
            val avg = if (topicAttempts.isNotEmpty()) {
                kotlin.math.round(topicAttempts.map { it.scorePercent }.average()).toInt()
            } else 0
            val cat = topic.categoryId?.let { catMap[it] }
            TopicWithStats(
                topic = topic,
                categoryName = cat?.name,
                categoryColorKey = cat?.colorKey,
                questionCount = topicQuestions,
                bestScorePercent = userBest,
                totalPlays = topicAttempts.size,
                averageScorePercent = avg,
                canCurrentUserEdit = isAdmin || (uid != null && topic.ownerUserId == uid)
            )
        }
    }

    val topicsWithStats: List<TopicWithStats>
        get() = buildTopicStats(topics)

    val playerTopicsWithStats: List<TopicWithStats>
        get() = buildTopicStats(visibleTopicsForPlayer)

    val playerOwnedTopicsWithStats: List<TopicWithStats>
        get() {
            val uid = currentUser?.id ?: return emptyList()
            return buildTopicStats(topics.filter { it.ownerUserId == uid })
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
