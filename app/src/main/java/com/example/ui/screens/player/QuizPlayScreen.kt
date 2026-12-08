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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.core.QuizConstants
import com.example.ui.components.StatBadgePill
import com.example.ui.state.QuizPlayState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.QuizArenaTheme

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
    val isLowTime = playState.remainingSeconds <= QuizConstants.LOW_TIME_THRESHOLD_SECONDS && !playState.isLocked
    val timerColor by animateColorAsState(
        targetValue = if (isLowTime) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        label = "timerColor"
    )
    val timerProgress by animateFloatAsState(
        targetValue = (playState.remainingSeconds / QuizConstants.QUESTION_TIME_LIMIT_SECONDS.toFloat()).coerceIn(0f, 1f),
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

        if (question == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Không có dữ liệu câu hỏi cho lượt chơi này.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = onRequestExit) {
                        Text("Quay lại")
                    }
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
            Spacer(Modifier.height(8.dp))
        }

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
