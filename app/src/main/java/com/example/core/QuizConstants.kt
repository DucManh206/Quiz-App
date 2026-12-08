package com.example.core

import kotlin.math.roundToInt

object QuizConstants {
    const val QUESTION_TIME_LIMIT_SECONDS = 20
    const val LOW_TIME_THRESHOLD_SECONDS = 5
    const val SCORE_HIGH_THRESHOLD = 80
    const val SCORE_PASS_THRESHOLD = 50

    fun calculateScorePercent(correctCount: Int, totalQuestions: Int): Int {
        if (totalQuestions <= 0) return 0
        return ((correctCount * 100.0) / totalQuestions).roundToInt().coerceIn(0, 100)
    }
}
