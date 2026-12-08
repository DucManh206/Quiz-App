package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.TextNormalizer
import com.example.data.local.QuestionEntity
import com.example.data.local.TopicEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.crud.CrudItemActionButtons
import com.example.ui.components.crud.CrudValidationBanner
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.QuizArenaTheme

@Composable
fun AdminQuestionListScreen(
    state: QuizArenaUiState,
    onTopicFilterChange: (Long?) -> Unit,
    onSearchChange: (String) -> Unit,
    onEditQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val topicMap = remember(state.topics) { state.topics.associateBy { it.id } }
    val filteredQuestions = remember(
        state.questions,
        state.adminSelectedTopicFilterId,
        state.adminQuestionSearch
    ) {
        val q = TextNormalizer.normalizeKey(state.adminQuestionSearch)
        state.questions.filter { question ->
            val topicMatches = state.adminSelectedTopicFilterId == null ||
                question.topicId == state.adminSelectedTopicFilterId
            val textMatches = q.isEmpty() ||
                TextNormalizer.normalizeKey(question.content).contains(q) ||
                TextNormalizer.normalizeKey(question.correctAnswerText()).contains(q)
            topicMatches && textMatches
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "question_topic_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.adminSelectedTopicFilterId == null,
                    onClick = { onTopicFilterChange(null) },
                    label = { Text("Tất cả (${state.questions.size})") },
                    modifier = Modifier.testTag("admin_question_filter_all")
                )
                state.topics.forEach { topic ->
                    FilterChip(
                        selected = state.adminSelectedTopicFilterId == topic.id,
                        onClick = { onTopicFilterChange(topic.id) },
                        label = { Text(topic.name) },
                        modifier = Modifier.testTag("admin_question_filter_${topic.id}")
                    )
                }
            }
        }

        item(key = "question_search") {
            RoundedSearchBar(
                query = state.adminQuestionSearch,
                placeholder = "Tìm nội dung câu hỏi…",
                onQueryChange = onSearchChange,
                testTag = "admin_question_search"
            )
        }

        if (filteredQuestions.isEmpty()) {
            item(key = "question_empty") {
                CrudEmptyStateCard(message = "Chưa có câu hỏi nào trong bộ lọc này.")
            }
        } else {
            items(filteredQuestions, key = { it.id }) { question ->
                val topicName = topicMap[question.topicId]?.name ?: "Chủ đề"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_question_card_${question.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatBadgePill(
                                text = topicName,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "4 đáp án",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = question.content,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Đáp án đúng",
                                    tint = extended.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Đáp án đúng: ${question.correctAnswerText()}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = extended.success,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            CrudItemActionButtons(
                                onEdit = { onEditQuestion(question) },
                                onDelete = { onDeleteQuestion(question) },
                                editContentDescription = "Sửa câu hỏi",
                                deleteContentDescription = "Xóa câu hỏi",
                                editTestTag = "admin_question_edit_${question.id}",
                                deleteTestTag = "admin_question_delete_${question.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminQuestionEditorDialog(
    editor: QuestionEditorState,
    topics: List<TopicEntity>,
    onUpdate: ((QuestionEditorState) -> QuestionEditorState) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    if (!editor.isOpen) return

    val extended = QuizArenaTheme.extended
    var topicMenuExpanded by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember(editor.isOpen, editor.editingQuestionId) { mutableStateOf(false) }
    val initialSnapshot = remember(editor.isOpen, editor.editingQuestionId) {
        editor.copy(errorMessage = null)
    }
    val hasUnsavedChanges = editor.copy(errorMessage = null) != initialSnapshot
    val requestClose = {
        if (hasUnsavedChanges) showDiscardConfirm = true else onDismiss()
    }
    val selectedTopicName = topics.find { it.id == editor.topicId }?.name ?: "Chọn chủ đề"

    Dialog(
        onDismissRequest = requestClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { requestClose() }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = requestClose,
                                modifier = Modifier.testTag("question_editor_cancel")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Hủy",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Hủy")
                            }
                            Text(
                                text = if (editor.editingQuestionId == 0L) "Thêm câu hỏi" else "Sửa câu hỏi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = onSave,
                                modifier = Modifier.testTag("question_editor_save"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text("Lưu")
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CrudValidationBanner(
                        errorMessage = editor.errorMessage,
                        testTag = "question_editor_error"
                    )

                    ExposedDropdownMenuBox(
                        expanded = topicMenuExpanded,
                        onExpandedChange = { topicMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedTopicName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Chủ đề") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("question_editor_topic_dropdown"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = topicMenuExpanded,
                            onDismissRequest = { topicMenuExpanded = false }
                        ) {
                            topics.forEach { topic ->
                                DropdownMenuItem(
                                    text = { Text(topic.name) },
                                    onClick = {
                                        onUpdate { it.copy(topicId = topic.id) }
                                        topicMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editor.content,
                        onValueChange = { value -> onUpdate { it.copy(content = value) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_editor_content"),
                        label = { Text("Nội dung câu hỏi") },
                        placeholder = { Text("Nhập câu hỏi trắc nghiệm…") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text(
                        text = "4 đáp án (chọn 1 đáp án đúng)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    val rows = listOf(
                        Triple(0, "A", editor.optionA),
                        Triple(1, "B", editor.optionB),
                        Triple(2, "C", editor.optionC),
                        Triple(3, "D", editor.optionD)
                    )
                    rows.forEach { (index, letter, value) ->
                        val isCorrect = editor.correctIndex == index
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCorrect) {
                                extended.successContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isCorrect) 1.5.dp else 1.dp,
                                color = if (isCorrect) extended.success else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isCorrect,
                                    onClick = { onUpdate { it.copy(correctIndex = index) } },
                                    modifier = Modifier.testTag("question_editor_radio_$index"),
                                    colors = RadioButtonDefaults.colors(selectedColor = extended.success)
                                )
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { text ->
                                        onUpdate {
                                            when (index) {
                                                0 -> it.copy(optionA = text)
                                                1 -> it.copy(optionB = text)
                                                2 -> it.copy(optionC = text)
                                                else -> it.copy(optionD = text)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("question_editor_option_$index"),
                                    label = { Text("Đáp án $letter") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                if (isCorrect) {
                                    Spacer(Modifier.width(6.dp))
                                    StatBadgePill(
                                        text = "Đúng",
                                        containerColor = extended.success,
                                        contentColor = extended.onSuccess
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        if (showDiscardConfirm) {
            ConfirmActionDialog(
                title = "Bỏ thay đổi chưa lưu?",
                message = "Nội dung câu hỏi bạn đang nhập sẽ bị mất nếu đóng bây giờ.",
                confirmText = "Bỏ thay đổi",
                dismissText = "Tiếp tục sửa",
                isDestructive = true,
                onConfirm = {
                    showDiscardConfirm = false
                    onDismiss()
                },
                onDismiss = { showDiscardConfirm = false }
            )
        }
    }
}
