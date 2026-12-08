package com.example.ui.logic

import com.example.core.QuizConstants
import com.example.data.local.QuestionEntity
import com.example.data.local.TopicEntity
import com.example.ui.state.AnswerOutcome
import com.example.ui.state.QuizAnswerRecord
import com.example.ui.state.QuizPlayState
import com.example.ui.state.QuizResultState
import com.example.ui.state.SaveResultStatus

object QuizPlayEngine {
    fun createSession(
        topic: TopicEntity,
        questions: List<QuestionEntity>,
        shuffleQuestions: Boolean = true,
        startIndex: Int = 0,
        remainingSeconds: Int = QuizConstants.QUESTION_TIME_LIMIT_SECONDS,
        preScore: Int = 0
    ): QuizPlayState {
        val orderedQuestions = if (shuffleQuestions && startIndex == 0) questions.shuffled() else questions
        val safeIndex = startIndex.coerceIn(0, orderedQuestions.lastIndex)
        val safePreScore = preScore.coerceIn(0, safeIndex)
        val preRecords = if (safeIndex > 0) {
            orderedQuestions.take(safeIndex).mapIndexed { idx, question ->
                val isRight = idx < safePreScore
                QuizAnswerRecord(
                    question = question,
                    selectedIndex = if (isRight) question.correctIndex else (question.correctIndex + 1) % 4,
                    outcome = if (isRight) AnswerOutcome.CORRECT else AnswerOutcome.WRONG
                )
            }
        } else {
            emptyList()
        }

        return QuizPlayState(
            topicId = topic.id,
            topicName = topic.name,
            topicIconKey = topic.iconKey,
            questions = orderedQuestions,
            currentIndex = safeIndex,
            score = safePreScore,
            remainingSeconds = remainingSeconds.coerceIn(1, QuizConstants.QUESTION_TIME_LIMIT_SECONDS),
            selectedOptionIndex = null,
            isTimedOut = false,
            isPaused = false,
            records = preRecords
        )
    }

    fun tickSecond(state: QuizPlayState): QuizPlayState {
        if (state.isPaused || state.isLocked) return state
        val nextSeconds = (state.remainingSeconds - 1).coerceAtLeast(0)
        if (nextSeconds > 0) {
            return state.copy(remainingSeconds = nextSeconds)
        }
        val currentQuestion = state.currentQuestion
        val updatedRecords = if (currentQuestion != null) {
            state.records + QuizAnswerRecord(
                question = currentQuestion,
                selectedIndex = null,
                outcome = AnswerOutcome.TIMEOUT
            )
        } else {
            state.records
        }
        return state.copy(
            remainingSeconds = 0,
            isTimedOut = true,
            records = updatedRecords
        )
    }

    fun selectOption(state: QuizPlayState, optionIndex: Int): QuizPlayState {
        if (state.isLocked || optionIndex !in 0..3) return state
        val question = state.currentQuestion ?: return state
        val isCorrect = optionIndex == question.correctIndex
        val record = QuizAnswerRecord(
            question = question,
            selectedIndex = optionIndex,
            outcome = if (isCorrect) AnswerOutcome.CORRECT else AnswerOutcome.WRONG
        )
        return state.copy(
            selectedOptionIndex = optionIndex,
            score = if (isCorrect) state.score + 1 else state.score,
            records = state.records + record
        )
    }

    fun advanceQuestion(state: QuizPlayState): QuizPlayState {
        if (!state.isLocked || state.isLastQuestion) return state
        return state.copy(
            currentIndex = state.currentIndex + 1,
            remainingSeconds = QuizConstants.QUESTION_TIME_LIMIT_SECONDS,
            selectedOptionIndex = null,
            isTimedOut = false,
            isPaused = false
        )
    }

    fun buildResult(state: QuizPlayState): QuizResultState {
        val total = state.questions.size
        val correct = state.records.count { it.outcome == AnswerOutcome.CORRECT }
        val wrong = state.records.count { it.outcome == AnswerOutcome.WRONG }
        val timeout = state.records.count { it.outcome == AnswerOutcome.TIMEOUT }
        return QuizResultState(
            topicId = state.topicId,
            topicName = state.topicName,
            topicIconKey = state.topicIconKey,
            correctCount = correct,
            wrongCount = wrong,
            timeoutCount = timeout,
            totalQuestions = total,
            scorePercent = QuizConstants.calculateScorePercent(correct, total),
            records = state.records,
            saveStatus = SaveResultStatus.SAVING
        )
    }
}
