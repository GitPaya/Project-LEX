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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.LegalCasesData
import com.example.data.content.LegalCurriculumData
import com.example.domain.engine.GameEngine
import com.example.domain.model.GameState
import com.example.domain.model.LessonSession
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LexCard
import com.example.ui.theme.LocalLexColors

@Composable
fun HomeScreen(
    state: GameState,
    recommendedLesson: LessonSession?,
    onStartLesson: (LessonSession) -> Unit,
    onOpenNextEvent: () -> Unit,
    onOpenClinicCase: () -> Unit,
    onSleepNextDay: () -> Unit,
    onOpenGlossary: () -> Unit,
    onGoToStudy: () -> Unit,
    onGoToCareer: () -> Unit
) {
    val lexColors = LocalLexColors.current
    val realMastery = GameEngine.calculateOverallRealMastery(state)
    val gameProgress = GameEngine.calculateGameProgressPercent(state)
    val examsPassed = LegalCurriculumData.disciplines.count { (state.disciplines[it.id]?.examGrade ?: 0) >= 3 }
    val clinicUnlocked = "legal_clinic" in state.unlockedLocations

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialHeroBanner(
                drawableRes = R.drawable.img_hero_university_1797137870367,
                contentDescription = "Главный корпус университета",
                eyebrow = "Семестр ${state.time.semester} • Неделя ${state.time.week} • ${state.time.dayName}",
                title = state.character.universityName,
                subtitle = "${state.character.programName} • Ориентир: ${state.character.aspirationTitle}",
                height = 178.dp
            )
        }

        // Fatigue / Burnout Warning Banner
        if (state.stats.energy < 25 || state.stats.wellbeing < 35) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = lexColors.burgundyContainer,
                    border = BorderStroke(1.dp, lexColors.burgundy)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = lexColors.burgundy
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Риск учебного выгорания",
                                style = MaterialTheme.typography.titleSmall,
                                color = lexColors.onBurgundyContainer
                            )
                            Text(
                                text = "Низкая энергия снижает качество усвоения материала на 30%. Отдохните в общежитии или сходите в кофейню.",
                                style = MaterialTheme.typography.bodySmall,
                                color = lexColors.onBurgundyContainer
                            )
                        }
                    }
                }
            }
        }

        // Chapter 1 Completion Celebration
        if (state.chapterCompleted) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = lexColors.emeraldContainer,
                    border = BorderStroke(1.5.dp, lexColors.emerald)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Глава 1 завершена: Первая сессия закрыта!",
                            style = MaterialTheme.typography.titleMedium,
                            color = lexColors.onEmeraldContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Вы сдали все три дисциплины и получили практику в клинике. Можно продолжать разбирать оставшиеся дела, улучшать оценки и изучать карту карьеры.",
                            style = MaterialTheme.typography.bodySmall,
                            color = lexColors.onEmeraldContainer
                        )
                    }
                }
            }
        }

        // Dual Progress Card: Real Educational Mastery vs Game Progress (Section 11)
        item {
            LexCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Прогресс 1 семестра",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Экзамены: $examsPassed/${LegalCurriculumData.disciplines.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = lexColors.gold
                        )
                    }

                    ProgressBarBlock(
                        label = "Реальное освоение знаний (проверенные ответы и дела)",
                        percent = realMastery,
                        color = lexColors.emerald
                    )
                    ProgressBarBlock(
                        label = "Игровой прогресс Главы 1 (события и этапы)",
                        percent = gameProgress,
                        color = lexColors.gold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MiniMetricTile(
                            title = "Дела клиники",
                            value = "${state.completedCases.size}/${LegalCasesData.cases.size}",
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricTile(
                            title = "Термины",
                            value = "${state.masteredTermIds.size}/${LegalCurriculumData.glossaryTerms.size}",
                            modifier = Modifier.weight(1f)
                        )
                        MiniMetricTile(
                            title = "Этика",
                            value = "${state.stats.ethics}/100",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Recommended Next Action
        item {
            EditorialSectionHeader(
                title = "Ближайшие действия",
                subtitle = "Сейчас: ${state.time.dayName}, ${state.time.slot.label.lowercase()}"
            )
            Spacer(Modifier.height(10.dp))

            if (recommendedLesson != null) {
                LexCard(
                    onClick = { onStartLesson(recommendedLesson) },
                    highlightBorder = true,
                    modifier = Modifier.testTag("home_recommended_lesson_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = lexColors.goldContainer,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = lexColors.onGoldContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Рекомендуемое занятие • ${recommendedLesson.kind.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.gold
                            )
                            Text(
                                text = recommendedLesson.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Энергия: -${recommendedLesson.energyCost}% • Проверка понимания",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Начать",
                            tint = lexColors.gold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            // Quick Action Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.Explore,
                    title = "Событие дня",
                    subtitle = "Решения и последствия (${state.completedEventIds.size}/12)",
                    onClick = onOpenNextEvent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_event_button")
                )
                QuickActionCard(
                    icon = Icons.Filled.Gavel,
                    title = "Клиника: дела",
                    subtitle = if (clinicUnlocked) "4 реальных кейса РФ" else "После 1-й лекции",
                    onClick = onOpenClinicCase,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_clinic_button")
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.MenuBook,
                    title = "Глоссарий",
                    subtitle = "Юр. термины просто",
                    onClick = onOpenGlossary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_glossary_button")
                )
                QuickActionCard(
                    icon = Icons.Filled.Bedtime,
                    title = "Отдых и сон",
                    subtitle = "+75% энергии, новый день",
                    onClick = onSleepNextDay,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_sleep_button")
                )
            }
        }

        // Quick navigation strip to full modules
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onGoToStudy,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Все дисциплины")
                }
                OutlinedButton(
                    onClick = onGoToCareer,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Карта карьеры")
                }
            }
        }

        // Recent Chronicle
        if (state.chronicle.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    title = "Хроника пути",
                    subtitle = "Последние решения и их итоги"
                )
                Spacer(Modifier.height(8.dp))
                LexCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        state.chronicle.take(4).forEach { entry ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "День ${entry.day}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = entry.description,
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
private fun ProgressBarBlock(
    label: String,
    percent: Int,
    color: androidx.compose.ui.graphics.Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun MiniMetricTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lexColors = LocalLexColors.current
    LexCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = lexColors.gold,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2
            )
        }
    }
}
