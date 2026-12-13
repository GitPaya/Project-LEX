package com.example.domain.engine

import com.example.data.content.LegalCasesData
import com.example.data.content.LegalCurriculumData
import com.example.data.content.WorldAndEventsData
import com.example.data.local.UserStudyQuestion
import com.example.domain.model.CaseOutcomeRecord
import com.example.domain.model.CaseOutcomeType
import com.example.domain.model.CharacterProfile
import com.example.domain.model.ChronicleEntry
import com.example.domain.model.DisciplineProgress
import com.example.domain.model.EventChoice
import com.example.domain.model.FinanceRecord
import com.example.domain.model.GameEvent
import com.example.domain.model.GameState
import com.example.domain.model.GameTime
import com.example.domain.model.InboxMessage
import com.example.domain.model.LegalCase
import com.example.domain.model.LessonKind
import com.example.domain.model.LessonSession
import com.example.domain.model.NpcCharacter
import com.example.domain.model.NpcDialogueChoice
import com.example.domain.model.PlayerStats
import com.example.domain.model.StatDelta
import com.example.domain.model.TimeSlot
import kotlin.math.roundToInt

/**
 * Pure deterministic game engine for LEX — Путь юриста.
 * Separates simulation rules from UI and persistence for strict testability.
 */
object GameEngine {

    const val WEEKLY_DORM_EXPENSE = 1800

    fun createNewGame(
        name: String,
        avatarIndex: Int,
        universityId: String,
        backgroundId: String,
        interestId: String,
        aspirationId: String,
        bonusAllocations: StatDelta,
        isDarkTheme: Boolean = false
    ): GameState {
        val uni = WorldAndEventsData.universities.firstOrNull { it.id == universityId }
            ?: WorldAndEventsData.universities.first()
        val bg = WorldAndEventsData.backgrounds.firstOrNull { it.id == backgroundId }
            ?: WorldAndEventsData.backgrounds.first()
        val interest = WorldAndEventsData.interests.firstOrNull { it.id == interestId }
            ?: WorldAndEventsData.interests.first()
        val aspiration = WorldAndEventsData.aspirations.firstOrNull { it.id == aspirationId }
            ?: WorldAndEventsData.aspirations.first()

        val cleanName = name.trim().ifBlank { "Алексей Смирнов" }

        var stats = PlayerStats(money = 0)
        stats = applyDelta(stats, uni.statBonus)
        stats = applyDelta(stats, bg.statBonus)
        stats = applyDelta(stats, interest.statBonus)
        stats = applyDelta(stats, bonusAllocations)

        val initialDisciplines = LegalCurriculumData.disciplines.associate { d ->
            d.id to DisciplineProgress(disciplineId = d.id)
        }
        val initialRelations = WorldAndEventsData.npcs.associate { npc ->
            npc.id to 25
        }

        val welcomeMessages = listOf(
            InboxMessage(
                id = "msg_dean_welcome",
                senderName = "Деканат юридического факультета",
                senderRole = uni.shortName,
                subject = "Добро пожаловать на 1 курс!",
                body = "Уважаемый(ая) $cleanName! Вы зачислены на направление «${uni.programName}». В первом семестре вас ждут три ключевые дисциплины (ТГП, Римское право, Юридическая риторика), работа в библиотеке и стажировка в Юридической клинике.",
                day = 1,
                isRead = false
            ),
            InboxMessage(
                id = "msg_marina_welcome",
                senderName = "Марина Ковалёва",
                senderRole = "Староста группы 101-Ю",
                subject = "Учебный чат и первые пары",
                body = "Привет! Рада видеть в нашей группе. Советую заглянуть на первую лекцию по ТГП и познакомиться с куратором клиники — практика здесь очень ценится!",
                day = 1,
                isRead = false
            )
        )

        val initialChronicle = listOf(
            ChronicleEntry(
                id = "chr_start",
                day = 1,
                week = 1,
                title = "Зачисление на юридический факультет",
                description = "Поступление в ${uni.shortName} (${uni.programName}). Выбранный ориентир: ${aspiration.title}.",
                category = "career"
            )
        )

        val initialFinance = listOf(
            FinanceRecord(
                id = "fin_start",
                day = 1,
                title = "Стартовые сбережения (${bg.title})",
                amount = stats.money
            )
        )

        val rawState = GameState(
            isCreated = true,
            isDarkTheme = isDarkTheme,
            character = CharacterProfile(
                name = cleanName,
                avatarIndex = avatarIndex.coerceIn(0, 5),
                universityId = uni.id,
                universityName = uni.shortName,
                programName = uni.programName,
                backgroundId = bg.id,
                backgroundTitle = bg.title,
                interestId = interest.id,
                interestTitle = interest.title,
                aspirationId = aspiration.id,
                aspirationTitle = aspiration.title,
                bio = "${bg.bioSnippet} Интерес: ${interest.title}. Мечта: ${aspiration.title}."
            ),
            stats = stats,
            time = GameTime(semester = 1, week = 1, dayOfWeek = 1, totalDay = 1, slot = TimeSlot.MORNING),
            disciplines = initialDisciplines,
            npcRelations = initialRelations,
            achievements = listOf("ach_first_step"),
            chronicle = initialChronicle,
            financeLog = initialFinance,
            inboxMessages = welcomeMessages
        )

        return evaluateUnlocksAndMilestones(rawState)
    }

    fun applyDelta(stats: PlayerStats, delta: StatDelta): PlayerStats {
        return stats.copy(
            legalKnowledge = (stats.legalKnowledge + delta.legalKnowledge).coerceIn(0, 100),
            logic = (stats.logic + delta.logic).coerceIn(0, 100),
            analytics = (stats.analytics + delta.analytics).coerceIn(0, 100),
            eloquence = (stats.eloquence + delta.eloquence).coerceIn(0, 100),
            negotiation = (stats.negotiation + delta.negotiation).coerceIn(0, 100),
            literacy = (stats.literacy + delta.literacy).coerceIn(0, 100),
            practicalExp = (stats.practicalExp + delta.practicalExp).coerceIn(0, 100),
            reputation = (stats.reputation + delta.reputation).coerceIn(0, 100),
            ethics = (stats.ethics + delta.ethics).coerceIn(0, 100),
            money = (stats.money + delta.money).coerceAtLeast(-50000),
            energy = (stats.energy + delta.energy).coerceIn(0, 100),
            wellbeing = (stats.wellbeing + delta.wellbeing).coerceIn(0, 100),
            connections = (stats.connections + delta.connections).coerceIn(0, 100)
        )
    }

    fun advanceTimeSlot(state: GameState): GameState {
        val current = state.time
        return when (current.slot) {
            TimeSlot.MORNING -> state.copy(time = current.copy(slot = TimeSlot.AFTERNOON))
            TimeSlot.AFTERNOON -> state.copy(time = current.copy(slot = TimeSlot.EVENING))
            TimeSlot.EVENING -> startNextDay(state, restedProperly = false)
        }
    }

    fun restAndSleep(state: GameState): GameState {
        return startNextDay(state, restedProperly = true)
    }

    private fun startNextDay(state: GameState, restedProperly: Boolean): GameState {
        val prev = state.time
        val nextTotalDay = prev.totalDay + 1
        val nextDayOfWeek = if (prev.dayOfWeek >= 7) 1 else prev.dayOfWeek + 1
        val isNewWeek = prev.dayOfWeek == 7
        val nextWeek = if (isNewWeek) prev.week + 1 else prev.week

        val energyGain = if (restedProperly) 75 else 35
        val wellbeingGain = if (restedProperly) 15 else -5

        var nextStats = applyDelta(
            state.stats,
            StatDelta(energy = energyGain, wellbeing = wellbeingGain)
        )
        val newFinance = state.financeLog.toMutableList()
        val newChronicle = state.chronicle.toMutableList()

        // Weekly cycle: stipend + living expenses on Monday of each new week
        if (isNewWeek) {
            val uni = WorldAndEventsData.universities.firstOrNull { it.id == state.character.universityId }
                ?: WorldAndEventsData.universities.first()
            val weeklyStipend = (uni.stipendRub / 2)
            nextStats = applyDelta(nextStats, StatDelta(money = weeklyStipend - WEEKLY_DORM_EXPENSE))
            newFinance.add(
                0,
                FinanceRecord(
                    id = "fin_stipend_$nextWeek",
                    day = nextTotalDay,
                    title = "Часть академической стипендии (нед. $nextWeek)",
                    amount = weeklyStipend
                )
            )
            newFinance.add(
                0,
                FinanceRecord(
                    id = "fin_rent_$nextWeek",
                    day = nextTotalDay,
                    title = "Бытовые расходы и общежитие (нед. $nextWeek)",
                    amount = -WEEKLY_DORM_EXPENSE
                )
            )
            newChronicle.add(
                0,
                ChronicleEntry(
                    id = "chr_week_$nextWeek",
                    day = nextTotalDay,
                    week = nextWeek,
                    title = "Начало учебной недели $nextWeek",
                    description = "Начислена часть стипендии (+$weeklyStipend ₽), оплачены еженедельные расходы (-$WEEKLY_DORM_EXPENSE ₽).",
                    category = "life"
                )
            )
        }

        val updated = state.copy(
            stats = nextStats,
            time = GameTime(
                semester = prev.semester,
                week = nextWeek,
                dayOfWeek = nextDayOfWeek,
                totalDay = nextTotalDay,
                slot = TimeSlot.MORNING
            ),
            financeLog = newFinance.take(40),
            chronicle = newChronicle.take(60),
            dailyActionsDone = 0
        )
        return evaluateUnlocksAndMilestones(updated)
    }

    /**
     * Completes a Lecture, Seminar, or Exam.
     * Enforces Section 11: Real Mastery ONLY grows based on actual correct answers,
     * NOT merely clicking "Attend Lecture"!
     */
    data class LessonCompletionResult(
        val updatedState: GameState,
        val accuracyPercent: Int,
        val masteryGained: Int,
        val assignedGrade: Int?,
        val fatiguePenaltyApplied: Boolean
    )

    fun completeLesson(
        state: GameState,
        lesson: LessonSession,
        correctAnswers: Int,
        totalQuestions: Int,
        missedTopics: List<String>
    ): LessonCompletionResult {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val accuracy = ((correctAnswers.toFloat() / safeTotal) * 100f).roundToInt().coerceIn(0, 100)
        val fatiguePenalty = state.stats.energy < 25

        // Real mastery depends strictly on comprehension check accuracy (Section 11)
        val baseMasteryGain = when (lesson.kind) {
            LessonKind.LECTURE -> ((accuracy / 100f) * 28f).roundToInt()
            LessonKind.SEMINAR -> ((accuracy / 100f) * 34f).roundToInt()
            LessonKind.EXAM -> ((accuracy / 100f) * 38f).roundToInt()
        }
        val masteryGain = if (fatiguePenalty) (baseMasteryGain * 0.7f).roundToInt() else baseMasteryGain

        val currentDisc = state.disciplines[lesson.disciplineId]
            ?: DisciplineProgress(disciplineId = lesson.disciplineId)

        val wasAlreadyCompleted = lesson.id in state.completedLessonIds
        val effectiveMasteryGain = if (wasAlreadyCompleted) (masteryGain / 3) else masteryGain

        val newGrade: Int? = if (lesson.kind == LessonKind.EXAM) {
            when {
                accuracy >= 95 -> 5
                accuracy >= 65 -> 4
                accuracy >= 34 -> 3
                else -> 2
            }
        } else {
            currentDisc.examGrade
        }

        val isRetake = lesson.kind == LessonKind.EXAM && currentDisc.examGrade != null
        val bestGrade = when {
            newGrade == null -> currentDisc.examGrade
            currentDisc.examGrade == null -> newGrade
            else -> maxOf(currentDisc.examGrade, newGrade)
        }

        val mergedWeakTopics = (currentDisc.weakTopics + missedTopics)
            .distinct()
            .filterNot { topic ->
                // Remove topic from weak list if player passed this session with 100%
                accuracy == 100 && lesson.questions.any { it.topicTag == topic }
            }

        val updatedDisc = currentDisc.copy(
            lecturesAttended = currentDisc.lecturesAttended + if (lesson.kind == LessonKind.LECTURE) 1 else 0,
            seminarsCompleted = currentDisc.seminarsCompleted + if (lesson.kind == LessonKind.SEMINAR) 1 else 0,
            realMastery = (currentDisc.realMastery + effectiveMasteryGain).coerceIn(0, 100),
            examGrade = bestGrade,
            retakesCount = currentDisc.retakesCount + if (isRetake) 1 else 0,
            weakTopics = mergedWeakTopics
        )

        // Scale stat rewards by comprehension accuracy so blind clicking doesn't farm stats
        val scale = if (accuracy >= 50) (accuracy / 100f) else 0.25f
        val fatigueScale = if (fatiguePenalty) 0.7f else 1f
        val multiplier = scale * fatigueScale

        val rewardDelta = StatDelta(
            legalKnowledge = (lesson.baseReward.legalKnowledge * multiplier).roundToInt(),
            logic = (lesson.baseReward.logic * multiplier).roundToInt(),
            analytics = (lesson.baseReward.analytics * multiplier).roundToInt(),
            eloquence = (lesson.baseReward.eloquence * multiplier).roundToInt(),
            negotiation = (lesson.baseReward.negotiation * multiplier).roundToInt(),
            literacy = (lesson.baseReward.literacy * multiplier).roundToInt(),
            practicalExp = (lesson.baseReward.practicalExp * multiplier).roundToInt(),
            reputation = (lesson.baseReward.reputation * multiplier).roundToInt(),
            ethics = (lesson.baseReward.ethics * multiplier).roundToInt(),
            energy = -lesson.energyCost,
            wellbeing = if (fatiguePenalty) -6 else -2
        )

        val nextStats = applyDelta(state.stats, rewardDelta)
        val nextCompletedLessons = if (lesson.kind == LessonKind.EXAM && (newGrade ?: 2) < 3) {
            state.completedLessonIds // Failed exam can be retaken!
        } else {
            (state.completedLessonIds + lesson.id).distinct()
        }

        val gradeNote = if (lesson.kind == LessonKind.EXAM) {
            " Оценка: ${gradeLabel(newGrade ?: 2)}."
        } else {
            ""
        }

        val entry = ChronicleEntry(
            id = "chr_les_${lesson.id}_${state.time.totalDay}_${state.chronicle.size}",
            day = state.time.totalDay,
            week = state.time.week,
            title = "${lesson.kind.label}: ${lesson.title}",
            description = "Точность проверки понимания: $accuracy%. Освоение +$effectiveMasteryGain%.$gradeNote",
            category = "study"
        )

        var nextState = state.copy(
            stats = nextStats,
            disciplines = state.disciplines + (lesson.disciplineId to updatedDisc),
            completedLessonIds = nextCompletedLessons,
            chronicle = (listOf(entry) + state.chronicle).take(60),
            dailyActionsDone = state.dailyActionsDone + 1
        )
        nextState = advanceTimeSlot(nextState)
        nextState = evaluateUnlocksAndMilestones(nextState)

        return LessonCompletionResult(
            updatedState = nextState,
            accuracyPercent = accuracy,
            masteryGained = effectiveMasteryGain,
            assignedGrade = if (lesson.kind == LessonKind.EXAM) newGrade else null,
            fatiguePenaltyApplied = fatiguePenalty
        )
    }

    /**
     * Evaluates a 6-stage legal case simulation.
     */
    data class CaseCompletionResult(
        val updatedState: GameState,
        val record: CaseOutcomeRecord,
        val rewardMoney: Int
    )

    fun completeLegalCase(
        state: GameState,
        legalCase: LegalCase,
        askedQuestionIds: Set<String>,
        markedCrucialDocIds: Set<String>,
        selectedLawIds: Set<String>,
        chosenStrategyId: String,
        chosenDebateId: String
    ): CaseCompletionResult {
        // 1. Interview score (max 15)
        val keyQuestions = legalCase.interviewQuestions.filter { it.revealsKeyFact }.map { it.id }.toSet()
        val interviewHits = keyQuestions.count { it in askedQuestionIds }
        val interviewScore = if (keyQuestions.isNotEmpty()) ((interviewHits.toFloat() / keyQuestions.size) * 15f).roundToInt() else 15

        // 2. Evidence score (max 15)
        val crucialDocs = legalCase.documents.filter { it.isLegallyCrucial }.map { it.id }.toSet()
        val falseDocs = markedCrucialDocIds.count { it !in crucialDocs }
        val docHits = crucialDocs.count { it in markedCrucialDocIds }
        val evidenceScore = (((docHits.toFloat() / crucialDocs.size.coerceAtLeast(1)) * 15f) - falseDocs * 4f)
            .roundToInt().coerceIn(0, 15)

        // 3. Legal qualification score (max 25)
        val applicableLaws = legalCase.lawArticles.filter { it.isApplicable }.map { it.id }.toSet()
        val wrongLaws = selectedLawIds.count { it !in applicableLaws }
        val lawHits = applicableLaws.count { it in selectedLawIds }
        val lawAccuracy = (((lawHits.toFloat() / applicableLaws.size.coerceAtLeast(1)) * 100f) - wrongLaws * 25f)
            .roundToInt().coerceIn(0, 100)
        val lawScore = ((lawAccuracy / 100f) * 25f).roundToInt()

        // 4. Strategy score (max 30)
        val strategy = legalCase.strategies.firstOrNull { it.id == chosenStrategyId }
            ?: legalCase.strategies.first()
        val strategyMetStat = strategy.statCheck?.invoke(state.stats) ?: true
        val strategyScore = if (strategyMetStat) strategy.scoreBonus else (strategy.scoreBonus * 0.8f).roundToInt()

        // 5. Debate score (max 25 -> capped total 100)
        val debate = legalCase.debateResponses.firstOrNull { it.id == chosenDebateId }
            ?: legalCase.debateResponses.first()
        val debateMetStat = debate.skillExtractor(state.stats) >= debate.minSkillValue
        val debateScore = if (debate.isLegallySound) {
            if (debateMetStat) debate.scoreBonus else (debate.scoreBonus * 0.8f).roundToInt()
        } else {
            debate.scoreBonus
        }

        val totalScore = (interviewScore + evidenceScore + lawScore + strategyScore + debateScore).coerceIn(0, 100)
        val finalOutcome = when {
            totalScore < 45 -> CaseOutcomeType.NEEDS_REVISION
            strategy.outcomeType == CaseOutcomeType.NEEDS_REVISION -> CaseOutcomeType.NEEDS_REVISION
            else -> strategy.outcomeType
        }

        val alreadySolved = state.completedCases.containsKey(legalCase.id)
        val honorarium = when {
            alreadySolved -> 0
            finalOutcome == CaseOutcomeType.NEEDS_REVISION -> (legalCase.rewardMoney * 0.25f).roundToInt()
            totalScore >= 80 -> legalCase.rewardMoney
            else -> (legalCase.rewardMoney * 0.65f).roundToInt()
        }

        val record = CaseOutcomeRecord(
            caseId = legalCase.id,
            outcomeType = finalOutcome,
            scorePercent = totalScore,
            legalAccuracyPercent = lawAccuracy,
            summary = strategy.feedback,
            completedDay = state.time.totalDay
        )

        val delta = StatDelta(
            legalKnowledge = if (lawAccuracy >= 70) 6 else 2,
            analytics = if (evidenceScore >= 10) 5 else 2,
            negotiation = if (finalOutcome == CaseOutcomeType.EXCELLENT_SETTLEMENT) 6 else 2,
            eloquence = if (debate.isLegallySound) 5 else 1,
            practicalExp = if (finalOutcome != CaseOutcomeType.NEEDS_REVISION) 9 else 4,
            reputation = if (totalScore >= 75) 8 else if (totalScore >= 50) 3 else -2,
            ethics = strategy.ethicsDelta,
            money = honorarium,
            energy = -20,
            wellbeing = if (totalScore >= 60) 4 else -4
        )

        val nextStats = applyDelta(state.stats, delta)
        val nextFinance = if (honorarium > 0) {
            (listOf(
                FinanceRecord(
                    id = "fin_case_${legalCase.id}_${state.time.totalDay}",
                    day = state.time.totalDay,
                    title = "Премия клиники: ${legalCase.title}",
                    amount = honorarium
                )
            ) + state.financeLog).take(40)
        } else state.financeLog

        val entry = ChronicleEntry(
            id = "chr_case_${legalCase.id}_${state.time.totalDay}_${state.chronicle.size}",
            day = state.time.totalDay,
            week = state.time.week,
            title = "${legalCase.title} — ${finalOutcome.title}",
            description = "Общий балл: $totalScore%, точность норм права: $lawAccuracy%. ${if (honorarium > 0) "Поощрение: +$honorarium ₽." else ""}",
            category = "case"
        )

        val prevBest = state.completedCases[legalCase.id]
        val mergedCaseRecord = if (prevBest != null && prevBest.scorePercent > record.scorePercent) prevBest else record

        var nextState = state.copy(
            stats = nextStats,
            completedCases = state.completedCases + (legalCase.id to mergedCaseRecord),
            financeLog = nextFinance,
            chronicle = (listOf(entry) + state.chronicle).take(60),
            dailyActionsDone = state.dailyActionsDone + 1
        )
        nextState = advanceTimeSlot(nextState)
        nextState = evaluateUnlocksAndMilestones(nextState)

        return CaseCompletionResult(nextState, record, honorarium)
    }

    fun applyEventChoice(state: GameState, event: GameEvent, choice: EventChoice): GameState {
        var nextStats = applyDelta(state.stats, choice.statDelta)
        val nextRelations = if (choice.relationNpcId != null) {
            val prev = state.npcRelations[choice.relationNpcId] ?: 25
            state.npcRelations + (choice.relationNpcId to (prev + choice.relationDelta).coerceIn(0, 100))
        } else state.npcRelations

        val nextLocations = if (choice.unlocksLocationId != null) {
            (state.unlockedLocations + choice.unlocksLocationId).distinct()
        } else state.unlockedLocations

        val nextFinance = if (choice.statDelta.money != 0) {
            (listOf(
                FinanceRecord(
                    id = "fin_ev_${event.id}_${state.time.totalDay}",
                    day = state.time.totalDay,
                    title = event.title,
                    amount = choice.statDelta.money
                )
            ) + state.financeLog).take(40)
        } else state.financeLog

        val entry = ChronicleEntry(
            id = "chr_ev_${event.id}_${state.time.totalDay}_${state.chronicle.size}",
            day = state.time.totalDay,
            week = state.time.week,
            title = event.title,
            description = choice.outcomeText,
            category = if (choice.statDelta.ethics != 0) "ethics" else "life"
        )

        var nextState = state.copy(
            stats = nextStats,
            npcRelations = nextRelations,
            completedEventIds = (state.completedEventIds + event.id).distinct(),
            unlockedLocations = nextLocations,
            financeLog = nextFinance,
            chronicle = (listOf(entry) + state.chronicle).take(60),
            dailyActionsDone = state.dailyActionsDone + 1
        )
        nextState = advanceTimeSlot(nextState)
        return evaluateUnlocksAndMilestones(nextState)
    }

    fun applyNpcDialogueChoice(
        state: GameState,
        npc: NpcCharacter,
        choice: NpcDialogueChoice
    ): GameState {
        val nextStats = applyDelta(state.stats, choice.statDelta.copy(energy = choice.statDelta.energy - 6))
        val prevRel = state.npcRelations[npc.id] ?: 25
        val nextRel = (prevRel + choice.relationDelta).coerceIn(0, 100)
        val entry = ChronicleEntry(
            id = "chr_npc_${npc.id}_${state.time.totalDay}_${state.chronicle.size}",
            day = state.time.totalDay,
            week = state.time.week,
            title = "Беседа: ${npc.name}",
            description = choice.chronicleNote,
            category = "life"
        )
        var nextState = state.copy(
            stats = nextStats,
            npcRelations = state.npcRelations + (npc.id to nextRel),
            chronicle = (listOf(entry) + state.chronicle).take(60),
            dailyActionsDone = state.dailyActionsDone + 1
        )
        return evaluateUnlocksAndMilestones(nextState)
    }

    fun performQuickLocationAction(
        state: GameState,
        actionId: String
    ): Pair<GameState, String> {
        return when (actionId) {
            "act_library_drill" -> {
                val nextStats = applyDelta(
                    state.stats,
                    StatDelta(legalKnowledge = 4, analytics = 3, literacy = 3, energy = -14, wellbeing = -2)
                )
                val entry = ChronicleEntry(
                    id = "chr_lib_${state.time.totalDay}_${state.chronicle.size}",
                    day = state.time.totalDay,
                    week = state.time.week,
                    title = "Работа в научной библиотеке",
                    description = "Изучение комментариев к ГК РФ и судебной практики. +4 Знания, +3 Аналитика, +3 Грамотность.",
                    category = "study"
                )
                val next = evaluateUnlocksAndMilestones(
                    advanceTimeSlot(
                        state.copy(
                            stats = nextStats,
                            chronicle = (listOf(entry) + state.chronicle).take(60)
                        )
                    )
                )
                next to "Вы разобрали ключевые статьи кодекса и заметно укрепили правовую базу (+4 Знания, +3 Аналитика)."
            }

            "act_self_study" -> {
                val nextStats = applyDelta(
                    state.stats,
                    StatDelta(logic = 3, literacy = 4, legalKnowledge = 2, energy = -10, wellbeing = 2)
                )
                val next = evaluateUnlocksAndMilestones(advanceTimeSlot(state.copy(stats = nextStats)))
                next to "Спокойное повторение конспектов дома укрепило логику и грамотность (+3 Логика, +4 Грамотность)."
            }

            "act_moot_debate" -> {
                val nextStats = applyDelta(
                    state.stats,
                    StatDelta(eloquence = 5, logic = 3, negotiation = 3, reputation = 4, energy = -16, wellbeing = 3)
                )
                val entry = ChronicleEntry(
                    id = "chr_moot_${state.time.totalDay}_${state.chronicle.size}",
                    day = state.time.totalDay,
                    week = state.time.week,
                    title = "Учебные прения в Moot Court",
                    description = "Отработка судебной речи и возражений оппонента. +5 Красноречие, +3 Логика, +4 Репутация.",
                    category = "career"
                )
                val next = evaluateUnlocksAndMilestones(
                    advanceTimeSlot(
                        state.copy(
                            stats = nextStats,
                            chronicle = (listOf(entry) + state.chronicle).take(60)
                        )
                    )
                )
                next to "Ваше выступление в учебных прениях вызвало аплодисменты клуба! (+5 Красноречие, +4 Репутация)."
            }

            "act_cafe_social" -> {
                val cost = 350
                val nextStats = applyDelta(
                    state.stats,
                    StatDelta(money = -cost, wellbeing = 16, energy = 15, connections = 4, negotiation = 2)
                )
                val fin = FinanceRecord(
                    id = "fin_cafe_${state.time.totalDay}_${state.financeLog.size}",
                    day = state.time.totalDay,
                    title = "Кофе и беседа с одногруппниками",
                    amount = -cost
                )
                val next = evaluateUnlocksAndMilestones(
                    advanceTimeSlot(
                        state.copy(
                            stats = nextStats,
                            financeLog = (listOf(fin) + state.financeLog).take(40)
                        )
                    )
                )
                next to "Тёплая беседа за кофе сняла усталость и укрепила связи с группой (+16 Самочувствие, +15 Энергия, +4 Связи)."
            }

            "act_firm_visit" -> {
                val nextStats = applyDelta(
                    state.stats,
                    StatDelta(practicalExp = 6, negotiation = 4, connections = 6, reputation = 5, energy = -18)
                )
                val entry = ChronicleEntry(
                    id = "chr_firm_${state.time.totalDay}_${state.chronicle.size}",
                    day = state.time.totalDay,
                    week = state.time.week,
                    title = "Визит в юридическую фирму «Аспект»",
                    description = "Наблюдение за разбором корпоративного контракта с практикующими юристами. +6 Практика, +6 Связи.",
                    category = "career"
                )
                val next = evaluateUnlocksAndMilestones(
                    advanceTimeSlot(
                        state.copy(
                            stats = nextStats,
                            chronicle = (listOf(entry) + state.chronicle).take(60)
                        )
                    )
                )
                next to "Старший юрист «Аспекта» отметил ваши вопросы на разборе договора (+6 Практика, +6 Связи, +5 Репутация)."
            }

            else -> state to "Действие выполнено."
        }
    }

    fun markTermMastered(state: GameState, termId: String): GameState {
        val already = termId in state.masteredTermIds
        val nextCount = (state.termReviewCounts[termId] ?: 0) + 1
        val nextStats = if (!already) {
            applyDelta(state.stats, StatDelta(legalKnowledge = 1, literacy = 1))
        } else {
            state.stats
        }
        val nextState = state.copy(
            stats = nextStats,
            masteredTermIds = (state.masteredTermIds + termId).distinct(),
            termReviewCounts = state.termReviewCounts + (termId to nextCount)
        )
        return evaluateUnlocksAndMilestones(nextState)
    }

    fun pickNextPendingEvent(state: GameState): GameEvent? {
        return WorldAndEventsData.events.firstOrNull { it.id !in state.completedEventIds }
            ?: WorldAndEventsData.events.getOrNull(state.time.totalDay % WorldAndEventsData.events.size)
    }

    fun evaluateUnlocksAndMilestones(state: GameState): GameState {
        val unlocked = state.unlockedLocations.toMutableSet()
        val messages = state.inboxMessages.toMutableList()
        val achievements = state.achievements.toMutableSet()

        // Unlock Legal Clinic after first lesson or knowledge >= 16
        if ("legal_clinic" !in unlocked && (state.completedLessonIds.isNotEmpty() || state.stats.legalKnowledge >= 16)) {
            unlocked.add("legal_clinic")
            if (messages.none { it.id == "msg_clinic_open" }) {
                messages.add(
                    0,
                    InboxMessage(
                        id = "msg_clinic_open",
                        senderName = "Ксения Орлова",
                        senderRole = "Юридическая клиника",
                        subject = "Доступ в Юридическую клинику открыт!",
                        body = "Вы освоили базовую теорию и допущены к разбору первых обращений граждан. Жду вас в локации «Юридическая клиника»!",
                        day = state.time.totalDay,
                        isRead = false
                    )
                )
            }
        }

        // Unlock Guest Law Firm when reputation >= 18 or practicalExp >= 15
        if ("law_firm_guest" !in unlocked && (state.stats.reputation >= 18 || state.stats.practicalExp >= 15)) {
            unlocked.add("law_firm_guest")
            if (messages.none { it.id == "msg_firm_invite" }) {
                messages.add(
                    0,
                    InboxMessage(
                        id = "msg_firm_invite",
                        senderName = "ЮФ «Аспект»",
                        senderRole = "Партнёр практики",
                        subject = "Приглашение на День открытых дверей",
                        body = "Кафедра рекомендовала вас как перспективного студента. Приглашаем посетить наш офис в разделе «Мир»!",
                        day = state.time.totalDay,
                        isRead = false
                    )
                )
            }
        }

        // Achievements
        if (state.completedLessonIds.isNotEmpty()) achievements.add("ach_first_lecture")
        if (state.completedCases.isNotEmpty()) achievements.add("ach_clinic_debut")
        if (state.completedCases.values.any { it.outcomeType == CaseOutcomeType.EXCELLENT_SETTLEMENT }) {
            achievements.add("ach_peacemaker")
        }
        if (state.stats.ethics >= 80) achievements.add("ach_ethics_guardian")
        if (state.masteredTermIds.size >= 5) achievements.add("ach_glossary_5")
        if (state.completedCases.size >= LegalCasesData.cases.size) achievements.add("ach_all_cases")

        val allExamsPassed = LegalCurriculumData.disciplines.all { disc ->
            (state.disciplines[disc.id]?.examGrade ?: 0) >= 3
        }
        if (allExamsPassed) achievements.add("ach_session_master")

        // Career Node Progression within Chapter 1
        val nextCareerNode = when {
            allExamsPassed && state.completedCases.size >= 2 -> "session_honors"
            "legal_clinic" in unlocked && (state.completedCases.isNotEmpty() || state.stats.practicalExp >= 10) -> "clinic_intern"
            else -> "student_year_1"
        }

        val chapterDone = nextCareerNode == "session_honors"
        if (chapterDone && !state.chapterCompleted && messages.none { it.id == "msg_chapter_done" }) {
            messages.add(
                0,
                InboxMessage(
                    id = "msg_chapter_done",
                    senderName = "Деканат юридического факультета",
                    senderRole = state.character.universityName,
                    subject = "Первая сессия успешно закрыта!",
                    body = "Поздравляем! Вы сдали все дисциплины первого семестра, получили практический опыт в клинике и сформировали профессиональное портфолио. В разделе «Карьера» вы можете изучить требования ко всем юридическим профессиям РФ и продолжать оттачивать мастерство!",
                    day = state.time.totalDay,
                    isRead = false
                )
            )
        }

        return state.copy(
            unlockedLocations = unlocked.toList(),
            inboxMessages = messages.take(30),
            achievements = achievements.toList(),
            currentCareerNodeId = nextCareerNode,
            chapterCompleted = chapterDone
        )
    }

    fun calculateOverallRealMastery(state: GameState): Int {
        if (state.disciplines.isEmpty()) return 0
        val avgDiscipline = state.disciplines.values.map { it.realMastery }.average()
        val glossaryRatio = (state.masteredTermIds.size.toDouble() / LegalCurriculumData.glossaryTerms.size.coerceAtLeast(1)) * 100.0
        val casesRatio = (state.completedCases.values.map { it.legalAccuracyPercent }.takeIf { it.isNotEmpty() }?.average() ?: 0.0)
        return ((avgDiscipline * 0.55) + (glossaryRatio * 0.2) + (casesRatio * 0.25)).roundToInt().coerceIn(0, 100)
    }

    fun calculateGameProgressPercent(state: GameState): Int {
        val totalLessons = LegalCurriculumData.disciplines.sumOf { it.lessons.size }
        val lessonScore = (state.completedLessonIds.size.toFloat() / totalLessons.coerceAtLeast(1)) * 45f
        val caseScore = (state.completedCases.size.toFloat() / LegalCasesData.cases.size.coerceAtLeast(1)) * 35f
        val eventScore = (state.completedEventIds.size.coerceAtMost(8).toFloat() / 8f) * 20f
        return (lessonScore + caseScore + eventScore).roundToInt().coerceIn(0, 100)
    }

    fun gradeLabel(grade: Int): String = when (grade) {
        5 -> "5 (Отлично)"
        4 -> "4 (Хорошо)"
        3 -> "3 (Удовлетв.)"
        else -> "2 (Незачёт — доступна пересдача)"
    }
}

/**
 * Deterministic offline parser for Section 11: converts user-uploaded lectures/notes
 * into interactive self-check questions without requiring cloud AI or fake responses.
 */
object StudyMaterialParser {

    fun generateQuestionsFromNote(title: String, rawContent: String): List<UserStudyQuestion> {
        val lines = rawContent.lines()
            .map { it.trim() }
            .filter { it.length >= 12 }

        val pairs = mutableListOf<Pair<String, String>>()

        // Extract "Термин — определение" or "Термин: определение" pairs
        val separators = listOf(" — ", " - ", ": ")
        for (line in lines) {
            val sep = separators.firstOrNull { line.contains(it) }
            if (sep != null) {
                val idx = line.indexOf(sep)
                val term = line.substring(0, idx).trim().trimStart('•', '-', '*')
                val def = line.substring(idx + sep.length).trim()
                if (term.length in 3..60 && def.length >= 10) {
                    pairs.add(term to def)
                }
            }
        }

        if (pairs.isEmpty()) {
            // Fallback: split by sentences and create structured recall cards
            val sentences = rawContent.split(Regex("[.!?]+"))
                .map { it.trim() }
                .filter { it.length >= 20 }
                .take(4)
            sentences.forEachIndexed { i, sentence ->
                val shortLead = sentence.split(" ").take(3).joinToString(" ")
                pairs.add("Тезис ${i + 1} («$shortLead...»)" to sentence)
            }
        }

        val fallbackDistractors = listOf(
            "Данное положение не относится к указанному понятию в конспекте",
            "Норма действует исключительно в международном морском праве",
            "Правило применяется только при отсутствии письменного закона"
        )

        return pairs.take(6).mapIndexed { index, (term, definition) ->
            val otherDefs = pairs.filterIndexed { i, _ -> i != index }.map { it.second }
            val distractors = (otherDefs + fallbackDistractors).distinct().take(3)
            val combined = (listOf(definition) + distractors).take(4)
            // Deterministic rotation so correct answer isn't always index 0
            val shift = index % combined.size
            val rotated = combined.drop(shift) + combined.take(shift)
            val correctIdx = rotated.indexOf(definition)

            UserStudyQuestion(
                prompt = "Согласно вашему конспекту «$title», что верно раскрывает понятие «$term»?",
                expectedAnswer = definition,
                options = rotated,
                correctIndex = correctIdx
            )
        }
    }
}
