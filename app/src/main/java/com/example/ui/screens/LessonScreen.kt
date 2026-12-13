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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.engine.GameEngine
import com.example.domain.model.LessonSession
import com.example.ui.components.LawCitationPill
import com.example.ui.components.LexCard
import com.example.ui.components.OverlayTopBar
import com.example.ui.theme.LocalLexColors

@Composable
fun LessonScreen(
    lesson: LessonSession,
    onCompleteLesson: (
        correctAnswers: Int,
        totalQuestions: Int,
        missedTopics: List<String>
    ) -> GameEngine.LessonCompletionResult,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)

    val lexColors = LocalLexColors.current
    var phase by remember(lesson.id) { mutableIntStateOf(0) } // 0 = notes, 1 = quiz, 2 = summary
    var questionIndex by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedOption by remember(lesson.id) { mutableStateOf<Int?>(null) }
    var answeredCurrent by remember(lesson.id) { mutableStateOf(false) }
    var correctCount by remember(lesson.id) { mutableIntStateOf(0) }
    var missedTopics by remember(lesson.id) { mutableStateOf(listOf<String>()) }
    var completionResult by remember(lesson.id) { mutableStateOf<GameEngine.LessonCompletionResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = lesson.title,
            subtitle = "${lesson.kind.label} • Проверка реального понимания",
            onBack = onClose
        )

        val progress = when (phase) {
            0 -> 0.25f
            1 -> 0.35f + (questionIndex.toFloat() / lesson.questions.size.coerceAtLeast(1)) * 0.55f
            else -> 1f
        }
        LinearProgressIndicator(
            progress = { progress },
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
                .testTag("lesson_phase_$phase"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (phase) {
                0 -> {
                    item {
                        Text(
                            text = "Учебный материал занятия",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Внимательно изучите тезисы и ссылки на нормы — реальное освоение темы начисляется только по итогам проверки понимания.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    lesson.lectureNotes.forEach { note ->
                        item {
                            LexCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(note.heading, style = MaterialTheme.typography.titleLarge)
                                    Text(note.body, style = MaterialTheme.typography.bodyMedium)
                                    if (note.lawCitation != null) {
                                        LawCitationPill(citation = note.lawCitation)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val q = lesson.questions.getOrNull(questionIndex)
                    if (q != null) {
                        item {
                            Text(
                                text = "Вопрос ${questionIndex + 1} из ${lesson.questions.size} • ${q.topicTag}",
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.gold
                            )
                            Spacer(Modifier.height(4.dp))
                            LexCard {
                                Text(
                                    text = q.prompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        q.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            item {
                                val borderColor = when {
                                    answeredCurrent && isCorrect -> lexColors.emerald
                                    answeredCurrent && isSelected && !isCorrect -> lexColors.burgundy
                                    isSelected -> lexColors.gold
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                Surface(
                                    onClick = {
                                        if (!answeredCurrent) {
                                            selectedOption = idx
                                            answeredCurrent = true
                                            if (idx == q.correctIndex) {
                                                correctCount++
                                            } else {
                                                missedTopics = (missedTopics + q.topicTag).distinct()
                                            }
                                        }
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    color = when {
                                        answeredCurrent && isCorrect -> lexColors.emeraldContainer
                                        answeredCurrent && isSelected && !isCorrect -> lexColors.burgundyContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(if (isSelected || (answeredCurrent && isCorrect)) 1.5.dp else 1.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lesson_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (answeredCurrent && isCorrect) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = "Верно",
                                                tint = lexColors.emerald,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (answeredCurrent && isSelected) {
                                            Icon(
                                                Icons.Filled.Cancel,
                                                contentDescription = "Ошибка",
                                                tint = lexColors.burgundy,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (answeredCurrent) {
                            item {
                                LexCard(highlightBorder = true) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (selectedOption == q.correctIndex) "Верный вывод!" else "Разбор ошибки",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selectedOption == q.correctIndex) lexColors.emerald else lexColors.burgundy
                                        )
                                        Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                                        LawCitationPill(citation = q.lawCitation)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val res = completionResult
                    if (res != null) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = if (res.accuracyPercent >= 60) lexColors.emeraldContainer else lexColors.goldContainer,
                                border = BorderStroke(1.5.dp, lexColors.gold)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.School, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Итоги занятия",
                                            style = MaterialTheme.typography.headlineSmall
                                        )
                                    }
                                    Text(
                                        text = "Верных ответов: $correctCount из ${lesson.questions.size} (${res.accuracyPercent}%)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Прирост реального освоения темы: +${res.masteryGained}%",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (res.assignedGrade != null) {
                                        Text(
                                            text = "Экзаменационная оценка: ${GameEngine.gradeLabel(res.assignedGrade)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = lexColors.onGoldContainer
                                        )
                                    }
                                    if (res.fatiguePenaltyApplied) {
                                        Text(
                                            text = "Внимание: вы пришли на занятие уставшим (<25% энергии), поэтому усвоение снижено на 30%.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = lexColors.burgundy
                                        )
                                    }
                                }
                            }
                        }
                        if (missedTopics.isNotEmpty()) {
                            item {
                                LexCard {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Темы для дополнительного повторения:",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        missedTopics.forEach { t ->
                                            Text("• $t", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(tonalElevation = 3.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                when (phase) {
                    0 -> Button(
                        onClick = { phase = 1 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_start_quiz_button")
                    ) {
                        Text("Перейти к проверке понимания (${lesson.questions.size} вопр.)")
                    }
                    1 -> Button(
                        onClick = {
                            if (questionIndex + 1 < lesson.questions.size) {
                                questionIndex++
                                selectedOption = null
                                answeredCurrent = false
                            } else {
                                completionResult = onCompleteLesson(
                                    correctCount,
                                    lesson.questions.size,
                                    missedTopics
                                )
                                phase = 2
                            }
                        },
                        enabled = answeredCurrent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_next_question_button")
                    ) {
                        Text(
                            if (questionIndex + 1 < lesson.questions.size) "Следующий вопрос →" else "Подвести итоги"
                        )
                    }
                    else -> Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_done_button")
                    ) {
                        Text("Вернуться к обучению")
                    }
                }
            }
        }
    }
}
