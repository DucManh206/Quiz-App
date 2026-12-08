package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.QuizConstants
import com.example.ui.components.RoleBadge
import com.example.ui.components.StatBadgePill
import com.example.ui.components.TopicIconBadge
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.formatDateTimeVi
import com.example.ui.state.AppScreen
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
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
        Triple(AppScreen.AdminTopics, Icons.Rounded.Category, Icons.Outlined.Category),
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
                                contentDescription = "Quay về chế độ chơi",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Chế độ chơi", style = MaterialTheme.typography.labelLarge)
                        }

                        Text(
                            text = currentScreen.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        RoleBadge(isAdmin = true)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                navItems.forEach { (screen, selectedIcon, unselectedIcon) ->
                    val selected = currentScreen == screen
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectAdminTab(screen) },
                        modifier = Modifier.testTag("admin_tab_${screen.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = screen.label
                            )
                        },
                        label = {
                            Text(
                                text = screen.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        },
        floatingActionButton = floatingActionButton,
        content = content
    )
}

@Composable
fun AdminDashboardScreen(
    state: QuizArenaUiState,
    onQuickAddTopic: () -> Unit,
    onQuickAddQuestion: () -> Unit,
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "kpi_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = "Chủ đề",
                        value = "${state.topics.size}",
                        icon = Icons.Rounded.Category,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Câu hỏi",
                        value = "${state.questions.size}",
                        icon = Icons.Rounded.Quiz,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AdminKpiCard(
                        title = "Người dùng",
                        value = "${state.users.size}",
                        icon = Icons.Rounded.Group,
                        accentColor = extended.success,
                        containerColor = extended.successContainer.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Lượt chơi",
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
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Thêm chủ đề", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onQuickAddQuestion,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_quick_add_question"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Thêm câu hỏi", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }

        item(key = "perf_header") {
            Text(
                text = "Hiệu suất theo chủ đề",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (topicStats.isEmpty()) {
            item(key = "perf_empty") {
                CrudEmptyStateCard(message = "Chưa có chủ đề nào để thống kê.")
            }
        } else {
            item(key = "perf_card") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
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
                                        TopicIconBadge(iconKey = item.topic.iconKey, size = 34.dp)
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.topic.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.totalPlays} lượt chơi • ${item.questionCount} câu hỏi",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = if (item.totalPlays > 0) "${item.averageScorePercent}%" else "—",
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
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                            if (idx < topicStats.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        }

        item(key = "recent_header") {
            Text(
                text = "Lượt chơi gần đây",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (recentAttempts.isEmpty()) {
            item(key = "recent_empty") {
                CrudEmptyStateCard(message = "Chưa có lượt chơi nào gần đây.")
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
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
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
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.username,
                                style = MaterialTheme.typography.titleSmall,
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
                            text = "${item.attempt.scorePercent}%",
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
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
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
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
