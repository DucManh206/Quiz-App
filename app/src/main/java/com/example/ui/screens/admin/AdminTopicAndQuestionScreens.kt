package com.example.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.core.TextNormalizer
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.TopicEntity
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.crud.CrudItemActionButtons
import com.example.ui.components.crud.CrudValidationBanner
import com.example.ui.state.QuestionEditorState
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.CategoryColorPalettes
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme
import com.example.ui.theme.TopicVisuals

// =========================================================================
// ADMIN TAB 2: DANH MỤC HỆ THỐNG (STANDALONE CRUD SCREEN)
// =========================================================================
@Composable
fun AdminCategoryListScreen(
    state: QuizArenaUiState,
    onCategorySearchChange: (String) -> Unit,
    onOpenCategoryTopics: (Long) -> Unit,
    onEditCategory: (QuizCategoryEntity) -> Unit,
    onDeleteCategory: (QuizCategoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = QuizArenaTheme.extended.isDark

    val filteredCategories = remember(state.systemCategoriesWithStats, state.adminCategorySearch) {
        val q = TextNormalizer.normalizeKey(state.adminCategorySearch)
        if (q.isEmpty()) state.systemCategoriesWithStats
        else state.systemCategoriesWithStats.filter {
            TextNormalizer.normalizeKey(it.category.name).contains(q) ||
                TextNormalizer.normalizeKey(it.category.description).contains(q)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = 12.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "category_search") {
            RoundedSearchBar(
                query = state.adminCategorySearch,
                placeholder = stringResource(R.string.admin_category_search_placeholder),
                onQueryChange = onCategorySearchChange,
                testTag = "admin_category_search"
            )
        }

        if (filteredCategories.isEmpty()) {
            item(key = "category_empty") {
                CrudEmptyStateCard(message = stringResource(R.string.admin_category_empty))
            }
        } else {
            items(filteredCategories, key = { it.category.id }) { item ->
                val palette = CategoryColorPalettes.resolve(item.category.colorKey)
                val accent = palette.accent(isDark)
                val container = palette.container(isDark)

                Card(
                    onClick = { onOpenCategoryTopics(item.category.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_category_card_${item.category.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(accent)
                        )
                        Spacer(Modifier.width(10.dp))
                        TopicIconBadge(
                            iconKey = item.category.iconKey,
                            colorKeyOverride = item.category.colorKey,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.category.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.category.description.isNotBlank()) {
                                Text(
                                    text = item.category.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            StatBadgePill(
                                text = stringResource(R.string.topic_count_format, item.topicCount),
                                containerColor = container,
                                contentColor = accent
                            )
                        }
                        CrudItemActionButtons(
                            onEdit = { onEditCategory(item.category) },
                            onDelete = { onDeleteCategory(item.category) },
                            editContentDescription = stringResource(R.string.admin_edit_category_cd),
                            deleteContentDescription = stringResource(R.string.admin_delete_category_cd),
                            editTestTag = "admin_category_edit_${item.category.id}",
                            deleteTestTag = "admin_category_delete_${item.category.id}"
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// ADMIN TAB 3: CHỦ ĐỀ (FOCUSED TOPIC CRUD WITH CATEGORY FILTER CHIPS)
// =========================================================================
@Composable
fun AdminTopicListScreen(
    state: QuizArenaUiState,
    onTopicSearchChange: (String) -> Unit,
    onTopicCategoryFilterChange: (Long?) -> Unit,
    onOpenTopicQuestions: (Long) -> Unit,
    onEditTopic: (TopicEntity) -> Unit,
    onDeleteTopic: (TopicEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark

    val filteredTopics = remember(
        state.topicsWithStats,
        state.adminTopicSearch,
        state.adminTopicCategoryFilterId
    ) {
        val q = TextNormalizer.normalizeKey(state.adminTopicSearch)
        state.topicsWithStats.filter { item ->
            val catMatch = state.adminTopicCategoryFilterId == null ||
                item.topic.categoryId == state.adminTopicCategoryFilterId
            val queryMatch = q.isEmpty() ||
                TextNormalizer.normalizeKey(item.topic.name).contains(q) ||
                (item.categoryName?.let { TextNormalizer.normalizeKey(it).contains(q) } == true)
            catMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = 12.dp,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "topic_category_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.adminTopicCategoryFilterId == null,
                    onClick = { onTopicCategoryFilterChange(null) },
                    label = { Text(stringResource(R.string.admin_filter_all_count, state.topics.size)) },
                    modifier = Modifier.testTag("admin_topic_cat_filter_all")
                )
                state.systemCategories.forEach { cat ->
                    FilterChip(
                        selected = state.adminTopicCategoryFilterId == cat.id,
                        onClick = { onTopicCategoryFilterChange(cat.id) },
                        label = { Text(cat.name) },
                        modifier = Modifier.testTag("admin_topic_cat_filter_${cat.id}")
                    )
                }
            }
        }

        item(key = "topic_search") {
            RoundedSearchBar(
                query = state.adminTopicSearch,
                placeholder = stringResource(R.string.admin_topic_search_placeholder),
                onQueryChange = onTopicSearchChange,
                testTag = "admin_topic_search"
            )
        }

        if (filteredTopics.isEmpty()) {
            item(key = "topic_empty") {
                CrudEmptyStateCard(message = stringResource(R.string.admin_topic_empty))
            }
        } else {
            items(filteredTopics, key = { it.topic.id }) { item ->
                val visual = TopicVisuals.resolve(item.topic.iconKey, item.categoryColorKey)
                val accent = visual.accent(isDark)

                Card(
                    onClick = { onOpenTopicQuestions(item.topic.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_topic_card_${item.topic.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = if (item.questionCount == 0) {
                        BorderStroke(1.dp, extended.warning.copy(alpha = 0.55f))
                    } else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopicIconBadge(
                            iconKey = item.topic.iconKey,
                            colorKeyOverride = item.categoryColorKey,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                item.categoryName?.let { catName ->
                                    StatBadgePill(
                                        text = catName,
                                        containerColor = visual.container(isDark),
                                        contentColor = accent
                                    )
                                }
                                if (item.topic.isPersonal) {
                                    StatBadgePill(
                                        text = stringResource(R.string.scope_personal),
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            if (item.categoryName != null || item.topic.isPersonal) {
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                text = item.topic.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            if (item.questionCount == 0) {
                                StatBadgePill(
                                    text = stringResource(R.string.admin_topic_zero_warning),
                                    containerColor = extended.warningContainer,
                                    contentColor = extended.onWarningContainer,
                                    icon = Icons.Rounded.WarningAmber
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.question_count_format, item.questionCount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        CrudItemActionButtons(
                            onEdit = { onEditTopic(item.topic) },
                            onDelete = { onDeleteTopic(item.topic) },
                            editContentDescription = stringResource(R.string.admin_edit_topic_cd),
                            deleteContentDescription = stringResource(R.string.admin_delete_topic_cd),
                            editTestTag = "admin_topic_edit_${item.topic.id}",
                            deleteTestTag = "admin_topic_delete_${item.topic.id}"
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// ADMIN TAB 4: CÂU HỎI
// =========================================================================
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
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = 12.dp,
            bottom = 96.dp
        ),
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
                    label = { Text(stringResource(R.string.admin_filter_all_count, state.questions.size)) },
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
                placeholder = stringResource(R.string.admin_question_search_placeholder),
                onQueryChange = onSearchChange,
                testTag = "admin_question_search"
            )
        }

        if (filteredQuestions.isEmpty()) {
            item(key = "question_empty") {
                CrudEmptyStateCard(message = stringResource(R.string.admin_question_empty))
            }
        } else {
            items(filteredQuestions, key = { it.id }) { question ->
                val topicName = topicMap[question.topicId]?.name ?: stringResource(R.string.admin_kpi_topics)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_question_card_${question.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                text = stringResource(R.string.admin_question_four_options),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = question.content,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
                                    contentDescription = stringResource(R.string.admin_question_correct_cd),
                                    tint = extended.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        R.string.admin_question_correct_answer_label,
                                        question.correctAnswerText()
                                    ),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = extended.success,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            CrudItemActionButtons(
                                onEdit = { onEditQuestion(question) },
                                onDelete = { onDeleteQuestion(question) },
                                editContentDescription = stringResource(R.string.admin_edit_question_cd),
                                deleteContentDescription = stringResource(R.string.admin_delete_question_cd),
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
    var topicMenuExpanded by remember(editor.isOpen, editor.topicId) { mutableStateOf(false) }
    val selectedTopicName = topics.find { it.id == editor.topicId }?.name
        ?: stringResource(R.string.admin_editor_select_topic)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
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
                                onClick = onDismiss,
                                modifier = Modifier.testTag("question_editor_cancel")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.admin_editor_cancel),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.admin_editor_cancel))
                            }
                            Text(
                                text = stringResource(
                                    if (editor.editingQuestionId == 0L) R.string.admin_editor_add_question_title
                                    else R.string.admin_editor_edit_question_title
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Button(
                                onClick = onSave,
                                modifier = Modifier.testTag("question_editor_save"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(stringResource(R.string.admin_editor_save))
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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

                    if (editor.lockTopicSelection) {
                        OutlinedTextField(
                            value = selectedTopicName,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text(stringResource(R.string.admin_editor_your_topic)) },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.admin_editor_topic_locked_cd),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("question_editor_topic_locked"),
                            shape = RoundedCornerShape(14.dp)
                        )
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = topicMenuExpanded,
                            onExpandedChange = { topicMenuExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedTopicName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.admin_kpi_topics)) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicMenuExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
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
                    }

                    OutlinedTextField(
                        value = editor.content,
                        onValueChange = { value -> onUpdate { it.copy(content = value) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("question_editor_content"),
                        label = { Text(stringResource(R.string.admin_editor_question_content_label)) },
                        placeholder = { Text(stringResource(R.string.admin_editor_question_content_placeholder)) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Text(
                        text = stringResource(R.string.admin_editor_options_hint),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
                                    label = { Text(stringResource(R.string.admin_editor_option_label, letter)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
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
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
