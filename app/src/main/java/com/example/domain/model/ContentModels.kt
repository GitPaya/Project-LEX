package com.example.domain.model

data class StatDelta(
    val legalKnowledge: Int = 0,
    val logic: Int = 0,
    val analytics: Int = 0,
    val eloquence: Int = 0,
    val negotiation: Int = 0,
    val literacy: Int = 0,
    val practicalExp: Int = 0,
    val reputation: Int = 0,
    val ethics: Int = 0,
    val money: Int = 0,
    val energy: Int = 0,
    val wellbeing: Int = 0,
    val connections: Int = 0
)

data class UniversityOption(
    val id: String,
    val shortName: String,
    val fullName: String,
    val programName: String,
    val city: String,
    val stipendRub: Int,
    val description: String,
    val bonusLabel: String,
    val statBonus: StatDelta
)

data class BackgroundOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val bioSnippet: String,
    val statBonus: StatDelta
)

data class InterestOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val statBonus: StatDelta
)

data class CareerAspirationOption(
    val id: String,
    val title: String,
    val shortDesc: String
)

data class WorldLocation(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val iconKey: String,
    val unlockHint: String,
    val npcIds: List<String>,
    val actions: List<LocationAction>
)

data class LocationAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val energyCost: Int,
    val advancesSlot: Boolean,
    val actionType: LocationActionType
)

enum class LocationActionType {
    ATTEND_CLASS,
    LIBRARY_DRILL,
    REST_AND_SLEEP,
    SELF_STUDY_HOME,
    OPEN_CLINIC_CASES,
    MOOT_DEBATE,
    SOCIALIZE_CAFE,
    GUEST_FIRM_VISIT,
    TRIGGER_EVENT
}

data class NpcCharacter(
    val id: String,
    val name: String,
    val role: String,
    val locationId: String,
    val trait: String,
    val greeting: String,
    val dialogues: List<NpcDialogue>
)

data class NpcDialogue(
    val id: String,
    val prompt: String,
    val options: List<NpcDialogueChoice>
)

data class NpcDialogueChoice(
    val id: String,
    val label: String,
    val requiredStatLabel: String? = null,
    val minStatCheck: ((PlayerStats) -> Boolean)? = null,
    val response: String,
    val relationDelta: Int,
    val statDelta: StatDelta,
    val chronicleNote: String
)

enum class LessonKind(val label: String) {
    LECTURE("Лекция"),
    SEMINAR("Семинар"),
    EXAM("Зачёт / Экзамен")
}

data class DisciplineContent(
    val id: String,
    val code: String,
    val title: String,
    val professorName: String,
    val mechanicName: String,
    val mechanicDescription: String,
    val semesterTag: String,
    val lessons: List<LessonSession>
)

data class LessonSession(
    val id: String,
    val disciplineId: String,
    val title: String,
    val kind: LessonKind,
    val energyCost: Int,
    val lectureNotes: List<LectureCard>,
    val questions: List<LegalQuestion>,
    val baseReward: StatDelta
)

data class LectureCard(
    val heading: String,
    val body: String,
    val lawCitation: String? = null
)

data class LegalQuestion(
    val id: String,
    val topicTag: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val lawCitation: String
)

data class LegalCase(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val clientName: String,
    val clientRole: String,
    val mentorIntro: String,
    val clientStory: String,
    val interviewQuestions: List<CaseInterviewQuestion>,
    val documents: List<CaseDocument>,
    val lawArticles: List<CaseLawArticle>,
    val strategies: List<CaseStrategyOption>,
    val debatePrompt: String,
    val opponentStatement: String,
    val debateResponses: List<CaseDebateResponse>,
    val fullLegalDebrief: String,
    val realWorldCitations: List<String>,
    val rewardMoney: Int
)

data class CaseInterviewQuestion(
    val id: String,
    val question: String,
    val clientAnswer: String,
    val revealsKeyFact: Boolean,
    val revealedFactSummary: String
)

data class CaseDocument(
    val id: String,
    val title: String,
    val excerpt: String,
    val isLegallyCrucial: Boolean,
    val legalAnalysis: String
)

data class CaseLawArticle(
    val id: String,
    val citation: String,
    val summary: String,
    val isApplicable: Boolean,
    val explanation: String
)

data class CaseStrategyOption(
    val id: String,
    val title: String,
    val description: String,
    val riskLevel: String,
    val outcomeType: CaseOutcomeType,
    val scoreBonus: Int,
    val ethicsDelta: Int,
    val statRequirementHint: String? = null,
    val statCheck: ((PlayerStats) -> Boolean)? = null,
    val feedback: String
)

data class CaseDebateResponse(
    val id: String,
    val argumentText: String,
    val requiredSkillName: String,
    val minSkillValue: Int,
    val skillExtractor: (PlayerStats) -> Int,
    val isLegallySound: Boolean,
    val judgeOrOpponentReaction: String,
    val scoreBonus: Int
)

data class GameEvent(
    val id: String,
    val title: String,
    val locationTag: String,
    val description: String,
    val choices: List<EventChoice>
)

data class EventChoice(
    val id: String,
    val title: String,
    val subtitle: String,
    val outcomeText: String,
    val statDelta: StatDelta,
    val relationNpcId: String? = null,
    val relationDelta: Int = 0,
    val unlocksLocationId: String? = null
)

data class GlossaryTerm(
    val id: String,
    val term: String,
    val latinOrCode: String,
    val category: String,
    val simpleExplanation: String,
    val legalDefinition: String,
    val practiceExample: String
)

data class CareerPathNode(
    val id: String,
    val title: String,
    val stage: String, // "Глава 1 (доступно)" or "Дорожная карта (будущие главы)"
    val isPlayableInMvp: Boolean,
    val parentId: String?,
    val branchTag: String,
    val description: String,
    val legalRequirementsRf: String,
    val lawBasis: String,
    val requiredKnowledge: Int,
    val requiredPractical: Int,
    val requiredReputation: Int,
    val requiredEthics: Int,
    val keyActivities: List<String>
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String
)
