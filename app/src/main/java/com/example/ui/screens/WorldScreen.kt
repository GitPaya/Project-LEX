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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.WorldAndEventsData
import com.example.domain.model.GameState
import com.example.domain.model.LocationActionType
import com.example.domain.model.NpcCharacter
import com.example.ui.components.EditorialHeroBanner
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LegalAvatarBadge
import com.example.ui.components.LexCard
import com.example.ui.theme.LocalLexColors

@Composable
fun WorldScreen(
    state: GameState,
    onSelectLocation: (String) -> Unit,
    onExecuteAction: (String, LocationActionType) -> Unit,
    onTalkToNpc: (NpcCharacter) -> Unit
) {
    val lexColors = LocalLexColors.current
    val activeLocation = WorldAndEventsData.locations.firstOrNull { it.id == state.activeLocationId }
        ?: WorldAndEventsData.locations.first()
    val npcsHere = WorldAndEventsData.npcs.filter { it.id in activeLocation.npcIds }

    val bannerDrawable = when (activeLocation.id) {
        "library" -> R.drawable.img_campus_library_1797137872132
        "legal_clinic", "law_firm_guest" -> R.drawable.img_legal_clinic_1797137871316
        "moot_court" -> R.drawable.img_career_horizon_1797137871515
        else -> R.drawable.img_hero_university_1797137870367
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("world_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EditorialSectionHeader(
                title = "Карта юридического мира",
                subtitle = "Открыто локаций: ${state.unlockedLocations.size} из ${WorldAndEventsData.locations.size} (Глава 1)"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(WorldAndEventsData.locations) { loc ->
                    val unlocked = loc.id in state.unlockedLocations
                    val selected = loc.id == activeLocation.id
                    Surface(
                        onClick = { onSelectLocation(loc.id) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) lexColors.gold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(156.dp)
                            .testTag("world_loc_${loc.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = locationIcon(loc.iconKey),
                                    contentDescription = null,
                                    tint = when {
                                        selected -> lexColors.gold
                                        unlocked -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Закрыто",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = loc.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2
                            )
                            Text(
                                text = if (unlocked) loc.subtitle else "Требуется прогресс",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Active Location Hero & Description
        item {
            EditorialHeroBanner(
                drawableRes = bannerDrawable,
                contentDescription = activeLocation.name,
                eyebrow = activeLocation.subtitle,
                title = activeLocation.name,
                subtitle = activeLocation.description,
                height = 176.dp
            )
        }

        // Location Actions
        item {
            EditorialSectionHeader(
                title = "Доступные действия",
                subtitle = "Каждое действие влияет на время, энергию и развитие персонажа"
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                activeLocation.actions.forEach { action ->
                    LexCard(
                        highlightBorder = action.actionType == LocationActionType.OPEN_CLINIC_CASES ||
                            action.actionType == LocationActionType.ATTEND_CLASS
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(action.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = action.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (action.energyCost > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Затраты энергии: -${action.energyCost}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = lexColors.gold
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Button(
                                onClick = { onExecuteAction(action.id, action.actionType) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("world_action_${action.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Начать")
                            }
                        }
                    }
                }
            }
        }

        // NPCs at this location
        if (npcsHere.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    title = "Персонажи в этой локации",
                    subtitle = "Диалоги с последствиями и развитием профессиональных связей"
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    npcsHere.forEachIndexed { idx, npc ->
                        val rel = state.npcRelations[npc.id] ?: 25
                        LexCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegalAvatarBadge(name = npc.name, avatarIndex = idx + 1, size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(npc.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = npc.role,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = lexColors.gold
                                    )
                                    Text(
                                        text = "Доверие: $rel/100 • ${npc.trait}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { onTalkToNpc(npc) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("talk_npc_${npc.id}")
                                ) {
                                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Беседа")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Future World Expansion Preview (transparently marked per Section 17)
        item {
            LexCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Расширение мира в следующих главах",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = lexColors.gold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "По мере роста карьеры (Главы 2–5, в планах развития): Районный и Арбитражный суды, Нотариальная контора, Адвокатское бюро, Государственные учреждения и Всероссийские юридические форумы.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun locationIcon(iconKey: String): ImageVector = when (iconKey) {
    "university" -> Icons.Filled.AccountBalance
    "library" -> Icons.Filled.LocalLibrary
    "dorm" -> Icons.Filled.Home
    "clinic" -> Icons.Filled.BusinessCenter
    "court" -> Icons.Filled.Gavel
    "cafe" -> Icons.Filled.LocalCafe
    else -> Icons.Filled.Apartment
}
