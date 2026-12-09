package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.crud.CrudDeleteRequest
import com.example.core.crud.CrudEditorMode
import com.example.core.crud.CrudResult
import com.example.data.QuizRepository
import com.example.data.local.CategoryTopicCrossRef
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.QuizDatabase
import com.example.data.local.TopicEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.state.AnswerOutcome
import com.example.ui.state.AppScreen
import com.example.ui.state.PlayerTab
import com.example.ui.state.QuestionDraftSnapshot
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.QuizAnswerRecord
import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.QuizPlayState
import com.example.ui.state.QuizResultState
import com.example.ui.state.SaveResultStatus
import com.example.ui.theme.TopicVisuals
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class QuizArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = QuizDatabase.getInstance(application)
    private val repository = QuizRepository(database.quizDao())

    private val _uiState = MutableStateFlow(QuizArenaUiState())
    val uiState: StateFlow<QuizArenaUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val primaryFlow = combine(
                repository.users.observeAll(),
                repository.categories.observeAll(),
                repository.categories.observeTopicRefs()
            ) { users, categories, refs ->
                Triple(users, categories, refs)
            }
            val secondaryFlow = combine(
                repository.topics.observeAll(),
                repository.questions.observeAll(),
                repository.attempts.observeAll()
            ) { topics, questions, attempts ->
                Triple(topics, questions, attempts)
            }
            combine(primaryFlow, secondaryFlow) { left, right ->
                DatabaseSnapshot(
                    users = left.first,
                    categories = left.second,
                    refs = left.third,
                    topics = right.first,
                    questions = right.second,
                    attempts = right.third
                )
            }.collect { data ->
                _uiState.update { current ->
                    val refreshedCurrentUser = current.currentUser?.let { active ->
                        data.users.find { it.id == active.id }
                    }
                    val validTopicId = current.selectedTopicId?.takeIf { id ->
                        data.topics.any { it.id == id }
                    } ?: data.topics.firstOrNull()?.id
                    val validHomeCategoryId = current.selectedHomeCategoryId?.takeIf { cid ->
                        data.categories.any { it.id == cid }
                    }
                    val validAdminCategoryFilter = current.adminTopicCategoryFilterId?.takeIf { cid ->
                        data.categories.any { it.id == cid }
                    }

                    current.copy(
                        isReady = true,
                        users = data.users,
                        categories = data.categories,
                        categoryTopicRefs = data.refs,
                        topics = data.topics,
                        questions = data.questions,
                        attempts = data.attempts,
                        currentUser = refreshedCurrentUser,
                        selectedTopicId = validTopicId,
                        selectedHomeCategoryId = validHomeCategoryId,
                        adminTopicCategoryFilterId = validAdminCategoryFilter
                    )
                }
            }
        }
    }

    private data class DatabaseSnapshot(
        val users: List<UserEntity>,
        val categories: List<QuizCategoryEntity>,
        val refs: List<CategoryTopicCrossRef>,
        val topics: List<TopicEntity>,
        val questions: List<QuestionEntity>,
        val attempts: List<QuizAttemptEntity>
    )

    // --- Theme & Utility ---
    fun toggleDarkTheme(dark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = dark) }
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
        if (request is CrudDeleteRequest.DeleteUser && request.userId == state.currentUser?.id) {
            return
        }
        _uiState.update { it.copy(pendingDelete = request) }
    }

    fun dismissPendingDelete() {
        _uiState.update { it.copy(pendingDelete = null) }
    }

    fun confirmPendingDelete() {
        val request = _uiState.value.pendingDelete ?: return
        viewModelScope.launch {
            val result: CrudResult<Unit> = when (request) {
                is CrudDeleteRequest.DeleteCategory -> {
                    val res = repository.categories.deleteById(request.categoryId)
                    _uiState.update {
                        it.copy(
                            pendingDelete = null,
                            selectedHomeCategoryId = if (it.selectedHomeCategoryId == request.categoryId) null else it.selectedHomeCategoryId,
                            adminTopicCategoryFilterId = if (it.adminTopicCategoryFilterId == request.categoryId) null else it.adminTopicCategoryFilterId
                        )
                    }
                    res
                }
                is CrudDeleteRequest.DeleteTopic -> {
                    val res = repository.topics.deleteById(request.topicId)
                    _uiState.update {
                        it.copy(
                            pendingDelete = null,
                            adminSelectedTopicFilterId = if (it.adminSelectedTopicFilterId == request.topicId) null else it.adminSelectedTopicFilterId,
                            currentScreen = if (it.currentScreen == AppScreen.QuizDetail && it.selectedTopicId == request.topicId) {
                                AppScreen.ListQuiz
                            } else it.currentScreen
                        )
                    }
                    res
                }
                is CrudDeleteRequest.DeleteQuestion -> {
                    val res = repository.questions.deleteById(request.questionId)
                    _uiState.update { it.copy(pendingDelete = null) }
                    res
                }
                is CrudDeleteRequest.DeleteUser -> {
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
                    val res = repository.attempts.deleteById(request.attemptId)
                    _uiState.update { it.copy(pendingDelete = null) }
                    res
                }
                is CrudDeleteRequest.DeleteAllUserAttempts -> {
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
        val username = state.loginUsername.trim()
        val password = state.loginPassword
        if (username.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(loginError = "Tên đăng nhập hoặc mật khẩu không đúng.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingIn = true, loginError = null) }
            delay(320)
            val user = repository.users.authenticate(username, password)
            if (user != null) {
                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        currentUser = user,
                        currentScreen = AppScreen.ListQuiz,
                        activePlayerTab = PlayerTab.Explore,
                        homeTopicScope = 0,
                        categoryTabScope = 0,
                        selectedHomeCategoryId = null,
                        showRegisterSuccessBanner = false,
                        loginError = null,
                        loginPassword = "",
                        forceEmptyHistoryPreview = false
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
        viewModelScope.launch {
            val user = repository.users.findByUsername(username)
            if (user != null) {
                stopTimer()
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        loginUsername = user.username,
                        loginPassword = "",
                        loginError = null,
                        activePlayerTab = PlayerTab.Explore,
                        homeTopicScope = 0,
                        categoryTabScope = 0,
                        selectedHomeCategoryId = null,
                        showRegisterSuccessBanner = false,
                        forceEmptyHistoryPreview = false,
                        simulateTopicsLoadError = false,
                        currentScreen = if (openAdminDirectly && user.role == UserRole.ADMIN) {
                            AppScreen.AdminDashboard
                        } else {
                            AppScreen.ListQuiz
                        }
                    )
                }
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
        val username = state.regUsername.trim()
        val password = state.regPassword
        val confirm = state.regConfirmPassword

        val usernameRegex = Regex("^[A-Za-z0-9_.-]{3,32}$")
        val uErr = when {
            username.isEmpty() -> "Vui lòng nhập tên đăng nhập."
            !usernameRegex.matches(username) -> "3–32 ký tự: chỉ gồm chữ, số, _, . hoặc -."
            else -> null
        }
        val pErr = when {
            password.length < 8 || password.length > 128 -> "Mật khẩu phải từ 8 đến 128 ký tự."
            else -> null
        }
        val cErr = when {
            confirm.isEmpty() -> "Vui lòng nhập lại mật khẩu."
            confirm != password -> "Mật khẩu nhập lại không khớp."
            else -> null
        }

        if (uErr != null || pErr != null || cErr != null) {
            _uiState.update {
                it.copy(
                    regUsernameError = uErr,
                    regPasswordError = pErr,
                    regConfirmError = cErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true) }
            delay(350)
            when (val result = repository.users.register(username, password)) {
                is CrudResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRegistering = false,
                            currentScreen = AppScreen.Login,
                            loginUsername = username,
                            loginPassword = "",
                            loginError = null,
                            showRegisterSuccessBanner = true
                        )
                    }
                }
                is CrudResult.ValidationError -> {
                    _uiState.update {
                        it.copy(isRegistering = false, regUsernameError = result.message)
                    }
                }
                is CrudResult.Failure -> {
                    _uiState.update {
                        it.copy(isRegistering = false, regUsernameError = result.message)
                    }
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
        _uiState.update {
            it.copy(
                showLogoutDialog = false,
                currentUser = null,
                currentScreen = AppScreen.Login,
                activePlayerTab = PlayerTab.Explore,
                homeTopicScope = 0,
                categoryTabScope = 0,
                selectedHomeCategoryId = null,
                showPlayerCategoriesSheet = false,
                loginPassword = "",
                loginError = null,
                showRegisterSuccessBanner = false,
                forceEmptyHistoryPreview = false,
                pendingDelete = null,
                categoryEditor = CrudEditorMode.Closed,
                topicEditor = CrudEditorMode.Closed
            )
        }
    }

    // --- Player Mobile Tab Navigation ---
    fun selectPlayerTab(tab: PlayerTab) {
        stopTimer()
        _uiState.update {
            it.copy(
                activePlayerTab = tab,
                currentScreen = AppScreen.ListQuiz,
                simulateTopicsLoadError = false,
                forceEmptyHistoryPreview = false
            )
        }
    }

    fun onHomeTopicScopeChange(scope: Int) {
        _uiState.update { it.copy(homeTopicScope = scope) }
    }

    fun onCategoryTabScopeChange(scope: Int) {
        _uiState.update { it.copy(categoryTabScope = scope) }
    }

    // --- Quiz Categories CRUD (Shared for Player Personal + Admin System) ---
    fun selectHomeCategory(categoryId: Long?) {
        _uiState.update { it.copy(selectedHomeCategoryId = categoryId) }
    }

    fun openPlayerCategoriesSheet() {
        _uiState.update { it.copy(showPlayerCategoriesSheet = true) }
    }

    fun closePlayerCategoriesSheet() {
        _uiState.update { it.copy(showPlayerCategoriesSheet = false) }
    }

    fun openCategoryEditor(category: QuizCategoryEntity? = null, isPersonal: Boolean) {
        val state = _uiState.value
        if (!isPersonal && !state.isCurrentUserAdmin) return
        if (isPersonal && state.currentUser == null) return
        if (category != null && category.isPersonal && category.ownerUserId != state.currentUser?.id && !state.isCurrentUserAdmin) return

        _uiState.update {
            it.copy(
                categoryEditor = if (category == null) CrudEditorMode.Create else CrudEditorMode.Edit(category),
                categoryEditorIsPersonal = category?.isPersonal ?: isPersonal
            )
        }
    }

    fun closeCategoryEditor() {
        _uiState.update { it.copy(categoryEditor = CrudEditorMode.Closed) }
    }

    fun saveCategory(
        name: String,
        description: String,
        iconKey: String,
        colorKey: String,
        selectedTopicIds: Set<Long>,
        onError: (String) -> Unit
    ) {
        val state = _uiState.value
        val editing = state.categoryEditor.editingItemOrNull
        val isPersonal = editing?.isPersonal ?: state.categoryEditorIsPersonal
        val ownerId = if (isPersonal) (editing?.ownerUserId ?: state.currentUser?.id) else null

        if (!isPersonal && !state.isCurrentUserAdmin) return
        if (isPersonal && ownerId == null) return

        val entity = QuizCategoryEntity(
            id = editing?.id ?: 0L,
            name = name,
            description = description,
            iconKey = iconKey,
            colorKey = colorKey,
            ownerUserId = ownerId,
            createdAt = editing?.createdAt ?: System.currentTimeMillis()
        )

        viewModelScope.launch {
            val result = if (isPersonal) {
                repository.categories.savePersonalCategoryWithTopics(entity, selectedTopicIds)
            } else {
                if (entity.id == 0L) repository.categories.create(entity)
                else repository.categories.update(entity)
            }
            when (result) {
                is CrudResult.Success -> {
                    _uiState.update { it.copy(categoryEditor = CrudEditorMode.Closed) }
                    result.message?.let { showToast(it) }
                }
                is CrudResult.ValidationError -> onError(result.message)
                is CrudResult.Failure -> onError(result.message)
            }
        }
    }

    fun requestDeleteCategory(category: QuizCategoryEntity) {
        val state = _uiState.value
        val canDelete = if (category.isPersonal) {
            category.ownerUserId == state.currentUser?.id || state.isCurrentUserAdmin
        } else {
            state.isCurrentUserAdmin
        }
        if (!canDelete) return

        val topicCount = if (category.isPersonal) {
            state.categoryTopicRefs.count { it.categoryId == category.id }
        } else {
            state.topics.count { it.categoryId == category.id }
        }
        requestDelete(
            CrudDeleteRequest.DeleteCategory(
                categoryId = category.id,
                categoryName = category.name,
                topicCount = topicCount,
                isPersonal = category.isPersonal
            )
        )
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
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.ListQuiz,
                simulateTopicsLoadError = false,
                forceEmptyHistoryPreview = false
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

    fun startQuiz(topicId: Long, customStartIndex: Int = 0, customRemainingSeconds: Int = 20, preScore: Int = 0) {
        viewModelScope.launch {
            val state = _uiState.value
            val topic = state.topics.find { it.id == topicId } ?: return@launch
            val questions = repository.questions.getByTopic(topicId)
            if (questions.isEmpty()) {
                showToast("Chủ đề này chưa có câu hỏi nào. Hãy thêm câu hỏi để bắt đầu!")
                return@launch
            }
            val safeIndex = customStartIndex.coerceIn(0, questions.lastIndex)
            val preRecords = if (safeIndex > 0) {
                questions.take(safeIndex).mapIndexed { idx, q ->
                    val isRight = idx < preScore
                    QuizAnswerRecord(
                        question = q,
                        selectedIndex = if (isRight) q.correctIndex else (q.correctIndex + 1) % 4,
                        outcome = if (isRight) AnswerOutcome.CORRECT else AnswerOutcome.WRONG
                    )
                }
            } else emptyList()

            _uiState.update {
                it.copy(
                    selectedTopicId = topic.id,
                    currentScreen = AppScreen.QuizPlay,
                    showExitQuizDialog = false,
                    quizPlay = QuizPlayState(
                        topicId = topic.id,
                        topicName = topic.name,
                        topicIconKey = topic.iconKey,
                        questions = questions,
                        currentIndex = safeIndex,
                        score = preScore,
                        remainingSeconds = customRemainingSeconds,
                        selectedOptionIndex = null,
                        isTimedOut = false,
                        isPaused = false,
                        records = preRecords
                    )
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
                val play = _uiState.value.quizPlay
                if (_uiState.value.currentScreen != AppScreen.QuizPlay) break
                if (play.isPaused || play.isLocked) continue

                val nextSeconds = (play.remainingSeconds - 1).coerceAtLeast(0)
                if (nextSeconds == 0) {
                    val currentQ = play.currentQuestion
                    val updatedRecords = if (currentQ != null) {
                        play.records + QuizAnswerRecord(
                            question = currentQ,
                            selectedIndex = null,
                            outcome = AnswerOutcome.TIMEOUT
                        )
                    } else play.records
                    _uiState.update {
                        it.copy(
                            quizPlay = play.copy(
                                remainingSeconds = 0,
                                isTimedOut = true,
                                records = updatedRecords
                            )
                        )
                    }
                    break
                } else {
                    _uiState.update {
                        it.copy(quizPlay = play.copy(remainingSeconds = nextSeconds))
                    }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectAnswer(optionIndex: Int) {
        val play = _uiState.value.quizPlay
        val question = play.currentQuestion ?: return
        if (play.isLocked) return

        stopTimer()
        val isCorrect = optionIndex == question.correctIndex
        val record = QuizAnswerRecord(
            question = question,
            selectedIndex = optionIndex,
            outcome = if (isCorrect) AnswerOutcome.CORRECT else AnswerOutcome.WRONG
        )
        _uiState.update {
            it.copy(
                quizPlay = play.copy(
                    selectedOptionIndex = optionIndex,
                    score = if (isCorrect) play.score + 1 else play.score,
                    records = play.records + record
                )
            )
        }
    }

    fun nextQuestionOrFinish() {
        val play = _uiState.value.quizPlay
        if (!play.isLocked) return

        if (play.isLastQuestion) {
            finishQuiz(play)
        } else {
            _uiState.update {
                it.copy(
                    quizPlay = play.copy(
                        currentIndex = play.currentIndex + 1,
                        remainingSeconds = 20,
                        selectedOptionIndex = null,
                        isTimedOut = false,
                        isPaused = false
                    )
                )
            }
            startQuestionTimer()
        }
    }

    private fun finishQuiz(play: QuizPlayState) {
        stopTimer()
        val total = play.questions.size
        val correct = play.records.count { it.outcome == AnswerOutcome.CORRECT }
        val wrong = play.records.count { it.outcome == AnswerOutcome.WRONG }
        val timeout = play.records.count { it.outcome == AnswerOutcome.TIMEOUT }
        val percent = if (total > 0) (correct * 100) / total else 0

        val initialResult = QuizResultState(
            topicId = play.topicId,
            topicName = play.topicName,
            topicIconKey = play.topicIconKey,
            correctCount = correct,
            wrongCount = wrong,
            timeoutCount = timeout,
            totalQuestions = total,
            scorePercent = percent,
            records = play.records,
            saveStatus = SaveResultStatus.SAVING
        )
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.QuizResult,
                quizResult = initialResult
            )
        }
        persistQuizResult(initialResult)
    }

    private fun persistQuizResult(result: QuizResultState) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(quizResult = state.quizResult?.copy(saveStatus = SaveResultStatus.SAVING))
            }
            delay(450)
            val state = _uiState.value
            if (state.simulateSaveError) {
                _uiState.update { s ->
                    s.copy(quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.ERROR))
                }
                return@launch
            }
            val userId = state.currentUser?.id
            if (userId != null) {
                repository.attempts.create(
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
            }
            _uiState.update { s ->
                s.copy(
                    quizResult = s.quizResult?.copy(saveStatus = SaveResultStatus.SAVED),
                    forceEmptyHistoryPreview = false
                )
            }
        }
    }

    fun retrySaveResult() {
        val result = _uiState.value.quizResult ?: return
        _uiState.update { it.copy(simulateSaveError = false) }
        persistQuizResult(result)
    }

    fun attemptLeaveResult(action: () -> Unit) {
        val result = _uiState.value.quizResult
        if (result != null && result.saveStatus == SaveResultStatus.ERROR) {
            _uiState.update {
                it.copy(
                    showUnsavedResultDialog = true,
                    pendingLeaveResultAction = action
                )
            }
        } else {
            action()
        }
    }

    fun dismissUnsavedResultDialog() {
        _uiState.update { it.copy(showUnsavedResultDialog = false, pendingLeaveResultAction = null) }
    }

    fun confirmLeaveUnsavedResult() {
        val action = _uiState.value.pendingLeaveResultAction
        _uiState.update {
            it.copy(
                showUnsavedResultDialog = false,
                pendingLeaveResultAction = null,
                simulateSaveError = false
            )
        }
        action?.invoke()
    }

    fun requestExitQuiz() {
        _uiState.update {
            it.copy(
                showExitQuizDialog = true,
                quizPlay = it.quizPlay.copy(isPaused = true)
            )
        }
    }

    fun resumeQuiz() {
        _uiState.update {
            it.copy(
                showExitQuizDialog = false,
                quizPlay = it.quizPlay.copy(isPaused = false)
            )
        }
    }

    fun confirmExitQuiz() {
        stopTimer()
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
            it.copy(
                currentScreen = AppScreen.ListQuiz,
                activePlayerTab = PlayerTab.Profile,
                forceEmptyHistoryPreview = false
            )
        }
    }

    fun openFullHistoryScreen() {
        stopTimer()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.History,
                forceEmptyHistoryPreview = false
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

    // --- Admin Navigation & Tab Modes ---
    fun openAdminSection(screen: AppScreen = AppScreen.AdminDashboard) {
        if (!_uiState.value.isCurrentUserAdmin) return
        stopTimer()
        _uiState.update {
            it.copy(
                currentScreen = if (screen.isAdmin) screen else AppScreen.AdminDashboard
            )
        }
    }

    fun exitAdminToPlayer() {
        stopTimer()
        _uiState.update { it.copy(currentScreen = AppScreen.ListQuiz) }
    }

    fun onAdminTopicTabModeChange(mode: Int) {
        _uiState.update { it.copy(adminTopicTabMode = mode) }
    }

    fun onAdminCategorySearchChange(q: String) {
        _uiState.update { it.copy(adminCategorySearch = q) }
    }

    fun onAdminTopicCategoryFilterChange(categoryId: Long?) {
        _uiState.update { it.copy(adminTopicCategoryFilterId = categoryId) }
    }

    // --- Topics CRUD (Shared for BOTH Admin & Player Personal Topics) ---
    fun onAdminTopicSearchChange(q: String) {
        _uiState.update { it.copy(adminTopicSearch = q) }
    }

    fun openQuestionsForTopic(topicId: Long) {
        if (!_uiState.value.isCurrentUserAdmin) return
        _uiState.update {
            it.copy(
                adminSelectedTopicFilterId = topicId,
                currentScreen = AppScreen.AdminQuestions
            )
        }
    }

    fun openTopicEditor(
        topic: TopicEntity? = null,
        isPersonal: Boolean = false,
        defaultCategoryId: Long? = null
    ) {
        val state = _uiState.value
        if (!isPersonal && !state.isCurrentUserAdmin) return
        if (isPersonal && state.currentUser == null) return
        if (topic != null && !state.isCurrentUserAdmin && topic.ownerUserId != state.currentUser?.id) return

        _uiState.update {
            it.copy(
                topicEditor = if (topic == null) CrudEditorMode.Create else CrudEditorMode.Edit(topic),
                topicEditorIsPersonal = topic?.isPersonal ?: isPersonal,
                topicEditorDefaultCategoryId = topic?.categoryId ?: defaultCategoryId
            )
        }
    }

    fun closeTopicEditor() {
        _uiState.update {
            it.copy(
                topicEditor = CrudEditorMode.Closed,
                topicEditorDefaultCategoryId = null
            )
        }
    }

    fun saveTopic(name: String, iconKey: String, categoryId: Long?, onError: (String) -> Unit) {
        val state = _uiState.value
        val editing = state.topicEditor.editingItemOrNull
        val isPersonal = editing?.isPersonal ?: state.topicEditorIsPersonal
        val ownerId = if (isPersonal) (editing?.ownerUserId ?: state.currentUser?.id) else null

        if (!isPersonal && !state.isCurrentUserAdmin) return
        if (isPersonal && ownerId == null) return

        viewModelScope.launch {
            val resolvedIcon = iconKey.ifBlank { TopicVisuals.inferKeyForName(name) }
            val result = if (editing == null) {
                repository.topics.create(
                    TopicEntity(
                        name = name,
                        iconKey = resolvedIcon,
                        categoryId = categoryId,
                        ownerUserId = ownerId
                    )
                )
            } else {
                repository.topics.update(
                    editing.copy(
                        name = name,
                        iconKey = resolvedIcon,
                        categoryId = categoryId
                    )
                )
            }
            when (result) {
                is CrudResult.Success -> {
                    _uiState.update {
                        it.copy(
                            topicEditor = CrudEditorMode.Closed,
                            topicEditorDefaultCategoryId = null
                        )
                    }
                    result.message?.let { showToast(it) }
                }
                is CrudResult.ValidationError -> onError(result.message)
                is CrudResult.Failure -> onError(result.message)
            }
        }
    }

    fun requestDeleteTopic(topic: TopicEntity) {
        val state = _uiState.value
        val canDelete = state.isCurrentUserAdmin || (state.currentUser != null && topic.ownerUserId == state.currentUser.id)
        if (!canDelete) return

        val qCount = state.questions.count { it.topicId == topic.id }
        requestDelete(
            CrudDeleteRequest.DeleteTopic(
                topicId = topic.id,
                topicName = topic.name,
                questionCount = qCount
            )
        )
    }

    // --- Questions CRUD (Shared for Admin + Player's Own Topics) ---
    fun onAdminQuestionSearchChange(q: String) {
        _uiState.update { it.copy(adminQuestionSearch = q) }
    }

    fun onAdminQuestionTopicFilterChange(topicId: Long?) {
        _uiState.update { it.copy(adminSelectedTopicFilterId = topicId) }
    }

    fun openQuestionEditor(
        question: QuestionEntity? = null,
        defaultTopicId: Long? = null,
        lockTopicSelection: Boolean = false
    ) {
        val state = _uiState.value
        val topics = state.topics
        val resolvedTopicId = question?.topicId
            ?: defaultTopicId
            ?: state.adminSelectedTopicFilterId
            ?: topics.firstOrNull()?.id
            ?: 0L

        val targetTopic = topics.find { it.id == resolvedTopicId }
        val allowed = state.isCurrentUserAdmin ||
            (state.currentUser != null && targetTopic?.ownerUserId == state.currentUser.id)
        if (!allowed) return

        _uiState.update {
            it.copy(
                questionEditor = if (question != null) {
                    QuestionEditorState(
                        isOpen = true,
                        editingQuestionId = question.id,
                        topicId = question.topicId,
                        lockTopicSelection = lockTopicSelection,
                        content = question.content,
                        optionA = question.optionA,
                        optionB = question.optionB,
                        optionC = question.optionC,
                        optionD = question.optionD,
                        correctIndex = question.correctIndex,
                        errorMessage = null
                    )
                } else {
                    QuestionEditorState(
                        isOpen = true,
                        editingQuestionId = 0L,
                        topicId = resolvedTopicId,
                        lockTopicSelection = lockTopicSelection,
                        content = "",
                        optionA = "",
                        optionB = "",
                        optionC = "",
                        optionD = "",
                        correctIndex = null,
                        errorMessage = null
                    )
                }
            )
        }
    }

    fun closeQuestionEditor() {
        _uiState.update { it.copy(questionEditor = QuestionEditorState(isOpen = false)) }
    }

    fun updateQuestionEditor(transform: (QuestionEditorState) -> QuestionEditorState) {
        _uiState.update {
            it.copy(
                questionEditor = transform(it.questionEditor).copy(
                    errorMessage = null,
                    showSavedNextBanner = false
                )
            )
        }
    }

    fun shuffleQuestionEditorOptions() {
        _uiState.update { state ->
            val editor = state.questionEditor
            val indexed = listOf(
                0 to editor.optionA,
                1 to editor.optionB,
                2 to editor.optionC,
                3 to editor.optionD
            )
            if (indexed.count { it.second.isNotBlank() } < 2) {
                return@update state
            }
            var shuffled = indexed.shuffled()
            if (shuffled.map { it.first } == listOf(0, 1, 2, 3)) {
                shuffled = indexed.drop(1) + indexed.first()
            }
            val newCorrectIndex = editor.correctIndex?.let { oldCorrect ->
                shuffled.indexOfFirst { it.first == oldCorrect }.takeIf { it >= 0 }
            }
            state.copy(
                questionEditor = editor.copy(
                    optionA = shuffled[0].second,
                    optionB = shuffled[1].second,
                    optionC = shuffled[2].second,
                    optionD = shuffled[3].second,
                    correctIndex = newCorrectIndex,
                    errorMessage = null,
                    showSavedNextBanner = false
                )
            )
        }
    }

    private fun stashCurrentEditorDraft(
        editor: QuestionEditorState,
        allQuestions: List<QuestionEntity>
    ): Pair<QuestionDraftSnapshot?, Map<Long, QuestionDraftSnapshot>> {
        val snapshot = editor.toSnapshot()
        var nextNewDraft = editor.newQuestionDraft
        val nextEditedDrafts = editor.editedDrafts.toMutableMap()
        if (editor.editingQuestionId == 0L) {
            nextNewDraft = if (snapshot.hasContent) snapshot else null
        } else {
            val original = allQuestions.find { it.id == editor.editingQuestionId }
            if (original != null && !snapshot.matches(original)) {
                nextEditedDrafts[editor.editingQuestionId] = snapshot
            } else {
                nextEditedDrafts.remove(editor.editingQuestionId)
            }
        }
        return nextNewDraft to nextEditedDrafts
    }

    fun switchEditorTopic(newTopicId: Long) {
        _uiState.update { state ->
            val editor = state.questionEditor
            if (editor.topicId == newTopicId) return@update state
            val targetTopic = state.topics.find { it.id == newTopicId }
            val allowed = state.isCurrentUserAdmin ||
                (state.currentUser != null && targetTopic?.ownerUserId == state.currentUser.id)
            if (!allowed) return@update state

            if (editor.editingQuestionId > 0L) {
                val (stashedNew, stashedEdits) = stashCurrentEditorDraft(editor, state.questions)
                val targetDraft = stashedNew ?: QuestionDraftSnapshot()
                state.copy(
                    questionEditor = editor.copy(
                        topicId = newTopicId,
                        editingQuestionId = 0L,
                        content = targetDraft.content,
                        optionA = targetDraft.optionA,
                        optionB = targetDraft.optionB,
                        optionC = targetDraft.optionC,
                        optionD = targetDraft.optionD,
                        correctIndex = targetDraft.correctIndex,
                        newQuestionDraft = null,
                        editedDrafts = stashedEdits,
                        errorMessage = null,
                        showSavedNextBanner = false
                    )
                )
            } else {
                state.copy(
                    questionEditor = editor.copy(
                        topicId = newTopicId,
                        errorMessage = null,
                        showSavedNextBanner = false
                    )
                )
            }
        }
    }

    fun switchToQuestionInEditor(question: QuestionEntity) {
        _uiState.update { state ->
            val editor = state.questionEditor
            if (editor.editingQuestionId == question.id) return@update state
            val (stashedNew, stashedEdits) = stashCurrentEditorDraft(editor, state.questions)
            val savedDraft = stashedEdits[question.id]
            state.copy(
                questionEditor = editor.copy(
                    editingQuestionId = question.id,
                    topicId = question.topicId,
                    content = savedDraft?.content ?: question.content,
                    optionA = savedDraft?.optionA ?: question.optionA,
                    optionB = savedDraft?.optionB ?: question.optionB,
                    optionC = savedDraft?.optionC ?: question.optionC,
                    optionD = savedDraft?.optionD ?: question.optionD,
                    correctIndex = savedDraft?.correctIndex ?: question.correctIndex,
                    newQuestionDraft = stashedNew,
                    editedDrafts = stashedEdits,
                    errorMessage = null,
                    showSavedNextBanner = false,
                    lastSavedWasUpdate = false
                )
            )
        }
    }

    fun switchToNewQuestionInEditor() {
        _uiState.update { state ->
            val editor = state.questionEditor
            if (editor.editingQuestionId == 0L) return@update state
            val (stashedNew, stashedEdits) = stashCurrentEditorDraft(editor, state.questions)
            val restored = stashedNew ?: QuestionDraftSnapshot()
            state.copy(
                questionEditor = editor.copy(
                    editingQuestionId = 0L,
                    content = restored.content,
                    optionA = restored.optionA,
                    optionB = restored.optionB,
                    optionC = restored.optionC,
                    optionD = restored.optionD,
                    correctIndex = restored.correctIndex,
                    newQuestionDraft = null,
                    editedDrafts = stashedEdits,
                    errorMessage = null,
                    showSavedNextBanner = false,
                    lastSavedWasUpdate = false
                )
            )
        }
    }

    fun saveQuestionFromEditor(addAnother: Boolean = false, keepOpen: Boolean = false) {
        val editor = _uiState.value.questionEditor
        if (editor.isSaving) return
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
        _uiState.update { it.copy(questionEditor = editor.copy(isSaving = true, errorMessage = null)) }
        viewModelScope.launch {
            val isNew = entity.id == 0L
            val result = if (isNew) {
                repository.questions.create(entity)
            } else {
                repository.questions.update(entity)
            }
            when (result) {
                is CrudResult.Success -> {
                    val cleanedEdits = editor.editedDrafts - entity.id
                    val nextCount = if (isNew) editor.createdCountInSession + 1 else editor.createdCountInSession
                    if (addAnother) {
                        val restoredNew = if (isNew) QuestionDraftSnapshot() else (editor.newQuestionDraft ?: QuestionDraftSnapshot())
                        _uiState.update {
                            it.copy(
                                questionEditor = QuestionEditorState(
                                    isOpen = true,
                                    editingQuestionId = 0L,
                                    topicId = editor.topicId,
                                    lockTopicSelection = editor.lockTopicSelection,
                                    content = restoredNew.content,
                                    optionA = restoredNew.optionA,
                                    optionB = restoredNew.optionB,
                                    optionC = restoredNew.optionC,
                                    optionD = restoredNew.optionD,
                                    correctIndex = restoredNew.correctIndex,
                                    errorMessage = null,
                                    showSavedNextBanner = true,
                                    lastSavedWasUpdate = !isNew,
                                    createdCountInSession = nextCount,
                                    isSaving = false,
                                    newQuestionDraft = null,
                                    editedDrafts = cleanedEdits
                                )
                            )
                        }
                    } else if (keepOpen && !isNew) {
                        _uiState.update {
                            it.copy(
                                questionEditor = editor.copy(
                                    isSaving = false,
                                    errorMessage = null,
                                    showSavedNextBanner = true,
                                    lastSavedWasUpdate = true,
                                    editedDrafts = cleanedEdits
                                )
                            )
                        }
                        result.message?.let { showToast(it) }
                    } else {
                        _uiState.update { it.copy(questionEditor = QuestionEditorState(isOpen = false)) }
                        result.message?.let { showToast(it) }
                    }
                }
                is CrudResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            questionEditor = editor.copy(
                                isSaving = false,
                                errorMessage = result.message,
                                showSavedNextBanner = false
                            )
                        )
                    }
                }
                is CrudResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            questionEditor = editor.copy(
                                isSaving = false,
                                errorMessage = result.message,
                                showSavedNextBanner = false
                            )
                        )
                    }
                }
            }
        }
    }

    fun requestDeleteQuestion(question: QuestionEntity) {
        requestDelete(
            CrudDeleteRequest.DeleteQuestion(
                questionId = question.id,
                contentPreview = question.content
            )
        )
    }

    // --- Admin Users CRUD ---
    fun onAdminUserSearchChange(q: String) {
        _uiState.update { it.copy(adminUserSearch = q) }
    }

    fun onAdminUserRoleFilterChange(role: String?) {
        _uiState.update { it.copy(adminUserRoleFilter = role) }
    }

    fun openUserHistorySheet(userId: Long) {
        _uiState.update { it.copy(viewingUserHistoryId = userId) }
    }

    fun closeUserHistorySheet() {
        _uiState.update { it.copy(viewingUserHistoryId = null) }
    }

    fun deleteUserAttemptDirect(attemptId: Long) {
        viewModelScope.launch {
            when (val res = repository.attempts.deleteById(attemptId)) {
                is CrudResult.Success -> res.message?.let { showToast(it) }
                is CrudResult.ValidationError -> showToast(res.message)
                is CrudResult.Failure -> showToast(res.message)
            }
        }
    }

    fun requestDeleteUser(user: UserEntity) {
        requestDelete(
            CrudDeleteRequest.DeleteUser(
                userId = user.id,
                username = user.username
            )
        )
    }

    // --- Prototype Jump & Special States (Admin Studio) ---
    fun jumpToScreen(screen: AppScreen) {
        viewModelScope.launch {
            stopTimer()
            val state = _uiState.value
            val ensuredUser = when {
                screen.isAdmin -> state.users.find { it.role == UserRole.ADMIN } ?: state.currentUser
                screen == AppScreen.Login || screen == AppScreen.Register -> state.currentUser
                else -> state.currentUser ?: state.users.find { it.username == "MinhAnh" } ?: state.users.firstOrNull()
            }
            val firstTopic = state.topics.firstOrNull()

            when (screen) {
                AppScreen.Login, AppScreen.Register -> {
                    _uiState.update {
                        it.copy(
                            currentScreen = screen,
                            loginError = null,
                            showRegisterSuccessBanner = false
                        )
                    }
                }
                AppScreen.ListQuiz, AppScreen.History -> {
                    _uiState.update {
                        it.copy(
                            currentUser = ensuredUser,
                            currentScreen = screen,
                            simulateTopicsLoadError = false,
                            forceEmptyHistoryPreview = false
                        )
                    }
                }
                AppScreen.QuizDetail -> {
                    _uiState.update {
                        it.copy(
                            currentUser = ensuredUser,
                            selectedTopicId = state.selectedTopicId ?: firstTopic?.id,
                            currentScreen = AppScreen.QuizDetail
                        )
                    }
                }
                AppScreen.QuizPlay -> {
                    _uiState.update { it.copy(currentUser = ensuredUser) }
                    val tid = state.selectedTopicId ?: firstTopic?.id ?: return@launch
                    startQuiz(tid, customStartIndex = 1, customRemainingSeconds = 14, preScore = 1)
                }
                AppScreen.QuizResult -> {
                    val tid = state.selectedTopicId ?: firstTopic?.id ?: return@launch
                    val topic = state.topics.find { it.id == tid } ?: firstTopic ?: return@launch
                    val qs = repository.questions.getByTopic(topic.id)
                    val sampleRecords = qs.mapIndexed { i, q ->
                        when (i) {
                            3 -> QuizAnswerRecord(q, (q.correctIndex + 1) % 4, AnswerOutcome.WRONG)
                            else -> QuizAnswerRecord(q, q.correctIndex, AnswerOutcome.CORRECT)
                        }
                    }
                    val correct = sampleRecords.count { it.outcome == AnswerOutcome.CORRECT }
                    val wrong = sampleRecords.count { it.outcome == AnswerOutcome.WRONG }
                    val total = sampleRecords.size.coerceAtLeast(1)
                    _uiState.update {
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
                                scorePercent = (correct * 100) / total,
                                records = sampleRecords,
                                saveStatus = SaveResultStatus.SAVED
                            )
                        )
                    }
                }
                AppScreen.AdminDashboard,
                AppScreen.AdminCategories,
                AppScreen.AdminTopics,
                AppScreen.AdminQuestions,
                AppScreen.AdminUsers -> {
                    _uiState.update {
                        it.copy(
                            currentUser = ensuredUser,
                            currentScreen = screen
                        )
                    }
                }
            }
        }
    }

    fun triggerLoginErrorPreview() {
        stopTimer()
        _uiState.update {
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
        stopTimer()
        _uiState.update {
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
        viewModelScope.launch {
            val state = _uiState.value
            val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
            val tid = state.selectedTopicId ?: state.topics.firstOrNull()?.id ?: return@launch
            _uiState.update { it.copy(currentUser = user) }
            startQuiz(tid, customStartIndex = 1, customRemainingSeconds = 4, preScore = 1)
        }
    }

    fun triggerSaveErrorPreview() {
        viewModelScope.launch {
            val state = _uiState.value
            val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
            val topic = state.topics.firstOrNull() ?: return@launch
            val qs = repository.questions.getByTopic(topic.id)
            val records = qs.mapIndexed { i, q ->
                when (i) {
                    2 -> QuizAnswerRecord(q, null, AnswerOutcome.TIMEOUT)
                    4 -> QuizAnswerRecord(q, (q.correctIndex + 1) % 4, AnswerOutcome.WRONG)
                    else -> QuizAnswerRecord(q, q.correctIndex, AnswerOutcome.CORRECT)
                }
            }
            val correct = records.count { it.outcome == AnswerOutcome.CORRECT }
            val wrong = records.count { it.outcome == AnswerOutcome.WRONG }
            val timeout = records.count { it.outcome == AnswerOutcome.TIMEOUT }
            val total = records.size.coerceAtLeast(1)

            stopTimer()
            _uiState.update {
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
                        scorePercent = (correct * 100) / total,
                        records = records,
                        saveStatus = SaveResultStatus.ERROR
                    )
                )
            }
        }
    }

    fun triggerEmptyHistoryPreview() {
        stopTimer()
        val state = _uiState.value
        val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
        _uiState.update {
            it.copy(
                currentUser = user,
                currentScreen = AppScreen.History,
                forceEmptyHistoryPreview = true
            )
        }
    }

    fun triggerZeroQuestionTopicPreview() {
        viewModelScope.launch {
            val state = _uiState.value
            val admin = state.users.find { it.role == UserRole.ADMIN }
            val hasZeroTopic = state.topicsWithStats.any { it.questionCount == 0 }
            if (!hasZeroTopic) {
                repository.topics.create(
                    TopicEntity(
                        name = "Văn học & Nghệ thuật",
                        iconKey = "book",
                        categoryId = state.systemCategories.lastOrNull()?.id
                    )
                )
            }
            stopTimer()
            _uiState.update {
                it.copy(
                    currentUser = admin,
                    currentScreen = AppScreen.AdminTopics,
                    adminTopicTabMode = 1
                )
            }
            showToast("Đã hiển thị chủ đề 0 câu hỏi với cảnh báo.")
        }
    }

    fun triggerTopicsLoadErrorPreview() {
        stopTimer()
        val state = _uiState.value
        val user = state.currentUser ?: state.users.find { it.username == "MinhAnh" }
        _uiState.update {
            it.copy(
                currentUser = user,
                currentScreen = AppScreen.ListQuiz,
                simulateTopicsLoadError = true
            )
        }
    }

    fun triggerContextualConfirmDialog() {
        val state = _uiState.value
        when (state.currentScreen) {
            AppScreen.QuizPlay -> requestExitQuiz()
            AppScreen.QuizResult -> {
                if (state.quizResult?.saveStatus == SaveResultStatus.ERROR) {
                    attemptLeaveResult { openHome() }
                } else {
                    _uiState.update {
                        it.copy(
                            showUnsavedResultDialog = true,
                            pendingLeaveResultAction = { openHome() }
                        )
                    }
                }
            }
            AppScreen.History -> requestDeleteAllHistory()
            AppScreen.AdminCategories -> state.systemCategories.firstOrNull()?.let { requestDeleteCategory(it) }
            AppScreen.AdminTopics -> state.topics.firstOrNull()?.let { requestDeleteTopic(it) }
            AppScreen.AdminQuestions -> state.questions.firstOrNull()?.let { requestDeleteQuestion(it) }
            AppScreen.AdminUsers -> state.users.firstOrNull { it.id != state.currentUser?.id }?.let { requestDeleteUser(it) }
            else -> requestLogout()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
