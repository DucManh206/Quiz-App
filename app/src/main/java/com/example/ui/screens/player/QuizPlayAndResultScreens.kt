package com.example.ui.screens.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizAttemptEntity
import com.example.ui.components.StatBadgePill
import com.example.ui.components.formatDateTimeVi
import com.example.ui.state.AnswerOutcome
import com.example.ui.state.QuizAnswerRecord
import com.example.ui.state.QuizPlayState
import com.example.ui.state.QuizResultState
import com.example.ui.state.SaveResultStatus
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaTheme
import kotlin.math.roundToInt

@Composable
fun QuizPlayScreen(
    playState: QuizPlayState,
    onRequestExit: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onRequestExit() }

    val extended = QuizArenaTheme.extended
    val question = playState.currentQuestion
    val isLowTime = playState.remainingSeconds <= 5 && !playState.isLocked
    val timerColor by animateColorAsState(
        targetValue = if (isLowTime) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        label = "timerColor"
    )
    val timerProgress by animateFloatAsState(
        targetValue = (playState.remainingSeconds / 20f).coerceIn(0f, 1f),
        label = "timerProgress"
    )
    val questionProgress = if (playState.totalQuestions > 0) {
        (playState.currentIndex + 1).toFloat() / playState.totalQuestions.toFloat()
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onRequestExit,
                modifier = Modifier.testTag("quiz_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Quay lại", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = playState.topicName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress & Score
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Câu ${playState.currentIndex + 1}/${playState.totalQuestions}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    StatBadgePill(
                        text = "Điểm: ${playState.score}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                LinearProgressIndicator(
                    progress = { questionProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // 20s Countdown Timer Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_timer_card"),
                shape = RoundedCornerShape(16.dp),
                color = if (isLowTime) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isLowTime) 1.5.dp else 1.dp,
                    color = if (isLowTime) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = "Thời gian còn lại",
                                tint = timerColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Thời gian còn lại",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isLowTime) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        Text(
                            text = "${playState.remainingSeconds}s",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = timerColor,
                            modifier = Modifier.testTag("quiz_timer_seconds")
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = timerColor,
                        trackColor = if (isLowTime) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                }
            }

            // Question Card
            if (question != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "CÂU HỎI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = question.content,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 4 Answer Option Cards
                val labels = listOf("A", "B", "C", "D")
                val options = question.options()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEachIndexed { idx, optionText ->
                        val isCorrectOption = idx == question.correctIndex
                        val isSelected = idx == playState.selectedOptionIndex
                        val locked = playState.isLocked

                        val containerColor = when {
                            !locked -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> extended.successContainer
                            isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                        val contentColor = when {
                            !locked -> MaterialTheme.colorScheme.onSurface
                            isCorrectOption -> extended.onSuccessContainer
                            isSelected && !isCorrectOption -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val borderColor = when {
                            !locked -> MaterialTheme.colorScheme.outlineVariant
                            isCorrectOption -> extended.success
                            isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                            else -> Color.Transparent
                        }

                        Card(
                            onClick = { if (!locked) onSelectOption(idx) },
                            enabled = !locked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = containerColor,
                                disabledContainerColor = containerColor
                            ),
                            border = BorderStroke(if (locked && (isCorrectOption || isSelected)) 1.5.dp else 1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                !locked -> MaterialTheme.colorScheme.primaryContainer
                                                isCorrectOption -> extended.success
                                                isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${labels[idx]}.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            !locked -> MaterialTheme.colorScheme.onPrimaryContainer
                                            isCorrectOption -> extended.onSuccess
                                            isSelected && !isCorrectOption -> MaterialTheme.colorScheme.onError
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (locked && isCorrectOption) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = contentColor,
                                    modifier = Modifier.weight(1f)
                                )
                                if (locked && isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Đáp án đúng",
                                        tint = extended.success,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (locked && isSelected && !isCorrectOption) {
                                    Icon(
                                        imageVector = Icons.Rounded.Cancel,
                                        contentDescription = "Đáp án sai",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Immediate feedback card
                AnimatedVisibility(visible = playState.isLocked) {
                    val isRight = playState.selectedOptionIndex == question.correctIndex
                    val isTimeout = playState.isTimedOut
                    val fbContainer = when {
                        isRight -> extended.successContainer
                        isTimeout -> extended.warningContainer
                        else -> MaterialTheme.colorScheme.errorContainer
                    }
                    val fbContent = when {
                        isRight -> extended.onSuccessContainer
                        isTimeout -> extended.onWarningContainer
                        else -> MaterialTheme.colorScheme.onErrorContainer
                    }
                    val fbIcon = when {
                        isRight -> Icons.Rounded.CheckCircle
                        isTimeout -> Icons.Rounded.AccessTime
                        else -> Icons.Rounded.Cancel
                    }
                    val fbText = when {
                        isRight -> "Chính xác! Bạn được cộng 1 điểm."
                        isTimeout -> "Hết giờ! Đáp án đúng: ${question.correctAnswerText()}"
                        else -> "Chưa chính xác. Đáp án đúng: ${question.correctAnswerText()}"
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_feedback_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = fbContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = fbIcon,
                                contentDescription = null,
                                tint = fbContent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = fbText,
                                style = MaterialTheme.typography.titleSmall,
                                color = fbContent
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Bottom Next / Result button
        Button(
            onClick = onNext,
            enabled = playState.isLocked,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
                .height(54.dp)
                .testTag("quiz_next_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (playState.isLastQuestion) "Xem kết quả" else "Câu tiếp theo",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun QuizResultScreen(
    result: QuizResultState?,
    onBack: () -> Unit,
    onRetrySave: () -> Unit,
    onPlayAgain: (Long) -> Unit,
    onOpenHistory: () -> Unit,
    onChooseAnotherTopic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val extended = QuizArenaTheme.extended
    if (result == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Chưa có dữ liệu kết quả.")
        }
        return
    }

    val praiseText = when {
        result.scorePercent >= 80 -> "Xuất sắc!"
        result.scorePercent >= 50 -> "Làm tốt lắm!"
        else -> "Hãy thử lại nhé!"
    }
    val scoreColor = when {
        result.scorePercent >= 80 -> extended.success
        result.scorePercent >= 50 -> MaterialTheme.colorScheme.primary
        else -> extended.warning
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        item(key = "result_topbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("result_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Quay lại",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Quay lại", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = result.topicName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
        }

        // Summary Trophy Card
        item(key = "result_summary") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(scoreColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Hoàn thành",
                            tint = scoreColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "HOÀN THÀNH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = result.topicName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${result.scorePercent}%",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = scoreColor
                    )
                    Text(
                        text = "${result.correctCount}/${result.totalQuestions} điểm",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (result.scorePercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = scoreColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = praiseText,
                        style = MaterialTheme.typography.titleLarge,
                        color = scoreColor
                    )
                }
            }
        }

        // 3 Stat Cards Row
        item(key = "result_stats_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ResultMiniStatCard(
                    label = "Đúng",
                    value = "${result.correctCount}",
                    containerColor = extended.successContainer,
                    contentColor = extended.onSuccessContainer,
                    modifier = Modifier.weight(1f)
                )
                ResultMiniStatCard(
                    label = "Sai",
                    value = "${result.wrongCount}",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
                ResultMiniStatCard(
                    label = "Hết giờ",
                    value = "${result.timeoutCount}",
                    containerColor = extended.warningContainer,
                    contentColor = extended.onWarningContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Save status card
        item(key = "result_save_status") {
            when (result.saveStatus) {
                SaveResultStatus.SAVING -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Đang lưu kết quả…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                SaveResultStatus.SAVED -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = extended.successContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = extended.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Đã lưu vào lịch sử làm bài.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onSuccessContainer
                            )
                        }
                    }
                }
                SaveResultStatus.ERROR -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_save_error_banner"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Lỗi lưu kết quả",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Chưa lưu được kết quả.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            TextButton(
                                onClick = onRetrySave,
                                modifier = Modifier.testTag("result_retry_save_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Thử lưu lại", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // 3 Vertical Action Buttons
        item(key = "result_actions") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onPlayAgain(result.topicId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_play_again_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Chơi lại", style = MaterialTheme.typography.labelLarge)
                }
                FilledTonalButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_open_history_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Xem lịch sử", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onChooseAnotherTopic,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_choose_other_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Chọn chủ đề khác", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Review answers section
        item(key = "review_header") {
            Text(
                text = "Xem lại đáp án",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        itemsIndexed(result.records, key = { index, rec -> "${rec.question.id}_$index" }) { index, rec ->
            AnswerReviewCard(index = index + 1, record = rec)
        }
    }
}

@Composable
private fun ResultMiniStatCard(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun AnswerReviewCard(
    index: Int,
    record: QuizAnswerRecord
) {
    val extended = QuizArenaTheme.extended
    val (statusIcon, statusTint) = when (record.outcome) {
        AnswerOutcome.CORRECT -> Icons.Rounded.CheckCircle to extended.success
        AnswerOutcome.WRONG -> Icons.Rounded.Cancel to MaterialTheme.colorScheme.error
        AnswerOutcome.TIMEOUT -> Icons.Rounded.AccessTime to extended.warning
    }
    val selectedText = if (record.selectedIndex == null) {
        "Hết giờ"
    } else {
        record.question.options().getOrElse(record.selectedIndex) { "—" }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = statusTint,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Câu $index: ${record.question.content}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (record.selectedIndex == null) "Trạng thái: Hết giờ" else "Bạn chọn: $selectedText",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusTint
                )
                Text(
                    text = "Đáp án đúng: ${record.question.correctAnswerText()}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = extended.success
                )
            }
        }
    }
}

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
        // Top bar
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

        // Heading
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

        // 3-Column Stats Summary Card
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
                    attempt.scorePercent >= 80 -> extended.successContainer
                    attempt.scorePercent >= 50 -> MaterialTheme.colorScheme.primaryContainer
                    else -> extended.warningContainer
                }
                val badgeContent = when {
                    attempt.scorePercent >= 80 -> extended.onSuccessContainer
                    attempt.scorePercent >= 50 -> MaterialTheme.colorScheme.onPrimaryContainer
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
