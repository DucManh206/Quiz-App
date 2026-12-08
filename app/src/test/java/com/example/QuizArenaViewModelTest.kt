package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.crud.CrudDeleteRequest
import com.example.core.crud.CrudResult
import com.example.data.QuizRepository
import com.example.data.local.QuestionEntity
import com.example.data.local.QuizDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.TopicEntity
import com.example.ui.QuizArenaViewModel
import com.example.ui.state.AppScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.Normalizer

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuizArenaViewModelTest {

    private lateinit var database: QuizDatabase
    private lateinit var repository: QuizRepository
    private lateinit var sessionPrefs: FakeSessionPreferences

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, QuizDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = QuizRepository(database)
        sessionPrefs = FakeSessionPreferences()
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `seed initializes data and login persists session across viewmodel recreation`() = runBlocking {
        val vm1 = QuizArenaViewModel(repository, sessionPrefs, isDebugMode = false, shuffleQuestions = false)
        val readyState = withTimeout(10_000) { vm1.uiState.first { it.isReady } }

        assertEquals(4, readyState.users.size)
        assertEquals(6, readyState.topics.size)
        assertEquals(30, readyState.questions.size)
        assertEquals(AppScreen.Login, readyState.currentScreen)

        // quickLoginAs must be ignored when isDebugMode = false.
        vm1.quickLoginAs("admin", openAdminDirectly = true)
        assertNull(vm1.uiState.value.currentUser)

        vm1.onLoginUsernameChange("MinhAnh")
        vm1.onLoginPasswordChange("12345678")
        vm1.submitLogin()

        val afterLogin = withTimeout(10_000) { vm1.uiState.first { it.currentUser != null } }
        assertEquals(AppScreen.ListQuiz, afterLogin.currentScreen)
        assertEquals(afterLogin.currentUser?.id, sessionPrefs.getCurrentUserId())

        // Recreating ViewModel restores the saved user session.
        val vm2 = QuizArenaViewModel(repository, sessionPrefs, isDebugMode = false, shuffleQuestions = false)
        val restored = withTimeout(10_000) { vm2.uiState.first { it.isReady && it.currentUser != null } }
        assertEquals(afterLogin.currentUser?.id, restored.currentUser?.id)
        assertEquals(AppScreen.ListQuiz, restored.currentScreen)
    }

    @Test
    fun `confirmLogout clears transient session and admin state`() = runBlocking {
        val vm = QuizArenaViewModel(repository, sessionPrefs, isDebugMode = true, shuffleQuestions = false)
        withTimeout(10_000) { vm.uiState.first { it.isReady } }

        vm.quickLoginAs("admin", openAdminDirectly = true)
        withTimeout(10_000) { vm.uiState.first { it.currentScreen == AppScreen.AdminDashboard } }

        vm.openQuestionEditor()
        vm.openUserHistorySheet(2L)
        vm.onAdminTopicSearchChange("Toán")

        vm.confirmLogout()

        val state = vm.uiState.value
        assertNull(state.currentUser)
        assertNull(sessionPrefs.getCurrentUserId())
        assertEquals(AppScreen.Login, state.currentScreen)
        assertFalse(state.questionEditor.isOpen)
        assertNull(state.viewingUserHistoryId)
        assertEquals("", state.adminTopicSearch)
    }

    @Test
    fun `player cannot invoke admin actions or delete another user attempt`() = runBlocking {
        val vm = QuizArenaViewModel(repository, sessionPrefs, isDebugMode = true, shuffleQuestions = false)
        withTimeout(10_000) { vm.uiState.first { it.isReady } }

        vm.quickLoginAs("MinhAnh", openAdminDirectly = false)
        val playerState = withTimeout(10_000) { vm.uiState.first { it.currentUser != null } }
        assertEquals(AppScreen.ListQuiz, playerState.currentScreen)

        vm.openAdminSection(AppScreen.AdminDashboard)
        assertEquals(AppScreen.ListQuiz, vm.uiState.value.currentScreen)

        vm.openTopicEditor()
        assertFalse(vm.uiState.value.topicEditor.isOpen)

        val adminAttempt = vm.uiState.value.attempts.first { it.userId != vm.uiState.value.currentUser?.id }
        vm.requestDelete(CrudDeleteRequest.DeleteAttempt(adminAttempt.id))
        assertNull(vm.uiState.value.pendingDelete)
    }

    @Test
    fun `topic rejects Vietnamese diacritic duplicates and question rejects duplicate options`() = runBlocking {
        repository.ensureSeeded()

        val nfdVariant = Normalizer.normalize("địa lý", Normalizer.Form.NFD)
        val topicResult = repository.topics.create(TopicEntity(name = nfdVariant, iconKey = ""))
        assertTrue(topicResult is CrudResult.ValidationError)

        val firstTopicId = database.quizDao().getAllTopics().first().id
        val dupOptionResult = repository.questions.create(
            QuestionEntity(
                topicId = firstTopicId,
                content = "Câu hỏi test?",
                optionA = "Hà Nội",
                optionB = "hà nội",
                optionC = "Huế",
                optionD = "Đà Nẵng",
                correctIndex = 0
            )
        )
        assertTrue(dupOptionResult is CrudResult.ValidationError)
        assertNotNull(firstTopicId)
    }

    private class FakeSessionPreferences : SessionPreferences {
        private var currentUserId: Long? = null
        private var darkThemeOverride: Boolean? = null

        override fun getCurrentUserId(): Long? = currentUserId
        override fun setCurrentUserId(userId: Long?) {
            currentUserId = userId
        }
        override fun getDarkThemeOverride(): Boolean? = darkThemeOverride
        override fun setDarkThemeOverride(dark: Boolean?) {
            darkThemeOverride = dark
        }
    }
}
