package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.crud.CategoryEditorSheet
import com.example.ui.components.crud.CrudDeleteConfirmDialog
import com.example.ui.components.crud.PlayerCategoriesManagerSheet
import com.example.ui.components.crud.QuestionComposerOverlay
import com.example.ui.components.crud.TopicEditorSheet
import com.example.ui.screens.admin.AdminCategoryListScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminQuestionListScreen
import com.example.ui.screens.admin.AdminShellScaffold
import com.example.ui.screens.admin.AdminTopicListScreen
import com.example.ui.screens.admin.AdminUserHistorySheet
import com.example.ui.screens.admin.AdminUserListScreen
import com.example.ui.screens.player.CategoriesTabScreen
import com.example.ui.screens.player.ExploreTabScreen
import com.example.ui.screens.player.HistoryScreen
import com.example.ui.screens.player.LoginScreen
import com.example.ui.screens.player.MyLibraryTabScreen
import com.example.ui.screens.player.PlayerShellScaffold
import com.example.ui.screens.player.ProfileTabScreen
import com.example.ui.screens.player.QuizDetailScreen
import com.example.ui.screens.player.QuizPlayScreen
import com.example.ui.screens.player.QuizResultScreen
import com.example.ui.screens.player.RegisterScreen
import com.example.ui.state.AppScreen
import com.example.ui.state.PlayerTab
import com.example.ui.state.QuizArenaUiState
import com.example.ui.studio.PrototypeStudioContent
import com.example.ui.theme.QuizArenaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizArenaApp(
    viewModel: QuizArenaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Compact mobile Prototype & Specs bottom sheet state (Admin only)
    var studioSheetOpen by remember { mutableStateOf(false) }
    var studioSheetInitialTab by remember { mutableIntStateOf(0) }
    val canAccessStudio = state.isCurrentUserAdmin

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

    QuizArenaTheme(darkTheme = state.isDarkTheme) {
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
                // Wide / Tablet Admin layout: side-by-side preview + Prototype & Design Specs Studio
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
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            Scaffold(
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets(0, 0, 0, 0)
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
                            isDarkTheme = state.isDarkTheme,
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
            } else {
                // Native Android mobile & adaptive tablet layout (no web-style phone mockup frame)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val containerModifier = if (isExpandedLayout) {
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                    } else {
                        Modifier.fillMaxSize()
                    }

                    Scaffold(
                        modifier = containerModifier,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            if (canAccessStudio) {
                                CompactPrototypeTopStrip(
                                    state = state,
                                    onToggleDarkTheme = { viewModel.toggleDarkTheme(!state.isDarkTheme) },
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
                            isDarkTheme = state.isDarkTheme,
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
            // Full-screen Edge-to-Edge Question Composer Overlay (zero Dialog inset clipping)
            if (state.questionEditor.isOpen) {
                val composerTopics = if (state.isCurrentUserAdmin) {
                    state.topicsWithStats
                } else {
                    state.playerOwnedTopicsWithStats
                }
                val topicQuestions = remember(state.questions, state.questionEditor.topicId) {
                    state.questions
                        .filter { it.topicId == state.questionEditor.topicId }
                        .sortedBy { it.id }
                }
                QuestionComposerOverlay(
                    editor = state.questionEditor,
                    topicsWithStats = composerTopics,
                    topicQuestions = topicQuestions,
                    allQuestions = state.questions,
                    onUpdate = viewModel::updateQuestionEditor,
                    onSwitchTopic = viewModel::switchEditorTopic,
                    onSelectExistingQuestion = viewModel::switchToQuestionInEditor,
                    onSelectNewQuestion = viewModel::switchToNewQuestionInEditor,
                    onShuffleOptions = viewModel::shuffleQuestionEditorOptions,
                    onDismiss = viewModel::closeQuestionEditor,
                    onSave = viewModel::saveQuestionFromEditor,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // --- Shared CRUD Modals, Sheets & Confirmation Dialogs ---
        val editingCategory = state.categoryEditor.editingItemOrNull
        val initialCategoryTopicIds = remember(editingCategory, state.categoryTopicRefs) {
            if (editingCategory == null) emptySet()
            else state.categoryTopicRefs
                .filter { it.categoryId == editingCategory.id }
                .map { it.topicId }
                .toSet()
        }
        CategoryEditorSheet(
            editorMode = state.categoryEditor,
            isPersonal = state.categoryEditorIsPersonal,
            availableTopics = state.visibleTopicsForPlayer,
            initialSelectedTopicIds = initialCategoryTopicIds,
            onDismiss = viewModel::closeCategoryEditor,
            onSave = viewModel::saveCategory
        )

        TopicEditorSheet(
            editorMode = state.topicEditor,
            isPersonal = state.topicEditorIsPersonal,
            availableCategories = if (state.topicEditorIsPersonal) {
                state.systemCategories + state.personalCategories
            } else {
                state.systemCategories
            },
            defaultCategoryId = state.topicEditorDefaultCategoryId,
            onDismiss = viewModel::closeTopicEditor,
            onSave = viewModel::saveTopic
        )

        PlayerCategoriesManagerSheet(
            isOpen = state.showPlayerCategoriesSheet,
            personalCategories = state.personalCategoriesWithStats,
            onDismiss = viewModel::closePlayerCategoriesSheet,
            onCreateCategory = {
                viewModel.closePlayerCategoriesSheet()
                viewModel.openCategoryEditor(category = null, isPersonal = true)
            },
            onSelectCategoryFilter = { catId ->
                viewModel.selectHomeCategory(catId)
                viewModel.selectPlayerTab(PlayerTab.Categories)
            },
            onEditCategory = { cat ->
                viewModel.closePlayerCategoriesSheet()
                viewModel.openCategoryEditor(category = cat, isPersonal = true)
            },
            onDeleteCategory = viewModel::requestDeleteCategory
        )

        val viewingUser = state.users.find { it.id == state.viewingUserHistoryId }
        if (viewingUser != null) {
            val userAttempts = state.attempts.filter { it.userId == viewingUser.id }
            AdminUserHistorySheet(
                user = viewingUser,
                attempts = userAttempts,
                onDismiss = viewModel::closeUserHistorySheet,
                onDeleteAttempt = viewModel::deleteUserAttemptDirect
            )
        }

        // Hộp thoại xác nhận xóa dùng chung cho toàn bộ thực thể CRUD
        CrudDeleteConfirmDialog(
            request = state.pendingDelete,
            onConfirm = viewModel::confirmPendingDelete,
            onDismiss = viewModel::dismissPendingDelete
        )

        if (state.showLogoutDialog) {
            ConfirmActionDialog(
                title = stringResource(R.string.dialog_logout_title),
                message = stringResource(R.string.dialog_logout_message),
                confirmText = stringResource(R.string.action_logout),
                isDestructive = true,
                onConfirm = viewModel::confirmLogout,
                onDismiss = viewModel::dismissLogoutDialog
            )
        }

        if (state.showExitQuizDialog) {
            ConfirmActionDialog(
                title = stringResource(R.string.dialog_exit_quiz_title),
                message = stringResource(R.string.dialog_exit_quiz_message),
                confirmText = stringResource(R.string.dialog_exit_quiz_confirm),
                dismissText = stringResource(R.string.dialog_exit_quiz_dismiss),
                isDestructive = true,
                onConfirm = viewModel::confirmExitQuiz,
                onDismiss = viewModel::resumeQuiz
            )
        }

        if (state.showUnsavedResultDialog) {
            ConfirmActionDialog(
                title = stringResource(R.string.dialog_unsaved_title),
                message = stringResource(R.string.dialog_unsaved_message),
                confirmText = stringResource(R.string.dialog_unsaved_confirm),
                dismissText = stringResource(R.string.dialog_unsaved_dismiss),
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
                            text = stringResource(
                                R.string.studio_screen_counter,
                                state.currentScreen.indexNumber,
                                AppScreen.entries.size
                            ),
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
                                contentDescription = stringResource(R.string.studio_prototype_cd),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.studio_prototype_label),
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
                                contentDescription = stringResource(R.string.studio_specs_cd),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.studio_specs_label),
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
                            imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.action_toggle_theme),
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
                    AppScreen.AdminCategories -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openCategoryEditor(category = null, isPersonal = false) },
                            modifier = Modifier.testTag("admin_fab_add_category"),
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.admin_fab_add_category)) }
                        )
                    }
                    AppScreen.AdminTopics -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openTopicEditor(topic = null, isPersonal = false) },
                            modifier = Modifier.testTag("admin_fab_add_topic"),
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.admin_fab_add_topic)) }
                        )
                    }
                    AppScreen.AdminQuestions -> {
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openQuestionEditor() },
                            modifier = Modifier.testTag("admin_fab_add_question"),
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.admin_fab_add_question)) }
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
                        onQuickAddTopic = { viewModel.openTopicEditor(topic = null, isPersonal = false) },
                        onQuickAddQuestion = { viewModel.openQuestionEditor() },
                        onOpenCategories = { viewModel.openAdminSection(AppScreen.AdminCategories) },
                        onOpenTopicQuestions = viewModel::openQuestionsForTopic
                    )
                    AppScreen.AdminCategories -> AdminCategoryListScreen(
                        state = state,
                        onCategorySearchChange = viewModel::onAdminCategorySearchChange,
                        onOpenCategoryTopics = { catId ->
                            viewModel.onAdminTopicCategoryFilterChange(catId)
                            viewModel.openAdminSection(AppScreen.AdminTopics)
                        },
                        onEditCategory = { viewModel.openCategoryEditor(category = it, isPersonal = false) },
                        onDeleteCategory = viewModel::requestDeleteCategory
                    )
                    AppScreen.AdminTopics -> AdminTopicListScreen(
                        state = state,
                        onTopicSearchChange = viewModel::onAdminTopicSearchChange,
                        onTopicCategoryFilterChange = viewModel::onAdminTopicCategoryFilterChange,
                        onOpenTopicQuestions = viewModel::openQuestionsForTopic,
                        onEditTopic = { viewModel.openTopicEditor(topic = it, isPersonal = it.isPersonal) },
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
            modifier = modifier,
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
                    onQuickLogin = viewModel::quickLoginAs,
                    modifier = Modifier.navigationBarsPadding()
                )
                AppScreen.Register -> RegisterScreen(
                    state = state,
                    onBackToLogin = viewModel::backToLogin,
                    onUsernameChange = viewModel::onRegUsernameChange,
                    onPasswordChange = viewModel::onRegPasswordChange,
                    onConfirmPasswordChange = viewModel::onRegConfirmPasswordChange,
                    onSubmitRegister = viewModel::submitRegister,
                    modifier = Modifier.navigationBarsPadding()
                )
                AppScreen.ListQuiz -> PlayerShellScaffold(
                    activeTab = state.activePlayerTab,
                    selectedCategoryId = state.selectedHomeCategoryId,
                    onSelectTab = viewModel::selectPlayerTab,
                    onCreatePersonalCategory = { viewModel.openCategoryEditor(category = null, isPersonal = true) },
                    onCreateTopicInSelectedCategory = { categoryId ->
                        viewModel.openTopicEditor(
                            topic = null,
                            isPersonal = true,
                            defaultCategoryId = categoryId
                        )
                    },
                    onCreatePersonalTopic = { viewModel.openTopicEditor(topic = null, isPersonal = true) }
                ) { tabPadding ->
                    Crossfade(
                        targetState = state.activePlayerTab,
                        modifier = Modifier.padding(tabPadding),
                        label = "playerTabCrossfade"
                    ) { tab ->
                        when (tab) {
                            PlayerTab.Explore -> ExploreTabScreen(
                                state = state,
                                onSearchChange = viewModel::onTopicSearchChange,
                                onHomeScopeChange = viewModel::onHomeTopicScopeChange,
                                onQuickPlayTopic = viewModel::startQuiz,
                                onTopicClick = viewModel::openTopicDetail,
                                onOpenCategoriesTab = { viewModel.selectPlayerTab(PlayerTab.Categories) },
                                onCreatePersonalTopic = { viewModel.openTopicEditor(topic = null, isPersonal = true) },
                                onOpenAdmin = { viewModel.openAdminSection(AppScreen.AdminDashboard) },
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onRetryLoad = viewModel::retryLoadTopics
                            )
                            PlayerTab.Categories -> CategoriesTabScreen(
                                state = state,
                                onScopeChange = viewModel::onCategoryTabScopeChange,
                                onSelectCategory = viewModel::selectHomeCategory,
                                onEditPersonalCategory = { cat ->
                                    viewModel.openCategoryEditor(category = cat, isPersonal = true)
                                },
                                onDeletePersonalCategory = viewModel::requestDeleteCategory,
                                onTopicClick = viewModel::openTopicDetail,
                                onCreatePersonalCategory = { viewModel.openCategoryEditor(category = null, isPersonal = true) }
                            )
                            PlayerTab.Library -> MyLibraryTabScreen(
                                state = state,
                                onCreatePersonalTopic = { viewModel.openTopicEditor(topic = null, isPersonal = true) },
                                onCreatePersonalCategory = { viewModel.openCategoryEditor(category = null, isPersonal = true) },
                                onTopicClick = viewModel::openTopicDetail,
                                onAddQuestionToTopic = { tid ->
                                    viewModel.openQuestionEditor(
                                        defaultTopicId = tid,
                                        lockTopicSelection = !state.isCurrentUserAdmin
                                    )
                                },
                                onEditTopic = { topic ->
                                    viewModel.openTopicEditor(topic = topic, isPersonal = topic.isPersonal)
                                },
                                onDeleteTopic = viewModel::requestDeleteTopic
                            )
                            PlayerTab.Profile -> ProfileTabScreen(
                                state = state,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onOpenFullHistory = viewModel::openFullHistoryScreen,
                                onRequestDeleteAttempt = viewModel::requestDeleteAttempt,
                                onRequestDeleteAllHistory = viewModel::requestDeleteAllHistory,
                                onOpenAdmin = { viewModel.openAdminSection(AppScreen.AdminDashboard) },
                                onRequestLogout = viewModel::requestLogout
                            )
                        }
                    }
                }
                AppScreen.QuizDetail -> {
                    val selected = state.topicsWithStats.find { it.topic.id == state.selectedTopicId }
                    QuizDetailScreen(
                        topicStats = selected,
                        onBack = viewModel::openHome,
                        onStartQuiz = { viewModel.startQuiz(it) },
                        onAddQuestion = { tid ->
                            viewModel.openQuestionEditor(
                                defaultTopicId = tid,
                                lockTopicSelection = !state.isCurrentUserAdmin
                            )
                        },
                        onEditTopic = { topic ->
                            viewModel.openTopicEditor(topic = topic, isPersonal = topic.isPersonal)
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
                AppScreen.QuizPlay -> QuizPlayScreen(
                    playState = state.quizPlay,
                    onRequestExit = viewModel::requestExitQuiz,
                    onSelectOption = viewModel::selectAnswer,
                    onNext = viewModel::nextQuestionOrFinish,
                    modifier = Modifier.navigationBarsPadding()
                )
                AppScreen.QuizResult -> QuizResultScreen(
                    result = state.quizResult,
                    onBack = { viewModel.attemptLeaveResult { viewModel.openHome() } },
                    onRetrySave = viewModel::retrySaveResult,
                    onPlayAgain = { tid -> viewModel.attemptLeaveResult { viewModel.startQuiz(tid) } },
                    onOpenHistory = { viewModel.attemptLeaveResult { viewModel.openHistory() } },
                    onChooseAnotherTopic = { viewModel.attemptLeaveResult { viewModel.openHome() } },
                    modifier = Modifier.navigationBarsPadding()
                )
                AppScreen.History -> HistoryScreen(
                    attempts = state.currentUserAttempts,
                    onBackToHome = viewModel::openHome,
                    onRequestDeleteAll = viewModel::requestDeleteAllHistory,
                    onRequestDeleteAttempt = viewModel::requestDeleteAttempt,
                    modifier = Modifier.navigationBarsPadding()
                )
                else -> Unit
            }
        }
    }
}
