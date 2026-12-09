package com.example.ui.screens.player

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.PlayerRankTier
import com.example.core.QuizConstants
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.QuizCategoryEntity
import com.example.data.local.TopicEntity
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RoleBadge
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.components.crud.CrudItemActionButtons
import com.example.ui.components.formatDateTimeVi
import com.example.ui.state.CategoryWithStats
import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.TopicWithStats
import com.example.ui.theme.CategoryColorPalettes
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme
import com.example.ui.theme.TopicVisuals
import kotlin.math.roundToInt

// =========================================================================
// TAB 2: DANH MỤC (VISUAL 2-COLUMN CATEGORY EXPLORER + IN-TAB DRILL-DOWN)
// =========================================================================
@Composable
fun CategoriesTabScreen(
    state: QuizArenaUiState,
    onScopeChange: (Int) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onEditPersonalCategory: (QuizCategoryEntity) -> Unit,
    onDeletePersonalCategory: (QuizCategoryEntity) -> Unit,
    onTopicClick: (Long) -> Unit,
    onCreatePersonalCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark
    val visibleCategories = state.visibleCategoriesWithStats
    val selectedCategory = visibleCategories.find { it.category.id == state.selectedHomeCategoryId }

    BackHandler(enabled = selectedCategory != null) {
        onSelectCategory(null)
    }

    val scopedCategories = remember(visibleCategories, state.categoryTabScope) {
        when (state.categoryTabScope) {
            1 -> visibleCategories.filter { !it.category.isPersonal }
            2 -> visibleCategories.filter { it.category.isPersonal }
            else -> visibleCategories
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = QuizArenaSpacing.sm,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (selectedCategory != null) {
            // In-tab Category Detail Drill-down
            val palette = CategoryColorPalettes.resolve(selectedCategory.category.colorKey)
            val accent = palette.accent(isDark)
            val container = palette.container(isDark)
            val topicsInCategory = state.playerTopicsWithStats.filter { it.topic.id in selectedCategory.topicIds }

            item(key = "cat_drill_back") {
                TextButton(
                    onClick = { onSelectCategory(null) },
                    modifier = Modifier.testTag("category_drill_back_button"),
                    contentPadding = PaddingValues(horizontal = QuizArenaSpacing.xxs)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.categories_back_to_all),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.categories_back_to_all),
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }

            item(key = "cat_drill_hero") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = container.copy(alpha = if (isDark) 0.55f else 0.8f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(QuizArenaSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TopicIconBadge(
                                iconKey = selectedCategory.category.iconKey,
                                colorKeyOverride = selectedCategory.category.colorKey,
                                size = 56.dp
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatBadgePill(
                                        text = if (selectedCategory.category.isPersonal) {
                                            stringResource(R.string.scope_personal)
                                        } else {
                                            stringResource(R.string.scope_system)
                                        },
                                        containerColor = accent.copy(alpha = 0.16f),
                                        contentColor = accent
                                    )
                                    StatBadgePill(
                                        text = stringResource(R.string.topic_count_format, selectedCategory.topicCount),
                                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.height(QuizArenaSpacing.xxs))
                                Text(
                                    text = selectedCategory.category.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (selectedCategory.category.isPersonal) {
                                CrudItemActionButtons(
                                    onEdit = { onEditPersonalCategory(selectedCategory.category) },
                                    onDelete = { onDeletePersonalCategory(selectedCategory.category) },
                                    editContentDescription = stringResource(R.string.categories_edit_cd),
                                    deleteContentDescription = stringResource(R.string.categories_delete_cd),
                                    editTestTag = "cat_drill_edit_${selectedCategory.category.id}",
                                    deleteTestTag = "cat_drill_delete_${selectedCategory.category.id}"
                                )
                            }
                        }
                        if (selectedCategory.category.description.isNotBlank()) {
                            Text(
                                text = selectedCategory.category.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (topicsInCategory.isEmpty()) {
                item(key = "cat_drill_empty") {
                    EmptyTabCard(
                        icon = Icons.Rounded.FolderSpecial,
                        title = stringResource(R.string.categories_topics_empty_title),
                        subtitle = stringResource(R.string.categories_topics_empty_subtitle)
                    )
                }
            } else {
                items(topicsInCategory, key = { "cat_topic_${it.topic.id}" }) { item ->
                    CleanTopicListCard(
                        item = item,
                        isDark = isDark,
                        onClick = { onTopicClick(item.topic.id) },
                        successColor = extended.success,
                        successContainer = extended.successContainer,
                        onSuccessContainer = extended.onSuccessContainer
                    )
                }
            }
        } else {
            // Category Grid View
            item(key = "cat_header") {
                Column(verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xxs)) {
                    Text(
                        text = stringResource(R.string.categories_title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.categories_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "cat_scope_bar") {
                SegmentedPillBar(
                    options = listOf(
                        stringResource(R.string.scope_all),
                        stringResource(R.string.scope_system),
                        stringResource(R.string.scope_personal)
                    ),
                    selectedIndex = state.categoryTabScope,
                    onSelect = onScopeChange,
                    testTagPrefix = "cat_tab_scope"
                )
            }

            if (scopedCategories.isEmpty()) {
                item(key = "cat_empty") {
                    EmptyTabCard(
                        icon = Icons.Rounded.FolderSpecial,
                        title = stringResource(R.string.categories_empty_title),
                        subtitle = stringResource(R.string.categories_empty_subtitle),
                        ctaLabel = stringResource(R.string.action_create_category),
                        onCtaClick = onCreatePersonalCategory
                    )
                }
            } else {
                val rows = scopedCategories.chunked(2)
                items(rows, key = { row -> row.joinToString("_") { it.category.id.toString() } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.sm)
                    ) {
                        pair.forEach { catStats ->
                            CategoryGridTile(
                                item = catStats,
                                isDark = isDark,
                                onClick = { onSelectCategory(catStats.category.id) },
                                onEdit = { onEditPersonalCategory(catStats.category) },
                                onDelete = { onDeletePersonalCategory(catStats.category) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridTile(
    item: CategoryWithStats,
    isDark: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = CategoryColorPalettes.resolve(item.category.colorKey)
    val accent = palette.accent(isDark)
    val container = palette.container(isDark)

    Card(
        onClick = onClick,
        modifier = modifier
            .height(198.dp)
            .testTag("category_grid_tile_${item.category.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            container.copy(alpha = if (isDark) 0.45f else 0.65f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TopicIconBadge(
                        iconKey = item.category.iconKey,
                        colorKeyOverride = item.category.colorKey,
                        size = 46.dp
                    )
                    if (item.category.isPersonal) {
                        StatBadgePill(
                            text = stringResource(R.string.scope_personal),
                            containerColor = accent.copy(alpha = 0.16f),
                            contentColor = accent
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xxs)) {
                    Text(
                        text = item.category.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.topic_count_format, item.topicCount),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = accent
                    )
                    if (item.category.isPersonal) {
                        CrudItemActionButtons(
                            onEdit = onEdit,
                            onDelete = onDelete,
                            editContentDescription = stringResource(R.string.categories_edit_cd),
                            deleteContentDescription = stringResource(R.string.categories_delete_cd),
                            editTestTag = "cat_tile_edit_${item.category.id}",
                            deleteTestTag = "cat_tile_delete_${item.category.id}"
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: CỦA TÔI (PERSONAL TOPICS & QUESTION STUDIO)
// =========================================================================
@Composable
fun MyLibraryTabScreen(
    state: QuizArenaUiState,
    onCreatePersonalTopic: () -> Unit,
    onCreatePersonalCategory: () -> Unit,
    onTopicClick: (Long) -> Unit,
    onAddQuestionToTopic: (Long) -> Unit,
    onEditTopic: (TopicEntity) -> Unit,
    onDeleteTopic: (TopicEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark
    val myTopics = state.playerOwnedTopicsWithStats
    val totalMyQuestions = remember(myTopics) { myTopics.sumOf { it.questionCount } }
    val myCategoryCount = state.personalCategories.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = QuizArenaSpacing.sm,
            bottom = 96.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "lib_header") {
            Column(verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xxs)) {
                Text(
                    text = stringResource(R.string.library_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.library_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Creator Summary Banner
        item(key = "lib_summary_banner") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.72f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.library_banner_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                    ) {
                        LibraryCountPill(
                            value = "${myTopics.size}",
                            label = stringResource(R.string.library_stat_topics),
                            modifier = Modifier.weight(1f)
                        )
                        LibraryCountPill(
                            value = "$totalMyQuestions",
                            label = stringResource(R.string.library_stat_questions),
                            modifier = Modifier.weight(1f)
                        )
                        LibraryCountPill(
                            value = "$myCategoryCount",
                            label = stringResource(R.string.library_stat_categories),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                    ) {
                        Button(
                            onClick = onCreatePersonalTopic,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("library_create_topic_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = QuizArenaSpacing.sm)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(QuizArenaSpacing.xxs))
                            Text(stringResource(R.string.action_create_topic), style = MaterialTheme.typography.labelLarge)
                        }
                        FilledTonalButton(
                            onClick = onCreatePersonalCategory,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("library_create_category_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = QuizArenaSpacing.sm)
                        ) {
                            Icon(Icons.Rounded.FolderSpecial, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(QuizArenaSpacing.xxs))
                            Text(stringResource(R.string.action_create_category), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item(key = "lib_section_title") {
            Text(
                text = stringResource(R.string.library_section_topics, myTopics.size),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (myTopics.isEmpty()) {
            item(key = "lib_empty") {
                EmptyTabCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = stringResource(R.string.library_empty_title),
                    subtitle = stringResource(R.string.library_empty_subtitle),
                    ctaLabel = stringResource(R.string.library_create_first_cta),
                    onCtaClick = onCreatePersonalTopic
                )
            }
        } else {
            items(myTopics, key = { "my_topic_${it.topic.id}" }) { item ->
                PersonalTopicStudioCard(
                    item = item,
                    isDark = isDark,
                    warningContainer = extended.warningContainer,
                    onWarningContainer = extended.onWarningContainer,
                    onOpenDetail = { onTopicClick(item.topic.id) },
                    onAddQuestion = { onAddQuestionToTopic(item.topic.id) },
                    onEdit = { onEditTopic(item.topic) },
                    onDelete = { onDeleteTopic(item.topic) }
                )
            }
        }
    }
}

@Composable
private fun LibraryCountPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = QuizArenaSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PersonalTopicStudioCard(
    item: TopicWithStats,
    isDark: Boolean,
    warningContainer: Color,
    onWarningContainer: Color,
    onOpenDetail: () -> Unit,
    onAddQuestion: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val visual = TopicVisuals.resolve(item.topic.iconKey, item.categoryColorKey)
    val accent = visual.accent(isDark)

    Card(
        onClick = onOpenDetail,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("personal_topic_card_${item.topic.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopicIconBadge(
                    iconKey = item.topic.iconKey,
                    colorKeyOverride = item.categoryColorKey,
                    size = 50.dp
                )
                Spacer(Modifier.width(QuizArenaSpacing.sm))
                Column(modifier = Modifier.weight(1f)) {
                    item.categoryName?.let { catName ->
                        StatBadgePill(
                            text = catName,
                            containerColor = visual.container(isDark),
                            contentColor = accent
                        )
                        Spacer(Modifier.height(QuizArenaSpacing.xxs))
                    }
                    Text(
                        text = item.topic.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(QuizArenaSpacing.xxs))
                    if (item.questionCount == 0) {
                        StatBadgePill(
                            text = stringResource(R.string.library_zero_questions_badge),
                            containerColor = warningContainer,
                            contentColor = onWarningContainer,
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
                if (item.questionCount > 0) {
                    FilledTonalButton(
                        onClick = onOpenDetail,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = QuizArenaSpacing.sm, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(stringResource(R.string.action_play_now), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 6.dp, top = QuizArenaSpacing.xxs, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = onAddQuestion,
                    modifier = Modifier.testTag("library_add_question_${item.topic.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = QuizArenaSpacing.xxs)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(QuizArenaSpacing.xxs))
                    Text(stringResource(R.string.action_add_question), style = MaterialTheme.typography.labelMedium)
                }
                CrudItemActionButtons(
                    onEdit = onEdit,
                    onDelete = onDelete,
                    editContentDescription = stringResource(R.string.library_edit_topic_cd),
                    deleteContentDescription = stringResource(R.string.library_delete_topic_cd),
                    editTestTag = "player_topic_edit_${item.topic.id}",
                    deleteTestTag = "player_topic_delete_${item.topic.id}"
                )
            }
        }
    }
}

// =========================================================================
// TAB 4: HỒ SƠ (PROFILE, ACHIEVEMENTS, EMBEDDED HISTORY & SETTINGS)
// =========================================================================
@Composable
fun ProfileTabScreen(
    state: QuizArenaUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenFullHistory: () -> Unit,
    onRequestDeleteAttempt: (Long) -> Unit,
    onRequestDeleteAllHistory: () -> Unit,
    onOpenAdmin: () -> Unit,
    onRequestLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark
    val username = state.currentUser?.username ?: stringResource(R.string.explore_default_player)
    val attempts = state.currentUserAttempts
    val totalPlays = attempts.size
    val avgScore = remember(attempts) {
        if (attempts.isEmpty()) 0 else attempts.map { it.scorePercent }.average().roundToInt()
    }
    val bestScore = remember(attempts) { attempts.maxOfOrNull { it.scorePercent } ?: 0 }
    val totalCorrect = remember(attempts) { attempts.sumOf { it.correctCount } }
    val rankTitle = stringResource(
        when (QuizConstants.resolveRankTier(totalPlays, avgScore)) {
            PlayerRankTier.LEGEND -> R.string.profile_rank_legend
            PlayerRankTier.MASTER -> R.string.profile_rank_master
            PlayerRankTier.SCHOLAR -> R.string.profile_rank_scholar
            PlayerRankTier.ROOKIE -> R.string.profile_rank_rookie
        }
    )
    val recentAttempts = remember(attempts) { attempts.take(QuizConstants.PROFILE_RECENT_HISTORY_LIMIT) }
    val emptyStatText = stringResource(R.string.explore_stat_empty_value)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = QuizArenaSpacing.sm,
            bottom = 36.dp
        ),
        verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.md)
    ) {
        item(key = "profile_title") {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Profile Hero Card
        item(key = "profile_hero") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.5f else 0.7f),
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (isDark) 0.35f else 0.55f)
                                )
                            )
                        )
                        .padding(QuizArenaSpacing.lg)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlayerAvatarBadge(
                            username = username,
                            size = 64.dp,
                            isAdmin = state.isCurrentUserAdmin
                        )
                        Spacer(Modifier.width(QuizArenaSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = username,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                            ) {
                                RoleBadge(isAdmin = state.isCurrentUserAdmin)
                                StatBadgePill(
                                    text = rankTitle,
                                    containerColor = extended.successContainer,
                                    contentColor = extended.onSuccessContainer,
                                    icon = Icons.Rounded.EmojiEvents
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2x2 Stats Grid
        item(key = "profile_stats_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMetricCard(
                        icon = Icons.Rounded.SportsScore,
                        value = "$totalPlays",
                        label = stringResource(R.string.profile_stat_total_plays),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMetricCard(
                        icon = Icons.Rounded.TrendingUp,
                        value = if (totalPlays > 0) stringResource(R.string.percent_format, avgScore) else emptyStatText,
                        label = stringResource(R.string.profile_stat_avg_score),
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMetricCard(
                        icon = Icons.Rounded.EmojiEvents,
                        value = if (totalPlays > 0) stringResource(R.string.percent_format, bestScore) else emptyStatText,
                        label = stringResource(R.string.profile_stat_best_score),
                        accent = extended.success,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMetricCard(
                        icon = Icons.Rounded.CheckCircle,
                        value = "$totalCorrect",
                        label = stringResource(R.string.profile_stat_correct_answers),
                        accent = extended.warning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent History Section
        item(key = "profile_history_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.profile_history_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (attempts.size > QuizConstants.PROFILE_RECENT_HISTORY_LIMIT) {
                        TextButton(
                            onClick = onOpenFullHistory,
                            modifier = Modifier.testTag("profile_see_all_history")
                        ) {
                            Text(stringResource(R.string.action_see_all), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (attempts.isNotEmpty()) {
                        TextButton(
                            onClick = onRequestDeleteAllHistory,
                            modifier = Modifier.testTag("profile_delete_all_history")
                        ) {
                            Text(
                                text = stringResource(R.string.action_delete_all),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        if (recentAttempts.isEmpty()) {
            item(key = "profile_history_empty") {
                EmptyTabCard(
                    icon = Icons.Rounded.HourglassEmpty,
                    title = stringResource(R.string.profile_history_empty_title),
                    subtitle = stringResource(R.string.profile_history_empty_subtitle)
                )
            }
        } else {
            items(recentAttempts, key = { "prof_attempt_${it.id}" }) { attempt ->
                ProfileAttemptRowCard(
                    attempt = attempt,
                    onDelete = { onRequestDeleteAttempt(attempt.id) }
                )
            }
        }

        // Settings Group
        item(key = "profile_settings_header") {
            Text(
                text = stringResource(R.string.profile_settings_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item(key = "profile_settings_card") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.5.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Dark mode toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleDarkTheme(!state.isDarkTheme) }
                            .padding(horizontal = QuizArenaSpacing.md, vertical = 14.dp)
                            .testTag("profile_dark_mode_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconCircle(
                            icon = Icons.Rounded.DarkMode,
                            tint = MaterialTheme.colorScheme.primary,
                            container = MaterialTheme.colorScheme.primaryContainer
                        )
                        Spacer(Modifier.width(QuizArenaSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.profile_setting_dark_mode),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.profile_setting_dark_mode_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.isDarkTheme,
                            onCheckedChange = onToggleDarkTheme,
                            modifier = Modifier.testTag("profile_dark_mode_switch")
                        )
                    }

                    if (state.isCurrentUserAdmin) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            modifier = Modifier.padding(horizontal = QuizArenaSpacing.md)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAdmin)
                                .padding(horizontal = QuizArenaSpacing.md, vertical = 14.dp)
                                .testTag("profile_open_admin_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconCircle(
                                icon = Icons.Rounded.AdminPanelSettings,
                                tint = MaterialTheme.colorScheme.secondary,
                                container = MaterialTheme.colorScheme.secondaryContainer
                            )
                            Spacer(Modifier.width(QuizArenaSpacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.profile_setting_admin),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.profile_setting_admin_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = QuizArenaSpacing.md)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onRequestLogout)
                            .padding(horizontal = QuizArenaSpacing.md, vertical = 14.dp)
                            .testTag("profile_logout_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconCircle(
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            tint = MaterialTheme.colorScheme.error,
                            container = MaterialTheme.colorScheme.errorContainer
                        )
                        Spacer(Modifier.width(QuizArenaSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.action_logout),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = stringResource(R.string.profile_setting_logout_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.5.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfileAttemptRowCard(
    attempt: QuizAttemptEntity,
    onDelete: () -> Unit
) {
    val extended = QuizArenaTheme.extended
    val scoreBg = when {
        attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.successContainer
        attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.primaryContainer
        else -> extended.warningContainer
    }
    val scoreFg = when {
        attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.onSuccessContainer
        attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> extended.onWarningContainer
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_attempt_${attempt.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(scoreBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.percent_format, attempt.scorePercent),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = scoreFg
                )
            }
            Spacer(Modifier.width(QuizArenaSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attempt.topicNameSnapshot,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.attempt_summary_format,
                        attempt.correctCount,
                        attempt.totalQuestions,
                        formatDateTimeVi(attempt.playedAt)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("profile_delete_attempt_${attempt.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.profile_delete_attempt_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsIconCircle(
    icon: ImageVector,
    tint: Color,
    container: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun EmptyTabCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(QuizArenaSpacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(QuizArenaSpacing.xxs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(Modifier.height(QuizArenaSpacing.md))
                Button(
                    onClick = onCtaClick,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
