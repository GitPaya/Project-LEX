package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.local.GameSaveEntity
import com.example.data.local.LexRepository
import com.example.domain.model.GameState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LegalAvatarBadge
import com.example.ui.components.LexCard
import com.example.ui.components.OverlayTopBar
import com.example.ui.components.StatProgressRow
import com.example.ui.theme.LocalLexColors

@Composable
fun ProfileScreen(
    state: GameState,
    onToggleTheme: () -> Unit,
    onOpenSaveManager: () -> Unit,
    onStartNewCharacter: () -> Unit
) {
    val lexColors = LocalLexColors.current
    var showNewGameDialog by remember { mutableStateOf(false) }

    if (showNewGameDialog) {
        AlertDialog(
            onDismissRequest = { showNewGameDialog = false },
            title = { Text("Начать путь заново?") },
            text = { Text("Вы перейдёте к созданию нового персонажа. Советуем предварительно сделать ручное сохранение в Менеджере сохранений.") },
            confirmButton = {
                Button(onClick = {
                    showNewGameDialog = false
                    onStartNewCharacter()
                }) { Text("Создать нового") }
            },
            dismissButton = {
                TextButton(onClick = { showNewGameDialog = false }) { Text("Отмена") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Character Dossier Header
        item {
            LexCard(highlightBorder = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LegalAvatarBadge(
                            name = state.character.name,
                            avatarIndex = state.character.avatarIndex,
                            size = 62.dp
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.character.name, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = state.character.universityName,
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.gold
                            )
                            Text(
                                text = "${state.character.programName} • 1 курс",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(state.character.bio, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Settings & Save Actions
        item {
            LexCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = lexColors.gold
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Тёмная тема оформления", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (state.isDarkTheme) "Вечерняя библиотека" else "Светлый пергамент",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.isDarkTheme,
                            onCheckedChange = { onToggleTheme() },
                            modifier = Modifier.testTag("profile_theme_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onOpenSaveManager,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_save_manager_btn")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Сохранения и JSON")
                        }
                        OutlinedButton(
                            onClick = { showNewGameDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Новый герой")
                        }
                    }
                }
            }
        }

        // All 12 Core Characteristics with Gameplay Impact Explanations
        item {
            EditorialSectionHeader(
                title = "Характеристики персонажа",
                subtitle = "Каждый параметр влияет на проверки в делах, диалогах и экзаменах"
            )
            Spacer(Modifier.height(10.dp))
            LexCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val s = state.stats
                    StatProgressRow("Юридические знания", s.legalKnowledge, "Открывает клинику, усиливает квалификацию норм права", lexColors.gold)
                    StatProgressRow("Логическое мышление", s.logic, "Помогает выявлять логические ошибки оппонентов", MaterialTheme.colorScheme.primary)
                    StatProgressRow("Аналитические способности", s.analytics, "Повышает точность анализа документов и доказательств", MaterialTheme.colorScheme.primary)
                    StatProgressRow("Красноречие", s.eloquence, "Усиливает прения, устные ответы и выступления в суде", lexColors.gold)
                    StatProgressRow("Навыки переговоров", s.negotiation, "Открывает выгодные мировые соглашения", lexColors.emerald)
                    StatProgressRow("Грамотность", s.literacy, "Качество юридических документов и конспектов", MaterialTheme.colorScheme.primary)
                    StatProgressRow("Практический опыт", s.practicalExp, "Доступ к сложным делам и стажировке в юрфирме", lexColors.emerald)
                    StatProgressRow("Репутация", s.reputation, "Отношение преподавателей, деканата и работодателей", lexColors.gold)
                    StatProgressRow("Профессиональная этика", s.ethics, "Честность, тайна клиента и отказ от неэтичных ходов", lexColors.emerald)
                    StatProgressRow("Профессиональные связи", s.connections, "Поддержка одногруппников, наставников и юристов", MaterialTheme.colorScheme.primary)
                    StatProgressRow("Энергия", s.energy, "При энергии < 25% снижается усвоение материала", if (s.energy < 25) lexColors.burgundy else lexColors.gold)
                    StatProgressRow("Самочувствие и баланс", s.wellbeing, "Защита от учебного выгорания и стресса", if (s.wellbeing < 35) lexColors.burgundy else lexColors.emerald)
                }
            }
        }

        // Financial Ledger
        item {
            EditorialSectionHeader(
                title = "Финансовое положение",
                subtitle = "Текущий баланс: ${state.stats.money} ₽"
            )
            Spacer(Modifier.height(8.dp))
            LexCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.financeLog.isEmpty()) {
                        Text("Операций пока нет.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        state.financeLog.take(8).forEach { rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "День ${rec.day} • ${rec.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${if (rec.amount >= 0) "+" else ""}${rec.amount} ₽",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (rec.amount >= 0) lexColors.emerald else lexColors.burgundy
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full Personal Chronicle
        item {
            EditorialSectionHeader(
                title = "Личная история персонажа",
                subtitle = "Всего записей: ${state.chronicle.size}"
            )
            Spacer(Modifier.height(8.dp))
            LexCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.chronicle.take(12).forEach { entry ->
                        Column {
                            Text(
                                text = "Нед. ${entry.week}, День ${entry.day} • ${entry.title}",
                                style = MaterialTheme.typography.titleSmall
                            )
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

@Composable
fun SaveManagerOverlayScreen(
    saves: List<GameSaveEntity>,
    onSaveSlot: (slotId: String, label: String) -> Unit,
    onLoadSlot: (slotId: String) -> Unit,
    onDeleteSlot: (slotId: String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current
    val clipboard = LocalClipboardManager.current

    var exportedPreview by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var statusNote by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = "Сохранения и экспорт JSON",
            subtitle = "Автосохранение, слоты и резервные копии",
            onBack = onClose
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Manual Save Slots
            item {
                EditorialSectionHeader(
                    title = "Ручные слоты сохранения",
                    subtitle = "Автосохранение обновляется автоматически после каждого шага"
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("slot_1" to "Слот 1", "slot_2" to "Слот 2", "slot_3" to "Слот 3").forEach { (id, label) ->
                        Button(
                            onClick = { onSaveSlot(id, label) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_$id"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text("В $label", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Saved entries in Room
            items(saves, key = { it.slotId }) { save ->
                LexCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(save.saveName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = save.summaryText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onLoadSlot(save.slotId) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("load_${save.slotId}")
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Загрузить")
                        }
                        if (save.slotId != LexRepository.AUTOSAVE_SLOT_ID) {
                            IconButton(
                                onClick = { onDeleteSlot(save.slotId) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Удалить слот")
                            }
                        }
                    }
                }
            }

            // Export JSON
            item {
                LexCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Экспорт сохранения (JSON)", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Скопируйте JSON-код сохранения, чтобы перенести прогресс или сделать резервную копию.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                val json = onExportJson()
                                exportedPreview = json
                                clipboard.setText(AnnotatedString(json))
                                statusNote = "JSON сохранения скопирован в буфер обмена (${json.length} символов)."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("export_json_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Сформировать и скопировать JSON")
                        }
                        if (exportedPreview.isNotBlank()) {
                            OutlinedTextField(
                                value = exportedPreview.take(400) + if (exportedPreview.length > 400) "..." else "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Фрагмент экспортированного JSON") },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Import JSON with corruption validation
            item {
                LexCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Импорт сохранения (JSON)", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Вставьте ранее экспортированный JSON. Система проверит целостность и защитит игру от повреждённых файлов.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = importText,
                            onValueChange = { importText = it },
                            label = { Text("Вставьте JSON сохранения") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_json_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    importText = clipboard.getText()?.text.orEmpty()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Из буфера")
                            }
                            Button(
                                onClick = {
                                    val ok = onImportJson(importText)
                                    statusNote = if (ok) {
                                        "Прогресс успешно восстановлен из JSON!"
                                    } else {
                                        "Ошибка: повреждённый или неверный JSON."
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_json_submit")
                            ) {
                                Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Импортировать")
                            }
                        }
                        if (statusNote != null) {
                            Text(
                                text = statusNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = lexColors.gold
                            )
                        }
                    }
                }
            }
        }
    }
}
