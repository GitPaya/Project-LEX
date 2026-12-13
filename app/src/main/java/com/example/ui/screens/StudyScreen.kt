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
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.LegalCurriculumData
import com.example.domain.engine.GameEngine
import com.example.domain.model.GameState
import com.example.domain.model.LessonKind
import com.example.domain.model.LessonSession
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LexCard
import com.example.ui.theme.LocalLexColors

@Composable
fun StudyScreen(
    state: GameState,
    customNotesCount: Int,
    onOpenLesson: (LessonSession) -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenCustomNotes: () -> Unit
) {
    val lexColors = LocalLexColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("study_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialHeroBanner(
                drawableRes = R.drawable.img_campus_library_1797137872132,
                contentDescription = "Научная юридическая библиотека",
                eyebrow = "Система реального обучения",
                title = "Учебная программа 1 семестра",
                subtitle = "Посещение пары даёт допуск, но реальное освоение растёт только при верных ответах и решении задач.",
                height = 172.dp
            )
        }

        // Quick Tools: Glossary & User's Own Study Materials (Section 11)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onOpenGlossary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_open_glossary_btn")
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Глоссарий (${state.masteredTermIds.size}/${LegalCurriculumData.glossaryTerms.size})")
                }
                OutlinedButton(
                    onClick = onOpenCustomNotes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("study_open_notes_btn")
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Мои конспекты ($customNotesCount)")
                }
            }
        }

        item {
            EditorialSectionHeader(
                title = "Дисциплины 1 курса",
                subtitle = "Сдайте все 3 экзамена/зачёта для закрытия первой сессии (доступны пересдачи)"
            )
        }

        items(LegalCurriculumData.disciplines) { disc ->
            val progress = state.disciplines[disc.id]
            val mastery = progress?.realMastery ?: 0
            val grade = progress?.examGrade

            LexCard(modifier = Modifier.testTag("discipline_card_${disc.id}")) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${disc.code} • ${disc.professorName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.gold
                            )
                            Text(disc.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Механика: ${disc.mechanicName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (grade != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (grade >= 4) lexColors.emeraldContainer else if (grade == 3) lexColors.goldContainer else lexColors.burgundyContainer
                            ) {
                                Text(
                                    text = "Оценка: $grade",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (grade >= 4) lexColors.onEmeraldContainer else if (grade == 3) lexColors.onGoldContainer else lexColors.onBurgundyContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Separate Attendance vs Real Mastery (Section 11)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Реальное освоение: $mastery% (Лекций: ${progress?.lecturesAttended ?: 0}, Семинаров: ${progress?.seminarsCompleted ?: 0})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (mastery / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = lexColors.emerald,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    if (!progress?.weakTopics.isNullOrEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = lexColors.burgundyContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "Требует повторения: ${progress?.weakTopics?.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = lexColors.onBurgundyContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Lessons List
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        disc.lessons.forEach { lesson ->
                            val isDone = lesson.id in state.completedLessonIds
                            val isExamRetake = lesson.kind == LessonKind.EXAM && grade != null && grade < 5

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (lesson.kind == LessonKind.EXAM) lexColors.gold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = lesson.kind.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = lexColors.gold
                                            )
                                            if (isDone) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = "Пройдено",
                                                    tint = lexColors.emerald,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Text(lesson.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "Энергия -${lesson.energyCost}% • Вопросов: ${lesson.questions.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (lesson.kind == LessonKind.EXAM && grade != null) {
                                        OutlinedButton(
                                            onClick = { onOpenLesson(lesson) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("lesson_btn_${lesson.id}")
                                        ) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isExamRetake) "Пересдать" else "Повторить")
                                        }
                                    } else {
                                        Button(
                                            onClick = { onOpenLesson(lesson) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("lesson_btn_${lesson.id}")
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isDone) "Повторить" else "Пройти")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (grade != null) {
                        Text(
                            text = "Итог по предмету: ${GameEngine.gradeLabel(grade)} • Пересдач: ${progress?.retakesCount ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
