package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.WorldAndEventsData
import com.example.domain.model.StatDelta
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LegalAvatarBadge
import com.example.ui.components.LexCard
import com.example.ui.theme.LocalLexColors

private val sampleNames = listOf(
    "Александр Соловьёв",
    "Екатерина Волкова",
    "Дмитрий Орлов",
    "Анастасия Белова",
    "Михаил Громов",
    "Софья Кузнецова"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterCreationScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onCreateComplete: (
        name: String,
        avatarIndex: Int,
        universityId: String,
        backgroundId: String,
        interestId: String,
        aspirationId: String,
        bonusAllocations: StatDelta
    ) -> Unit
) {
    val lexColors = LocalLexColors.current

    var name by rememberSaveable { mutableStateOf("Александр Соловьёв") }
    var avatarIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedUniId by rememberSaveable { mutableStateOf(WorldAndEventsData.universities.first().id) }
    var selectedBgId by rememberSaveable { mutableStateOf(WorldAndEventsData.backgrounds.first().id) }
    var selectedInterestId by rememberSaveable { mutableStateOf(WorldAndEventsData.interests.first().id) }
    var selectedAspirationId by rememberSaveable { mutableStateOf(WorldAndEventsData.aspirations.first().id) }

    var bonusKnowledge by rememberSaveable { mutableIntStateOf(2) }
    var bonusLogic by rememberSaveable { mutableIntStateOf(2) }
    var bonusEloquence by rememberSaveable { mutableIntStateOf(1) }
    var bonusAnalytics by rememberSaveable { mutableIntStateOf(1) }
    val totalPool = 6
    val remainingPoints = totalPool - (bonusKnowledge + bonusLogic + bonusEloquence + bonusAnalytics)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("character_creation_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LEX — Путь юриста",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Глава 1 • Поступление на 1 курс",
                            style = MaterialTheme.typography.labelMedium,
                            color = lexColors.gold
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Сменить тему",
                            tint = lexColors.gold
                        )
                    }
                }
            }

            item {
                EditorialHeroBanner(
                    drawableRes = R.drawable.img_hero_university_1797137870367,
                    contentDescription = "Главный корпус юридического факультета",
                    eyebrow = "Образовательная карьерная RPG",
                    title = "От первого конспекта до зала суда",
                    subtitle = "Реальное российское право, многоэтапные дела клиники и честная система освоения знаний.",
                    height = 190.dp
                )
            }

            // 1. Name and Avatar
            item {
                EditorialSectionHeader(
                    title = "1. Личное дело абитуриента",
                    subtitle = "Создайте вымышленного героя или собственное виртуальное отражение"
                )
                Spacer(Modifier.height(10.dp))
                LexCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LegalAvatarBadge(name = name, avatarIndex = avatarIndex, size = 56.dp)
                            OutlinedTextField(
                                value = name,
                                onValueChange = { if (it.length <= 36) name = it },
                                label = { Text("Имя и фамилия") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("character_name_input")
                            )
                            IconButton(
                                onClick = {
                                    val next = sampleNames.random()
                                    name = next
                                    avatarIndex = (avatarIndex + 1) % 6
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Casino,
                                    contentDescription = "Случайное имя",
                                    tint = lexColors.gold
                                )
                            }
                        }
                        Text(
                            text = "Стиль герба / аватара:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (i in 0..5) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    border = if (avatarIndex == i) BorderStroke(2.dp, lexColors.gold) else null,
                                    modifier = Modifier
                                        .clickable { avatarIndex = i }
                                        .padding(2.dp)
                                ) {
                                    LegalAvatarBadge(name = name, avatarIndex = i, size = 40.dp)
                                }
                            }
                        }
                    }
                }
            }

            // 2. University & Program
            item {
                EditorialSectionHeader(
                    title = "2. Университет и направление",
                    subtitle = "Влияет на стартовые бонусы и размер академической стипендии"
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WorldAndEventsData.universities.forEach { uni ->
                        val selected = uni.id == selectedUniId
                        LexCard(
                            onClick = { selectedUniId = uni.id },
                            highlightBorder = selected,
                            modifier = Modifier.testTag("uni_card_${uni.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = uni.shortName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Выбрано",
                                            tint = lexColors.gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${uni.programName} • ${uni.city}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = lexColors.gold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = uni.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "${uni.bonusLabel} • Стипендия ${uni.stipendRub} ₽/мес",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = lexColors.emerald
                                )
                            }
                        }
                    }
                }
            }

            // 3. Starting Background
            item {
                EditorialSectionHeader(
                    title = "3. Стартовые обстоятельства",
                    subtitle = "Определяют начальный капитал, связи и характер героя"
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorldAndEventsData.backgrounds.forEach { bg ->
                        val selected = bg.id == selectedBgId
                        LexCard(
                            onClick = { selectedBgId = bg.id },
                            highlightBorder = selected
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(bg.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${bg.statBonus.money} ₽",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = lexColors.gold
                                    )
                                }
                                Text(
                                    text = bg.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. Personal Interest & Career Aspiration
            item {
                EditorialSectionHeader(
                    title = "4. Интересы и карьерная мечта",
                    subtitle = "Направление можно будет менять на протяжении жизни персонажа"
                )
                Spacer(Modifier.height(10.dp))
                LexCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Личный интерес:", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WorldAndEventsData.interests.forEach { item ->
                                FilterChip(
                                    selected = item.id == selectedInterestId,
                                    onClick = { selectedInterestId = item.id },
                                    label = { Text(item.title) }
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Профессиональная цель:", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WorldAndEventsData.aspirations.forEach { asp ->
                                FilterChip(
                                    selected = asp.id == selectedAspirationId,
                                    onClick = { selectedAspirationId = asp.id },
                                    label = { Text(asp.title) }
                                )
                            }
                        }
                    }
                }
            }

            // 5. Stat Distribution
            item {
                EditorialSectionHeader(
                    title = "5. Распределение способностей",
                    subtitle = "Свободных очков: $remainingPoints из $totalPool"
                )
                Spacer(Modifier.height(10.dp))
                LexCard {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatPointRow(
                            label = "Юридические знания",
                            points = bonusKnowledge,
                            canInc = remainingPoints > 0 && bonusKnowledge < 4,
                            canDec = bonusKnowledge > 0,
                            onInc = { bonusKnowledge++ },
                            onDec = { bonusKnowledge-- }
                        )
                        StatPointRow(
                            label = "Логическое мышление",
                            points = bonusLogic,
                            canInc = remainingPoints > 0 && bonusLogic < 4,
                            canDec = bonusLogic > 0,
                            onInc = { bonusLogic++ },
                            onDec = { bonusLogic-- }
                        )
                        StatPointRow(
                            label = "Аналитические способности",
                            points = bonusAnalytics,
                            canInc = remainingPoints > 0 && bonusAnalytics < 4,
                            canDec = bonusAnalytics > 0,
                            onInc = { bonusAnalytics++ },
                            onDec = { bonusAnalytics-- }
                        )
                        StatPointRow(
                            label = "Красноречие",
                            points = bonusEloquence,
                            canInc = remainingPoints > 0 && bonusEloquence < 4,
                            canDec = bonusEloquence > 0,
                            onInc = { bonusEloquence++ },
                            onDec = { bonusEloquence-- }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onCreateComplete(
                            name,
                            avatarIndex,
                            selectedUniId,
                            selectedBgId,
                            selectedInterestId,
                            selectedAspirationId,
                            StatDelta(
                                legalKnowledge = bonusKnowledge * 2,
                                logic = bonusLogic * 2,
                                analytics = bonusAnalytics * 2,
                                eloquence = bonusEloquence * 2
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_game_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Filled.School, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Поступить на 1 курс и начать путь",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatPointRow(
    label: String,
    points: Int,
    canInc: Boolean,
    canDec: Boolean,
    onInc: () -> Unit,
    onDec: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = onDec,
                enabled = canDec,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Уменьшить", modifier = Modifier.size(16.dp))
            }
            Text(
                text = "+${points * 2}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            OutlinedButton(
                onClick = onInc,
                enabled = canInc,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Увеличить", modifier = Modifier.size(16.dp))
            }
        }
    }
}
