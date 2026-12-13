package com.example.data.local

import com.example.domain.engine.StudyMaterialParser
import com.example.domain.model.GameState
import kotlinx.coroutines.flow.Flow

class LexRepository(private val dao: LexDao) {
    companion object {
        const val AUTOSAVE_SLOT_ID = "autosave"
    }

    val saves: Flow<List<GameSaveEntity>> = dao.observeSaves()
    val studyNotes: Flow<List<StudyNoteEntity>> = dao.observeStudyNotes()

    suspend fun loadAutosave(): GameState? {
        val entity = dao.getSaveBySlot(AUTOSAVE_SLOT_ID) ?: return null
        return GameSaveCodec.decodeGameState(entity.jsonPayload).getOrNull()
    }

    suspend fun saveGame(
        slotId: String,
        saveName: String,
        state: GameState
    ) {
        val json = GameSaveCodec.encodeGameState(state)
        val summary = "${state.character.name.ifBlank { "Студент" }} • Неделя ${state.time.week}, ${state.time.shortDayName} (${state.time.slot.label}) • ${state.stats.money} ₽"
        dao.upsertSave(
            GameSaveEntity(
                slotId = slotId,
                saveName = saveName,
                summaryText = summary,
                jsonPayload = json,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun loadSlot(slotId: String): Result<GameState> {
        val entity = dao.getSaveBySlot(slotId)
            ?: return Result.failure(IllegalStateException("Слот сохранения не найден"))
        return GameSaveCodec.decodeGameState(entity.jsonPayload)
    }

    suspend fun deleteSlot(slotId: String) {
        dao.deleteSave(slotId)
    }

    fun exportJson(state: GameState): String = GameSaveCodec.encodeGameState(state)

    fun importJson(rawJson: String): Result<GameState> = GameSaveCodec.decodeGameState(rawJson)

    suspend fun addStudyNote(
        disciplineId: String,
        title: String,
        content: String
    ): Long {
        val questions = StudyMaterialParser.generateQuestionsFromNote(title, content)
        val json = GameSaveCodec.encodeUserQuestions(questions)
        return dao.insertStudyNote(
            StudyNoteEntity(
                disciplineId = disciplineId,
                title = title.trim(),
                content = content.trim(),
                generatedQuestionsJson = json,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteStudyNote(id: Long) {
        dao.deleteStudyNote(id)
    }
}
