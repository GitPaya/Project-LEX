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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.EventChoice
import com.example.domain.model.GameEvent
import com.example.domain.model.InboxMessage
import com.example.domain.model.NpcCharacter
import com.example.domain.model.NpcDialogueChoice
import com.example.domain.model.PlayerStats
import com.example.ui.components.LegalAvatarBadge
import com.example.ui.components.LexCard
import com.example.ui.components.OverlayTopBar
import com.example.ui.theme.LocalLexColors

@Composable
fun EventModalScreen(
    event: GameEvent,
    onChoose: (EventChoice) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current
    var resolvedChoice by remember(event.id) { mutableStateOf<EventChoice?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = event.title,
            subtitle = "Событие • ${event.locationTag}",
            onBack = onClose
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LexCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(event.locationTag.uppercase(), style = MaterialTheme.typography.labelMedium, color = lexColors.gold)
                        Spacer(Modifier.height(6.dp))
                        Text(event.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (resolvedChoice == null) {
                item {
                    Text("Ваше решение:", style = MaterialTheme.typography.titleLarge)
                }
                items(event.choices) { choice ->
                    LexCard(
                        onClick = {
                            resolvedChoice = choice
                            onChoose(choice)
                        },
                        highlightBorder = false,
                        modifier = Modifier.testTag("event_choice_${choice.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(choice.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = choice.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = lexColors.gold
                            )
                        }
                    }
                }
            } else {
                val chosen = resolvedChoice!!
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = lexColors.emeraldContainer,
                        border = BorderStroke(1.5.dp, lexColors.emerald)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Последствия решения",
                                style = MaterialTheme.typography.titleMedium,
                                color = lexColors.onEmeraldContainer
                            )
                            Text(
                                text = chosen.outcomeText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = lexColors.onEmeraldContainer
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_close_button")
                    ) {
                        Text("Продолжить путь")
                    }
                }
            }
        }
    }
}

@Composable
fun NpcDialogueScreen(
    npc: NpcCharacter,
    relationScore: Int,
    playerStats: PlayerStats,
    onSelectChoice: (NpcDialogueChoice) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current
    val dialogue = npc.dialogues.first()
    var pickedChoice by remember(npc.id) { mutableStateOf<NpcDialogueChoice?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = npc.name,
            subtitle = "${npc.role} • Доверие: $relationScore/100",
            onBack = onClose
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LexCard {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegalAvatarBadge(name = npc.name, avatarIndex = 2, size = 54.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(npc.greeting, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Характер: ${npc.trait}",
                                style = MaterialTheme.typography.labelSmall,
                                color = lexColors.gold
                            )
                        }
                    }
                }
            }

            item {
                LexCard(highlightBorder = true) {
                    Text(
                        text = dialogue.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            if (pickedChoice == null) {
                items(dialogue.options) { opt ->
                    val unlocked = opt.minStatCheck?.invoke(playerStats) ?: true
                    LexCard(
                        onClick = if (unlocked) {
                            {
                                pickedChoice = opt
                                onSelectChoice(opt)
                            }
                        } else null,
                        modifier = Modifier.testTag("npc_opt_${opt.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (opt.requiredStatLabel != null) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (unlocked) "✓ Доступно (${opt.requiredStatLabel})"
                                    else "Недостаточно навыка: ${opt.requiredStatLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) lexColors.emerald else lexColors.burgundy
                                )
                            }
                        }
                    }
                }
            } else {
                val chosen = pickedChoice!!
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = lexColors.goldContainer,
                        border = BorderStroke(1.dp, lexColors.gold)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Ответ собеседника",
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.onGoldContainer
                            )
                            Text(
                                text = chosen.response,
                                style = MaterialTheme.typography.bodyMedium,
                                color = lexColors.onGoldContainer
                            )
                            Text(
                                text = "Изменение доверия: ${if (chosen.relationDelta >= 0) "+" else ""}${chosen.relationDelta}",
                                style = MaterialTheme.typography.labelMedium,
                                color = lexColors.onGoldContainer
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Завершить беседу")
                    }
                }
            }
        }
    }
}

@Composable
fun InboxScreen(
    messages: List<InboxMessage>,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val lexColors = LocalLexColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        OverlayTopBar(
            title = "Сообщения и уведомления",
            subtitle = "Деканат, кураторы и одногруппники",
            onBack = onClose
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    LexCard {
                        Text(
                            text = "Новых сообщений пока нет.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(messages) { msg ->
                    LexCard {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(msg.senderName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "День ${msg.day}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = lexColors.gold
                                )
                            }
                            Text(
                                text = msg.subject,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = msg.body,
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
