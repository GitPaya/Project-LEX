package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.LegalCasesData
import com.example.data.content.LegalCurriculumData
import com.example.data.content.WorldAndEventsData
import com.example.data.local.GameSaveEntity
import com.example.data.local.LexDatabase
import com.example.data.local.LexRepository
import com.example.data.local.StudyNoteEntity
import com.example.domain.engine.GameEngine
import com.example.domain.model.EventChoice
import com.example.domain.model.GameEvent
import com.example.domain.model.GameState
import com.example.domain.model.LegalCase
import com.example.domain.model.LessonSession
import com.example.domain.model.LocationActionType
import com.example.domain.model.NpcCharacter
import com.example.domain.model.NpcDialogueChoice
import com.example.domain.model.StatDelta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    HOME("Главная"),
    WORLD("Мир"),
    STUDY("Обучение"),
    CAREER("Карьера"),
    PROFILE("Профиль")
}

sealed interface ActiveScreen {
    data object MainTabs : ActiveScreen
    data class LessonOverlay(val lesson: LessonSession) : ActiveScreen
    data class CaseOverlay(val legalCase: LegalCase) : ActiveScreen
    data class EventOverlay(val event: GameEvent) : ActiveScreen
    data class NpcDialogueOverlay(val npc: NpcCharacter) : ActiveScreen
    data object GlossaryOverlay : ActiveScreen
    data object CustomNotesOverlay : ActiveScreen
    data object InboxOverlay : ActiveScreen
    data object SaveManagerOverlay : ActiveScreen
}

data class LexUiState(
    val isLoading: Boolean = true,
    val gameState: GameState = GameState(),
    val selectedTab: MainTab = MainTab.HOME,
    val activeScreen: ActiveScreen = ActiveScreen.MainTabs,
    val feedbackBanner: String? = null,
    val isBusy: Boolean = false
)

class LexViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: LexRepository = LexRepository(
        LexDatabase.getInstance(application).lexDao()
    )

    private val _uiState = MutableStateFlow(LexUiState())
    val uiState: StateFlow<LexUiState> = _uiState.asStateFlow()

    val savedSlots: StateFlow<List<GameSaveEntity>> = repository.saves.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val studyNotes: StateFlow<List<StudyNoteEntity>> = repository.studyNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            val loaded = repository.loadAutosave()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    gameState = loaded ?: GameState()
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab, activeScreen = ActiveScreen.MainTabs) }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.MainTabs) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    fun toggleTheme() {
        updateGameState(autosave = true) { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun createCharacter(
        name: String,
        avatarIndex: Int,
        universityId: String,
        backgroundId: String,
        interestId: String,
        aspirationId: String,
        bonusAllocations: StatDelta
    ) {
        if (_uiState.value.isBusy) return
        val keepDark = _uiState.value.gameState.isDarkTheme
        val created = GameEngine.createNewGame(
            name = name,
            avatarIndex = avatarIndex,
            universityId = universityId,
            backgroundId = backgroundId,
            interestId = interestId,
            aspirationId = aspirationId,
            bonusAllocations = bonusAllocations,
            isDarkTheme = keepDark
        )
        _uiState.update {
            it.copy(
                gameState = created,
                selectedTab = MainTab.HOME,
                activeScreen = ActiveScreen.MainTabs,
                feedbackBanner = "Добро пожаловать на 1 курс, ${created.character.name}!"
            )
        }
        persistAutosave(created)
    }

    fun startNewCharacterFlow() {
        val keepDark = _uiState.value.gameState.isDarkTheme
        _uiState.update {
            it.copy(
                gameState = GameState(isCreated = false, isDarkTheme = keepDark),
                selectedTab = MainTab.HOME,
                activeScreen = ActiveScreen.MainTabs,
                feedbackBanner = null
            )
        }
    }

    fun selectLocation(locationId: String) {
        val state = _uiState.value.gameState
        if (locationId !in state.unlockedLocations) {
            val loc = WorldAndEventsData.locations.firstOrNull { it.id == locationId }
            _uiState.update {
                it.copy(feedbackBanner = "Локация пока закрыта. ${loc?.unlockHint.orEmpty()}")
            }
            return
        }
        updateGameState(autosave = true) { it.copy(activeLocationId = locationId) }
    }

    fun openLesson(lesson: LessonSession) {
        _uiState.update { it.copy(activeScreen = ActiveScreen.LessonOverlay(lesson)) }
    }

    fun openCase(legalCase: LegalCase) {
        if ("legal_clinic" !in _uiState.value.gameState.unlockedLocations) {
            _uiState.update {
                it.copy(feedbackBanner = "Сначала посетите первое занятие или откройте Юридическую клинику!")
            }
            return
        }
        _uiState.update { it.copy(activeScreen = ActiveScreen.CaseOverlay(legalCase)) }
    }

    fun openNextEvent() {
        val ev = GameEngine.pickNextPendingEvent(_uiState.value.gameState) ?: return
        _uiState.update { it.copy(activeScreen = ActiveScreen.EventOverlay(ev)) }
    }

    fun openNpcDialogue(npc: NpcCharacter) {
        _uiState.update { it.copy(activeScreen = ActiveScreen.NpcDialogueOverlay(npc)) }
    }

    fun openGlossary() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.GlossaryOverlay) }
    }

    fun openCustomNotes() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.CustomNotesOverlay) }
    }

    fun openInbox() {
        updateGameState(autosave = true) { state ->
            state.copy(inboxMessages = state.inboxMessages.map { it.copy(isRead = true) })
        }
        _uiState.update { it.copy(activeScreen = ActiveScreen.InboxOverlay) }
    }

    fun openSaveManager() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.SaveManagerOverlay) }
    }

    fun executeLocationAction(actionId: String, type: LocationActionType) {
        if (_uiState.value.isBusy) return
        val current = _uiState.value.gameState
        when (type) {
            LocationActionType.ATTEND_CLASS -> {
                _uiState.update { it.copy(selectedTab = MainTab.STUDY, activeScreen = ActiveScreen.MainTabs) }
            }
            LocationActionType.OPEN_CLINIC_CASES -> {
                val nextCase = LegalCasesData.cases.firstOrNull { it.id !in current.completedCases }
                    ?: LegalCasesData.cases.first()
                openCase(nextCase)
            }
            LocationActionType.REST_AND_SLEEP -> {
                val rested = GameEngine.restAndSleep(current)
                applyUpdatedState(
                    rested,
                    "Вы хорошо выспались! Начался новый день: Неделя ${rested.time.week}, ${rested.time.dayName}."
                )
            }
            LocationActionType.TRIGGER_EVENT -> {
                openNextEvent()
            }
            LocationActionType.SOCIALIZE_CAFE -> {
                if (current.stats.money < 350) {
                    _uiState.update { it.copy(feedbackBanner = "Недостаточно средств (нужно 350 ₽).") }
                    return
                }
                val (next, msg) = GameEngine.performQuickLocationAction(current, actionId)
                applyUpdatedState(next, msg)
            }
            else -> {
                if (current.stats.energy < 10) {
                    _uiState.update {
                        it.copy(feedbackBanner = "Слишком мало энергии! Отдохните в общежитии или кофейне, чтобы не выгореть.")
                    }
                    return
                }
                val (next, msg) = GameEngine.performQuickLocationAction(current, actionId)
                applyUpdatedState(next, msg)
            }
        }
    }

    fun completeLesson(
        lesson: LessonSession,
        correctAnswers: Int,
        totalQuestions: Int,
        missedTopics: List<String>
    ): GameEngine.LessonCompletionResult {
        val result = GameEngine.completeLesson(
            state = _uiState.value.gameState,
            lesson = lesson,
            correctAnswers = correctAnswers,
            totalQuestions = totalQuestions,
            missedTopics = missedTopics
        )
        applyUpdatedState(
            result.updatedState,
            "Занятие завершено: точность ${result.accuracyPercent}%, освоение +${result.masteryGained}%."
        )
        return result
    }

    fun completeLegalCase(
        legalCase: LegalCase,
        askedQuestionIds: Set<String>,
        markedCrucialDocIds: Set<String>,
        selectedLawIds: Set<String>,
        chosenStrategyId: String,
        chosenDebateId: String
    ): GameEngine.CaseCompletionResult {
        val result = GameEngine.completeLegalCase(
            state = _uiState.value.gameState,
            legalCase = legalCase,
            askedQuestionIds = askedQuestionIds,
            markedCrucialDocIds = markedCrucialDocIds,
            selectedLawIds = selectedLawIds,
            chosenStrategyId = chosenStrategyId,
            chosenDebateId = chosenDebateId
        )
        applyUpdatedState(
            result.updatedState,
            "${result.record.outcomeType.title} (${result.record.scorePercent}%)"
        )
        return result
    }

    fun resolveEventChoice(event: GameEvent, choice: EventChoice) {
        if (_uiState.value.isBusy) return
        val next = GameEngine.applyEventChoice(_uiState.value.gameState, event, choice)
        applyUpdatedState(next, choice.outcomeText)
    }

    fun resolveNpcDialogue(npc: NpcCharacter, choice: NpcDialogueChoice) {
        if (_uiState.value.isBusy) return
        val next = GameEngine.applyNpcDialogueChoice(_uiState.value.gameState, npc, choice)
        applyUpdatedState(next, "Отношения с ${npc.name} обновлены.")
    }

    fun markGlossaryTermMastered(termId: String) {
        updateGameState(autosave = true) { GameEngine.markTermMastered(it, termId) }
    }

    fun addCustomStudyNote(disciplineId: String, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) {
            _uiState.update { it.copy(feedbackBanner = "Введите название и текст конспекта.") }
            return
        }
        viewModelScope.launch {
            repository.addStudyNote(disciplineId, title, content)
            updateGameState(autosave = true) { state ->
                state.copy(stats = GameEngine.applyDelta(state.stats, StatDelta(literacy = 2, legalKnowledge = 1)))
            }
            _uiState.update {
                it.copy(feedbackBanner = "Конспект сохранён и превращён в тренировочные карточки!")
            }
        }
    }

    fun deleteCustomStudyNote(id: Long) {
        viewModelScope.launch {
            repository.deleteStudyNote(id)
        }
    }

    fun saveToManualSlot(slotId: String, label: String) {
        val state = _uiState.value.gameState
        viewModelScope.launch {
            repository.saveGame(slotId, label, state)
            _uiState.update { it.copy(feedbackBanner = "Сохранено в слот «$label».") }
        }
    }

    fun loadFromSlot(slotId: String) {
        viewModelScope.launch {
            val result = repository.loadSlot(slotId)
            result.onSuccess { restored ->
                _uiState.update {
                    it.copy(
                        gameState = restored,
                        activeScreen = ActiveScreen.MainTabs,
                        feedbackBanner = "Сохранение успешно загружено!"
                    )
                }
                persistAutosave(restored)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(feedbackBanner = "Ошибка загрузки: ${err.message}")
                }
            }
        }
    }

    fun deleteSaveSlot(slotId: String) {
        if (slotId == LexRepository.AUTOSAVE_SLOT_ID) return
        viewModelScope.launch {
            repository.deleteSlot(slotId)
        }
    }

    fun exportSaveJson(): String {
        return repository.exportJson(_uiState.value.gameState)
    }

    fun importSaveJson(rawJson: String): Boolean {
        val result = repository.importJson(rawJson)
        return result.fold(
            onSuccess = { restored ->
                _uiState.update {
                    it.copy(
                        gameState = restored,
                        activeScreen = ActiveScreen.MainTabs,
                        feedbackBanner = "Прогресс успешно импортирован из JSON!"
                    )
                }
                persistAutosave(restored)
                true
            },
            onFailure = { err ->
                _uiState.update {
                    it.copy(feedbackBanner = "Ошибка импорта: ${err.message ?: "повреждённый JSON"}")
                }
                false
            }
        )
    }

    fun recommendedNextLesson(): LessonSession? {
        val done = _uiState.value.gameState.completedLessonIds
        return LegalCurriculumData.disciplines
            .flatMap { it.lessons }
            .firstOrNull { it.id !in done }
    }

    private fun updateGameState(autosave: Boolean, transform: (GameState) -> GameState) {
        val updated = transform(_uiState.value.gameState)
        _uiState.update { it.copy(gameState = updated) }
        if (autosave && updated.isCreated) {
            persistAutosave(updated)
        }
    }

    private fun applyUpdatedState(updated: GameState, banner: String?) {
        _uiState.update {
            it.copy(
                gameState = updated,
                feedbackBanner = banner
            )
        }
        if (updated.isCreated) {
            persistAutosave(updated)
        }
    }

    private fun persistAutosave(state: GameState) {
        viewModelScope.launch {
            repository.saveGame(
                slotId = LexRepository.AUTOSAVE_SLOT_ID,
                saveName = "Автосохранение",
                state = state
            )
        }
    }
}
