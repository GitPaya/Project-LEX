package com.example

import com.example.data.content.LegalCasesData
import com.example.data.content.LegalCurriculumData
import com.example.data.content.WorldAndEventsData
import com.example.data.local.GameSaveCodec
import com.example.domain.engine.GameEngine
import com.example.domain.engine.StudyMaterialParser
import com.example.domain.model.CaseOutcomeType
import com.example.domain.model.StatDelta
import com.example.domain.model.TimeSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * QA Test Suite covering Section 16 requirements:
 * - Game logic & stat bounds
 * - Separation of real mastery vs attendance
 * - Multi-stage legal case evaluation (settlement, court, revision)
 * - Save/Load JSON codec & negative corruption testing
 * - Legal content data integrity verification
 * - Custom study note offline quiz parser
 */
class LexGameEngineTest {

    @Test
    fun `character creation initializes valid stats, university, and starting finances`() {
        val state = GameEngine.createNewGame(
            name = "Анна Морозова",
            avatarIndex = 2,
            universityId = "msu",
            backgroundId = "regional_scholar",
            interestId = "legal_science",
            aspirationId = "judiciary",
            bonusAllocations = StatDelta(legalKnowledge = 4, logic = 4, analytics = 2, eloquence = 2)
        )
        assertTrue(state.isCreated)
        assertEquals("Анна Морозова", state.character.name)
        assertEquals("Юрфак МГУ", state.character.universityName)
        assertEquals(3, state.disciplines.size)
        assertTrue(state.stats.legalKnowledge >= 20)
        assertTrue(state.stats.money > 0)
        assertTrue("ach_first_step" in state.achievements)
    }

    @Test
    fun `real mastery does NOT grow from 0 percent comprehension even when lecture is attended`() {
        val initial = GameEngine.createNewGame(
            name = "Тест Студент",
            avatarIndex = 0,
            universityId = "msal",
            backgroundId = "regional_scholar",
            interestId = "consumer_protection",
            aspirationId = "advocacy",
            bonusAllocations = StatDelta()
        )
        val tgpLec = LegalCurriculumData.disciplines.first { it.id == "tgp" }.lessons.first()

        val zeroAccuracyResult = GameEngine.completeLesson(
            state = initial,
            lesson = tgpLec,
            correctAnswers = 0,
            totalQuestions = 2,
            missedTopics = listOf("Структура нормы права")
        )
        assertEquals(0, zeroAccuracyResult.accuracyPercent)
        assertEquals(0, zeroAccuracyResult.masteryGained)
        assertEquals(1, zeroAccuracyResult.updatedState.disciplines["tgp"]?.lecturesAttended)
        assertEquals(0, zeroAccuracyResult.updatedState.disciplines["tgp"]?.realMastery)
        assertTrue("Структура нормы права" in zeroAccuracyResult.updatedState.disciplines["tgp"]!!.weakTopics)

        val fullAccuracyResult = GameEngine.completeLesson(
            state = initial,
            lesson = tgpLec,
            correctAnswers = 2,
            totalQuestions = 2,
            missedTopics = emptyList()
        )
        assertEquals(100, fullAccuracyResult.accuracyPercent)
        assertTrue(fullAccuracyResult.masteryGained >= 25)
        assertTrue("legal_clinic" in fullAccuracyResult.updatedState.unlockedLocations)
    }

    @Test
    fun `failed exam allows retake and preserves highest grade`() {
        var state = GameEngine.createNewGame(
            name = "Пересдача Тест",
            avatarIndex = 1,
            universityId = "spbu",
            backgroundId = "tech_analyst",
            interestId = "court_rhetoric",
            aspirationId = "advocacy",
            bonusAllocations = StatDelta()
        )
        val exam = LegalCurriculumData.disciplines.first { it.id == "tgp" }.lessons.last()

        val failed = GameEngine.completeLesson(state, exam, 0, 3, listOf("Высшая сила Конституции"))
        assertEquals(2, failed.assignedGrade)
        assertFalse(exam.id in failed.updatedState.completedLessonIds)

        val retaken = GameEngine.completeLesson(failed.updatedState, exam, 3, 3, emptyList())
        assertEquals(5, retaken.assignedGrade)
        assertEquals(5, retaken.updatedState.disciplines["tgp"]?.examGrade)
        assertEquals(1, retaken.updatedState.disciplines["tgp"]?.retakesCount)
        assertTrue(exam.id in retaken.updatedState.completedLessonIds)
    }

    @Test
    fun `multi-stage smartphone consumer case rewards lawful pretrial settlement`() {
        val state = GameEngine.createNewGame(
            name = "Юрист Практик",
            avatarIndex = 0,
            universityId = "msal",
            backgroundId = "legal_dynasty",
            interestId = "consumer_protection",
            aspirationId = "advocacy",
            bonusAllocations = StatDelta(legalKnowledge = 4, eloquence = 4)
        )
        val smartphoneCase = LegalCasesData.cases.first { it.id == "case_smartphone_defect" }
        val result = GameEngine.completeLegalCase(
            state = state,
            legalCase = smartphoneCase,
            askedQuestionIds = setOf("c1_q1", "c1_q2"),
            markedCrucialDocIds = setOf("c1_doc1", "c1_doc2"),
            selectedLawIds = setOf("c1_law1", "c1_law2"),
            chosenStrategyId = "c1_strat_claim",
            chosenDebateId = "c1_deb_1"
        )
        assertEquals(CaseOutcomeType.EXCELLENT_SETTLEMENT, result.record.outcomeType)
        assertTrue(result.record.scorePercent >= 90)
        assertEquals(100, result.record.legalAccuracyPercent)
        assertEquals(smartphoneCase.rewardMoney, result.rewardMoney)
        assertTrue("ach_peacemaker" in result.updatedState.achievements)
    }

    @Test
    fun `time cycle advances slots, days, weeks and applies stipend and expenses`() {
        var state = GameEngine.createNewGame(
            name = "Хронос",
            avatarIndex = 0,
            universityId = "msal",
            backgroundId = "regional_scholar",
            interestId = "consumer_protection",
            aspirationId = "advocacy",
            bonusAllocations = StatDelta()
        )
        assertEquals(TimeSlot.MORNING, state.time.slot)
        state = GameEngine.advanceTimeSlot(state)
        assertEquals(TimeSlot.AFTERNOON, state.time.slot)
        state = GameEngine.advanceTimeSlot(state)
        assertEquals(TimeSlot.EVENING, state.time.slot)

        // Advance through 7 days to trigger new week stipend/rent
        repeat(7) {
            state = GameEngine.restAndSleep(state)
        }
        assertEquals(2, state.time.week)
        assertTrue(state.financeLog.any { it.title.contains("стипендии") })
        assertTrue(state.financeLog.any { it.title.contains("Бытовые расходы") })
    }

    @Test
    fun `negative test - corrupted and malformed JSON saves are rejected safely`() {
        assertTrue(GameSaveCodec.decodeGameState("").isFailure)
        assertTrue(GameSaveCodec.decodeGameState("not-json-at-all").isFailure)
        assertTrue(GameSaveCodec.decodeGameState("{\"schemaVersion\": 999}").isFailure)
        assertTrue(GameSaveCodec.decodeGameState("{\"time\":{\"week\":-5}}").isFailure)

        // Round-trip valid save succeeds and preserves data
        val valid = GameEngine.createNewGame(
            name = "Мария Петрова",
            avatarIndex = 3,
            universityId = "msu",
            backgroundId = "debate_captain",
            interestId = "court_rhetoric",
            aspirationId = "advocacy",
            bonusAllocations = StatDelta(eloquence = 4)
        )
        val json = GameSaveCodec.encodeGameState(valid)
        val restored = GameSaveCodec.decodeGameState(json).getOrNull()
        assertNotNull(restored)
        assertEquals("Мария Петрова", restored!!.character.name)
        assertEquals(valid.stats, restored.stats)
    }

    @Test
    fun `legal content integrity check - MVP thresholds and verified citations`() {
        assertTrue("Must have >= 5 locations", WorldAndEventsData.locations.size >= 5)
        assertTrue("Must have >= 3 disciplines", LegalCurriculumData.disciplines.size >= 3)
        assertTrue("Must have >= 10 events", WorldAndEventsData.events.size >= 10)
        assertTrue("Must have >= 3 multi-stage cases", LegalCasesData.cases.size >= 3)

        LegalCasesData.cases.forEach { c ->
            assertTrue("Case ${c.id} needs >=2 interview questions", c.interviewQuestions.size >= 2)
            assertTrue("Case ${c.id} needs >=2 documents", c.documents.size >= 2)
            assertTrue("Case ${c.id} needs applicable law", c.lawArticles.any { it.isApplicable })
            assertTrue("Case ${c.id} needs citations", c.realWorldCitations.isNotEmpty())
        }

        LegalCurriculumData.disciplines.forEach { d ->
            d.lessons.forEach { l ->
                l.questions.forEach { q ->
                    assertTrue(
                        "Question ${q.id} correctIndex out of range",
                        q.correctIndex in q.options.indices
                    )
                    assertTrue("Question ${q.id} missing citation", q.lawCitation.isNotBlank())
                }
            }
        }
    }

    @Test
    fun `offline study note parser generates valid quizzes from user notes`() {
        val raw = """
            Оферта — адресованное одному или нескольким лицам предложение заключить договор.
            Акцепт — полное и безоговорочное согласие лица принять оферту.
            Исковая давность — срок для защиты права по иску лица, право которого нарушено.
        """.trimIndent()

        val questions = StudyMaterialParser.generateQuestionsFromNote("Договоры", raw)
        assertEquals(3, questions.size)
        questions.forEach { q ->
            assertTrue(q.correctIndex in q.options.indices)
            assertEquals(q.expectedAnswer, q.options[q.correctIndex])
        }
    }
}
