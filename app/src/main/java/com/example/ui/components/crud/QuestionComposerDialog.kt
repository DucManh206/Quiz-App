package com.example.ui.components.crud

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.QuizConstants
import com.example.core.TextNormalizer
import com.example.data.local.QuestionEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.TopicWithStats
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme

/**
 * Full-screen edge-to-edge Mobile Question Composer Overlay rendered directly inside the
 * app's main window (zero Android Dialog inset clipping).
 *
 * - Primary "Lưu" action sits cleanly in the Top App Bar (never covered by keyboard or gesture pill).
 * - Horizontal Question Deck Strip switches seamlessly between existing questions and "+ Câu mới"
 *   while preserving unsaved drafts in both directions.
 * - Bottom Utility Dock provides Prev/Next navigation and either "Lưu & câu mới" (when dirty/composing)
 *   or "Danh sách (N câu)" (when browsing a saved question) with zero duplicate buttons.
 */
@Composable
fun QuestionComposerOverlay(
    editor: QuestionEditorState,
    topicsWithStats: List<TopicWithStats>,
    topicQuestions: List<QuestionEntity>,
    allQuestions: List<QuestionEntity>,
    onUpdate: ((QuestionEditorState) -> QuestionEditorState) -> Unit,
    onSwitchTopic: (Long) -> Unit,
    onSelectExistingQuestion: (QuestionEntity) -> Unit,
    onSelectNewQuestion: () -> Unit,
    onShuffleOptions: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (addAnother: Boolean, keepOpen: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!editor.isOpen) return

    val extended = QuizArenaTheme.extended
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val deckRowState = rememberLazyListState()

    var activeTab by remember(editor.isOpen) { mutableIntStateOf(0) } // 0 = Soạn thảo, 1 = Xem trước
    var showTopicPicker by remember { mutableStateOf(false) }
    var showQuickPaste by remember { mutableStateOf(false) }
    var showDeckSheet by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val currentExistingIndex = remember(topicQuestions, editor.editingQuestionId) {
        if (editor.editingQuestionId == 0L) -1
        else topicQuestions.indexOfFirst { it.id == editor.editingQuestionId }
    }

    // Smoothly scroll editor to top & keep active deck chip in view on question switches
    LaunchedEffect(editor.editingQuestionId, editor.createdCountInSession) {
        activeTab = 0
        scrollState.animateScrollTo(0)
        val chipIndex = if (editor.editingQuestionId == 0L) {
            topicQuestions.size
        } else {
            currentExistingIndex.coerceAtLeast(0)
        }
        deckRowState.animateScrollToItem(chipIndex.coerceAtLeast(0))
    }

    val hasAnyUnsaved = remember(editor, allQuestions) {
        editor.hasAnyUnsavedDrafts(allQuestions)
    }
    val isCurrentDirty = remember(editor, allQuestions) {
        editor.isCurrentDirty(allQuestions)
    }

    val requestClose: () -> Unit = {
        focusManager.clearFocus()
        if (hasAnyUnsaved) {
            showDiscardDialog = true
        } else {
            onDismiss()
        }
    }

    BackHandler {
        when {
            activeTab != 0 -> activeTab = 0
            else -> requestClose()
        }
    }

    val selectedTopic = remember(topicsWithStats, editor.topicId) {
        topicsWithStats.find { it.topic.id == editor.topicId }
    }

    val options = listOf(editor.optionA, editor.optionB, editor.optionC, editor.optionD)
    val normalizedOptions = remember(editor.optionA, editor.optionB, editor.optionC, editor.optionD) {
        options.map { TextNormalizer.normalizeKey(it) }
    }
    val duplicateIndices = remember(normalizedOptions) {
        val counts = normalizedOptions.filter { it.isNotEmpty() }.groupingBy { it }.eachCount()
        normalizedOptions.mapIndexedNotNull { idx, key ->
            if (key.isNotEmpty() && (counts[key] ?: 0) > 1) idx else null
        }.toSet()
    }

    val hasTopic = selectedTopic != null
    val hasQuestion = editor.content.isNotBlank()
    val hasAllUniqueOptions = normalizedOptions.all { it.isNotEmpty() } && duplicateIndices.isEmpty()
    val hasCorrectAnswer = editor.correctIndex in 0 until QuizConstants.QUESTION_OPTION_COUNT
    val completedSteps = listOf(hasTopic, hasQuestion, hasAllUniqueOptions, hasCorrectAnswer).count { it }
    val totalSteps = QuizConstants.QUESTION_OPTION_COUNT
    val readinessFraction by animateFloatAsState(
        targetValue = completedSteps.toFloat() / totalSteps.toFloat(),
        label = "composerReadiness"
    )
    val isReadyToSave = completedSteps == totalSteps

    // Prev / Next navigation across [Q1..Qn, NewQuestion]
    val canGoPrev = if (editor.editingQuestionId == 0L) {
        topicQuestions.isNotEmpty()
    } else {
        currentExistingIndex > 0
    }
    val canGoNext = if (editor.editingQuestionId == 0L) {
        false
    } else {
        true // Either next existing question or "+ Câu mới"
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // --- Top App Bar with Clean Primary Save Pill ---
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = requestClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("question_editor_cancel")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.composer_close_cd),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (editor.isEditingExisting && currentExistingIndex >= 0) {
                                    "${stringResource(R.string.composer_title_edit)} • ${stringResource(R.string.composer_deck_question_chip, currentExistingIndex + 1)}"
                                } else {
                                    stringResource(R.string.composer_title_create)
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(
                                    R.string.composer_progress_label,
                                    completedSteps,
                                    totalSteps
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isReadyToSave) extended.success else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onSave(false, false)
                            },
                            enabled = !editor.isSaving,
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("question_editor_save"),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReadyToSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isReadyToSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (editor.isSaving) R.string.composer_saving
                                    else R.string.composer_save_top_cta
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    // --- Horizontal Question Deck Strip (Switch seamlessly between Old & New Questions) ---
                    if (topicQuestions.isNotEmpty() || editor.isEditingExisting) {
                        LazyRow(
                            state = deckRowState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .testTag("composer_question_deck"),
                            contentPadding = PaddingValues(horizontal = QuizArenaSpacing.md),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(topicQuestions, key = { _, q -> "deck_${q.id}" }) { index, q ->
                                val isSelected = editor.editingQuestionId == q.id
                                val hasDraft = if (isSelected) {
                                    !editor.toSnapshot().matches(q)
                                } else {
                                    editor.editedDrafts[q.id]?.let { !it.matches(q) } == true
                                }
                                ComposerDeckChip(
                                    label = stringResource(R.string.composer_deck_question_chip, index + 1),
                                    isSelected = isSelected,
                                    hasUnsavedDot = hasDraft,
                                    isNewSlot = false,
                                    onClick = {
                                        focusManager.clearFocus()
                                        onSelectExistingQuestion(q)
                                    },
                                    modifier = Modifier.testTag("composer_deck_q_${q.id}")
                                )
                            }

                            item(key = "deck_new_slot") {
                                val isNewSelected = editor.editingQuestionId == 0L
                                val hasNewDraft = if (isNewSelected) {
                                    editor.hasUnsavedInput
                                } else {
                                    editor.newQuestionDraft?.hasContent == true
                                }
                                ComposerDeckChip(
                                    label = stringResource(R.string.composer_deck_new_chip),
                                    isSelected = isNewSelected,
                                    hasUnsavedDot = hasNewDraft,
                                    isNewSlot = true,
                                    onClick = {
                                        focusManager.clearFocus()
                                        onSelectNewQuestion()
                                    },
                                    modifier = Modifier.testTag("composer_deck_new")
                                )
                            }
                        }
                    }

                    // Segmented Mode Switcher: Soạn thảo | Xem trước
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = QuizArenaSpacing.md)
                            .padding(bottom = 10.dp)
                    ) {
                        SegmentedPillBar(
                            options = listOf(
                                stringResource(R.string.composer_tab_edit),
                                stringResource(R.string.composer_tab_preview)
                            ),
                            selectedIndex = activeTab,
                            onSelect = {
                                focusManager.clearFocus()
                                activeTab = it
                            },
                            testTagPrefix = "composer_mode_tab"
                        )
                    }

                    LinearProgressIndicator(
                        progress = { readinessFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = if (isReadyToSave) extended.success else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            // --- Main Scrollable Body: Compose or Live Preview ---
            Crossfade(
                targetState = activeTab,
                modifier = Modifier.weight(1f),
                label = "composerBodyCrossfade"
            ) { tab ->
                if (tab == 1) {
                    QuestionLivePreviewPane(
                        editor = editor,
                        selectedTopic = selectedTopic
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = QuizArenaSpacing.md, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Session Saved / Updated Banner
                        AnimatedVisibility(
                            visible = editor.showSavedNextBanner && (editor.createdCountInSession > 0 || editor.lastSavedWasUpdate),
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("composer_saved_next_banner"),
                                shape = RoundedCornerShape(16.dp),
                                color = extended.successContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = extended.success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (editor.lastSavedWasUpdate) {
                                            stringResource(R.string.composer_updated_banner)
                                        } else {
                                            stringResource(
                                                R.string.composer_saved_next_banner,
                                                editor.createdCountInSession
                                            )
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = extended.onSuccessContainer
                                    )
                                }
                            }
                        }

                        // Validation Error Banner
                        CrudValidationBanner(
                            errorMessage = editor.errorMessage,
                            testTag = "question_editor_error"
                        )

                        // Live 4-Step Checklist Pills
                        ComposerChecklistRow(
                            hasTopic = hasTopic,
                            hasQuestion = hasQuestion,
                            hasOptions = hasAllUniqueOptions,
                            hasDuplicateOptions = duplicateIndices.isNotEmpty(),
                            hasCorrect = hasCorrectAnswer
                        )

                        // 1. Visual Topic Selector Card
                        ComposerTopicSelectorCard(
                            selectedTopic = selectedTopic,
                            isLocked = editor.lockTopicSelection,
                            onClick = {
                                focusManager.clearFocus()
                                showTopicPicker = true
                            }
                        )

                        // 2. Question Content Card with Quick Tools
                        ComposerQuestionInputCard(
                            content = editor.content,
                            onContentChange = { text ->
                                val clamped = text.take(QuizConstants.QUESTION_CONTENT_MAX_LENGTH)
                                onUpdate { it.copy(content = clamped) }
                            },
                            onAppendQuestionMark = {
                                val trimmed = editor.content.trimEnd()
                                if (trimmed.isNotEmpty() && !trimmed.endsWith("?")) {
                                    val next = "$trimmed?".take(QuizConstants.QUESTION_CONTENT_MAX_LENGTH)
                                    onUpdate { it.copy(content = next) }
                                }
                            },
                            onOpenQuickPaste = {
                                focusManager.clearFocus()
                                showQuickPaste = true
                            },
                            onNextFocus = { focusManager.moveFocus(FocusDirection.Down) }
                        )

                        // 3. 4 Tactile Answer Option Cards + Shuffle/Clear Tools
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.composer_options_section),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = stringResource(R.string.composer_options_tap_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    val canShuffle = options.count { it.isNotBlank() } >= 2
                                    TextButton(
                                        onClick = onShuffleOptions,
                                        enabled = canShuffle,
                                        modifier = Modifier.testTag("composer_shuffle_options"),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.composer_shuffle_options),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (options.any { it.isNotBlank() }) {
                                        IconButton(
                                            onClick = {
                                                onUpdate {
                                                    it.copy(
                                                        optionA = "",
                                                        optionB = "",
                                                        optionC = "",
                                                        optionD = "",
                                                        correctIndex = null
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("composer_clear_options")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteSweep,
                                                contentDescription = stringResource(R.string.composer_clear_options),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            options.forEachIndexed { index, value ->
                                val letter = QuizConstants.QUESTION_OPTION_LETTERS.getOrElse(index) { "" }
                                val isCorrect = editor.correctIndex == index
                                val isDuplicate = index in duplicateIndices
                                val isLastOption = index == QuizConstants.QUESTION_OPTION_COUNT - 1

                                ComposerOptionCard(
                                    index = index,
                                    letter = letter,
                                    value = value,
                                    isCorrect = isCorrect,
                                    isDuplicate = isDuplicate,
                                    isLastOption = isLastOption,
                                    onValueChange = { text ->
                                        val clamped = text.take(QuizConstants.QUESTION_OPTION_MAX_LENGTH)
                                        onUpdate {
                                            when (index) {
                                                0 -> it.copy(optionA = clamped)
                                                1 -> it.copy(optionB = clamped)
                                                2 -> it.copy(optionC = clamped)
                                                else -> it.copy(optionD = clamped)
                                            }
                                        }
                                    },
                                    onMarkCorrect = {
                                        onUpdate { it.copy(correctIndex = index) }
                                    },
                                    onImeNext = {
                                        if (isLastOption) {
                                            focusManager.clearFocus()
                                        } else {
                                            focusManager.moveFocus(FocusDirection.Down)
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            // --- Clean Bottom Utility Dock (Strictly above Gesture Navigation Bar) ---
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = QuizArenaSpacing.sm, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Prev Question Button
                        IconButton(
                            onClick = {
                                focusManager.clearFocus()
                                if (editor.editingQuestionId == 0L) {
                                    topicQuestions.lastOrNull()?.let(onSelectExistingQuestion)
                                } else if (currentExistingIndex > 0) {
                                    onSelectExistingQuestion(topicQuestions[currentExistingIndex - 1])
                                }
                            },
                            enabled = canGoPrev,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("composer_dock_prev_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.composer_deck_prev_cd)
                            )
                        }

                        // Center Action: Either "Lưu & câu mới" (when composing/dirty) OR "Danh sách (N câu)" (no duplicate + Câu mới!)
                        val showSaveAndNext = !editor.isEditingExisting || isCurrentDirty
                        if (showSaveAndNext) {
                            FilledTonalButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSave(true, true)
                                },
                                enabled = !editor.isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("question_editor_save_and_next"),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.composer_save_and_add_short),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    showDeckSheet = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("composer_dock_list_btn"),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.List,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.composer_deck_list_pill, topicQuestions.size),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Next Question Button
                        IconButton(
                            onClick = {
                                focusManager.clearFocus()
                                if (currentExistingIndex >= 0 && currentExistingIndex < topicQuestions.lastIndex) {
                                    onSelectExistingQuestion(topicQuestions[currentExistingIndex + 1])
                                } else {
                                    onSelectNewQuestion()
                                }
                            },
                            enabled = canGoNext,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("composer_dock_next_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.composer_deck_next_cd)
                            )
                        }
                    }
                }
            }
        }
    }

    TopicPickerBottomSheet(
        isOpen = showTopicPicker,
        topics = topicsWithStats,
        selectedTopicId = editor.topicId,
        onSelectTopic = onSwitchTopic,
        onDismiss = { showTopicPicker = false }
    )

    QuestionDeckBottomSheet(
        isOpen = showDeckSheet,
        editor = editor,
        topicQuestions = topicQuestions,
        onSelectQuestion = onSelectExistingQuestion,
        onSelectNewQuestion = onSelectNewQuestion,
        onDismiss = { showDeckSheet = false }
    )

    QuickPasteQuestionSheet(
        isOpen = showQuickPaste,
        onApply = { parsed ->
            onUpdate {
                it.copy(
                    content = parsed.content,
                    optionA = parsed.optionA,
                    optionB = parsed.optionB,
                    optionC = parsed.optionC,
                    optionD = parsed.optionD,
                    correctIndex = parsed.correctIndex ?: it.correctIndex
                )
            }
        },
        onDismiss = { showQuickPaste = false }
    )

    if (showDiscardDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.composer_discard_title),
            message = stringResource(R.string.composer_discard_message),
            confirmText = stringResource(R.string.composer_discard_confirm),
            dismissText = stringResource(R.string.composer_discard_stay),
            isDestructive = true,
            onConfirm = {
                showDiscardDialog = false
                onDismiss()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun ComposerDeckChip(
    label: String,
    isSelected: Boolean,
    hasUnsavedDot: Boolean,
    isNewSlot: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val bg = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isNewSlot -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val fg = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isNewSlot -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = if (!isSelected && hasUnsavedDot) {
            BorderStroke(1.dp, extended.warning)
        } else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isNewSlot) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = fg
            )
            if (hasUnsavedDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else extended.warning)
                )
            }
        }
    }
}

@Composable
private fun ComposerChecklistRow(
    hasTopic: Boolean,
    hasQuestion: Boolean,
    hasOptions: Boolean,
    hasDuplicateOptions: Boolean,
    hasCorrect: Boolean
) {
    val extended = QuizArenaTheme.extended
    val items = listOf(
        Triple(stringResource(R.string.composer_check_topic), hasTopic, false),
        Triple(stringResource(R.string.composer_check_question), hasQuestion, false),
        Triple(stringResource(R.string.composer_check_options), hasOptions, hasDuplicateOptions),
        Triple(stringResource(R.string.composer_check_correct), hasCorrect, false)
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items.forEach { (label, done, isError) ->
            val bg = when {
                isError -> MaterialTheme.colorScheme.errorContainer
                done -> extended.successContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            }
            val fg = when {
                isError -> MaterialTheme.colorScheme.onErrorContainer
                done -> extended.onSuccessContainer
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = bg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (done || isError) {
                        Icon(
                            imageVector = if (isError) Icons.Rounded.WarningAmber else Icons.Rounded.Check,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (done || isError) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposerTopicSelectorCard(
    selectedTopic: TopicWithStats?,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = { if (!isLocked) onClick() },
        enabled = !isLocked,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isLocked) "question_editor_topic_locked" else "question_editor_topic_dropdown"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedTopic != null) {
                TopicIconBadge(
                    iconKey = selectedTopic.topic.iconKey,
                    colorKeyOverride = selectedTopic.categoryColorKey,
                    size = 44.dp
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        if (isLocked) R.string.admin_editor_your_topic
                        else R.string.composer_topic_section
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selectedTopic?.topic?.name ?: stringResource(R.string.composer_topic_tap_to_change),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selectedTopic != null) {
                    Text(
                        text = stringResource(R.string.question_count_format, selectedTopic.questionCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (isLocked) stringResource(R.string.admin_editor_topic_locked_cd) else null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ComposerQuestionInputCard(
    content: String,
    onContentChange: (String) -> Unit,
    onAppendQuestionMark: () -> Unit,
    onOpenQuickPaste: () -> Unit,
    onNextFocus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.composer_question_section),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.composer_char_counter,
                        content.length,
                        QuizConstants.QUESTION_CONTENT_MAX_LENGTH
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("question_editor_content"),
                placeholder = { Text(stringResource(R.string.composer_question_hint)) },
                minLines = 3,
                maxLines = 5,
                trailingIcon = if (content.isNotEmpty()) {
                    {
                        IconButton(onClick = { onContentChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = stringResource(R.string.composer_clear_text_cd),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { onNextFocus() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val showQuestionMarkHelper = content.trim().isNotEmpty() && !content.trim().endsWith("?")
                if (showQuestionMarkHelper) {
                    Surface(
                        onClick = onAppendQuestionMark,
                        modifier = Modifier.testTag("composer_append_qmark"),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.composer_add_question_mark),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Surface(
                    onClick = onOpenQuickPaste,
                    modifier = Modifier.testTag("composer_open_quick_paste"),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.composer_quick_paste),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerOptionCard(
    index: Int,
    letter: String,
    value: String,
    isCorrect: Boolean,
    isDuplicate: Boolean,
    isLastOption: Boolean,
    onValueChange: (String) -> Unit,
    onMarkCorrect: () -> Unit,
    onImeNext: () -> Unit
) {
    val extended = QuizArenaTheme.extended
    val containerColor by animateColorAsState(
        targetValue = when {
            isDuplicate -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
            isCorrect -> extended.successContainer.copy(alpha = 0.5f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "optionCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isDuplicate -> MaterialTheme.colorScheme.error
            isCorrect -> extended.success
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        label = "optionCardBorder"
    )
    val badgeBg by animateColorAsState(
        targetValue = when {
            isCorrect -> extended.success
            isDuplicate -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "optionBadgeBg"
    )
    val badgeFg by animateColorAsState(
        targetValue = when {
            isCorrect -> extended.onSuccess
            isDuplicate -> MaterialTheme.colorScheme.onError
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "optionBadgeFg"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCorrect) 2.dp else 1.dp),
        border = BorderStroke(if (isCorrect || isDuplicate) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onMarkCorrect)
                        .testTag("question_editor_radio_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.composer_mark_correct_cd, letter),
                                tint = badgeFg,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = badgeFg
                            )
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))

                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("question_editor_option_$index"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.composer_option_placeholder, letter),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    isError = isDuplicate,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = if (isLastOption) ImeAction.Done else ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { onImeNext() },
                        onDone = { onImeNext() }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                if (isCorrect) {
                    Spacer(Modifier.width(6.dp))
                    StatBadgePill(
                        text = stringResource(R.string.admin_editor_option_correct_badge),
                        containerColor = extended.success,
                        contentColor = extended.onSuccess
                    )
                }
            }

            if (isDuplicate) {
                Row(
                    modifier = Modifier.padding(start = 54.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.composer_option_duplicate_error),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
