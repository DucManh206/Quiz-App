package com.example.ui.studio

import com.example.core.QuizConstants
import com.example.core.crud.CrudEditorMode
import com.example.data.QuizRepository
import com.example.data.local.QuestionEntity
import com.example.data.local.TopicEntity
import com.example.data.local.UserRole
import com.example.ui.logic.QuizStatsCalculator
import com.example.ui.state.AnswerOutcome
import com.example.ui.state.AppScreen
import com.example.ui.state.PendingResultDestination
import com.example.ui.state.QuizAnswerRecord
import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.QuizResultState
import com.example.ui.state.SaveResultStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PrototypePreviewHandler(
    private val isDebugMode: Boolean,
    private val repository: QuizRepository,
    private val uiState: MutableStateFlow<QuizArenaUiState>,
    private val scope: CoroutineScope,
    private val stopTimer: () -> Unit,
    private val startQuiz: (Long, Int, Int, Int) -> Unit,
    private val showToast: (String) -> Unit,
    private val onRequestExitQuiz: () -> Unit,
    private val onAttemptLeaveResult: (PendingResultDestination) -> Unit,
    private val onRequestDeleteAllHistory: () -> Unit,
    private val onRequestDeleteTopic: (TopicEntity) -> Unit,
    private val onRequestDeleteQuestion: (QuestionEntity) -> Unit,
    private val onRequestDeleteUser: (com.example.data.local.UserEntity) -> Unit,
    private val onRequestLogout: () -> Unit
) {
    fun jumpToScreen(screen: AppScreen) {
        if (!isDebugMode) return
        scope.launch {
            stopTimer()
            val state = uiState.value
            val ensuredUser = when {
                screen.isAdmin -> state.users.find { it.role == UserRole.ADMIN } ?: state.currentUser
                screen == AppScreen.Login || screen == AppScreen.Register -> state.currentUser
                else -> state.currentUser ?: state.users.find { it.username == "MinhAnh" } ?: state.users.firstOrNull()
            }
            val firstTopic = state.topics.firstOrNull()

            when (screen) {
                AppScreen.Login, AppScreen.Register -> {
                    uiState.update {
                        it.copy(
                            currentScreen = screen,
                            loginError = null,
                            showRegisterSuccessBanner = false
                        )
                    }
                }
                AppScreen.ListQuiz, AppScreen.History -> {
                    uiState.update {
                        QuizStatsCalculator.applyTo(
                            it.copy(
                                currentUser = ensuredUser,
                                currentScreen = screen,
                                simulateTopicsLoadError = false,
                                forceEmptyHistoryPreview = false
                            )
                        )
                    }
                }
                AppScreen.QuizDetail -> {
                    uiState.update {
                        QuizStatsCalculator.applyTo(
                            it.copy(
                                currentUser = ensuredUser,
                                selectedTopicId = state.selectedTopicId ?: firstTopic?.id,
                                currentScreen = AppScreen.QuizDetail
                            )
                        )
                    }
                }
                AppScreen.QuizPlay -> {
                    uiState.update { QuizStatsCalculator.applyTo(it.copy(currentUser = ensuredUser)) }
                    val tid = state.selectedTopicId ?: firstTopic?.id ?: return@launch
                    startQuiz(tid, 1, 14, 1)
                }
                AppScreen.QuizResult -> {
                    val tid = state.selectedTopicId ?: firstTopic?.id ?: return@launch
                    val topic = state.topics.find { it.id == tid } ?: firstTopic ?: return@launch
                    val qs = repository.questions.getByTopic(topic.id)
                    val sampleRecords = qs.mapIndexed { index, question ->
                        if (index == 3) QuizAnswerRecord(question, (question.correctIndex + 1) % 4, AnswerOutcome.WRONG)
                        else QuizAnswerRecord(question, question.correctIndex, AnswerOutcome.CORRECT)
                    }
                    val correct = sampleRecords.count { it.outcome == AnswerOutcome.CORRECT }
                    val wrong = sampleRecords.count { it.outcome == AnswerOutcome.WRONG }
                    val total = sampleRecords.size.coerceAtLeast(1)
                    uiState.update {
                        QuizStatsCalculator.applyTo(
                            it.copy(
                                currentUser = ensuredUser,
                                currentScreen = AppScreen.QuizResult,
                                simulateSaveError = false,
                                quizResult = QuizResultState(
                                    topicId = topic.id,
                                    topicName = topic.name,
                                    topicIconKey = topic.iconKey,
                                    correctCount = correct,
                                    wrongCount = wrong,
                                    timeoutCount = 0,
                                    totalQuestions = total,
                                    scorePercent = QuizConstants.calculateScorePercent(correct, total),
                                    records = sampleRecords,
                                    saveStatus = SaveResultStatus.SAVED
                                )
                            )
                        )
                    }
                }
                AppScreen.AdminDashboard,
                AppScreen.AdminTopics,
                AppScreen.AdminQuestions,
                AppScreen.AdminUsers -> {
                    uiState.update {
                        QuizStatsCalculator.applyTo(
                            it.copy(
                                currentUser = ensuredUser,
                                currentScreen = screen
                            )
                        )
                    }
                }
            }
        }
    }

    fun triggerLoginErrorPreview() {
        if (!isDebugMode) return
        stopTimer()
        uiState.update {
            it.copy(
                currentScreen = AppScreen.Login,
                loginUsername = "MinhAnh",
                loginPassword = "sai_mat_khau",
                loginError = "Tên đăng nhập hoặc mật khẩu không đúng.",
                showRegisterSuccessBanner = false
            )
        }
    }

    fun triggerRegisterSuccessBannerPreview() {
        if (!isDebugMode) return
        stopTimer()
        uiState.update {
            it.copy(
                currentScreen = AppScreen.Login,
                loginUsername = "MinhAnh",
                loginPassword = "",
                loginError = null,
                showRegisterSuccessBanner = true
            )
        }
    }

    fun triggerLowTimeQuizPreview() {
        if (!isDebugMode) return
        scope.launch {
            val state = uiState.value
            val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
            val tid = state.selectedTopicId ?: state.topics.firstOrNull()?.id ?: return@launch
            uiState.update { QuizStatsCalculator.applyTo(it.copy(currentUser = user)) }
            startQuiz(tid, 1, 4, 1)
        }
    }

    fun triggerSaveErrorPreview() {
        if (!isDebugMode) return
        scope.launch {
            val state = uiState.value
            val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
            val topic = state.topics.firstOrNull() ?: return@launch
            val qs = repository.questions.getByTopic(topic.id)
            val records = qs.mapIndexed { index, question ->
                when (index) {
                    2 -> QuizAnswerRecord(question, null, AnswerOutcome.TIMEOUT)
                    4 -> QuizAnswerRecord(question, (question.correctIndex + 1) % 4, AnswerOutcome.WRONG)
                    else -> QuizAnswerRecord(question, question.correctIndex, AnswerOutcome.CORRECT)
                }
            }
            val correct = records.count { it.outcome == AnswerOutcome.CORRECT }
            val wrong = records.count { it.outcome == AnswerOutcome.WRONG }
            val timeout = records.count { it.outcome == AnswerOutcome.TIMEOUT }
            val total = records.size.coerceAtLeast(1)

            stopTimer()
            uiState.update {
                QuizStatsCalculator.applyTo(
                    it.copy(
                        currentUser = user,
                        currentScreen = AppScreen.QuizResult,
                        simulateSaveError = true,
                        quizResult = QuizResultState(
                            topicId = topic.id,
                            topicName = topic.name,
                            topicIconKey = topic.iconKey,
                            correctCount = correct,
                            wrongCount = wrong,
                            timeoutCount = timeout,
                            totalQuestions = total,
                            scorePercent = QuizConstants.calculateScorePercent(correct, total),
                            records = records,
                            saveStatus = SaveResultStatus.ERROR
                        )
                    )
                )
            }
        }
    }

    fun triggerEmptyHistoryPreview() {
        if (!isDebugMode) return
        stopTimer()
        val state = uiState.value
        val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
        uiState.update {
            QuizStatsCalculator.applyTo(
                it.copy(
                    currentUser = user,
                    currentScreen = AppScreen.History,
                    forceEmptyHistoryPreview = true
                )
            )
        }
    }

    // Never mutates Room DB during preview; opens the topic editor when no empty topic exists yet.
    fun triggerZeroQuestionTopicPreview() {
        if (!isDebugMode) return
        stopTimer()
        val state = uiState.value
        val admin = state.users.find { it.role == UserRole.ADMIN }
        val hasZeroTopic = state.topicsWithStats.any { it.questionCount == 0 }
        uiState.update {
            QuizStatsCalculator.applyTo(
                it.copy(
                    currentUser = admin,
                    currentScreen = AppScreen.AdminTopics,
                    topicEditor = if (hasZeroTopic) CrudEditorMode.Closed else CrudEditorMode.Create
                )
            )
        }
        val msg = if (hasZeroTopic) {
            "Đã hiển thị chủ đề 0 câu hỏi với cảnh báo."
        } else {
            "Chưa có chủ đề 0 câu hỏi — nhập tên để tạo mới và xem cảnh báo."
        }
        showToast(msg)
    }

    fun triggerTopicsLoadErrorPreview() {
        if (!isDebugMode) return
        stopTimer()
        val state = uiState.value
        val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
        uiState.update {
            QuizStatsCalculator.applyTo(
                it.copy(
                    currentUser = user,
                    currentScreen = AppScreen.ListQuiz,
                    simulateTopicsLoadError = true
                )
            )
        }
    }

    fun triggerContextualConfirmDialog() {
        if (!isDebugMode) return
        val state = uiState.value
        when (state.currentScreen) {
            AppScreen.QuizPlay -> onRequestExitQuiz()
            AppScreen.QuizResult -> {
                if (state.quizResult?.saveStatus == SaveResultStatus.ERROR) {
                    onAttemptLeaveResult(PendingResultDestination.Home)
                } else {
                    onRequestLogout()
                }
            }
            AppScreen.History -> onRequestDeleteAllHistory()
            AppScreen.AdminTopics -> state.topics.firstOrNull()?.let(onRequestDeleteTopic)
            AppScreen.AdminQuestions -> state.questions.firstOrNull()?.let(onRequestDeleteQuestion)
            AppScreen.AdminUsers -> state.users.firstOrNull { it.id != state.currentUser?.id }?.let(onRequestDeleteUser)
            else -> onRequestLogout()
        }
    }
}
