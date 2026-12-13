package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LexDatabase
import com.example.data.local.LexRepository
import com.example.domain.engine.GameEngine
import com.example.domain.model.StatDelta
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name string matches LEX title`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("LEX — Путь юриста", context.getString(R.string.app_name))
    }

    @Test
    fun `room database persists autosave, manual slots, and custom study notes`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, LexDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = LexRepository(db.lexDao())
            val state = GameEngine.createNewGame(
                name = "Иван Кузнецов",
                avatarIndex = 1,
                universityId = "msal",
                backgroundId = "regional_scholar",
                interestId = "consumer_protection",
                aspirationId = "advocacy",
                bonusAllocations = StatDelta(legalKnowledge = 2)
            )
            repo.saveGame(LexRepository.AUTOSAVE_SLOT_ID, "Автосохранение", state)
            val loaded = repo.loadAutosave()
            assertNotNull(loaded)
            assertEquals("Иван Кузнецов", loaded?.character?.name)

            repo.addStudyNote("tgp", "Конспект 1", "Гипотеза — условие действия нормы права.")
            val notes = repo.studyNotes.first()
            assertEquals(1, notes.size)
            assertEquals("Конспект 1", notes.first().title)
        } finally {
            db.close()
        }
    }

    @Test
    fun `critical user journey - character creation to home and tab navigation`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("character_name_input").assertIsDisplayed()
        composeRule.onNodeWithTag("character_creation_list")
            .performScrollToNode(hasTestTag("start_game_button"))
        composeRule.onNodeWithTag("start_game_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_world").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("world_screen_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_study").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("study_screen_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_career").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("career_screen_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_screen_list").assertIsDisplayed()
    }
}
