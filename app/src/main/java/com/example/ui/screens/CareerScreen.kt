package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.content.LegalCasesData
import com.example.data.content.WorldAndEventsData
import com.example.domain.model.CareerPathNode
import com.example.domain.model.GameState
import com.example.domain.model.LegalCase
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LawCitationPill
import com.example.ui.components.LexCard
import com.example.ui.theme.LocalLexColors

@Composable
fun CareerScreen(
    state: GameState,
    onOpenCase: (LegalCase) -> Unit
) {
    val lexColors = LocalLexColors.current
    var inspectedNode by remember {
        mutableStateOf(
            WorldAndEventsData.careerNodes.firstOrNull { it.id == state.currentCareerNodeId }
                ?: WorldAndEventsData.careerNodes.first()
        )
    }
    val clinicUnlocked = "legal_clinic" in state.unlockedLocations

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("career_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialHeroBanner(
                drawableRes = R.drawable.img_career_horizon_1797137871515,
                contentDescription = "Горизонт юридической карьеры",
                eyebrow = "Профессиональная траектория в РФ",
                title = "Карьера и практика",
                subtitle = "Текущая цель: ${state.character.aspirationTitle}. Изучайте требования закона ко всем 7 ветвям профессии.",
                height = 176.dp
            )
        }

        // Legal Clinic Cases Section
        item {
            EditorialSectionHeader(
                title = "Юридическая клиника: дела",
                subtitle = if (clinicUnlocked) "4 многоэтапных дела гражданского и трудового права РФ" else "Откроется после первой лекции или при Юр. знаниях ≥ 16"
            )
        }

        items(LegalCasesData.cases) { legalCase ->
            val solved = state.completedCases[legalCase.id]
            LexCard(
                highlightBorder = solved != null,
                modifier = Modifier.testTag("career_case_card_${legalCase.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${legalCase.category} • ${legalCase.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = lexColors.gold
                        )
                        Text(legalCase.title, style = MaterialTheme.typography.titleMedium)
                        if (solved != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "✓ ${solved.outcomeType.title} • ${solved.scorePercent}% (нормы: ${solved.legalAccuracyPercent}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = lexColors.emerald
                            )
                        } else {
                            Text(
                                text = "Клиент: ${legalCase.clientName} • Премия до ${legalCase.rewardMoney} ₽",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onOpenCase(legalCase) },
                        enabled = clinicUnlocked,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("open_case_${legalCase.id}")
                    ) {
                        Icon(
                            imageVector = if (clinicUnlocked) Icons.Filled.Gavel else Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (solved != null) "Повторить" else "Вести")
                    }
                }
            }
        }

        // Interactive Career Tree
        item {
            EditorialSectionHeader(
                title = "Интерактивное дерево карьеры",
                subtitle = "Нажмите на любой этап или профессию, чтобы увидеть реальные требования законов РФ"
            )
        }

        // Chapter 1 playable trunk
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ЭТАПЫ ГЛАВЫ 1 (АКТИВНО В MVP)",
                    style = MaterialTheme.typography.labelMedium,
                    color = lexColors.emerald
                )
                WorldAndEventsData.careerNodes.filter { it.isPlayableInMvp }.forEach { node ->
                    val isCurrent = node.id == state.currentCareerNodeId
                    val isSelected = node.id == inspectedNode.id
                    CareerNodeRow(
                        node = node,
                        isCurrent = isCurrent,
                        isSelected = isSelected,
                        onClick = { inspectedNode = node }
                    )
                }
            }
        }

        // 7 Future Legal Branches (Roadmap transparently labeled per Section 17)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "7 ПРОФЕССИОНАЛЬНЫХ ВЕТВЕЙ (ДОРОЖНАЯ КАРТА • ГЛАВЫ 2–5)",
                    style = MaterialTheme.typography.labelMedium,
                    color = lexColors.gold
                )
                WorldAndEventsData.careerNodes.filter { !it.isPlayableInMvp }.forEach { node ->
                    CareerNodeRow(
                        node = node,
                        isCurrent = false,
                        isSelected = node.id == inspectedNode.id,
                        onClick = { inspectedNode = node }
                    )
                }
            }
        }

        // Detailed Node Inspector
        item {
            val readiness = calculateNodeReadiness(state, inspectedNode)
            LexCard(highlightBorder = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = inspectedNode.stage,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (inspectedNode.isPlayableInMvp) lexColors.emerald else lexColors.gold
                            )
                            Text(inspectedNode.title, style = MaterialTheme.typography.headlineSmall)
                        }
                        Icon(
                            imageVector = Icons.Filled.Timeline,
                            contentDescription = null,
                            tint = lexColors.gold
                        )
                    }
                    Text(inspectedNode.description, style = MaterialTheme.typography.bodyMedium)
                    LawCitationPill(citation = inspectedNode.lawBasis)

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Законодательные требования допуска (РФ):",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = inspectedNode.legalRequirementsRf,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Текущая готовность характеристик", style = MaterialTheme.typography.labelMedium)
                            Text("$readiness%", style = MaterialTheme.typography.labelMedium, color = lexColors.gold)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { readiness / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = lexColors.gold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ориентиры: Знания ${state.stats.legalKnowledge}/${inspectedNode.requiredKnowledge} • Практика ${state.stats.practicalExp}/${inspectedNode.requiredPractical} • Репутация ${state.stats.reputation}/${inspectedNode.requiredReputation} • Этика ${state.stats.ethics}/${inspectedNode.requiredEthics}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text("Ключевые задачи направления:", style = MaterialTheme.typography.titleSmall)
                    inspectedNode.keyActivities.forEach { act ->
                        Text("• $act", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Achievements & Portfolio
        item {
            EditorialSectionHeader(
                title = "Достижения и портфолио",
                subtitle = "Получено: ${state.achievements.size} из ${WorldAndEventsData.achievements.size}"
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WorldAndEventsData.achievements.forEach { ach ->
                    val unlocked = ach.id in state.achievements
                    LexCard(highlightBorder = unlocked) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (unlocked) lexColors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(ach.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = ach.description,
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

@Composable
private fun CareerNodeRow(
    node: CareerPathNode,
    isCurrent: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val lexColors = LocalLexColors.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = when {
            isCurrent -> lexColors.emeraldContainer
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected || isCurrent) 1.5.dp else 1.dp,
            color = when {
                isCurrent -> lexColors.emerald
                isSelected -> lexColors.gold
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("career_node_${node.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = node.branchTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (node.isPlayableInMvp) lexColors.emerald else lexColors.gold
                    )
                    if (isCurrent) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "• ВЫ ЗДЕСЬ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = lexColors.emerald
                        )
                    }
                }
                Text(node.title, style = MaterialTheme.typography.titleMedium)
            }
            Icon(
                imageVector = when {
                    isCurrent -> Icons.Filled.CheckCircle
                    node.isPlayableInMvp -> Icons.Filled.PlayArrow
                    else -> Icons.Filled.Lock
                },
                contentDescription = null,
                tint = if (isCurrent) lexColors.emerald else lexColors.gold,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun calculateNodeReadiness(state: GameState, node: CareerPathNode): Int {
    val k = if (node.requiredKnowledge <= 0) 1f else (state.stats.legalKnowledge.toFloat() / node.requiredKnowledge).coerceAtMost(1f)
    val p = if (node.requiredPractical <= 0) 1f else (state.stats.practicalExp.toFloat() / node.requiredPractical).coerceAtMost(1f)
    val r = if (node.requiredReputation <= 0) 1f else (state.stats.reputation.toFloat() / node.requiredReputation).coerceAtMost(1f)
    val e = if (node.requiredEthics <= 0) 1f else (state.stats.ethics.toFloat() / node.requiredEthics).coerceAtMost(1f)
    return (((k + p + r + e) / 4f) * 100f).toInt().coerceIn(0, 100)
}
