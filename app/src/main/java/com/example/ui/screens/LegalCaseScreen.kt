package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.engine.GameEngine
import com.example.domain.model.CaseOutcomeType
import com.example.domain.model.LegalCase
import com.example.domain.model.PlayerStats
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.LawCitationPill
import com.example.ui.components.LexCard
import com.example.ui.components.OverlayTopBar
import com.example.ui.theme.LocalLexColors

@Composable
fun LegalCaseScreen(
    legalCase: LegalCase,
    playerStats: PlayerStats,
    onCompleteCase: (
        askedQuestionIds: Set<String>,
        markedCrucialDocIds: Set<String>,
        selectedLawIds: Set<String>,
        chosenStrategyId: String,
        chosenDebateId: String
    ) -> GameEngine.CaseCompletionResult,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val lexColors = LocalLexColors.current
    var step by remember(legalCase.id) { mutableIntStateOf(1) } // 1..6
    var askedQuestions by remember(legalCase.id) { mutableStateOf(setOf<String>()) }
    var markedDocs by remember(legalCase.id) { mutableStateOf(setOf<String>()) }
    var selectedLaws by remember(legalCase.id) { mutableStateOf(setOf<String>()) }
    var chosenStrategyId by remember(legalCase.id) { mutableStateOf<String?>(null) }
    var chosenDebateId by remember(legalCase.id) { mutableStateOf<String?>(null) }
    var completionResult by remember(legalCase.id) { mutableStateOf<GameEngine.CaseCompletionResult?>(null) }

    val stageLabels = listOf(
        "1. Интервью клиента",
        "2. Документы и факты",
        "3. Нормы права РФ",
        "4. Риски и стратегия",
        "5. Позиция и прения",
        "6. Разбор дела"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = legalCase.title,
            subtitle = "${legalCase.category} • ${stageLabels[(step - 1).coerceIn(0, 5)]}",
            onBack = onClose
        )

        LinearProgressIndicator(
            progress = { step / 6f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = lexColors.gold,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("legal_case_stage_$step"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                // STAGE 1: Client intake & clarifying questions
                1 -> {
                    item {
                        EditorialHeroBanner(
                            drawableRes = R.drawable.img_legal_clinic_1797137871316,
                            contentDescription = "Юридическая клиника",
                            eyebrow = "Этап 1 из 6 • Приём клиента",
                            title = legalCase.clientName,
                            subtitle = legalCase.clientRole,
                            height = 152.dp
                        )
                    }
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = lexColors.goldContainer
                        ) {
                            Text(
                                text = legalCase.mentorIntro,
                                style = MaterialTheme.typography.bodySmall,
                                color = lexColors.onGoldContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    item {
                        LexCard {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Обращение клиента", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(legalCase.clientStory, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Задайте уточняющие вопросы (выявите юридически значимые факты):",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    legalCase.interviewQuestions.forEach { q ->
                        val asked = q.id in askedQuestions
                        item {
                            LexCard(
                                onClick = { askedQuestions = askedQuestions + q.id },
                                highlightBorder = asked && q.revealsKeyFact,
                                modifier = Modifier.testTag("case_question_${q.id}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (asked) Icons.Filled.QuestionAnswer else Icons.Filled.HelpOutline,
                                            contentDescription = null,
                                            tint = if (asked) lexColors.gold else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = q.question,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (asked) {
                                        Spacer(Modifier.height(8.dp))
                                        Text(q.clientAnswer, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (q.revealsKeyFact) lexColors.emeraldContainer else MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = if (q.revealsKeyFact) "Ключевой факт: ${q.revealedFactSummary}" else q.revealedFactSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (q.revealsKeyFact) lexColors.onEmeraldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // STAGE 2: Inspecting documents & marking key evidence
                2 -> {
                    item {
                        Text(
                            text = "Этап 2: Изучение материалов дела",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Отметьте документы, которые имеют решающее доказательственное значение для правовой позиции.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    legalCase.documents.forEach { doc ->
                        val checked = doc.id in markedDocs
                        item {
                            LexCard(
                                onClick = {
                                    markedDocs = if (checked) markedDocs - doc.id else markedDocs + doc.id
                                },
                                highlightBorder = checked,
                                modifier = Modifier.testTag("case_doc_${doc.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            markedDocs = if (checked) markedDocs - doc.id else markedDocs + doc.id
                                        }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.Description,
                                                contentDescription = null,
                                                tint = lexColors.gold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(doc.title, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = doc.excerpt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // STAGE 3: Legal Qualification (Selecting Applicable RF Law Norms)
                3 -> {
                    item {
                        Text(
                            text = "Этап 3: Правовая квалификация",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Выберите нормы российского законодательства, применимые к данному спору. Остерегайтесь ложных статей!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    legalCase.lawArticles.forEach { article ->
                        val checked = article.id in selectedLaws
                        item {
                            LexCard(
                                onClick = {
                                    selectedLaws = if (checked) selectedLaws - article.id else selectedLaws + article.id
                                },
                                highlightBorder = checked,
                                modifier = Modifier.testTag("case_law_${article.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            selectedLaws = if (checked) selectedLaws - article.id else selectedLaws + article.id
                                        }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        LawCitationPill(citation = article.citation)
                                        Spacer(Modifier.height(6.dp))
                                        Text(article.summary, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                // STAGE 4: Risk assessment & strategy selection
                4 -> {
                    item {
                        Text(
                            text = "Этап 4: Оценка рисков и способ разрешения",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Успех юриста — не только суд. Оцените сроки, расходы клиента и риски, затем выберите оптимальную стратегию.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    legalCase.strategies.forEach { strat ->
                        val selected = chosenStrategyId == strat.id
                        val statOk = strat.statCheck?.invoke(playerStats) ?: true
                        item {
                            LexCard(
                                onClick = { chosenStrategyId = strat.id },
                                highlightBorder = selected,
                                modifier = Modifier.testTag("case_strategy_${strat.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { chosenStrategyId = strat.id }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(strat.title, style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = strat.riskLevel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = lexColors.gold
                                        )
                                        if (strat.statRequirementHint != null) {
                                            Text(
                                                text = if (statOk) "✓ Требование выполнено: ${strat.statRequirementHint}"
                                                else "Рекомендация: ${strat.statRequirementHint}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (statOk) lexColors.emerald else lexColors.burgundy
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = strat.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // STAGE 5: Negotiation / Hearing Debate
                5 -> {
                    item {
                        Text(
                            text = "Этап 5: Защита правовой позиции",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = lexColors.burgundyContainer,
                            border = BorderStroke(1.dp, lexColors.burgundy.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Возражение оппонента / вопрос суда",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = lexColors.onBurgundyContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = legalCase.debatePrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lexColors.onBurgundyContainer
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Подсказка анализа: ${legalCase.opponentStatement}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lexColors.onBurgundyContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                    legalCase.debateResponses.forEach { resp ->
                        val selected = chosenDebateId == resp.id
                        val currentSkill = resp.skillExtractor(playerStats)
                        val skillMet = currentSkill >= resp.minSkillValue
                        item {
                            LexCard(
                                onClick = { chosenDebateId = resp.id },
                                highlightBorder = selected,
                                modifier = Modifier.testTag("case_debate_${resp.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { chosenDebateId = resp.id }
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(resp.argumentText, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Навык: ${resp.requiredSkillName} ($currentSkill / ${resp.minSkillValue})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (skillMet) lexColors.emerald else lexColors.gold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // STAGE 6: Full Legal Debrief & Breakdown
                6 -> {
                    val res = completionResult
                    if (res != null) {
                        val isSuccess = res.record.outcomeType != CaseOutcomeType.NEEDS_REVISION
                        val chosenDebate = legalCase.debateResponses.firstOrNull { it.id == chosenDebateId }
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = if (isSuccess) lexColors.emeraldContainer else lexColors.burgundyContainer,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (isSuccess) lexColors.emerald else lexColors.burgundy
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isSuccess) Icons.Filled.Verified else Icons.Filled.Gavel,
                                            contentDescription = null,
                                            tint = if (isSuccess) lexColors.emerald else lexColors.burgundy
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = res.record.outcomeType.title,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = if (isSuccess) lexColors.onEmeraldContainer else lexColors.onBurgundyContainer
                                        )
                                    }
                                    Text(
                                        text = "Итоговый балл: ${res.record.scorePercent}% • Точность квалификации норм: ${res.record.legalAccuracyPercent}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSuccess) lexColors.onEmeraldContainer else lexColors.onBurgundyContainer
                                    )
                                    if (res.rewardMoney > 0) {
                                        Text(
                                            text = "Поощрение клиники: +${res.rewardMoney} ₽",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSuccess) lexColors.onEmeraldContainer else lexColors.onBurgundyContainer
                                        )
                                    }
                                    Text(
                                        text = res.record.summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isSuccess) lexColors.onEmeraldContainer else lexColors.onBurgundyContainer
                                    )
                                }
                            }
                        }

                        if (chosenDebate != null) {
                            item {
                                LexCard {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("Реакция в переговорах / заседании", style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(4.dp))
                                        Text(chosenDebate.judgeOrOpponentReaction, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }

                        item {
                            LexCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Подробный правовой разбор", style = MaterialTheme.typography.titleLarge)
                                    Text(legalCase.fullLegalDebrief, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Применимые нормы РФ:", style = MaterialTheme.typography.titleSmall)
                                    legalCase.realWorldCitations.forEach { cit ->
                                        LawCitationPill(citation = cit)
                                    }
                                }
                            }
                        }

                        item {
                            LexCard {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Разбор выбранных норм права", style = MaterialTheme.typography.titleMedium)
                                    legalCase.lawArticles.forEach { law ->
                                        val picked = law.id in selectedLaws
                                        val ok = picked == law.isApplicable
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = if (ok) lexColors.emerald else lexColors.burgundy,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(16.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "${law.citation} — ${if (law.isApplicable) "Применима" else "Не применима"}",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = law.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step in 2..5) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(0.4f)
                    ) {
                        Text("Назад")
                    }
                }
                when (step) {
                    1 -> Button(
                        onClick = { step = 2 },
                        enabled = askedQuestions.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("case_next_step_button")
                    ) {
                        Text(if (askedQuestions.isEmpty()) "Задайте хотя бы 1 вопрос" else "К документам дела →")
                    }
                    2 -> Button(
                        onClick = { step = 3 },
                        enabled = markedDocs.isNotEmpty(),
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("case_next_step_button")
                    ) {
                        Text("К нормам права →")
                    }
                    3 -> Button(
                        onClick = { step = 4 },
                        enabled = selectedLaws.isNotEmpty(),
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("case_next_step_button")
                    ) {
                        Text("К стратегии →")
                    }
                    4 -> Button(
                        onClick = { step = 5 },
                        enabled = chosenStrategyId != null,
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("case_next_step_button")
                    ) {
                        Text("К защите позиции →")
                    }
                    5 -> Button(
                        onClick = {
                            val stratId = chosenStrategyId ?: return@Button
                            val debId = chosenDebateId ?: return@Button
                            completionResult = onCompleteCase(
                                askedQuestions,
                                markedDocs,
                                selectedLaws,
                                stratId,
                                debId
                            )
                            step = 6
                        },
                        enabled = chosenDebateId != null,
                        modifier = Modifier
                            .weight(0.6f)
                            .testTag("case_submit_button")
                    ) {
                        Text("Завершить дело")
                    }
                    else -> Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("case_finish_close_button")
                    ) {
                        Text("Вернуться в клинику")
                    }
                }
            }
        }
    }
}
