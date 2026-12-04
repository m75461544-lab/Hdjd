package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ParsibanCurriculum
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.ExamBuilderScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LessonsHubScreen
import com.example.ui.screens.LiteraryHistoryScreen
import com.example.ui.screens.PinLockOverlay
import com.example.ui.screens.SettingsAndSecuritySheet
import com.example.viewmodel.ParsibanUiState
import com.example.viewmodel.ParsibanViewModel

object ParsibanRoutes {
    const val ROUTE_LESSONS_HUB = "lessons_hub"
    const val ROUTE_LESSON_DETAIL = "lesson_detail/{lessonId}"
    const val ROUTE_GRAMMAR = "grammar"
    const val ROUTE_EXAM = "exam"
    const val ROUTE_DICTIONARY = "dictionary"
    const val ROUTE_HISTORY = "literary_history"

    fun lessonDetail(lessonId: String) = "lesson_detail/$lessonId"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

private val topTabs = listOf(
    NavTabItem(ParsibanRoutes.ROUTE_LESSONS_HUB, "دروس", Icons.Rounded.AutoStories, "nav_lessons"),
    NavTabItem(ParsibanRoutes.ROUTE_GRAMMAR, "دستور", Icons.Rounded.MenuBook, "nav_grammar"),
    NavTabItem(ParsibanRoutes.ROUTE_EXAM, "آزمون‌ساز", Icons.Rounded.Quiz, "nav_exam"),
    NavTabItem(ParsibanRoutes.ROUTE_DICTIONARY, "واژه‌نامه", Icons.Rounded.Translate, "nav_dictionary"),
    NavTabItem(ParsibanRoutes.ROUTE_HISTORY, "تاریخ ادبیات", Icons.Rounded.HistoryEdu, "nav_history")
)

@Composable
fun ParsibanRoot(
    uiState: ParsibanUiState,
    viewModel: ParsibanViewModel
) {
    if (uiState.isAppLocked) {
        PinLockOverlay(
            pinError = uiState.pinError,
            lockoutRemainingSeconds = uiState.lockoutRemainingSeconds,
            onSubmitPin = viewModel::verifyUnlockPin
        )
    } else {
        ParsibanUnlockedShell(
            uiState = uiState,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParsibanUnlockedShell(
    uiState: ParsibanUiState,
    viewModel: ParsibanViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isDetailRoute = currentRoute?.startsWith("lesson_detail/") == true
    var showSettingsSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    if (showSettingsSheet) {
        SettingsAndSecuritySheet(
            uiState = uiState,
            onDismiss = { showSettingsSheet = false },
            onSelectTheme = viewModel::setTheme,
            onSelectFont = viewModel::setFont,
            onFontScaleChange = viewModel::setFontScale,
            onSetPin = viewModel::configurePin,
            onDisablePin = viewModel::disablePin,
            onLockNow = viewModel::lockNow,
            onSimulateTamper = viewModel::simulateTamperForDebug
        )
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(ParsibanRoutes.ROUTE_LESSONS_HUB) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!isDetailRoute) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "پارسی‌بان",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            if (uiState.hasPinConfigured) {
                                IconButton(
                                    onClick = viewModel::lockNow,
                                    modifier = Modifier.testTag("topbar_lock_button")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "قفل کردن برنامه")
                                }
                            }
                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier.testTag("topbar_settings_button")
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "تنظیمات تم، قلم و امنیت")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useRail && !isDetailRoute) {
                    NavigationBar {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isDetailRoute) {
                    NavigationRail {
                        Spacer(modifier = Modifier.width(4.dp))
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.tag}_rail")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ParsibanRoutes.ROUTE_LESSONS_HUB,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(ParsibanRoutes.ROUTE_LESSONS_HUB) {
                        LessonsHubScreen(
                            searchQuery = uiState.lessonSearchQuery,
                            onSearchChange = viewModel::updateLessonSearch,
                            onOpenLesson = { lessonId ->
                                navController.navigate(ParsibanRoutes.lessonDetail(lessonId))
                            },
                            onNavigateToGrammar = { navigateTopTab(ParsibanRoutes.ROUTE_GRAMMAR) },
                            onNavigateToExam = { navigateTopTab(ParsibanRoutes.ROUTE_EXAM) },
                            onNavigateToDictionary = { navigateTopTab(ParsibanRoutes.ROUTE_DICTIONARY) },
                            onNavigateToHistory = { navigateTopTab(ParsibanRoutes.ROUTE_HISTORY) }
                        )
                    }

                    composable(
                        route = ParsibanRoutes.ROUTE_LESSON_DETAIL,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val lesson = ParsibanCurriculum.getLessonById(lessonId)
                        if (lesson != null) {
                            LessonDetailScreen(
                                lesson = lesson,
                                aiAnalysisState = uiState.aiAnalysisState,
                                aiLastTopicLabel = uiState.aiLastTopicLabel,
                                ttsState = uiState.ttsState,
                                onlinePoemState = uiState.onlinePoemState,
                                onBack = { navController.popBackStack() },
                                onRunAiAnalysis = viewModel::runAiAnalysis,
                                onClearAiAnalysis = viewModel::clearAiAnalysis,
                                onSpeakText = viewModel::speakPersianText,
                                onStopRecitation = viewModel::stopRecitation,
                                onFetchOnlinePoem = viewModel::fetchOnlinePoem,
                                onStartQuickLessonExam = { lid ->
                                    viewModel.startQuickLessonExam(lid)
                                    navigateTopTab(ParsibanRoutes.ROUTE_EXAM)
                                }
                            )
                        }
                    }

                    composable(ParsibanRoutes.ROUTE_GRAMMAR) {
                        GrammarScreen(
                            query = uiState.grammarSearchQuery,
                            topics = uiState.filteredGrammar,
                            aiAnalysisState = uiState.aiAnalysisState,
                            aiLastTopicLabel = uiState.aiLastTopicLabel,
                            onQueryChange = viewModel::updateGrammarSearch,
                            onRunDeepAiGrammar = { topicLabel, prompt ->
                                viewModel.runAiAnalysis(topicLabel, prompt, useDeepThinking = true)
                            },
                            onClearAiAnalysis = viewModel::clearAiAnalysis
                        )
                    }

                    composable(ParsibanRoutes.ROUTE_EXAM) {
                        ExamBuilderScreen(
                            budgetConfig = uiState.budgetConfig,
                            activeExam = uiState.activeExam,
                            scoreReports = uiState.scoreReports,
                            validAverage20 = viewModel.computeValidAverageScore20(),
                            onUpdateConfig = viewModel::updateExamBudgetConfig,
                            onStartExam = viewModel::startConfiguredExam,
                            onSelectAnswer = viewModel::selectExamAnswer,
                            onMoveQuestion = viewModel::moveExamQuestion,
                            onFinishExam = viewModel::finishActiveExam,
                            onExitExam = viewModel::exitExamSession,
                            onClearHistory = viewModel::clearScoreHistory
                        )
                    }

                    composable(ParsibanRoutes.ROUTE_DICTIONARY) {
                        DictionaryScreen(
                            query = uiState.dictionaryQuery,
                            entries = uiState.filteredDictionary,
                            aiAnalysisState = uiState.aiAnalysisState,
                            aiLastTopicLabel = uiState.aiLastTopicLabel,
                            ttsState = uiState.ttsState,
                            onQueryChange = viewModel::updateDictionarySearch,
                            onSpeakWord = viewModel::speakPersianText,
                            onStopRecitation = viewModel::stopRecitation,
                            onAskAiWordFamily = { word ->
                                val prompt = "واژه «$word» را برای دانش‌آموز فارسی دهم بررسی کن: ۱) حداقل ۳ معنی دقیق و کاربردی، ۲) واژگان هم‌خانواده با ذکر ریشه، ۳) نکته املایی و کاربردی."
                                viewModel.runAiAnalysis("واژه‌کاوی: $word", prompt, useDeepThinking = false)
                            },
                            onClearAiAnalysis = viewModel::clearAiAnalysis
                        )
                    }

                    composable(ParsibanRoutes.ROUTE_HISTORY) {
                        LiteraryHistoryScreen(
                            query = uiState.literarySearchQuery,
                            figures = uiState.filteredFigures,
                            onQueryChange = viewModel::updateLiterarySearch
                        )
                    }
                }
            }
        }
    }
}
