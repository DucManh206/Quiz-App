package com.example.ui.screens.admin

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.QuizConstants
import com.example.core.TextNormalizer
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.ui.components.RoleBadge
import com.example.ui.components.RoundedSearchBar
import com.example.ui.components.StatBadgePill
import com.example.ui.components.crud.CrudEmptyStateCard
import com.example.ui.components.crud.CrudItemActionButtons
import com.example.ui.components.formatDateTimeVi
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.QuizArenaTheme

@Composable
fun AdminUserListScreen(
    state: QuizArenaUiState,
    onSearchChange: (String) -> Unit,
    onRoleFilterChange: (String?) -> Unit,
    onViewUserHistory: (Long) -> Unit,
    onRequestDeleteUser: (UserEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredUsers = remember(state.usersWithStats, state.adminUserSearch, state.adminUserRoleFilter) {
        val q = TextNormalizer.normalizeKey(state.adminUserSearch)
        state.usersWithStats.filter { item ->
            val roleMatch = state.adminUserRoleFilter == null || item.user.role == state.adminUserRoleFilter
            val nameMatch = q.isEmpty() || TextNormalizer.normalizeKey(item.user.username).contains(q)
            roleMatch && nameMatch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "user_search") {
            RoundedSearchBar(
                query = state.adminUserSearch,
                placeholder = "Tìm kiếm theo tên đăng nhập…",
                onQueryChange = onSearchChange,
                testTag = "admin_user_search"
            )
        }

        item(key = "user_role_filters") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.adminUserRoleFilter == null,
                    onClick = { onRoleFilterChange(null) },
                    label = { Text("Tất cả") },
                    modifier = Modifier.testTag("admin_user_filter_all")
                )
                FilterChip(
                    selected = state.adminUserRoleFilter == UserRole.ADMIN,
                    onClick = { onRoleFilterChange(UserRole.ADMIN) },
                    label = { Text("Admin") },
                    modifier = Modifier.testTag("admin_user_filter_admin")
                )
                FilterChip(
                    selected = state.adminUserRoleFilter == UserRole.PLAYER,
                    onClick = { onRoleFilterChange(UserRole.PLAYER) },
                    label = { Text("Người chơi") },
                    modifier = Modifier.testTag("admin_user_filter_player")
                )
            }
        }

        if (filteredUsers.isEmpty()) {
            item(key = "user_empty") {
                CrudEmptyStateCard(message = "Không có người dùng nào phù hợp.")
            }
        } else {
            items(filteredUsers, key = { it.user.id }) { item ->
                val isAdmin = item.user.role == UserRole.ADMIN
                val isSelf = item.user.id == state.currentUser?.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_card_${item.user.username}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isAdmin) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.user.username.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isAdmin) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.user.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    RoleBadge(isAdmin = isAdmin)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${item.attemptCount} lượt chơi • Điểm TB: ${item.averageScorePercent}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { onViewUserHistory(item.user.id) },
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("admin_view_history_${item.user.username}"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp)
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Xem kết quả", style = MaterialTheme.typography.labelMedium)
                            }

                            CrudItemActionButtons(
                                onDelete = { onRequestDeleteUser(item.user) },
                                deleteContentDescription = "Xóa tài khoản",
                                deleteEnabled = !isSelf,
                                disabledDeleteHint = "Tài khoản hiện tại",
                                deleteTestTag = "admin_delete_user_${item.user.username}"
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
fun AdminUserHistorySheet(
    user: UserEntity?,
    attempts: List<QuizAttemptEntity>,
    onDismiss: () -> Unit,
    onDeleteAttempt: (Long) -> Unit
) {
    if (user == null) return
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
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Kết quả của ${user.username}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${attempts.size} lượt làm bài đã lưu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RoleBadge(isAdmin = user.role == UserRole.ADMIN)
            }

            Spacer(Modifier.height(14.dp))

            if (attempts.isEmpty()) {
                Text(
                    text = "Người dùng này chưa có lượt làm bài nào.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(attempts, key = { it.id }) { attempt ->
                        val bg = if (attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD) extended.successContainer
                        else MaterialTheme.colorScheme.primaryContainer
                        val fg = if (attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD) extended.onSuccessContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = attempt.topicNameSnapshot,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${attempt.correctCount}/${attempt.totalQuestions} câu đúng • ${formatDateTimeVi(attempt.playedAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatBadgePill(
                                    text = "${attempt.scorePercent}%",
                                    containerColor = bg,
                                    contentColor = fg
                                )
                                IconButton(
                                    onClick = { onDeleteAttempt(attempt.id) },
                                    modifier = Modifier.testTag("admin_user_attempt_delete_${attempt.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Xóa lượt làm bài",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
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
