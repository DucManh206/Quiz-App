package com.example.ui.screens.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.QuizConstants
import com.example.core.TextNormalizer
import com.example.data.local.TopicEntity
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.TopicWithStats
import com.example.ui.theme.DarkAccentForeground
import com.example.ui.theme.HeroCtaContent
import com.example.ui.theme.HeroKickerAccent
import com.example.ui.theme.HeroScrimEnd
import com.example.ui.theme.HeroScrimMid
import com.example.ui.theme.HeroScrimStart
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme
import com.example.ui.theme.TopicVisuals
import kotlin.math.roundToInt

@Composable
fun ExploreTabScreen(
    state: QuizArenaUiState,
    onSearchChange: (String) -> Unit,
    onHomeScopeChange: (Int) -> Unit,
    onQuickPlayTopic: (Long) -> Unit,
    onTopicClick: (Long) -> Unit,
    onOpenCategoriesTab: () -> Unit,
    onCreatePersonalTopic: () -> Unit,
    onOpenAdmin: () -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark
    val allPlayerTopics = state.playerTopicsWithStats

    val featuredTopics = remember(allPlayerTopics) {
        allPlayerTopics
            .filter { it.questionCount > 0 }
            .sortedWith(compareBy<TopicWithStats> { it.bestScorePercent ?: -1 }.thenByDescending { it.questionCount })
            .take(QuizConstants.FEATURED_TOPICS_LIMIT)
    }

    val filteredTopics = remember(allPlayerTopics, state.homeTopicScope, state.topicSearchQuery) {
        val q = TextNormalizer.normalizeKey(state.topicSearchQuery)
        allPlayerTopics.filter { item ->
            val scopeMatch = when (state.homeTopicScope) {
                1 -> !item.topic.isPersonal
                2 -> item.topic.isPersonal
                else -> true
            }
            val queryMatch = q.isEmpty() ||
                TextNormalizer.normalizeKey(item.topic.name).contains(q) ||
                (item.categoryName?.let { TextNormalizer.normalizeKey(it).contains(q) } == true)
            scopeMatch && queryMatch
        }
    }

    val userAttempts = state.currentUserAttempts
    val totalPlays = userAttempts.size
    val avgScore = remember(userAttempts) {
        if (userAttempts.isEmpty()) 0
        else userAttempts.map { it.scorePercent }.average().roundToInt()
    }
    val bestScore = remember(userAttempts) {
        userAttempts.maxOfOrNull { it.scorePercent } ?: 0
    }
    val quickPlayCandidate = featuredTopics.firstOrNull()
    val username = state.currentUser?.username ?: stringResource(R.string.explore_default_player)
    val emptyStatText = stringResource(R.string.explore_stat_empty_value)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = QuizArenaSpacing.sm,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.md)
    ) {
        // Native Mobile Top Greeting Bar
        item(key = "explore_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerAvatarBadge(
                        username = username,
                        size = 46.dp,
                        isAdmin = state.isCurrentUserAdmin
                    )
                    Spacer(Modifier.width(QuizArenaSpacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.explore_greeting, username),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.explore_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                ) {
                    if (state.isCurrentUserAdmin) {
                        FilledTonalButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("home_open_admin_button"),
                            contentPadding = PaddingValues(horizontal = QuizArenaSpacing.sm),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = stringResource(R.string.action_open_admin),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(QuizArenaSpacing.xxs))
                            Text(stringResource(R.string.action_admin), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (!state.isCurrentUserAdmin) {
                        FilledTonalIconButton(
                            onClick = { onToggleDarkTheme(!state.isDarkTheme) },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("home_theme_toggle_button"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(
                                imageVector = if (state.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = stringResource(R.string.action_toggle_theme),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Immersive Hero Challenge Card with live Quick-Play CTA
        item(key = "hero_banner") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = stringResource(R.string.explore_hero_banner_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(HeroScrimStart, HeroScrimMid, HeroScrimEnd)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(QuizArenaSpacing.lg),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.84f)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = stringResource(R.string.explore_hero_kicker),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HeroKickerAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(QuizArenaSpacing.xs))
                            Text(
                                text = stringResource(R.string.explore_hero_title),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.explore_hero_meta,
                                    allPlayerTopics.size,
                                    QuizConstants.QUESTION_TIME_LIMIT_SECONDS
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            if (quickPlayCandidate != null) {
                                Button(
                                    onClick = { onQuickPlayTopic(quickPlayCandidate.topic.id) },
                                    modifier = Modifier
                                        .height(40.dp)
                                        .testTag("home_hero_quick_play"),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = HeroCtaContent
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(QuizArenaSpacing.xxs))
                                    Text(
                                        text = stringResource(R.string.action_quick_play),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sleek Elevated 3-Metric Stats Strip
        item(key = "personal_stats_strip") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_personal_stats_strip"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = QuizArenaSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactStatColumn(
                        icon = Icons.Rounded.SportsScore,
                        value = "$totalPlays",
                        label = stringResource(R.string.explore_stat_plays),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    )
                    CompactStatColumn(
                        icon = Icons.Rounded.TrendingUp,
                        value = if (totalPlays > 0) stringResource(R.string.percent_format, avgScore) else emptyStatText,
                        label = stringResource(R.string.explore_stat_avg),
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    )
                    CompactStatColumn(
                        icon = Icons.Rounded.EmojiEvents,
                        value = if (totalPlays > 0) stringResource(R.string.percent_format, bestScore) else emptyStatText,
                        label = stringResource(R.string.explore_stat_best),
                        accent = extended.success,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Horizontal Featured Carousel
        if (featuredTopics.isNotEmpty() && !state.simulateTopicsLoadError) {
            item(key = "featured_carousel") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.explore_featured_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = onOpenCategoriesTab,
                            modifier = Modifier.testTag("home_see_all_categories")
                        ) {
                            Text(stringResource(R.string.tab_categories), style = MaterialTheme.typography.labelLarge)
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.sm),
                        modifier = Modifier.testTag("home_featured_carousel")
                    ) {
                        items(featuredTopics, key = { "feat_${it.topic.id}" }) { item ->
                            FeaturedTopicCarouselCard(
                                item = item,
                                isDark = isDark,
                                onClick = { onTopicClick(item.topic.id) }
                            )
                        }
                    }
                }
            }
        }

        // Search + Scope Tabs for All Topics
        item(key = "topics_section_header") {
            Column(verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.explore_all_topics_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.explore_topics_count, filteredTopics.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RoundedSearchBar(
                    query = state.topicSearchQuery,
                    placeholder = stringResource(R.string.explore_search_placeholder),
                    onQueryChange = onSearchChange,
                    testTag = "home_topic_search"
                )
                SegmentedPillBar(
                    options = listOf(
                        stringResource(R.string.scope_all),
                        stringResource(R.string.scope_system),
                        stringResource(R.string.scope_yours)
                    ),
                    selectedIndex = state.homeTopicScope,
                    onSelect = onHomeScopeChange,
                    testTagPrefix = "home_scope"
                )
            }
        }

        if (state.simulateTopicsLoadError) {
            item(key = "load_error") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_error_state"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(QuizArenaSpacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudOff,
                            contentDescription = stringResource(R.string.explore_error_title),
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.explore_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.height(QuizArenaSpacing.xxs))
                        Text(
                            text = stringResource(R.string.explore_error_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onRetryLoad,
                            modifier = Modifier.testTag("home_retry_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }
        } else if (filteredTopics.isEmpty()) {
            item(key = "empty_search") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_empty_search"),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.explore_empty_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.explore_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        FilledTonalButton(
                            onClick = onCreatePersonalTopic,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_create_topic_new))
                        }
                    }
                }
            }
        } else {
            items(filteredTopics, key = { it.topic.id }) { item ->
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
    }
}

@Composable
private fun CompactStatColumn(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xxs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xxs)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun FeaturedTopicCarouselCard(
    item: TopicWithStats,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val visual = TopicVisuals.resolve(item.topic.iconKey, item.categoryColorKey)
    val accent = visual.accent(isDark)
    val container = visual.container(isDark)

    Card(
        onClick = onClick,
        modifier = Modifier
            .width(178.dp)
            .testTag("featured_topic_${item.topic.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(container, container.copy(alpha = 0.55f))
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TopicIconBadge(
                        iconKey = item.topic.iconKey,
                        colorKeyOverride = item.categoryColorKey,
                        size = 42.dp
                    )
                    Surface(
                        shape = CircleShape,
                        color = accent
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.action_play_now),
                            tint = if (isDark) DarkAccentForeground else Color.White,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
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
                LinearProgressIndicator(
                    progress = { ((item.bestScorePercent ?: 0) / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun CleanTopicListCard(
    item: TopicWithStats,
    isDark: Boolean,
    onClick: () -> Unit,
    successColor: Color,
    successContainer: Color,
    onSuccessContainer: Color
) {
    val visual = TopicVisuals.resolve(item.topic.iconKey, item.categoryColorKey)
    val accent = visual.accent(isDark)
    val accentContainer = visual.container(isDark)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_card_${item.topic.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopicIconBadge(
                    iconKey = item.topic.iconKey,
                    colorKeyOverride = item.categoryColorKey,
                    size = 52.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.categoryName?.let { catName ->
                            StatBadgePill(
                                text = catName,
                                containerColor = accentContainer.copy(alpha = if (isDark) 0.7f else 0.9f),
                                contentColor = accent
                            )
                        }
                        if (item.topic.isPersonal) {
                            StatBadgePill(
                                text = stringResource(R.string.scope_yours),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    if (item.categoryName != null || item.topic.isPersonal) {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)
                    ) {
                        Text(
                            text = stringResource(R.string.question_count_format, item.questionCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.bestScorePercent != null) {
                            StatBadgePill(
                                text = stringResource(R.string.percent_format, item.bestScorePercent),
                                containerColor = successContainer,
                                contentColor = onSuccessContainer,
                                icon = Icons.Rounded.EmojiEvents
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.action_open_topic),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (item.bestScorePercent != null) {
                LinearProgressIndicator(
                    progress = { (item.bestScorePercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = QuizArenaSpacing.md, end = QuizArenaSpacing.md, bottom = QuizArenaSpacing.sm)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (item.bestScorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD) successColor else accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun QuizDetailScreen(
    topicStats: TopicWithStats?,
    onBack: () -> Unit,
    onStartQuiz: (Long) -> Unit,
    onAddQuestion: ((Long) -> Unit)? = null,
    onEditTopic: ((TopicEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val extended = QuizArenaTheme.extended
    val isDark = extended.isDark

    if (topicStats == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.detail_no_topic))
        }
        return
    }

    val visual = TopicVisuals.resolve(topicStats.topic.iconKey, topicStats.categoryColorKey)
    val accent = visual.accent(isDark)
    val container = visual.container(isDark)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = QuizArenaSpacing.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = QuizArenaSpacing.xs, bottom = QuizArenaSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_back), style = MaterialTheme.typography.titleSmall)
            }
            if (topicStats.canCurrentUserEdit && topicStats.topic.isPersonal && onEditTopic != null) {
                TextButton(
                    onClick = { onEditTopic(topicStats.topic) },
                    modifier = Modifier.testTag("detail_edit_topic_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.action_edit_topic),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(QuizArenaSpacing.xxs))
                    Text(stringResource(R.string.action_edit_topic), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.md)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = container.copy(alpha = if (isDark) 0.55f else 0.75f)
            ) {
                Row(
                    modifier = Modifier.padding(QuizArenaSpacing.lg),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TopicIconBadge(
                        iconKey = topicStats.topic.iconKey,
                        colorKeyOverride = topicStats.categoryColorKey,
                        size = 66.dp
                    )
                    Spacer(Modifier.width(QuizArenaSpacing.md))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            topicStats.categoryName?.let { catName ->
                                StatBadgePill(
                                    text = catName,
                                    containerColor = accent.copy(alpha = 0.16f),
                                    contentColor = accent
                                )
                            }
                            if (topicStats.topic.isPersonal) {
                                StatBadgePill(
                                    text = stringResource(R.string.scope_yours),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = topicStats.topic.name,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.sm)
            ) {
                DetailMetricChip(
                    icon = Icons.Rounded.Quiz,
                    value = stringResource(R.string.question_count_format, topicStats.questionCount),
                    label = stringResource(R.string.detail_metric_total_label),
                    modifier = Modifier.weight(1f)
                )
                DetailMetricChip(
                    icon = Icons.Rounded.Timer,
                    value = stringResource(R.string.detail_metric_time_value, QuizConstants.QUESTION_TIME_LIMIT_SECONDS),
                    label = stringResource(R.string.detail_metric_time_label),
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.5.dp
            ) {
                Column(
                    modifier = Modifier.padding(QuizArenaSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.detail_rules_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    RuleRowItem(
                        icon = Icons.Rounded.StarOutline,
                        tint = MaterialTheme.colorScheme.primary,
                        text = stringResource(R.string.detail_rule_score)
                    )
                    RuleRowItem(
                        icon = Icons.Rounded.CheckCircleOutline,
                        tint = extended.success,
                        text = stringResource(R.string.detail_rule_instant)
                    )
                    RuleRowItem(
                        icon = Icons.Rounded.HourglassBottom,
                        tint = extended.warning,
                        text = stringResource(R.string.detail_rule_timeout)
                    )
                }
            }

            if (topicStats.bestScorePercent != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = extended.successContainer,
                    border = BorderStroke(1.dp, extended.success.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extended.success.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = stringResource(R.string.explore_stat_best),
                                tint = extended.success,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.detail_personal_best_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.onSuccessContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = stringResource(R.string.detail_personal_best_value, topicStats.bestScorePercent),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = extended.onSuccessContainer
                            )
                        }
                    }
                }
            }

            if (topicStats.canCurrentUserEdit && onAddQuestion != null && (topicStats.topic.isPersonal || topicStats.questionCount == 0)) {
                FilledTonalButton(
                    onClick = { onAddQuestion(topicStats.topic.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_add_question_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_question_for_topic), style = MaterialTheme.typography.labelLarge)
                }
            }

            if (topicStats.questionCount == 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = extended.warningContainer
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = extended.warning
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (topicStats.canCurrentUserEdit) {
                                stringResource(R.string.detail_empty_questions_editable)
                            } else {
                                stringResource(R.string.detail_empty_questions_readonly)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.onWarningContainer
                        )
                    }
                }
            }
            Spacer(Modifier.height(QuizArenaSpacing.xs))
        }

        Button(
            onClick = { onStartQuiz(topicStats.topic.id) },
            enabled = topicStats.questionCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = QuizArenaSpacing.md)
                .height(56.dp)
                .testTag("detail_start_quiz_button"),
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(QuizArenaSpacing.xs))
            Text(stringResource(R.string.action_start_quiz), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun DetailMetricChip(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun RuleRowItem(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(QuizArenaSpacing.sm))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
