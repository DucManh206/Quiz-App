package com.example

import com.example.core.QuizConstants
import com.example.data.local.QuestionEntity
import com.example.data.local.TopicEntity
import com.example.ui.logic.QuizPlayEngine
import com.example.ui.state.AnswerOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizPlayEngineTest {

    private val topic = TopicEntity(id = 1L, name = "Công nghệ", iconKey = "tech")
    private val q1 = QuestionEntity(
        id = 10L,
        topicId = 1L,
        content = "Q1",
        optionA = "A",
        optionB = "B",
        optionC = "C",
        optionD = "D",
        correctIndex = 1
    )
    private val q2 = QuestionEntity(
        id = 11L,
        topicId = 1L,
        content = "Q2",
        optionA = "1",
        optionB = "2",
        optionC = "3",
        optionD = "4",
        correctIndex = 0
    )

    @Test
    fun `calculateScorePercent rounds half-up cleanly`() {
        assertEquals(0, QuizConstants.calculateScorePercent(0, 0))
        assertEquals(67, QuizConstants.calculateScorePercent(2, 3))
        assertEquals(80, QuizConstants.calculateScorePercent(4, 5))
    }

    @Test
    fun `selecting option locks question and ignores subsequent ticks or selections`() {
        val start = QuizPlayEngine.createSession(topic, listOf(q1, q2), shuffleQuestions = false)
        val afterCorrect = QuizPlayEngine.selectOption(start, 1)

        assertTrue(afterCorrect.isLocked)
        assertEquals(1, afterCorrect.score)
        assertEquals(1, afterCorrect.records.size)
        assertEquals(AnswerOutcome.CORRECT, afterCorrect.records.first().outcome)

        // Subsequent tick or second click must be no-ops.
        val afterExtraTick = QuizPlayEngine.tickSecond(afterCorrect)
        val afterSecondClick = QuizPlayEngine.selectOption(afterExtraTick, 0)
        assertEquals(afterCorrect, afterSecondClick)
    }

    @Test
    fun `countdown reaching zero marks question timed out and advances cleanly`() {
        var state = QuizPlayEngine.createSession(topic, listOf(q1, q2), shuffleQuestions = false, remainingSeconds = 1)
        state = QuizPlayEngine.tickSecond(state)

        assertTrue(state.isTimedOut)
        assertTrue(state.isLocked)
        assertEquals(0, state.remainingSeconds)
        assertEquals(AnswerOutcome.TIMEOUT, state.records.single().outcome)

        val next = QuizPlayEngine.advanceQuestion(state)
        assertEquals(1, next.currentIndex)
        assertFalse(next.isLocked)
        assertEquals(QuizConstants.QUESTION_TIME_LIMIT_SECONDS, next.remainingSeconds)

        val finalState = QuizPlayEngine.selectOption(next, 0)
        val result = QuizPlayEngine.buildResult(finalState)
        assertEquals(1, result.correctCount)
        assertEquals(0, result.wrongCount)
        assertEquals(1, result.timeoutCount)
        assertEquals(50, result.scorePercent)
    }
}
