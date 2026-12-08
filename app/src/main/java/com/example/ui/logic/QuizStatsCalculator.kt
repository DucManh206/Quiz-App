package com.example.ui.logic

import com.example.ui.state.QuizArenaUiState
import com.example.ui.state.RecentAttemptItem
import com.example.ui.state.TopicWithStats
import com.example.ui.state.UserWithStats
import kotlin.math.roundToInt

object QuizStatsCalculator {
    private const val RECENT_ATTEMPTS_LIMIT = 4

    fun applyTo(state: QuizArenaUiState): QuizArenaUiState {
        val questionsByTopic = state.questions.groupBy { it.topicId }
        val attemptsByTopic = state.attempts.groupBy { it.topicId }
        val attemptsByUser = state.attempts.groupBy { it.userId }
        val usersById = state.users.associateBy { it.id }
        val currentUid = state.currentUser?.id

        val topicsWithStats = state.topics.map { topic ->
            val topicQuestions = questionsByTopic[topic.id].orEmpty()
            val topicAttempts = attemptsByTopic[topic.id].orEmpty()
            val userBest = if (currentUid != null) {
                topicAttempts.filter { it.userId == currentUid }.maxOfOrNull { it.scorePercent }
            } else {
                null
            }
            val avg = if (topicAttempts.isNotEmpty()) {
                topicAttempts.map { it.scorePercent }.average().roundToInt()
            } else {
                0
            }
            TopicWithStats(
                topic = topic,
                questionCount = topicQuestions.size,
                bestScorePercent = userBest,
                totalPlays = topicAttempts.size,
                averageScorePercent = avg
            )
        }

        val currentUserAttempts = if (state.forceEmptyHistoryPreview || currentUid == null) {
            emptyList()
        } else {
            attemptsByUser[currentUid].orEmpty().sortedByDescending { it.playedAt }
        }

        val usersWithStats = state.users.map { user ->
            val userAttempts = attemptsByUser[user.id].orEmpty()
            val avg = if (userAttempts.isNotEmpty()) {
                userAttempts.map { it.scorePercent }.average().roundToInt()
            } else {
                0
            }
            UserWithStats(
                user = user,
                attemptCount = userAttempts.size,
                averageScorePercent = avg
            )
        }

        val recentAttempts = state.attempts
            .sortedByDescending { it.playedAt }
            .take(RECENT_ATTEMPTS_LIMIT)
            .map { attempt ->
                RecentAttemptItem(
                    attempt = attempt,
                    username = usersById[attempt.userId]?.username ?: "Ẩn danh"
                )
            }

        return state.copy(
            topicsWithStats = topicsWithStats,
            currentUserAttempts = currentUserAttempts,
            usersWithStats = usersWithStats,
            recentAttempts = recentAttempts
        )
    }
}
