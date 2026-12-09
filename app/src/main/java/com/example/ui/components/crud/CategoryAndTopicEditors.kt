package com.example.ui.components.crud

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.crud.CrudEditorMode
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.TopicEntity
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.theme.DarkAccentForeground
import com.example.ui.state.CategoryWithStats
import com.example.ui.theme.CategoryColorPalettes
import com.example.ui.theme.QuizArenaTheme
import com.example.ui.theme.TopicVisuals

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorSheet(
    editorMode: CrudEditorMode<QuizCategoryEntity>,
    isPersonal: Boolean,
    availableTopics: List<TopicEntity>,
    initialSelectedTopicIds: Set<Long>,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        description: String,
        iconKey: String,
        colorKey: String,
        selectedTopicIds: Set<Long>,
        onError: (String) -> Unit
    ) -> Unit
) {
    if (!editorMode.isOpen) return

    val editing = editorMode.editingItemOrNull
    val isDark = QuizArenaTheme.extended.isDark

    var name by remember(editorMode) { mutableStateOf(editing?.name ?: "") }
    var description by remember(editorMode) { mutableStateOf(editing?.description ?: "") }
    var iconKey by remember(editorMode) { mutableStateOf(editing?.iconKey ?: "general") }
    var colorKey by remember(editorMode) { mutableStateOf(editing?.colorKey ?: "indigo") }
    var selectedTopicIds by remember(editorMode, initialSelectedTopicIds) {
        mutableStateOf(initialSelectedTopicIds)
    }
    var errorMsg by remember(editorMode) { mutableStateOf<String?>(null) }

    val previewPalette = CategoryColorPalettes.resolve(colorKey)
    val previewAccent = previewPalette.accent(isDark)
    val previewContainer = previewPalette.container(isDark)

    CrudEditorSheetScaffold(
        title = when {
            editorMode.isEditing && isPersonal -> "Sửa danh mục cá nhân"
            editorMode.isEditing -> "Chỉnh sửa danh mục"
            isPersonal -> "Tạo danh mục cá nhân"
            else -> "Thêm danh mục hệ thống"
        },
        errorMessage = errorMsg,
        saveTestTag = "category_editor_save_button",
        onDismiss = onDismiss,
        onSave = {
            onSave(name, description, iconKey, colorKey, selectedTopicIds) { err ->
                errorMsg = err
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 430.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Preview Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = previewContainer.copy(alpha = if (isDark) 0.55f else 0.7f),
                border = BorderStroke(1.5.dp, previewAccent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopicIconBadge(
                        iconKey = iconKey,
                        colorKeyOverride = colorKey,
                        size = 48.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = name.ifBlank { "Tên danh mục xem trước" },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            StatBadgePill(
                                text = if (isPersonal) "Cá nhân" else "Hệ thống",
                                containerColor = previewAccent.copy(alpha = 0.16f),
                                contentColor = previewAccent
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = description.ifBlank { "Mô tả ngắn giúp người chơi nhận diện nhanh nhóm kiến thức." },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_editor_name_input"),
                label = { Text("Tên danh mục") },
                placeholder = { Text("Ví dụ: Ôn thi cuối kỳ, Khoa học tự nhiên…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                isError = errorMsg != null
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_editor_desc_input"),
                label = { Text("Mô tả ngắn") },
                placeholder = { Text("Tóm tắt nội dung các chủ đề thuộc danh mục này") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp)
            )

            // Color Picker
            Text(
                text = "Màu nhấn danh mục",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryColorPalettes.all.forEach { palette ->
                    val swatchColor = palette.accent(isDark)
                    val selected = colorKey == palette.key
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { colorKey = palette.key }
                            .testTag("category_color_${palette.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = palette.label,
                                tint = if (isDark) DarkAccentForeground else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Icon Picker
            Text(
                text = "Biểu tượng đặc trưng",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopicVisuals.iconOptions.forEach { option ->
                    val selected = iconKey == option.key
                    Surface(
                        onClick = { iconKey = option.key },
                        modifier = Modifier.testTag("category_icon_${option.key}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) previewContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) previewAccent else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (selected) previewAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) previewAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isPersonal && availableTopics.isNotEmpty()) {
                Text(
                    text = "Chọn chủ đề gom vào danh mục (${selectedTopicIds.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableTopics.forEach { topic ->
                        val checked = topic.id in selectedTopicIds
                        FilterChip(
                            selected = checked,
                            onClick = {
                                selectedTopicIds = if (checked) {
                                    selectedTopicIds - topic.id
                                } else {
                                    selectedTopicIds + topic.id
                                }
                            },
                            label = { Text(topic.name) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicEditorSheet(
    editorMode: CrudEditorMode<TopicEntity>,
    isPersonal: Boolean,
    availableCategories: List<QuizCategoryEntity>,
    defaultCategoryId: Long? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, iconKey: String, categoryId: Long?, onError: (String) -> Unit) -> Unit
) {
    if (!editorMode.isOpen) return

    val editing = editorMode.editingItemOrNull
    val isDark = QuizArenaTheme.extended.isDark

    var name by remember(editorMode) { mutableStateOf(editing?.name ?: "") }
    var iconKey by remember(editorMode) { mutableStateOf(editing?.iconKey ?: "general") }
    var selectedCategoryId by remember(editorMode, defaultCategoryId) {
        mutableStateOf(editing?.categoryId ?: defaultCategoryId ?: availableCategories.firstOrNull()?.id)
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember(editorMode) { mutableStateOf<String?>(null) }

    val selectedCategory = availableCategories.find { it.id == selectedCategoryId }
    val visual = TopicVisuals.resolve(iconKey, selectedCategory?.colorKey)
    val accent = visual.accent(isDark)

    CrudEditorSheetScaffold(
        title = when {
            editorMode.isEditing -> "Chỉnh sửa chủ đề"
            isPersonal -> "Tạo chủ đề mới"
            else -> "Thêm chủ đề"
        },
        errorMessage = errorMsg,
        saveTestTag = "topic_editor_save_button",
        onDismiss = onDismiss,
        onSave = {
            onSave(name, iconKey, selectedCategoryId) { err ->
                errorMsg = err
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Preview Topic Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    TopicIconBadge(
                        iconKey = iconKey,
                        colorKeyOverride = selectedCategory?.colorKey,
                        size = 46.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name.ifBlank { "Tên chủ đề xem trước" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            selectedCategory?.let { cat ->
                                StatBadgePill(
                                    text = cat.name,
                                    containerColor = visual.container(isDark),
                                    contentColor = accent
                                )
                            }
                            if (isPersonal) {
                                StatBadgePill(
                                    text = "Của bạn",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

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
                placeholder = { Text("Ví dụ: Từ vựng Tiếng Anh, Văn học Việt Nam…") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                isError = errorMsg != null,
                supportingText = {
                    Text(
                        text = if (isPersonal) "Sau khi tạo, bạn có thể thêm câu hỏi 4 đáp án và chơi ngay."
                        else "Tên chủ đề không được trùng với chủ đề đã có."
                    )
                }
            )

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedCategory?.name ?: "Chưa phân loại",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Thuộc danh mục") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                        .testTag("topic_editor_category_dropdown"),
                    shape = RoundedCornerShape(14.dp)
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Chưa phân loại") },
                        onClick = {
                            selectedCategoryId = null
                            categoryExpanded = false
                        }
                    )
                    availableCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Text(if (cat.isPersonal) "${cat.name} (Cá nhân)" else cat.name)
                            },
                            onClick = {
                                selectedCategoryId = cat.id
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // Icon Picker
            Text(
                text = "Biểu tượng chủ đề",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopicVisuals.iconOptions.forEach { option ->
                    val selected = iconKey == option.key
                    val optStyle = TopicVisuals.resolve(option.key, selectedCategory?.colorKey)
                    val optAccent = optStyle.accent(isDark)
                    Surface(
                        onClick = { iconKey = option.key },
                        modifier = Modifier.testTag("topic_icon_${option.key}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) optStyle.container(isDark) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) optAccent else Color.Transparent
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (selected) optAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) optAccent else MaterialTheme.colorScheme.onSurfaceVariant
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
fun PlayerCategoriesManagerSheet(
    isOpen: Boolean,
    personalCategories: List<CategoryWithStats>,
    onDismiss: () -> Unit,
    onCreateCategory: () -> Unit,
    onSelectCategoryFilter: (Long) -> Unit,
    onEditCategory: (QuizCategoryEntity) -> Unit,
    onDeleteCategory: (QuizCategoryEntity) -> Unit
) {
    if (!isOpen) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = QuizArenaTheme.extended.isDark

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
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Danh mục của tôi",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tự gom chủ đề yêu thích thành bộ ôn tập riêng.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onCreateCategory,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("player_create_personal_category_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tạo danh mục cá nhân", style = MaterialTheme.typography.labelLarge)
            }

            if (personalCategories.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderSpecial,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Bạn chưa tạo danh mục cá nhân nào.",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Tạo danh mục riêng để lọc nhanh các chủ đề bạn muốn luyện tập.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(personalCategories, key = { it.category.id }) { item ->
                        val palette = CategoryColorPalettes.resolve(item.category.colorKey)
                        val accent = palette.accent(isDark)
                        val container = palette.container(isDark)

                        Card(
                            onClick = {
                                onSelectCategoryFilter(item.category.id)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("personal_cat_item_${item.category.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(container.copy(alpha = 0.35f), Color.Transparent)
                                        )
                                    )
                                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TopicIconBadge(
                                    iconKey = item.category.iconKey,
                                    colorKeyOverride = item.category.colorKey,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.category.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (item.category.description.isNotBlank()) {
                                        Text(
                                            text = item.category.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${item.topicCount} chủ đề",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                CrudItemActionButtons(
                                    onEdit = { onEditCategory(item.category) },
                                    onDelete = { onDeleteCategory(item.category) },
                                    editContentDescription = "Sửa danh mục cá nhân",
                                    deleteContentDescription = "Xóa danh mục cá nhân",
                                    editTestTag = "personal_cat_edit_${item.category.id}",
                                    deleteTestTag = "personal_cat_delete_${item.category.id}"
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
