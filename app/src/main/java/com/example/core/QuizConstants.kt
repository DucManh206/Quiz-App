package com.example.core

import kotlin.math.roundToInt

enum class PlayerRankTier {
    ROOKIE,
    SCHOLAR,
    MASTER,
    LEGEND
}

object QuizConstants {
    const val QUESTION_TIME_LIMIT_SECONDS = 20
    const val LOW_TIME_THRESHOLD_SECONDS = 5
    const val SCORE_HIGH_THRESHOLD = 80
    const val SCORE_PASS_THRESHOLD = 50

    const val FEATURED_TOPICS_LIMIT = 5
    const val PROFILE_RECENT_HISTORY_LIMIT = 5

    const val RANK_LEGEND_MIN_PLAYS = 5
    const val RANK_LEGEND_MIN_AVG = 85
    const val RANK_MASTER_MIN_AVG = 70
    const val RANK_SCHOLAR_MIN_AVG = 50

    fun calculateScorePercent(correctCount: Int, totalQuestions: Int): Int {
        if (totalQuestions <= 0) return 0
        return ((correctCount * 100.0) / totalQuestions).roundToInt().coerceIn(0, 100)
    }

    fun resolveRankTier(totalPlays: Int, avgScorePercent: Int): PlayerRankTier = when {
        totalPlays >= RANK_LEGEND_MIN_PLAYS && avgScorePercent >= RANK_LEGEND_MIN_AVG -> PlayerRankTier.LEGEND
        totalPlays > 0 && avgScorePercent >= RANK_MASTER_MIN_AVG -> PlayerRankTier.MASTER
        totalPlays > 0 && avgScorePercent >= RANK_SCHOLAR_MIN_AVG -> PlayerRankTier.SCHOLAR
        else -> PlayerRankTier.ROOKIE
    }
}
