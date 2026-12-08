package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.crud.CrudDeleteConfirmDialog
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminQuestionEditorDialog
import com.example.ui.screens.admin.AdminQuestionListScreen
import com.example.ui.screens.admin.AdminShellScaffold
import com.example.ui.screens.admin.AdminTopicEditorSheet
import com.example.ui.screens.admin.AdminTopicListScreen
import com.example.ui.screens.admin.AdminUserHistorySheet
import com.example.ui.screens.admin.AdminUserListScreen
import com.example.ui.screens.player.HistoryScreen
import com.example.ui.screens.player.ListQuizScreen
import com.example.ui.screens.player.LoginScreen
import com.example.ui.screens.player.QuizDetailScreen
import com.example.ui.screens.player.QuizPlayScreen
import com.example.ui.screens.player.QuizResultScreen
import com.example.ui.screens.player.RegisterScreen
import com.example.ui.state.AppScreen
import com.example.ui.state.PendingResultDestination
import com.example.ui.state.QuizArenaUiState
import com.example.ui.studio.PrototypeStudioContent
import com.example.ui.theme.QuizArenaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizArenaApp() {
    val context = LocalContext.current
    val viewModel: QuizArenaViewModel = viewModel(
        factory = remember(context) { QuizArenaViewModel.factory(context) }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val isDarkTheme = state.resolveDarkTheme(isSystemInDarkTheme())
    val canAccessStudio = BuildConfig.DEBUG && state.isCurrentUserAdmin

    var studioSheetOpen by remember { mutableStateOf(false) }
    var studioSheetInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(canAccessStudio) {
        if (!canAccessStudio) {
            studioSheetOpen = false
        }
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    QuizArenaTheme(darkTheme = isDarkTheme) {
        if (!state.isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@QuizArenaTheme
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val isExpandedLayout = maxWidth >= 780.dp

            if (isExpandedLayout && canAccessStudio) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .width(390.dp)
                                .height(844.dp.coerceAtMost(this@BoxWithConstraints.maxHeight - 32.dp))
                                .shadow(18.dp, RoundedCornerShape(36.dp)),
                            shape = RoundedCornerShape(36.dp),
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Scaffold(
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                containerColor = MaterialTheme.colorScheme.background
                            ) { inner ->
                                QuizArenaScreenRouter(
                                    state = state,
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(inner)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        PrototypeStudioContent(
                            state = state,
                            isDarkTheme = isDarkTheme,
                            initialTab = studioSheetInitialTab,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onSwitchToPlayer = { viewModel.quickLoginAs("MinhAnh", false) },
                            onSwitchToAdmin = { viewModel.quickLoginAs("admin", true) },
                            onJumpToScreen = viewModel::jumpToScreen,
                            onTriggerLoginError = viewModel::triggerLoginErrorPreview,
                            onTriggerRegisterSuccess = viewModel::triggerRegisterSuccessBannerPreview,
                            onTriggerLowTime = viewModel::triggerLowTimeQuizPreview,
                            onTriggerSaveError = viewModel::triggerSaveErrorPreview,
                            onTriggerEmptyHistory = viewModel::triggerEmptyHistoryPreview,
                            onTriggerZeroQuestionTopic = viewModel::triggerZeroQuestionTopicPreview,
                            onTriggerLoadError = viewModel::triggerTopicsLoadErrorPreview,
                            onTriggerConfirmDialog = viewModel::triggerContextualConfirmDialog
                        )
                    }
                }
            } else if (isExpandedLayout) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Scaffold(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize(),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background
                    ) { innerPadding ->
                        QuizArenaScreenRouter(
                            state = state,
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            } else {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        if (canAccessStudio) {
                            CompactPrototypeTopStrip(
                                state = state,
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = { viewModel.toggleDarkTheme(!isDarkTheme) },
                                onOpenControls = {
                                    studioSheetInitialTab = 0
                                    studioSheetOpen = true
                                },
                                onOpenSpecs = {
                                    studioSheetInitialTab = 1
                                    studioSheetOpen = true
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    QuizArenaScreenRouter(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .padding(innerPadding)
                            .then(if (!canAccessStudio) Modifier.statusBarsPadding() else Modifier)
                    )
                }

                if (canAccessStudio && studioSheetOpen) {
                    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                    ModalBottomSheet(
                        onDismissRequest = { studioSheetOpen = false },
                        sheetState = sheetState,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        PrototypeStudioContent(
                            state = state,
                            isDarkTheme = isDarkTheme,
                            initialTab = studioSheetInitialTab,
                            onToggleDarkTheme = viewModel::toggleDarkTheme,
                            onSwitchToPlayer = {
                                viewModel.quickLoginAs("MinhAnh", false)
                                studioSheetOpen = false
                            },
                            onSwitchToAdmin = {
                                viewModel.quickLoginAs("admin", true)
                                studioSheetOpen = false
                            },
                            onJumpToScreen = { screen ->
                                viewModel.jumpToScreen(screen)
                                studioSheetOpen = false
                            },
                            onTriggerLoginError = {
                                viewModel.triggerLoginErrorPreview()
                                studioSheetOpen = false
                            },
                            onTriggerRegisterSuccess = {
                                viewModel.triggerRegisterSuccessBannerPreview()
                                studioSheetOpen = false
                            },
                            onTriggerLowTime = {
                                viewModel.triggerLowTimeQuizPreview()
                                studioSheetOpen = false
                            },
                            onTriggerSaveError = {
                                viewModel.triggerSaveErrorPreview()
                                studioSheetOpen = false
                            },
                            onTriggerEmptyHistory = {
                                viewModel.triggerEmptyHistoryPreview()
                                studioSheetOpen = false
                            },
                            onTriggerZeroQuestionTopic = {
                                viewModel.triggerZeroQuestionTopicPreview()
                                studioSheetOpen = false
                            },
                            onTriggerLoadError = {
                                viewModel.triggerTopicsLoadErrorPreview()
                                studioSheetOpen = false
                            },
                            onTriggerConfirmDialog = {
                                studioSheetOpen = false
                                viewModel.triggerContextualConfirmDialog()
                            },
                            modifier = Modifier.navigationBarsPadding()
                        )
                    }
                }
            }
        }

        AdminTopicEditorSheet(
            editorMode = state.topicEditor,
            onDismiss = viewModel::closeTopicEditor,
            onSave = viewModel::saveTopic
        )

        AdminQuestionEditorDialog(
            editor = state.questionEditor,
            topics = state.topics,
            onUpdate = viewModel::updateQuestionEditor,
            onDismiss = viewModel::closeQuestionEditor,
            onSave = viewModel::saveQuestionFromEditor
        )

        val viewingUser = state.users.find { it.id == state.viewingUserHistoryId }
        if (viewingUser != null) {
            val userAttempts = state.attempts.filter { it.userId == viewingUser.id }
            AdminUserHistorySheet(
                user = viewingUser,
                attempts = userAttempts,
                onDismiss = viewModel::closeUserHistorySheet,
                onDeleteAttempt = viewModel::requestDeleteAttempt
            )
        }

        CrudDeleteConfirmDialog(
            request = state.pendingDelete,
            onConfirm = viewModel::confirmPendingDelete,
            onDismiss = viewModel::dismissPendingDelete
        )

        if (state.showLogoutDialog) {
            ConfirmActionDialog(
                title = "Đăng xuất tài khoản?",
                message = "Bạn sẽ quay về màn hình đăng nhập. Dữ liệu điểm số ngoại tuyến vẫn được lưu an toàn.",
                confirmText = "Đăng xuất",
                isDestructive = true,
                onConfirm = viewModel::confirmLogout,
                onDismiss = viewModel::dismissLogoutDialog
            )
        }

        if (state.showExitQuizDialog) {
            ConfirmActionDialog(
                title = "Thoát lượt chơi?",
                message = "Tiến độ hiện tại sẽ không được lưu vào lịch sử làm bài.",
                confirmText = "Thoát",
                dismissText = "Tiếp tục chơi",
                isDestructive = true,
                onConfirm = viewModel::confirmExitQuiz,
                onDismiss = viewModel::resumeQuiz
            )
        }

        if (state.showUnsavedResultDialog) {
            ConfirmActionDialog(
                title = "Kết quả chưa được lưu",
                message = "Điểm của lượt chơi này chưa thể lưu vào lịch sử. Bạn vẫn muốn rời khỏi màn hình kết quả?",
                confirmText = "Rời đi",
                dismissText = "Ở lại",
                isDestructive = true,
                onConfirm = viewModel::confirmLeaveUnsavedResult,
                onDismiss = viewModel::dismissUnsavedResultDialog
            )
        }
    }
}

@Composable
private fun CompactPrototypeTopStrip(
    state: QuizArenaUiState,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenControls: () -> Unit,
    onOpenSpecs: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "Màn ${state.currentScreen.indexNumber}/${AppScreen.entries.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = state.currentScreen.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onOpenControls,
                        modifier = Modifier.testTag("open_prototype_controls"),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Điều khiển prototype",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Prototype",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSpecs,
                        modifier = Modifier.testTag("open_design_specs"),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Design Specs",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Specs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleDarkTheme,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("quick_toggle_theme")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Chuyển Light/Dark Mode",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun QuizArenaScreenRouter(
    state: QuizArenaUiState,
    viewModel: QuizArenaViewModel,
    modifier: Modifier = Modifier
) {
    if (state.currentScreen.isAdmin) {
        AdminShellScaffold(
            currentScreen = state.currentScreen,
            onSelectAdminTab = viewModel::openAdminSection,
            onBackToDashboard = { viewModel.openAdminSection(AppScreen.AdminDashboard) },
            onExitToPlayer = viewModel::exitAdminToPlayer,
            modifier = modifier,
            floatingActionButton = {
                when (state.currentScreen) {
                    AppScreen.AdminTopics -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openTopicEditor(null) },
                            modifier = Modifier.testTag("admin_fab_add_topic"),
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Thêm chủ đề") }
                        )
                    }
                    AppScreen.AdminQuestions -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openQuestionEditor() },
                            modifier = Modifier.testTag("admin_fab_add_question"),
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text("Thêm câu hỏi") }
                        )
                    }
                    else -> Unit
                }
            }
        ) { adminPadding ->
            Box(modifier = Modifier.padding(adminPadding)) {
                when (state.currentScreen) {
                    AppScreen.AdminDashboard -> AdminDashboardScreen(
                        state = state,
                        onQuickAddTopic = { viewModel.openTopicEditor(null) },
                        onQuickAddQuestion = { viewModel.openQuestionEditor() },
                        onOpenTopicQuestions = viewModel::openQuestionsForTopic
                    )
                    AppScreen.AdminTopics -> AdminTopicListScreen(
                        state = state,
                        onSearchChange = viewModel::onAdminTopicSearchChange,
                        onOpenTopicQuestions = viewModel::openQuestionsForTopic,
                        onEditTopic = { viewModel.openTopicEditor(it) },
                        onDeleteTopic = viewModel::requestDeleteTopic
                    )
                    AppScreen.AdminQuestions -> AdminQuestionListScreen(
                        state = state,
                        onTopicFilterChange = viewModel::onAdminQuestionTopicFilterChange,
                        onSearchChange = viewModel::onAdminQuestionSearchChange,
                        onEditQuestion = { viewModel.openQuestionEditor(question = it) },
                        onDeleteQuestion = viewModel::requestDeleteQuestion
                    )
                    AppScreen.AdminUsers -> AdminUserListScreen(
                        state = state,
                        onSearchChange = viewModel::onAdminUserSearchChange,
                        onRoleFilterChange = viewModel::onAdminUserRoleFilterChange,
                        onViewUserHistory = viewModel::openUserHistorySheet,
                        onRequestDeleteUser = viewModel::requestDeleteUser
                    )
                    else -> Unit
                }
            }
        }
    } else {
        Crossfade(
            targetState = state.currentScreen,
            modifier = modifier.navigationBarsPadding(),
            label = "playerScreenCrossfade"
        ) { screen ->
            when (screen) {
                AppScreen.Login -> LoginScreen(
                    state = state,
                    showDebugQuickLogin = BuildConfig.DEBUG,
                    onUsernameChange = viewModel::onLoginUsernameChange,
                    onPasswordChange = viewModel::onLoginPasswordChange,
                    onSubmitLogin = viewModel::submitLogin,
                    onNavigateToRegister = viewModel::openRegisterScreen,
                    onQuickLogin = viewModel::quickLoginAs
                )
                AppScreen.Register -> RegisterScreen(
                    state = state,
                    onBackToLogin = viewModel::backToLogin,
                    onUsernameChange = viewModel::onRegUsernameChange,
                    onPasswordChange = viewModel::onRegPasswordChange,
                    onConfirmPasswordChange = viewModel::onRegConfirmPasswordChange,
                    onSubmitRegister = viewModel::submitRegister
                )
                AppScreen.ListQuiz -> ListQuizScreen(
                    state = state,
                    onSearchChange = viewModel::onTopicSearchChange,
                    onTopicClick = viewModel::openTopicDetail,
                    onOpenHistory = viewModel::openHistory,
                    onOpenAdmin = { viewModel.openAdminSection(AppScreen.AdminDashboard) },
                    onLogoutClick = viewModel::requestLogout,
                    onRetryLoad = viewModel::retryLoadTopics
                )
                AppScreen.QuizDetail -> {
                    val selected = state.topicsWithStats.find { it.topic.id == state.selectedTopicId }
                    QuizDetailScreen(
                        topicStats = selected,
                        onBack = viewModel::openHome,
                        onStartQuiz = { viewModel.startQuiz(it) }
                    )
                }
                AppScreen.QuizPlay -> {
                    // Collected only while playing so 1s timer ticks do not recompose the entire app shell.
                    val playState by viewModel.quizPlayState.collectAsStateWithLifecycle()
                    QuizPlayScreen(
                        playState = playState,
                        onRequestExit = viewModel::requestExitQuiz,
                        onSelectOption = viewModel::selectAnswer,
                        onNext = viewModel::nextQuestionOrFinish
                    )
                }
                AppScreen.QuizResult -> QuizResultScreen(
                    result = state.quizResult,
                    onBack = { viewModel.attemptLeaveResult(PendingResultDestination.Home) },
                    onRetrySave = viewModel::retrySaveResult,
                    onPlayAgain = { tid -> viewModel.attemptLeaveResult(PendingResultDestination.PlayAgain(tid)) },
                    onOpenHistory = { viewModel.attemptLeaveResult(PendingResultDestination.History) },
                    onChooseAnotherTopic = { viewModel.attemptLeaveResult(PendingResultDestination.Home) }
                )
                AppScreen.History -> HistoryScreen(
                    attempts = state.currentUserAttempts,
                    onBackToHome = viewModel::openHome,
                    onRequestDeleteAll = viewModel::requestDeleteAllHistory,
                    onRequestDeleteAttempt = viewModel::requestDeleteAttempt
                )
                else -> Unit
            }
        }
    }
}
