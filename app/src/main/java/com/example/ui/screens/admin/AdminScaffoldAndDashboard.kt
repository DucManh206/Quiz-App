package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Topic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Topic
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.QuizConstants
import com.example.ui.components.RoleBadge
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.formatDateTimeVi
import com.example.ui.state.AppScreen
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaSpacing
import com.example.ui.theme.QuizArenaTheme

@Composable
fun AdminShellScaffold(
    currentScreen: AppScreen,
    onSelectAdminTab: (AppScreen) -> Unit,
    onBackToDashboard: () -> Unit,
    onExitToPlayer: () -> Unit,
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    BackHandler {
        if (currentScreen != AppScreen.AdminDashboard) {
            onBackToDashboard()
        } else {
            onExitToPlayer()
        }
    }

    val navItems = listOf(
        Triple(AppScreen.AdminDashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        Triple(AppScreen.AdminCategories, Icons.Rounded.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic),
        Triple(AppScreen.AdminTopics, Icons.Rounded.Topic, Icons.Outlined.Topic),
        Triple(AppScreen.AdminQuestions, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
        Triple(AppScreen.AdminUsers, Icons.Rounded.Group, Icons.Outlined.Group)
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onExitToPlayer,
                            modifier = Modifier.testTag("admin_back_to_player"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.admin_back_to_player_cd),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.admin_back_to_player),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Text(
                            text = stringResource(adminTabLabelRes(currentScreen)),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        RoleBadge(isAdmin = true)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                navItems.forEach { (screen, selectedIcon, unselectedIcon) ->
                    val selected = currentScreen == screen
                    val label = stringResource(adminTabLabelRes(screen))
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectAdminTab(screen) },
                        modifier = Modifier.testTag("admin_tab_${screen.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        },
        floatingActionButton = floatingActionButton,
        content = content
    )
}

private fun adminTabLabelRes(screen: AppScreen): Int = when (screen) {
    AppScreen.AdminDashboard -> R.string.admin_tab_dashboard
    AppScreen.AdminCategories -> R.string.admin_tab_categories
    AppScreen.AdminTopics -> R.string.admin_tab_topics
    AppScreen.AdminQuestions -> R.string.admin_tab_questions
    AppScreen.AdminUsers -> R.string.admin_tab_users
    else -> R.string.admin_tab_dashboard
}

@Composable
fun AdminDashboardScreen(
    state: QuizArenaUiState,
    onQuickAddTopic: () -> Unit,
    onQuickAddQuestion: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenTopicQuestions: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = QuizArenaTheme.extended
    val topicStats = state.topicsWithStats
    val recentAttempts = state.recentAttempts

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = QuizArenaSpacing.md,
            end = QuizArenaSpacing.md,
            top = 14.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Categories quick summary pill card
        item(key = "categories_summary_card") {
            Card(
                onClick = onOpenCategories,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_dashboard_open_categories"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesomeMosaic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_dashboard_manage_categories),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(
                                R.string.admin_dashboard_categories_banner,
                                state.systemCategories.size,
                                state.topics.size
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 2x2 KPI Grid
        item(key = "kpi_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = stringResource(R.string.admin_kpi_topics),
                        value = "${state.topics.size}",
                        icon = Icons.Rounded.Topic,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = stringResource(R.string.admin_kpi_questions),
                        value = "${state.questions.size}",
                        icon = Icons.Rounded.Quiz,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = stringResource(R.string.admin_kpi_users),
                        value = "${state.users.size}",
                        icon = Icons.Rounded.Group,
                        accentColor = extended.success,
                        containerColor = extended.successContainer.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = stringResource(R.string.admin_kpi_attempts),
                        value = "${state.attempts.size}",
                        icon = Icons.Rounded.History,
                        accentColor = extended.warning,
                        containerColor = extended.warningContainer.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onQuickAddTopic,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_quick_add_topic"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.admin_fab_add_topic),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
                FilledTonalButton(
                    onClick = onQuickAddQuestion,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_quick_add_question"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.admin_fab_add_question),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }

        item(key = "perf_header") {
            Text(
                text = stringResource(R.string.admin_dashboard_perf_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (topicStats.isEmpty()) {
            item(key = "perf_empty") {
                CrudEmptyStateCard(message = stringResource(R.string.admin_dashboard_perf_empty))
            }
        } else {
            item(key = "perf_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        topicStats.forEachIndexed { idx, item ->
                            val barColor = when {
                                item.totalPlays == 0 -> MaterialTheme.colorScheme.outline
                                item.averageScorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.success
                                item.averageScorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.primary
                                else -> extended.warning
                            }
                            Surface(
                                onClick = { onOpenTopicQuestions(item.topic.id) },
                                color = Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TopicIconBadge(
                                            iconKey = item.topic.iconKey,
                                            colorKeyOverride = item.categoryColorKey,
                                            size = 36.dp
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.topic.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = stringResource(
                                                    R.string.admin_dashboard_perf_meta,
                                                    item.totalPlays,
                                                    item.questionCount
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = if (item.totalPlays > 0) {
                                                stringResource(R.string.percent_format, item.averageScorePercent)
                                            } else {
                                                stringResource(R.string.explore_stat_empty_value)
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = barColor
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (item.averageScorePercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = barColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                            if (idx < topicStats.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }

        item(key = "recent_header") {
            Text(
                text = stringResource(R.string.admin_dashboard_recent_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (recentAttempts.isEmpty()) {
            item(key = "recent_empty") {
                CrudEmptyStateCard(message = stringResource(R.string.admin_dashboard_recent_empty))
            }
        } else {
            items(recentAttempts, key = { it.attempt.id }) { item ->
                val scoreBg = when {
                    item.attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.successContainer
                    item.attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.primaryContainer
                    else -> extended.warningContainer
                }
                val scoreFg = when {
                    item.attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.onSuccessContainer
                    item.attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> extended.onWarningContainer
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.username.take(1).uppercase(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.username,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.attempt.topicNameSnapshot} • ${formatDateTimeVi(item.attempt.playedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatBadgePill(
                            text = stringResource(R.string.percent_format, item.attempt.scorePercent),
                            containerColor = scoreBg,
                            contentColor = scoreFg
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
