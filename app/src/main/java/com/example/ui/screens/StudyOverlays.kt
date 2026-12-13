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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.content.LegalCurriculumData
import com.example.data.local.GameSaveCodec
import com.example.data.local.StudyNoteEntity
import com.example.data.local.UserStudyQuestion
import com.example.ui.components.LawCitationPill
import com.example.ui.components.LexCard
import com.example.ui.components.OverlayTopBar
import com.example.ui.theme.LocalLexColors

@Composable
fun GlossaryOverlayScreen(
    masteredTermIds: List<String>,
    onMarkMastered: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }

    val categories = remember {
        listOf("Все") + LegalCurriculumData.glossaryTerms.map { it.category }.distinct()
    }
    val filtered = remember(query, selectedCategory) {
        LegalCurriculumData.glossaryTerms.filter { term ->
            val matchCat = selectedCategory == "Все" || term.category == selectedCategory
            val matchQ = query.isBlank() ||
                term.term.contains(query, ignoreCase = true) ||
                term.simpleExplanation.contains(query, ignoreCase = true) ||
                term.latinOrCode.contains(query, ignoreCase = true)
            matchCat && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = "Юридический глоссарий",
            subtitle = "Освоено терминов: ${masteredTermIds.size} из ${LegalCurriculumData.glossaryTerms.size}",
            onBack = onClose
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск термина или статьи...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { term ->
                val isMastered = term.id in masteredTermIds
                LexCard(highlightBorder = isMastered) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(term.term, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                            if (isMastered) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Освоено",
                                    tint = lexColors.emerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        LawCitationPill(citation = "${term.category} • ${term.latinOrCode}")
                        Text(
                            text = "Простыми словами: ${term.simpleExplanation}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Точное определение: ${term.legalDefinition}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "На практике: ${term.practiceExample}",
                            style = MaterialTheme.typography.bodySmall,
                            color = lexColors.gold
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { onMarkMastered(term.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("master_term_${term.id}")
                        ) {
                            Text(if (isMastered) "Повторить ещё раз" else "Закрепить термин (+1 Знания, +1 Грамотность)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomNotesOverlayScreen(
    notes: List<StudyNoteEntity>,
    onAddNote: (disciplineId: String, title: String, content: String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current

    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    var selectedDisciplineId by remember { mutableStateOf("tgp") }
    var activeQuizNote by remember { mutableStateOf<Pair<String, List<UserStudyQuestion>>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = "Мои учебные материалы",
            subtitle = "Добавляйте лекции и создавайте задания на их основе",
            onBack = {
                if (activeQuizNote != null) activeQuizNote = null else onClose()
            }
        )

        val quiz = activeQuizNote
        if (quiz != null) {
            UserNoteQuizView(
                noteTitle = quiz.first,
                questions = quiz.second,
                onDone = { activeQuizNote = null }
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LexCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Добавить собственный конспект / методичку", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Пишите определения через тире (например: «Оферта — предложение заключить договор»), и система автоматически сгенерирует тренировочный тест для самопроверки.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(LegalCurriculumData.disciplines) { d ->
                                    FilterChip(
                                        selected = selectedDisciplineId == d.id,
                                        onClick = { selectedDisciplineId = d.id },
                                        label = { Text(d.code) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = noteTitle,
                                onValueChange = { noteTitle = it },
                                label = { Text("Название темы или лекции") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_note_title_input")
                            )
                            OutlinedTextField(
                                value = noteBody,
                                onValueChange = { noteBody = it },
                                label = { Text("Текст конспекта (термин — определение)") },
                                minLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_note_body_input")
                            )
                            Button(
                                onClick = {
                                    if (noteTitle.isNotBlank() && noteBody.isNotBlank()) {
                                        onAddNote(selectedDisciplineId, noteTitle, noteBody)
                                        noteTitle = ""
                                        noteBody = ""
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_note_save_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Сохранить и создать задания")
                            }
                        }
                    }
                }

                if (notes.isEmpty()) {
                    item {
                        LexCard {
                            Text(
                                text = "Вы ещё не добавили собственные учебные материалы. Введите конспект выше — он сохранится в базе данных устройства и станет интерактивным тренажёром.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(notes, key = { it.id }) { note ->
                        val questions = remember(note.generatedQuestionsJson) {
                            GameSaveCodec.decodeUserQuestions(note.generatedQuestionsJson)
                        }
                        LexCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "Сгенерировано заданий: ${questions.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = lexColors.gold
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteNote(note.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Удалить конспект")
                                    }
                                }
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4
                                )
                                if (questions.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = { activeQuizNote = note.title to questions },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Пройти тренировку по конспекту")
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

@Composable
private fun UserNoteQuizView(
    noteTitle: String,
    questions: List<UserStudyQuestion>,
    onDone: () -> Unit
) {
    val lexColors = LocalLexColors.current
    var idx by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!finished) {
            val q = questions[idx]
            item {
                Text("Тренировка по «$noteTitle» • Вопрос ${idx + 1}/${questions.size}", style = MaterialTheme.typography.labelMedium, color = lexColors.gold)
                Spacer(Modifier.height(6.dp))
                LexCard {
                    Text(q.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                }
            }
            q.options.forEachIndexed { oIdx, opt ->
                val answered = picked != null
                val isCorrect = oIdx == q.correctIndex
                item {
                    Surface(
                        onClick = {
                            if (picked == null) {
                                picked = oIdx
                                if (isCorrect) score++
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = when {
                            answered && isCorrect -> lexColors.emeraldContainer
                            answered && picked == oIdx && !isCorrect -> lexColors.burgundyContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        if (idx + 1 < questions.size) {
                            idx++
                            picked = null
                        } else {
                            finished = true
                        }
                    },
                    enabled = picked != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (idx + 1 < questions.size) "Далее →" else "Показать результат")
                }
            }
        } else {
            item {
                LexCard(highlightBorder = true) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Самопроверка завершена!", style = MaterialTheme.typography.headlineSmall)
                        Text("Верных ответов: $score из ${questions.size}", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                            Text("Вернуться к конспектам")
                        }
                    }
                }
            }
        }
    }
}
