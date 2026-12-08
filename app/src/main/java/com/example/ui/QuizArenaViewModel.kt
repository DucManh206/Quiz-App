package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.core.QuizConstants
import com.example.core.crud.CrudDeleteRequest
import com.example.core.crud.CrudEditorMode
import com.example.core.crud.CrudResult
import com.example.data.QuizRepository
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.SharedPreferencesSessionStore
import com.example.data.local.TopicEntity
import com.example.data.local.TopicIconKeys
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.logic.AuthValidator
import com.example.ui.logic.QuizPlayEngine
import com.example.ui.logic.QuizStatsCalculator
import com.example.ui.state.AppScreen
import com.example.ui.state.PendingResultDestination
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.QuizPlayState
import com.example.ui.state.QuizResultState
import com.example.ui.state.SaveResultStatus
import com.example.ui.studio.PrototypePreviewHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizArenaViewModel(
    private val repository: QuizRepository,
    private val sessionPrefs: SessionPreferences,
    private val isDebugMode: Boolean = BuildConfig.DEBUG,
    private val shuffleQuestions: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        QuizArenaUiState(darkThemeOverride = sessionPrefs.getDarkThemeOverride())
    )
    val uiState: StateFlow<QuizArenaUiState> = _uiState.asStateFlow()

    private val _quizPlayState = MutableStateFlow(QuizPlayState())
    val quizPlayState: StateFlow<QuizPlayState> = _quizPlayState.asStateFlow()

    private var timerJob: Job? = null
    private var saveResultJob: Job? = null

    private val previewHandler = PrototypePreviewHandler(
        isDebugMode = isDebugMode,
        repository = repository,
        uiState = _uiState,
        scope = viewModelScope,
        stopTimer = ::stopTimer,
        startQuiz = ::startQuiz,
        showToast = ::showToast,
        onRequestExitQuiz = ::requestExitQuiz,
        onAttemptLeaveResult = ::attemptLeaveResult,
        onRequestDeleteAllHistory = ::requestDeleteAllHistory,
        onRequestDeleteTopic = ::requestDeleteTopic,
        onRequestDeleteQuestion = ::requestDeleteQuestion,
        onRequestDeleteUser = ::requestDeleteUser,
        onRequestLogout = ::requestLogout
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            var sessionRestored = false
            combine(
                repository.users.observeAll(),
                repository.topics.observeAll(),
                repository.questions.observeAll(),
                repository.attempts.observeAll()
            ) { users, topics, questions, attempts ->
                DatabaseSnapshot(users, topics, questions, attempts)
            }.collect { data ->
                _uiState.update { current ->
                    val activeUser = if (!sessionRestored) {
                        sessionRestored = true
                        val savedUserId = sessionPrefs.getCurrentUserId()
                        val restored = savedUserId?.let { id -> data.users.find { it.id == id } }
                        if (savedUserId != null && restored == null) {
                            sessionPrefs.setCurrentUserId(null)
                        }
                        restored
                    } else {
                        current.currentUser?.let { active -> data.users.find { it.id == active.id } }
                    }

                    val nextScreen = if (current.currentScreen == AppScreen.Login && activeUser != null && !current.isReady) {
                        AppScreen.ListQuiz
                    } else {
                        current.currentScreen
                    }

                    val validTopicId = current.selectedTopicId?.takeIf { id ->
                        data.topics.any { it.id == id }
                    } ?: data.topics.firstOrNull()?.id

                    QuizStatsCalculator.applyTo(
                        current.copy(
                            isReady = true,
                            users = data.users,
                            topics = data.topics,
                            questions = data.questions,
                            attempts = data.attempts,
                            currentUser = activeUser,
                            currentScreen = nextScreen,
                            selectedTopicId = validTopicId
                        )
                    )
                }
            }
        }
    }

    private data class DatabaseSnapshot(
        val users: List<UserEntity>,
        val topics: List<TopicEntity>,
        val questions: List<QuestionEntity>,
        val attempts: List<QuizAttemptEntity>
    )

    private inline fun requireAdmin(block: () -> Unit) {
        if (_uiState.value.isCurrentUserAdmin) {
            block()
        }
    }

    // --- Theme & Utility ---
    fun toggleDarkTheme(dark: Boolean) {
        sessionPrefs.setDarkThemeOverride(dark)
        _uiState.update { it.copy(darkThemeOverride = dark) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    // --- Unified Shared CRUD Delete Pipeline ---
    fun requestDelete(request: CrudDeleteRequest) {
        val state = _uiState.value
        val allowed = when (request) {
            is CrudDeleteRequest.DeleteTopic,
            is CrudDeleteRequest.DeleteQuestion -> state.isCurrentUserAdmin
            is CrudDeleteRequest.DeleteUser ->
                state.isCurrentUserAdmin && request.userId != state.currentUser?.id
            is CrudDeleteRequest.DeleteAttempt -> {
                val attempt = state.attempts.find { it.id == request.attemptId }
                state.isCurrentUserAdmin || (attempt != null && attempt.userId == state.currentUser?.id)
            }
            is CrudDeleteRequest.DeleteAllUserAttempts ->
                state.isCurrentUserAdmin || request.userId == state.currentUser?.id
        }
        if (!allowed) return
        _uiState.update { it.copy(pendingDelete = request) }
    }

    fun dismissPendingDelete() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    fun confirmPendingDelete() {
        val state = _uiState.value
        val request = state.pendingDelete ?: return
        viewModelScope.launch {
            val result: CrudResult<Unit> = when (request) {
                is CrudDeleteRequest.DeleteTopic -> {
                    if (!state.isCurrentUserAdmin) {
                        _uiState.update { it.copy(pendingDelete = null) }
                        return@launch
                    }
                    val res = repository.topics.deleteById(request.topicId)
                    _uiState.update {
                        it.copy(
                            pendingDelete = null,
                            adminSelectedTopicFilterId = if (it.adminSelectedTopicFilterId == request.topicId) null else it.adminSelectedTopicFilterId
                        )
                    }
                    res
                }
                is CrudDeleteRequest.DeleteQuestion -> {
                    if (!state.isCurrentUserAdmin) {
                        _uiState.update { it.copy(pendingDelete = null) }
                        return@launch
                    }
                    val res = repository.questions.deleteById(request.questionId)
                    _uiState.update { it.copy(pendingDelete = null) }
                    res
                }
                is CrudDeleteRequest.DeleteUser -> {
                    if (!state.isCurrentUserAdmin || request.userId == state.currentUser?.id) {
                        _uiState.update { it.copy(pendingDelete = null) }
                        return@launch
                    }
                    val res = repository.users.deleteById(request.userId)
                    _uiState.update {
                        it.copy(
                            pendingDelete = null,
                            viewingUserHistoryId = if (it.viewingUserHistoryId == request.userId) null else it.viewingUserHistoryId
                        )
                    }
                    res
                }
                is CrudDeleteRequest.DeleteAttempt -> {
                    val attempt = state.attempts.find { it.id == request.attemptId }
                    val canDelete = state.isCurrentUserAdmin || (attempt != null && attempt.userId == state.currentUser?.id)
                    if (!canDelete) {
                        _uiState.update { it.copy(pendingDelete = null) }
                        return@launch
                    }
                    val res = repository.attempts.deleteById(request.attemptId)
                    _uiState.update { it.copy(pendingDelete = null) }
                    res
                }
                is CrudDeleteRequest.DeleteAllUserAttempts -> {
                    val canDelete = state.isCurrentUserAdmin || request.userId == state.currentUser?.id
                    if (!canDelete) {
                        _uiState.update { it.copy(pendingDelete = null) }
                        return@launch
                    }
                    val res = repository.attempts.deleteAllByUser(request.userId)
                    _uiState.update { it.copy(pendingDelete = null) }
                    res
                }
            }
            when (result) {
                is CrudResult.Success -> result.message?.let { showToast(it) }
                is CrudResult.ValidationError -> showToast(result.message)
                is CrudResult.Failure -> showToast(result.message)
            }
        }
    }

    // --- Authentication ---
    fun onLoginUsernameChange(value: String) {
        _uiState.update { it.copy(loginUsername = value, loginError = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update { it.copy(loginPassword = value, loginError = null) }
    }

    fun submitLogin() {
        val state = _uiState.value
        val validationError = AuthValidator.validateLogin(state.loginUsername, state.loginPassword)
        if (validationError != null) {
            _uiState.update { it.copy(loginError = validationError) }
            return
        }
        val username = state.loginUsername
        val password = state.loginPassword
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            val user = repository.users.authenticate(username, password)
            if (user != null) {
                sessionPrefs.setCurrentUserId(user.id)
                _uiState.update { current ->
                    QuizStatsCalculator.applyTo(
                        current.copy(
                            isLoggingIn = false,
                            currentUser = user,
                            currentScreen = AppScreen.ListQuiz,
                            showRegisterSuccessBanner = false,
                            loginError = null,
                            loginPassword = "",
                            forceEmptyHistoryPreview = false
                        )
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        loginError = "Tên đăng nhập hoặc mật khẩu không đúng."
                    )
                }
            }
        }
    }

    fun quickLoginAs(username: String, openAdminDirectly: Boolean = false) {
        if (!isDebugMode) return
        viewModelScope.launch {
            val user = repository.users.findByUsername(username) ?: return@launch
            stopTimer()
            sessionPrefs.setCurrentUserId(user.id)
            _uiState.update { current ->
                QuizStatsCalculator.applyTo(
                    current.copy(
                        currentUser = user,
                        loginUsername = user.username,
                        loginPassword = "",
                        loginError = null,
                        showRegisterSuccessBanner = false,
                        forceEmptyHistoryPreview = false,
                        simulateTopicsLoadError = false,
                        currentScreen = if (openAdminDirectly && user.role == UserRole.ADMIN) {
                            AppScreen.AdminDashboard
                        } else {
                            AppScreen.ListQuiz
                        }
                    )
                )
            }
        }
    }

    fun openRegisterScreen() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.Register,
                regUsername = "",
                regPassword = "",
                regConfirmPassword = "",
                regUsernameError = null,
                regPasswordError = null,
                regConfirmError = null
            )
        }
    }

    fun backToLogin() {
        _uiState.update { it.copy(currentScreen = AppScreen.Login, loginError = null) }
    }

    fun onRegUsernameChange(value: String) {
        _uiState.update { it.copy(regUsername = value, regUsernameError = null) }
    }

    fun onRegPasswordChange(value: String) {
        _uiState.update { it.copy(regPassword = value, regPasswordError = null) }
    }

    fun onRegConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(regConfirmPassword = value, regConfirmError = null) }
    }

    fun submitRegister() {
        val state = _uiState.value
        val validation = AuthValidator.validateRegistration(
            username = state.regUsername,
            password = state.regPassword,
            confirmPassword = state.regConfirmPassword
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    regUsernameError = validation.usernameError,
                    regPasswordError = validation.passwordError,
                    regConfirmError = validation.confirmError
                )
            }
            return
        }

        val password = state.regPassword
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true) }
            when (val result = repository.users.register(validation.normalizedUsername, password)) {
                is CrudResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRegistering = false,
                            currentScreen = AppScreen.Login,
                            loginUsername = result.data.username,
                            loginPassword = "",
                            loginError = null,
                            showRegisterSuccessBanner = true
                        )
                    }
                }
                is CrudResult.ValidationError -> {
                    _uiState.update { it.copy(isRegistering = false, regUsernameError = result.message) }
                }
                is CrudResult.Failure -> {
                    _uiState.update { it.copy(isRegistering = false, regUsernameError = result.message) }
                }
            }
        }
    }

    fun requestLogout() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun confirmLogout() {
        stopTimer()
        saveResultJob?.cancel()
        saveResultJob = null
        sessionPrefs.setCurrentUserId(null)
        _quizPlayState.value = QuizPlayState()
        _uiState.update { current ->
            QuizStatsCalculator.applyTo(
                QuizArenaUiState(
                    isReady = current.isReady,
                    darkThemeOverride = current.darkThemeOverride,
                    currentScreen = AppScreen.Login,
                    users = current.users,
                    topics = current.topics,
                    questions = current.questions,
                    attempts = current.attempts,
                    selectedTopicId = current.topics.firstOrNull()?.id
                )
            )
        }
    }

    // --- Player Navigation & Quiz Flow ---
    fun onTopicSearchChange(query: String) {
        _uiState.update { it.copy(topicSearchQuery = query) }
    }

    fun retryLoadTopics() {
        _uiState.update { it.copy(simulateTopicsLoadError = false) }
        showToast("Đã tải lại danh sách chủ đề.")
    }

    fun openHome() {
        stopTimer()
        _uiState.update { current ->
            QuizStatsCalculator.applyTo(
                current.copy(
                    currentScreen = AppScreen.ListQuiz,
                    simulateTopicsLoadError = false,
                    forceEmptyHistoryPreview = false
                )
            )
        }
    }

    fun openTopicDetail(topicId: Long) {
        stopTimer()
        _uiState.update {
            it.copy(
                selectedTopicId = topicId,
                currentScreen = AppScreen.QuizDetail
            )
        }
    }

    fun startQuiz(
        topicId: Long,
        customStartIndex: Int = 0,
        customRemainingSeconds: Int = QuizConstants.QUESTION_TIME_LIMIT_SECONDS,
        preScore: Int = 0
    ) {
        viewModelScope.launch {
            val state = _uiState.value
            val topic = state.topics.find { it.id == topicId } ?: return@launch
            val questions = repository.questions.getByTopic(topicId)
            if (questions.isEmpty()) {
                showToast("Chủ đề này chưa có câu hỏi nào.")
                return@launch
            }
            val session = QuizPlayEngine.createSession(
                topic = topic,
                questions = questions,
                shuffleQuestions = shuffleQuestions,
                startIndex = customStartIndex,
                remainingSeconds = customRemainingSeconds,
                preScore = preScore
            )
            _quizPlayState.value = session
            _uiState.update {
                it.copy(
                    selectedTopicId = topic.id,
                    currentScreen = AppScreen.QuizPlay,
                    showExitQuizDialog = false
                )
            }
            startQuestionTimer()
        }
    }

    private fun startQuestionTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_uiState.value.currentScreen != AppScreen.QuizPlay) break
                val updated = _quizPlayState.updateAndGetCompat { QuizPlayEngine.tickSecond(it) }
                if (updated.isTimedOut) break
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectAnswer(optionIndex: Int) {
        var lockedNow = false
        _quizPlayState.update { current ->
            if (current.isLocked) return@update current
            lockedNow = true
            QuizPlayEngine.selectOption(current, optionIndex)
        }
        if (lockedNow) {
            stopTimer()
        }
    }

    fun nextQuestionOrFinish() {
        val currentPlay = _quizPlayState.value
        if (!currentPlay.isLocked) return

        if (currentPlay.isLastQuestion) {
            finishQuiz(currentPlay)
        } else {
            _quizPlayState.update { QuizPlayEngine.advanceQuestion(it) }
            startQuestionTimer()
        }
    }

    private fun finishQuiz(play: QuizPlayState) {
        stopTimer()
        val initialResult = QuizPlayEngine.buildResult(play)
        val userId = _uiState.value.currentUser?.id
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.QuizResult,
                quizResult = initialResult
            )
        }
        persistQuizResult(initialResult, userId)
    }

    private fun persistQuizResult(result: QuizResultState, userId: Long?) {
        if (saveResultJob?.isActive == true) return
        saveResultJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(quizResult = state.quizResult?.copy(saveStatus = SaveResultStatus.SAVING))
            }
            val state = _uiState.value
            if (state.simulateSaveError) {
                _uiState.update { s ->
                    s.copy(quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.ERROR))
                }
                return@launch
            }
            if (userId == null) {
                _uiState.update { s ->
                    s.copy(quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.ERROR))
                }
                return@launch
            }

            val saveResult = repository.attempts.create(
                QuizAttemptEntity(
                    userId = userId,
                    topicId = result.topicId,
                    topicNameSnapshot = result.topicName,
                    correctCount = result.correctCount,
                    wrongCount = result.wrongCount,
                    timeoutCount = result.timeoutCount,
                    totalQuestions = result.totalQuestions,
                    scorePercent = result.scorePercent,
                    playedAt = System.currentTimeMillis()
                )
            )

            _uiState.update { s ->
                when (saveResult) {
                    is CrudResult.Success -> QuizStatsCalculator.applyTo(
                        s.copy(
                            quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.SAVED),
                            forceEmptyHistoryPreview = false
                        )
                    )
                    is CrudResult.ValidationError,
                    is CrudResult.Failure -> s.copy(
                        quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.ERROR)
                    )
                }
            }
        }
    }

    fun retrySaveResult() {
        val state = _uiState.value
        val result = state.quizResult ?: return
        if (result.saveStatus == SaveResultStatus.SAVING || result.saveStatus == SaveResultStatus.SAVED) return
        _uiState.update { it.copy(simulateSaveError = false) }
        persistQuizResult(result, state.currentUser?.id)
    }

    fun attemptLeaveResult(destination: PendingResultDestination) {
        val saveStatus = _uiState.value.quizResult?.saveStatus
        if (saveStatus == SaveResultStatus.ERROR || saveStatus == SaveResultStatus.SAVING) {
            _uiState.update {
                it.copy(
                    showUnsavedResultDialog = true,
                    pendingResultDestination = destination
                )
            }
        } else {
            navigateToResultDestination(destination)
        }
    }

    fun dismissUnsavedResultDialog() {
        _uiState.update { it.copy(showUnsavedResultDialog = false, pendingResultDestination = null) }
    }

    fun confirmLeaveUnsavedResult() {
        val destination = _uiState.value.pendingResultDestination
        saveResultJob?.cancel()
        saveResultJob = null
        _uiState.update {
            it.copy(
                showUnsavedResultDialog = false,
                pendingResultDestination = null,
                simulateSaveError = false
            )
        }
        if (destination != null) {
            navigateToResultDestination(destination)
        }
    }

    private fun navigateToResultDestination(destination: PendingResultDestination) {
        when (destination) {
            PendingResultDestination.Home -> openHome()
            PendingResultDestination.History -> openHistory()
            is PendingResultDestination.PlayAgain -> startQuiz(destination.topicId)
        }
    }

    fun requestExitQuiz() {
        _uiState.update { it.copy(showExitQuizDialog = true) }
        _quizPlayState.update { it.copy(isPaused = true) }
    }

    fun resumeQuiz() {
        _uiState.update { it.copy(showExitQuizDialog = false) }
        _quizPlayState.update { it.copy(isPaused = false) }
    }

    fun confirmExitQuiz() {
        stopTimer()
        _quizPlayState.value = QuizPlayState()
        _uiState.update {
            it.copy(
                showExitQuizDialog = false,
                currentScreen = AppScreen.QuizDetail
            )
        }
    }

    // --- History ---
    fun openHistory() {
        stopTimer()
        _uiState.update {
            QuizStatsCalculator.applyTo(
                it.copy(
                    currentScreen = AppScreen.History,
                    forceEmptyHistoryPreview = false
                )
            )
        }
    }

    fun requestDeleteAttempt(attemptId: Long) {
        requestDelete(CrudDeleteRequest.DeleteAttempt(attemptId))
    }

    fun requestDeleteAllHistory() {
        val uid = _uiState.value.currentUser?.id ?: return
        requestDelete(CrudDeleteRequest.DeleteAllUserAttempts(uid))
    }

    // --- Admin Navigation ---
    fun openAdminSection(screen: AppScreen = AppScreen.AdminDashboard) {
        requireAdmin {
            stopTimer()
            _uiState.update {
                it.copy(currentScreen = if (screen.isAdmin) screen else AppScreen.AdminDashboard)
            }
        }
    }

    fun exitAdminToPlayer() {
        stopTimer()
        _uiState.update { it.copy(currentScreen = AppScreen.ListQuiz) }
    }

    // --- Admin Topics CRUD ---
    fun onAdminTopicSearchChange(q: String) {
        _uiState.update { it.copy(adminTopicSearch = q) }
    }

    fun openQuestionsForTopic(topicId: Long) {
        requireAdmin {
            _uiState.update {
                it.copy(
                    adminSelectedTopicFilterId = topicId,
                    currentScreen = AppScreen.AdminQuestions
                )
            }
        }
    }

    fun openTopicEditor(topic: TopicEntity? = null) {
        requireAdmin {
            _uiState.update {
                it.copy(topicEditor = if (topic == null) CrudEditorMode.Create else CrudEditorMode.Edit(topic))
            }
        }
    }

    fun closeTopicEditor() {
        _uiState.update { it.copy(topicEditor = CrudEditorMode.Closed) }
    }

    fun saveTopic(name: String, onError: (String) -> Unit) {
        requireAdmin {
            val editing = _uiState.value.topicEditor.editingItemOrNull
            viewModelScope.launch {
                val result = if (editing == null) {
                    repository.topics.create(
                        TopicEntity(
                            name = name,
                            iconKey = TopicIconKeys.inferFromName(name)
                        )
                    )
                } else {
                    repository.topics.update(editing.copy(name = name))
                }
                when (result) {
                    is CrudResult.Success -> {
                        _uiState.update { it.copy(topicEditor = CrudEditorMode.Closed) }
                        result.message?.let { showToast(it) }
                    }
                    is CrudResult.ValidationError -> onError(result.message)
                    is CrudResult.Failure -> onError(result.message)
                }
            }
        }
    }

    fun requestDeleteTopic(topic: TopicEntity) {
        requireAdmin {
            val qCount = _uiState.value.questions.count { it.topicId == topic.id }
            requestDelete(
                CrudDeleteRequest.DeleteTopic(
                    topicId = topic.id,
                    topicName = topic.name,
                    questionCount = qCount
                )
            )
        }
    }

    // --- Admin Questions CRUD ---
    fun onAdminQuestionSearchChange(q: String) {
        _uiState.update { it.copy(adminQuestionSearch = q) }
    }

    fun onAdminQuestionTopicFilterChange(topicId: Long?) {
        _uiState.update { it.copy(adminSelectedTopicFilterId = topicId) }
    }

    fun openQuestionEditor(question: QuestionEntity? = null, defaultTopicId: Long? = null) {
        requireAdmin {
            val state = _uiState.value
            val resolvedTopicId = question?.topicId
                ?: defaultTopicId
                ?: state.adminSelectedTopicFilterId
                ?: state.topics.firstOrNull()?.id
                ?: 0L

            _uiState.update {
                it.copy(
                    questionEditor = if (question != null) {
                        QuestionEditorState(
                            isOpen = true,
                            editingQuestionId = question.id,
                            topicId = question.topicId,
                            content = question.content,
                            optionA = question.optionA,
                            optionB = question.optionB,
                            optionC = question.optionC,
                            optionD = question.optionD,
                            correctIndex = question.correctIndex
                        )
                    } else {
                        QuestionEditorState(
                            isOpen = true,
                            topicId = resolvedTopicId
                        )
                    }
                )
            }
        }
    }

    fun closeQuestionEditor() {
        _uiState.update { it.copy(questionEditor = QuestionEditorState(isOpen = false)) }
    }

    fun updateQuestionEditor(transform: (QuestionEditorState) -> QuestionEditorState) {
        _uiState.update {
            it.copy(questionEditor = transform(it.questionEditor).copy(errorMessage = null))
        }
    }

    fun saveQuestionFromEditor() {
        requireAdmin {
            val editor = _uiState.value.questionEditor
            val entity = QuestionEntity(
                id = editor.editingQuestionId,
                topicId = editor.topicId,
                content = editor.content,
                optionA = editor.optionA,
                optionB = editor.optionB,
                optionC = editor.optionC,
                optionD = editor.optionD,
                correctIndex = editor.correctIndex ?: -1
            )
            viewModelScope.launch {
                val result = if (entity.id == 0L) {
                    repository.questions.create(entity)
                } else {
                    repository.questions.update(entity)
                }
                when (result) {
                    is CrudResult.Success -> {
                        _uiState.update { it.copy(questionEditor = QuestionEditorState(isOpen = false)) }
                        result.message?.let { showToast(it) }
                    }
                    is CrudResult.ValidationError -> {
                        _uiState.update { it.copy(questionEditor = it.questionEditor.copy(errorMessage = result.message)) }
                    }
                    is CrudResult.Failure -> {
                        _uiState.update { it.copy(questionEditor = it.questionEditor.copy(errorMessage = result.message)) }
                    }
                }
            }
        }
    }

    fun requestDeleteQuestion(question: QuestionEntity) {
        requireAdmin {
            requestDelete(
                CrudDeleteRequest.DeleteQuestion(
                    questionId = question.id,
                    contentPreview = question.content
                )
            )
        }
    }

    // --- Admin Users CRUD ---
    fun onAdminUserSearchChange(q: String) {
        _uiState.update { it.copy(adminUserSearch = q) }
    }

    fun onAdminUserRoleFilterChange(role: String?) {
        _uiState.update { it.copy(adminUserRoleFilter = role) }
    }

    fun openUserHistorySheet(userId: Long) {
        requireAdmin {
            _uiState.update { it.copy(viewingUserHistoryId = userId) }
        }
    }

    fun closeUserHistorySheet() {
        _uiState.update { it.copy(viewingUserHistoryId = null) }
    }

    fun requestDeleteUser(user: UserEntity) {
        requireAdmin {
            requestDelete(
                CrudDeleteRequest.DeleteUser(
                    userId = user.id,
                    username = user.username
                )
            )
        }
    }

    // --- Prototype Jump & Special States (Debug Admin Studio) ---
    fun jumpToScreen(screen: AppScreen) = previewHandler.jumpToScreen(screen)
    fun triggerLoginErrorPreview() = previewHandler.triggerLoginErrorPreview()
    fun triggerRegisterSuccessBannerPreview() = previewHandler.triggerRegisterSuccessBannerPreview()
    fun triggerLowTimeQuizPreview() = previewHandler.triggerLowTimeQuizPreview()
    fun triggerSaveErrorPreview() = previewHandler.triggerSaveErrorPreview()
    fun triggerEmptyHistoryPreview() = previewHandler.triggerEmptyHistoryPreview()
    fun triggerZeroQuestionTopicPreview() = previewHandler.triggerZeroQuestionTopicPreview()
    fun triggerTopicsLoadErrorPreview() = previewHandler.triggerTopicsLoadErrorPreview()
    fun triggerContextualConfirmDialog() = previewHandler.triggerContextualConfirmDialog()

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        saveResultJob?.cancel()
    }

    private inline fun <T> MutableStateFlow<T>.updateAndGetCompat(function: (T) -> T): T {
        while (true) {
            val prev = value
            val next = function(prev)
            if (compareAndSet(prev, next)) return next
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = QuizDatabase.getInstance(appContext)
                    val repository = QuizRepository(database)
                    val sessionStore = SharedPreferencesSessionStore(appContext)
                    return QuizArenaViewModel(
                        repository = repository,
                        sessionPrefs = sessionStore,
                        isDebugMode = BuildConfig.DEBUG
                    ) as T
                }
            }
        }
    }
}
