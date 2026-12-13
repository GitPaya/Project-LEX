package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.content.LegalCasesData
import com.example.ui.ActiveScreen
import com.example.ui.LexViewModel
import com.example.ui.MainTab
import com.example.ui.components.LexTopStatusHeader
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.CharacterCreationScreen
import com.example.ui.screens.CustomNotesOverlayScreen
import com.example.ui.screens.EventModalScreen
import com.example.ui.screens.GlossaryOverlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.LegalCaseScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.NpcDialogueScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SaveManagerOverlayScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.WorldScreen
import com.example.ui.theme.LexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LexRootApp()
        }
    }
}

@Composable
fun LexRootApp(viewModel: LexViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedSlots by viewModel.savedSlots.collectAsStateWithLifecycle()
    val studyNotes by viewModel.studyNotes.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackBanner) {
        val message = uiState.feedbackBanner
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.dismissBanner()
        }
    }

    LexTheme(darkTheme = uiState.gameState.isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                !uiState.gameState.isCreated -> {
                    CharacterCreationScreen(
                        isDarkTheme = uiState.gameState.isDarkTheme,
                        onToggleTheme = viewModel::toggleTheme,
                        onCreateComplete = viewModel::createCharacter
                    )
                }

                else -> {
                    when (val screen = uiState.activeScreen) {
                        is ActiveScreen.LessonOverlay -> {
                            LessonScreen(
                                lesson = screen.lesson,
                                onCompleteLesson = { correct, total, missed ->
                                    viewModel.completeLesson(screen.lesson, correct, total, missed)
                                },
                                onClose = viewModel::closeOverlay
                            )
                        }

                        is ActiveScreen.CaseOverlay -> {
                            LegalCaseScreen(
                                legalCase = screen.legalCase,
                                playerStats = uiState.gameState.stats,
                                onCompleteCase = { asked, docs, laws, strat, deb ->
                                    viewModel.completeLegalCase(screen.legalCase, asked, docs, laws, strat, deb)
                                },
                                onClose = viewModel::closeOverlay
                            )
                        }

                        is ActiveScreen.EventOverlay -> {
                            EventModalScreen(
                                event = screen.event,
                                onChoose = { choice -> viewModel.resolveEventChoice(screen.event, choice) },
                                onClose = viewModel::closeOverlay
                            )
                        }

                        is ActiveScreen.NpcDialogueOverlay -> {
                            NpcDialogueScreen(
                                npc = screen.npc,
                                relationScore = uiState.gameState.npcRelations[screen.npc.id] ?: 25,
                                playerStats = uiState.gameState.stats,
                                onSelectChoice = { choice -> viewModel.resolveNpcDialogue(screen.npc, choice) },
                                onClose = viewModel::closeOverlay
                            )
                        }

                        ActiveScreen.GlossaryOverlay -> {
                            GlossaryOverlayScreen(
                                masteredTermIds = uiState.gameState.masteredTermIds,
                                onMarkMastered = viewModel::markGlossaryTermMastered,
                                onClose = viewModel::closeOverlay
                            )
                        }

                        ActiveScreen.CustomNotesOverlay -> {
                            CustomNotesOverlayScreen(
                                notes = studyNotes,
                                onAddNote = viewModel::addCustomStudyNote,
                                onDeleteNote = viewModel::deleteCustomStudyNote,
                                onClose = viewModel::closeOverlay
                            )
                        }

                        ActiveScreen.InboxOverlay -> {
                            InboxScreen(
                                messages = uiState.gameState.inboxMessages,
                                onClose = viewModel::closeOverlay
                            )
                        }

                        ActiveScreen.SaveManagerOverlay -> {
                            SaveManagerOverlayScreen(
                                saves = savedSlots,
                                onSaveSlot = viewModel::saveToManualSlot,
                                onLoadSlot = viewModel::loadFromSlot,
                                onDeleteSlot = viewModel::deleteSaveSlot,
                                onExportJson = viewModel::exportSaveJson,
                                onImportJson = viewModel::importSaveJson,
                                onClose = viewModel::closeOverlay
                            )
                        }

                        ActiveScreen.MainTabs -> {
                            val unread = uiState.gameState.inboxMessages.count { !it.isRead }
                            Scaffold(
                                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    LexTopStatusHeader(
                                        state = uiState.gameState,
                                        unreadCount = unread,
                                        onOpenInbox = viewModel::openInbox,
                                        onToggleTheme = viewModel::toggleTheme,
                                        modifier = Modifier.statusBarsPadding()
                                    )
                                },
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = uiState.selectedTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.title
                                                    )
                                                },
                                                label = { Text(tab.title, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .widthIn(max = 680.dp)
                                    ) {
                                        when (uiState.selectedTab) {
                                            MainTab.HOME -> HomeScreen(
                                                state = uiState.gameState,
                                                recommendedLesson = viewModel.recommendedNextLesson(),
                                                onStartLesson = viewModel::openLesson,
                                                onOpenNextEvent = viewModel::openNextEvent,
                                                onOpenClinicCase = {
                                                    val nextCase = LegalCasesData.cases.firstOrNull {
                                                        it.id !in uiState.gameState.completedCases
                                                    } ?: LegalCasesData.cases.first()
                                                    viewModel.openCase(nextCase)
                                                },
                                                onSleepNextDay = {
                                                    viewModel.executeLocationAction(
                                                        "act_sleep",
                                                        com.example.domain.model.LocationActionType.REST_AND_SLEEP
                                                    )
                                                },
                                                onOpenGlossary = viewModel::openGlossary,
                                                onGoToStudy = { viewModel.selectTab(MainTab.STUDY) },
                                                onGoToCareer = { viewModel.selectTab(MainTab.CAREER) }
                                            )

                                            MainTab.WORLD -> WorldScreen(
                                                state = uiState.gameState,
                                                onSelectLocation = viewModel::selectLocation,
                                                onExecuteAction = viewModel::executeLocationAction,
                                                onTalkToNpc = viewModel::openNpcDialogue
                                            )

                                            MainTab.STUDY -> StudyScreen(
                                                state = uiState.gameState,
                                                customNotesCount = studyNotes.size,
                                                onOpenLesson = viewModel::openLesson,
                                                onOpenGlossary = viewModel::openGlossary,
                                                onOpenCustomNotes = viewModel::openCustomNotes
                                            )

                                            MainTab.CAREER -> CareerScreen(
                                                state = uiState.gameState,
                                                onOpenCase = viewModel::openCase
                                            )

                                            MainTab.PROFILE -> ProfileScreen(
                                                state = uiState.gameState,
                                                onToggleTheme = viewModel::toggleTheme,
                                                onOpenSaveManager = viewModel::openSaveManager,
                                                onStartNewCharacter = viewModel::startNewCharacterFlow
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
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.WORLD -> if (selected) Icons.Filled.Public else Icons.Outlined.Public
    MainTab.STUDY -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    MainTab.CAREER -> if (selected) Icons.Filled.Work else Icons.Outlined.WorkOutline
    MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
