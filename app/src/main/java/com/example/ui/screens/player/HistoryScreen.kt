package com.example.ui.screens.player

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.QuizConstants
import com.example.data.local.QuizAttemptEntity
import com.example.ui.components.StatBadgePill
import com.example.ui.components.formatDateTimeVi
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaTheme
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(
    attempts: List<QuizAttemptEntity>,
    onBackToHome: () -> Unit,
    onRequestDeleteAll: () -> Unit,
    onRequestDeleteAttempt: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToHome() }

    val extended = QuizArenaTheme.extended
    val totalPlays = attempts.size
    val avgPercent = if (attempts.isNotEmpty()) {
        attempts.map { it.scorePercent }.average().roundToInt()
    } else 0
    val maxPercent = attempts.maxOfOrNull { it.scorePercent } ?: 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "history_topbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBackToHome,
                    modifier = Modifier.testTag("history_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại trang chủ",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Trang chủ", style = MaterialTheme.typography.titleSmall)
                }
                if (attempts.isNotEmpty()) {
                    TextButton(
                        onClick = onRequestDeleteAll,
                        modifier = Modifier.testTag("history_delete_all_button")
                    ) {
                        Text(
                            text = "Xóa tất cả",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item(key = "history_heading") {
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = "Lịch sử làm bài",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Theo dõi kết quả của tài khoản này.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "history_stats") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HistoryStatCol(label = "Lượt chơi", value = "$totalPlays")
                    HistoryStatCol(label = "Trung bình", value = "$avgPercent%")
                    HistoryStatCol(label = "Cao nhất", value = "$maxPercent%")
                }
            }
        }

        if (attempts.isEmpty()) {
            item(key = "history_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .testTag("history_empty_state"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HourglassEmpty,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Bạn chưa có kết quả nào.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Hoàn thành một chủ đề để lưu điểm số của bạn.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onBackToHome,
                            modifier = Modifier.testTag("history_choose_topic_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Chọn chủ đề")
                        }
                    }
                }
            }
        } else {
            items(attempts, key = { it.id }) { attempt ->
                val badgeContainer = when {
                    attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.successContainer
                    attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.primaryContainer
                    else -> extended.warningContainer
                }
                val badgeContent = when {
                    attempt.scorePercent >= QuizConstants.SCORE_HIGH_THRESHOLD -> extended.onSuccessContainer
                    attempt.scorePercent >= QuizConstants.SCORE_PASS_THRESHOLD -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> extended.onWarningContainer
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_item_${attempt.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.topicNameSnapshot,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = formatDateTimeVi(attempt.playedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${attempt.correctCount}/${attempt.totalQuestions} câu đúng",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        StatBadgePill(
                            text = "${attempt.scorePercent}%",
                            containerColor = badgeContainer,
                            contentColor = badgeContent
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(
                            onClick = { onRequestDeleteAttempt(attempt.id) },
                            modifier = Modifier.testTag("history_delete_${attempt.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Xóa kết quả",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryStatCol(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
