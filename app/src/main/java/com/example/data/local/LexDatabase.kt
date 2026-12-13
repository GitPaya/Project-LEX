package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.domain.model.GameState
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Database(
    entities = [GameSaveEntity::class, StudyNoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LexDatabase : RoomDatabase() {
    abstract fun lexDao(): LexDao

    companion object {
        @Volatile
        private var INSTANCE: LexDatabase? = null

        fun getInstance(context: Context): LexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LexDatabase::class.java,
                    "lex_lawyer_path.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object GameSaveCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val gameStateAdapter = moshi.adapter(GameState::class.java)
    private val questionListType = Types.newParameterizedType(
        List::class.java,
        UserStudyQuestion::class.java
    )
    private val questionListAdapter = moshi.adapter<List<UserStudyQuestion>>(questionListType)

    fun encodeGameState(state: GameState): String {
        return gameStateAdapter.toJson(state)
    }

    fun decodeGameState(rawJson: String): Result<GameState> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("{")) {
            return Result.failure(IllegalArgumentException("Пустой или некорректный формат JSON"))
        }
        return runCatching {
            val parsed = gameStateAdapter.fromJson(trimmed)
                ?: throw IllegalArgumentException("Сохранение не содержит данных игры")
            validateAndSanitize(parsed)
        }
    }

    fun encodeUserQuestions(questions: List<UserStudyQuestion>): String {
        return questionListAdapter.toJson(questions)
    }

    fun decodeUserQuestions(rawJson: String): List<UserStudyQuestion> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            questionListAdapter.fromJson(rawJson).orEmpty()
        }.getOrDefault(emptyList())
    }

    private fun validateAndSanitize(state: GameState): GameState {
        require(state.schemaVersion in 1..GameState.CURRENT_SCHEMA_VERSION) {
            "Неподдерживаемая версия сохранения: ${state.schemaVersion}"
        }
        require(state.time.week >= 1 && state.time.totalDay >= 1 && state.time.dayOfWeek in 1..7) {
            "Повреждённые данные игрового времени"
        }
        val safeStats = state.stats.copy(
            legalKnowledge = state.stats.legalKnowledge.coerceIn(0, 100),
            logic = state.stats.logic.coerceIn(0, 100),
            analytics = state.stats.analytics.coerceIn(0, 100),
            eloquence = state.stats.eloquence.coerceIn(0, 100),
            negotiation = state.stats.negotiation.coerceIn(0, 100),
            literacy = state.stats.literacy.coerceIn(0, 100),
            practicalExp = state.stats.practicalExp.coerceIn(0, 100),
            reputation = state.stats.reputation.coerceIn(0, 100),
            ethics = state.stats.ethics.coerceIn(0, 100),
            energy = state.stats.energy.coerceIn(0, 100),
            wellbeing = state.stats.wellbeing.coerceIn(0, 100),
            connections = state.stats.connections.coerceIn(0, 100),
            money = state.stats.money.coerceAtLeast(-50000)
        )
        return state.copy(stats = safeStats)
    }
}
