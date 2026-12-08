package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.TextNormalizer
import com.example.core.crud.CrudEditorMode
import com.example.data.local.TopicEntity
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.components.crud.CrudEditorSheetScaffold
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.crud.CrudItemActionButtons
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.QuizArenaTheme

@Composable
fun AdminTopicListScreen(
    state: QuizArenaUiState,
    onSearchChange: (String) -> Unit,
    onOpenTopicQuestions: (Long) -> Unit,
    onEditTopic: (TopicEntity) -> Unit,
    onDeleteTopic: (TopicEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val topics = remember(state.topicsWithStats, state.adminTopicSearch) {
        val q = TextNormalizer.normalizeKey(state.adminTopicSearch)
        if (q.isEmpty()) state.topicsWithStats
        else state.topicsWithStats.filter { TextNormalizer.normalizeKey(it.topic.name).contains(q) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "topic_search") {
            RoundedSearchBar(
                query = state.adminTopicSearch,
                placeholder = "Tìm kiếm chủ đề…",
                onQueryChange = onSearchChange,
                testTag = "admin_topic_search"
            )
        }

        if (topics.isEmpty()) {
            item(key = "topic_empty") {
                CrudEmptyStateCard(message = "Không có chủ đề nào phù hợp.")
            }
        } else {
            items(topics, key = { it.topic.id }) { item ->
                Card(
                    onClick = { onOpenTopicQuestions(item.topic.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_topic_card_${item.topic.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (item.questionCount == 0) extended.warning.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopicIconBadge(iconKey = item.topic.iconKey, size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.topic.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            if (item.questionCount == 0) {
                                StatBadgePill(
                                    text = "0 câu hỏi • Cần bổ sung",
                                    containerColor = extended.warningContainer,
                                    contentColor = extended.onWarningContainer,
                                    icon = Icons.Rounded.WarningAmber
                                )
                            } else {
                                Text(
                                    text = "${item.questionCount} câu hỏi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CrudItemActionButtons(
                            onEdit = { onEditTopic(item.topic) },
                            onDelete = { onDeleteTopic(item.topic) },
                            editContentDescription = "Sửa chủ đề",
                            deleteContentDescription = "Xóa chủ đề",
                            editTestTag = "admin_topic_edit_${item.topic.id}",
                            deleteTestTag = "admin_topic_delete_${item.topic.id}"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTopicEditorSheet(
    editorMode: CrudEditorMode<TopicEntity>,
    onDismiss: () -> Unit,
    onSave: (String, (String) -> Unit) -> Unit
) {
    if (!editorMode.isOpen) return
    val editingTopic = editorMode.editingItemOrNull
    var name by remember(editorMode) { mutableStateOf(editingTopic?.name ?: "") }
    var errorMsg by remember(editorMode) { mutableStateOf<String?>(null) }

    CrudEditorSheetScaffold(
        title = if (editorMode.isEditing) "Chỉnh sửa chủ đề" else "Thêm chủ đề",
        saveTestTag = "topic_editor_save_button",
        onDismiss = onDismiss,
        onSave = { onSave(name) { err -> errorMsg = err } }
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMsg = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("topic_editor_name_input"),
            label = { Text("Tên chủ đề") },
            placeholder = { Text("Ví dụ: Văn học Việt Nam") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            isError = errorMsg != null,
            supportingText = {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                } else {
                    Text("Tên chủ đề không được trùng với chủ đề đã có.")
                }
            }
        )
    }
}
