package com.example.domain.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GameState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val isCreated: Boolean = false,
    val isDarkTheme: Boolean = false,
    val character: CharacterProfile = CharacterProfile(),
    val stats: PlayerStats = PlayerStats(),
    val time: GameTime = GameTime(),
    val disciplines: Map<String, DisciplineProgress> = emptyMap(),
    val npcRelations: Map<String, Int> = emptyMap(),
    val completedLessonIds: List<String> = emptyList(),
    val completedEventIds: List<String> = emptyList(),
    val completedCases: Map<String, CaseOutcomeRecord> = emptyMap(),
    val masteredTermIds: List<String> = emptyList(),
    val termReviewCounts: Map<String, Int> = emptyMap(),
    val achievements: List<String> = emptyList(),
    val unlockedLocations: List<String> = listOf(
        "university", "library", "dorm", "campus_cafe", "moot_court"
    ),
    val chronicle: List<ChronicleEntry> = emptyList(),
    val financeLog: List<FinanceRecord> = emptyList(),
    val inboxMessages: List<InboxMessage> = emptyList(),
    val currentCareerNodeId: String = "student_year_1",
    val activeLocationId: String = "university",
    val dailyActionsDone: Int = 0,
    val chapterCompleted: Boolean = false
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@JsonClass(generateAdapter = true)
data class CharacterProfile(
    val name: String = "",
    val avatarIndex: Int = 0,
    val universityId: String = "msal",
    val universityName: String = "МГЮА им. О.Е. Кутафина",
    val programName: String = "Гражданско-правовой профиль",
    val backgroundId: String = "regional_scholar",
    val backgroundTitle: String = "Стипендиат из региона",
    val interestId: String = "consumer_protection",
    val interestTitle: String = "Защита прав граждан",
    val aspirationId: String = "advocacy",
    val aspirationTitle: String = "Адвокатура",
    val bio: String = ""
)

@JsonClass(generateAdapter = true)
data class PlayerStats(
    val legalKnowledge: Int = 12,
    val logic: Int = 14,
    val analytics: Int = 12,
    val eloquence: Int = 12,
    val negotiation: Int = 10,
    val literacy: Int = 15,
    val practicalExp: Int = 5,
    val reputation: Int = 10,
    val ethics: Int = 65,
    val money: Int = 12000,
    val energy: Int = 100,
    val wellbeing: Int = 85,
    val connections: Int = 8
)

@JsonClass(generateAdapter = true)
data class GameTime(
    val semester: Int = 1,
    val week: Int = 1,
    val dayOfWeek: Int = 1, // 1 = Пн .. 7 = Вс
    val totalDay: Int = 1,
    val slot: TimeSlot = TimeSlot.MORNING
) {
    val dayName: String
        get() = when (dayOfWeek) {
            1 -> "Понедельник"
            2 -> "Вторник"
            3 -> "Среда"
            4 -> "Четверг"
            5 -> "Пятница"
            6 -> "Суббота"
            else -> "Воскресенье"
        }

    val shortDayName: String
        get() = when (dayOfWeek) {
            1 -> "Пн"
            2 -> "Вт"
            3 -> "Ср"
            4 -> "Чт"
            5 -> "Пт"
            6 -> "Сб"
            else -> "Вс"
        }
}

enum class TimeSlot(val label: String) {
    MORNING("Утро"),
    AFTERNOON("День"),
    EVENING("Вечер")
}

@JsonClass(generateAdapter = true)
data class DisciplineProgress(
    val disciplineId: String,
    val lecturesAttended: Int = 0,
    val seminarsCompleted: Int = 0,
    val realMastery: Int = 0, // 0..100 — grows ONLY via verified comprehension / practice
    val examGrade: Int? = null, // 2..5
    val retakesCount: Int = 0,
    val weakTopics: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CaseOutcomeRecord(
    val caseId: String,
    val outcomeType: CaseOutcomeType,
    val scorePercent: Int,
    val legalAccuracyPercent: Int,
    val summary: String,
    val completedDay: Int
)

enum class CaseOutcomeType(val title: String) {
    EXCELLENT_SETTLEMENT("Мировое / досудебный успех"),
    COURT_VICTORY("Убедительная победа в суде"),
    REASONED_CONSULTATION("Обоснованная консультация"),
    PARTIAL_SUCCESS("Частичное удовлетворение"),
    NEEDS_REVISION("Позиция требует доработки")
}

@JsonClass(generateAdapter = true)
data class ChronicleEntry(
    val id: String,
    val day: Int,
    val week: Int,
    val title: String,
    val description: String,
    val category: String // "study", "case", "life", "career", "ethics"
)

@JsonClass(generateAdapter = true)
data class FinanceRecord(
    val id: String,
    val day: Int,
    val title: String,
    val amount: Int // positive income, negative expense
)

@JsonClass(generateAdapter = true)
data class InboxMessage(
    val id: String,
    val senderName: String,
    val senderRole: String,
    val subject: String,
    val body: String,
    val day: Int,
    val isRead: Boolean = false
)
