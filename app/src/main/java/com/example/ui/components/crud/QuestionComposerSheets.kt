package com.example.ui.components.crud

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.QuizConstants
import com.example.core.TextNormalizer
import com.example.data.local.QuestionEntity
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.TopicWithStats
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme

/**
 * Live Quiz Play preview inside the Mobile Question Composer so creators immediately see
 * how players will experience their question on mobile.
 */
@Composable
internal fun QuestionLivePreviewPane(
    editor: QuestionEditorState,
    selectedTopic: TopicWithStats?,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val options = listOf(editor.optionA, editor.optionB, editor.optionC, editor.optionD)
    val topicName = selectedTopic?.topic?.name ?: stringResource(R.string.admin_editor_select_topic)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = QuizArenaSpacing.md, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = stringResource(R.string.composer_preview_header),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Simulated Play Header Row (Topic pill + 20s timer)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (selectedTopic != null) {
                    TopicIconBadge(
                        iconKey = selectedTopic.topic.iconKey,
                        colorKeyOverride = selectedTopic.categoryColorKey,
                        size = 34.dp
                    )
                }
                Text(
                    text = topicName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            StatBadgePill(
                text = stringResource(
                    R.string.composer_preview_timer,
                    QuizConstants.QUESTION_TIME_LIMIT_SECONDS
                ),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                icon = Icons.Rounded.Timer
            )
        }

        // Question Display Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("composer_preview_question_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                val hasQuestion = editor.content.isNotBlank()
                Text(
                    text = if (hasQuestion) {
                        editor.content.trim()
                    } else {
                        stringResource(R.string.composer_preview_question_fallback)
                    },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (hasQuestion) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    }
                )
            }
        }

        // 4 Option Tiles Preview
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEachIndexed { index, rawText ->
                val letter = QuizConstants.QUESTION_OPTION_LETTERS.getOrElse(index) { "" }
                val isCorrect = editor.correctIndex == index
                val hasText = rawText.isNotBlank()

                val containerColor by animateColorAsState(
                    targetValue = if (isCorrect) {
                        extended.successContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    label = "previewOptionBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isCorrect) {
                        extended.success
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    },
                    label = "previewOptionBorder"
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = containerColor,
                    border = BorderStroke(if (isCorrect) 1.5.dp else 1.dp, borderColor),
                    shadowElevation = if (isCorrect) 2.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCorrect) extended.success
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.admin_question_correct_cd),
                                    tint = extended.onSuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (hasText) {
                                rawText.trim()
                            } else {
                                stringResource(R.string.composer_preview_option_fallback, letter)
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isCorrect) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = when {
                                isCorrect -> extended.onSuccessContainer
                                hasText -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Feedback Tip Banner
        val hasCorrect = editor.correctIndex in 0 until QuizConstants.QUESTION_OPTION_COUNT
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (hasCorrect) {
                extended.successContainer.copy(alpha = 0.45f)
            } else {
                extended.warningContainer.copy(alpha = 0.6f)
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (hasCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = if (hasCorrect) extended.success else extended.warning,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(
                        if (hasCorrect) R.string.composer_preview_correct_hint
                        else R.string.composer_preview_no_correct_hint
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hasCorrect) extended.onSuccessContainer else extended.onWarningContainer
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

/**
 * Searchable visual Topic Picker bottom sheet with TopicIconBadge and live question counts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TopicPickerBottomSheet(
    isOpen: Boolean,
    topics: List<TopicWithStats>,
    selectedTopicId: Long,
    onSelectTopic: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var query by remember { mutableStateOf("") }
    val filtered = remember(topics, query) {
        val normalized = TextNormalizer.normalizeKey(query)
        if (normalized.isEmpty()) topics
        else topics.filter { item ->
            TextNormalizer.normalizeKey(item.topic.name).contains(normalized) ||
                (item.categoryName?.let { TextNormalizer.normalizeKey(it).contains(normalized) } == true)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = QuizArenaSpacing.md)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.composer_topic_picker_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            RoundedSearchBar(
                query = query,
                placeholder = stringResource(R.string.composer_topic_picker_search),
                onQueryChange = { query = it },
                testTag = "composer_topic_picker_search"
            )

            if (filtered.isEmpty()) {
                CrudEmptyStateCard(message = stringResource(R.string.composer_topic_picker_empty))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filtered, key = { it.topic.id }) { item ->
                        val isSelected = item.topic.id == selectedTopicId
                        Surface(
                            onClick = {
                                onSelectTopic(item.topic.id)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_topic_option_${item.topic.id}"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = if (isSelected) {
                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            } else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TopicIconBadge(
                                    iconKey = item.topic.iconKey,
                                    colorKeyOverride = item.categoryColorKey,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.topic.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.question_count_format, item.questionCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal data class ParsedQuickPasteQuestion(
    val content: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int?
)

internal fun parseQuickPasteLines(rawText: String): ParsedQuickPasteQuestion? {
    val lines = rawText
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    if (lines.size < QuizConstants.QUESTION_OPTION_COUNT + 1) return null

    val questionLine = lines.first().take(QuizConstants.QUESTION_CONTENT_MAX_LENGTH)
    var detectedCorrect: Int? = null
    val cleanedOptions = lines.drop(1)
        .take(QuizConstants.QUESTION_OPTION_COUNT)
        .mapIndexed { idx, line ->
            var text = line
            if (text.startsWith("*")) {
                detectedCorrect = idx
                text = text.removePrefix("*").trim()
            }
            text = text.replace(Regex("^[A-Da-d][.):\\-]\\s*"), "").trim()
            if (text.startsWith("*")) {
                detectedCorrect = idx
                text = text.removePrefix("*").trim()
            }
            text.take(QuizConstants.QUESTION_OPTION_MAX_LENGTH)
        }

    return ParsedQuickPasteQuestion(
        content = questionLine,
        optionA = cleanedOptions[0],
        optionB = cleanedOptions[1],
        optionC = cleanedOptions[2],
        optionD = cleanedOptions[3],
        correctIndex = detectedCorrect
    )
}

/**
 * Mobile Quick-Paste Bottom Sheet: paste 5 lines (Question + 4 options, optional * on correct)
 * to populate the entire question form in one tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickPasteQuestionSheet(
    isOpen: Boolean,
    onApply: (ParsedQuickPasteQuestion) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var rawText by remember { mutableStateOf("") }
    var parseError by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = QuizArenaSpacing.md)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.composer_paste_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.composer_paste_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = {
                    rawText = it
                    parseError = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("composer_paste_input"),
                placeholder = { Text(stringResource(R.string.composer_paste_placeholder)) },
                minLines = 6,
                maxLines = 8,
                isError = parseError,
                supportingText = if (parseError) {
                    { Text(stringResource(R.string.composer_paste_error_lines)) }
                } else null,
                shape = RoundedCornerShape(16.dp)
            )

            Button(
                onClick = {
                    val parsed = parseQuickPasteLines(rawText)
                    if (parsed != null) {
                        onApply(parsed)
                        onDismiss()
                    } else {
                        parseError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("composer_paste_apply_btn"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.composer_paste_apply),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/**
 * Full Question Deck Bottom Sheet showing all saved questions in the active topic plus
 * any unsaved draft indicators, so creators can jump freely between old and new questions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuestionDeckBottomSheet(
    isOpen: Boolean,
    editor: QuestionEditorState,
    topicQuestions: List<QuestionEntity>,
    onSelectQuestion: (QuestionEntity) -> Unit,
    onSelectNewQuestion: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    val extended = QuizArenaTheme.extended
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = QuizArenaSpacing.md)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.composer_deck_sheet_title, topicQuestions.size),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.composer_deck_sheet_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // New question slot
            val isNewSelected = editor.editingQuestionId == 0L
            val hasNewDraft = if (isNewSelected) editor.hasUnsavedInput else (editor.newQuestionDraft?.hasContent == true)
            Surface(
                onClick = {
                    onSelectNewQuestion()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("composer_deck_sheet_new"),
                shape = RoundedCornerShape(18.dp),
                color = if (isNewSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = if (isNewSelected) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.composer_deck_new_chip),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val draftPreview = if (isNewSelected) editor.content.trim() else editor.newQuestionDraft?.content?.trim().orEmpty()
                        if (draftPreview.isNotEmpty()) {
                            Text(
                                text = draftPreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (hasNewDraft) {
                        StatBadgePill(
                            text = stringResource(R.string.composer_deck_unsaved_badge),
                            containerColor = extended.warningContainer,
                            contentColor = extended.onWarningContainer
                        )
                    }
                }
            }

            if (topicQuestions.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(topicQuestions.withIndex().toList(), key = { it.value.id }) { (idx, q) ->
                        val isSelected = editor.editingQuestionId == q.id
                        val isDirty = if (isSelected) {
                            !editor.toSnapshot().matches(q)
                        } else {
                            editor.editedDrafts[q.id]?.let { !it.matches(q) } == true
                        }
                        val previewContent = if (isSelected) {
                            editor.content.ifBlank { q.content }
                        } else {
                            editor.editedDrafts[q.id]?.content?.ifBlank { q.content } ?: q.content
                        }

                        Surface(
                            onClick = {
                                onSelectQuestion(q)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_deck_sheet_item_${q.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            border = if (isSelected) {
                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            } else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surface
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = previewContent,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isDirty) {
                                    StatBadgePill(
                                        text = stringResource(R.string.composer_deck_unsaved_badge),
                                        containerColor = extended.warningContainer,
                                        contentColor = extended.onWarningContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
