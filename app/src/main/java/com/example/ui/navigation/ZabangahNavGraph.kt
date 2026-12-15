package com.example.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.ThemeMode
import com.example.domain.AdaptivePlacementEngine
import com.example.data.model.PlacementResultSummary
import com.example.ui.ZabangahUiState
import com.example.ui.ZabangahViewModel
import com.example.ui.components.ZabangahTopBar
import com.example.ui.screens.AccountAuthScreen
import com.example.ui.screens.AdaptivePlacementScreen
import com.example.ui.screens.CefrExplorerScreen
import com.example.ui.screens.CommunityAndLeaguesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LanguageOnboardingScreen
import com.example.ui.screens.LearningPathScreen
import com.example.ui.screens.LessonStudioScreen
import com.example.ui.screens.ProfileAndAccountScreen
import com.example.ui.screens.SmartReviewScreen
import com.example.ui.screens.VipStoreScreen

object ZabangahRoutes {
    const val ONBOARDING = "onboarding"
    const val LANGUAGE_SETTINGS = "language_settings"
    const val HOME = "home"
    const val PATH = "path"
    const val REVIEW = "review"
    const val COMMUNITY = "community"
    const val PROFILE = "profile"
    const val PLACEMENT = "placement"
    const val CEFR_EXPLORER = "cefr_explorer"
    const val ACCOUNT_AUTH = "account_auth"
    const val VIP_STORE = "vip_store"
    const val LESSON_STUDIO = "lesson_studio/{lessonId}"
    fun lessonStudio(lessonId: String) = "lesson_studio/$lessonId"
}

private data class BottomTab(
    val route: String,
    val labelFa: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val MAIN_TABS = listOf(
    BottomTab(ZabangahRoutes.HOME, "خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomTab(ZabangahRoutes.PATH, "مسیر", Icons.Filled.Map, Icons.Outlined.Map, "nav_path"),
    BottomTab(ZabangahRoutes.REVIEW, "مرور", Icons.Filled.Psychology, Icons.Outlined.Psychology, "nav_review"),
    BottomTab(ZabangahRoutes.COMMUNITY, "انجمن", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_community"),
    BottomTab(ZabangahRoutes.PROFILE, "پروفایل", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun ZabangahRoot(
    uiState: ZabangahUiState,
    placementSession: AdaptivePlacementEngine.SessionState?,
    placementResult: PlacementResultSummary?,
    isDarkTheme: Boolean,
    viewModel: ZabangahViewModel
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tooba_3d_hero),
                    contentDescription = "طوبا Zabangah",
                    modifier = Modifier.size(116.dp),
                    contentScale = ContentScale.Fit
                )
                Text("Zabangah", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                CircularProgressIndicator()
            }
        }
        return
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerFa) {
        val msg = uiState.statusBannerFa
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    val startDest = remember {
        if (uiState.prefs.onboardingCompleted) ZabangahRoutes.HOME else ZabangahRoutes.ONBOARDING
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showMainChrome = currentRoute in MAIN_TABS.map { it.route }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (showMainChrome) {
                    ZabangahTopBar(
                        titleFa = "Zabangah",
                        streakDays = uiState.account?.streakDays ?: 0,
                        diamonds = uiState.account?.diamonds ?: 0,
                        totalXp = uiState.account?.totalXp ?: 0,
                        usePersianDigits = uiState.prefs.usePersianDigits,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val next = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                            viewModel.setThemeMode(next)
                        },
                        onOpenLanguagePicker = { navController.navigate(ZabangahRoutes.LANGUAGE_SETTINGS) },
                        languageFlag = uiState.activeLanguage.flag
                    )
                }
            },
            bottomBar = {
                if (showMainChrome && !isWideScreen) {
                    NavigationBar {
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFa
                                    )
                                },
                                label = { Text(tab.labelFa, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (showMainChrome && isWideScreen) {
                    NavigationRail {
                        Spacer(modifier = Modifier.height(12.dp))
                        MAIN_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelFa
                                    )
                                },
                                label = { Text(tab.labelFa) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDest
                        ) {
                            composable(ZabangahRoutes.ONBOARDING) {
                                LanguageOnboardingScreen(
                                    initialPrefs = uiState.prefs,
                                    isEditingExisting = false,
                                    onConfirmSelection = { name, age, native, target, accent, goal, focus, goToPlacement ->
                                        viewModel.saveOnboarding(name, age, native, target, accent, goal, focus)
                                        if (goToPlacement) {
                                            viewModel.startPlacementTest(target.code)
                                            navController.navigate(ZabangahRoutes.PLACEMENT) {
                                                popUpTo(ZabangahRoutes.ONBOARDING) { inclusive = true }
                                            }
                                        } else {
                                            navController.navigate(ZabangahRoutes.HOME) {
                                                popUpTo(ZabangahRoutes.ONBOARDING) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(ZabangahRoutes.LANGUAGE_SETTINGS) {
                                LanguageOnboardingScreen(
                                    initialPrefs = uiState.prefs,
                                    isEditingExisting = true,
                                    onConfirmSelection = { name, age, native, target, accent, goal, focus, _ ->
                                        viewModel.saveOnboarding(name, age, native, target, accent, goal, focus)
                                        navController.popBackStack()
                                    },
                                    onCancel = { navController.popBackStack() }
                                )
                            }

                            composable(ZabangahRoutes.HOME) {
                                HomeDashboardScreen(
                                    uiState = uiState,
                                    onOpenLesson = { id -> navController.navigate(ZabangahRoutes.lessonStudio(id)) },
                                    onOpenPlacementTest = { navController.navigate(ZabangahRoutes.PLACEMENT) },
                                    onOpenCefrExplorer = { navController.navigate(ZabangahRoutes.CEFR_EXPLORER) },
                                    onOpenSmartReview = { navigateTab(ZabangahRoutes.REVIEW) },
                                    onOpenLanguageChange = { navController.navigate(ZabangahRoutes.LANGUAGE_SETTINGS) },
                                    onOpenVipStore = { navController.navigate(ZabangahRoutes.VIP_STORE) },
                                    onOpenAccount = { navController.navigate(ZabangahRoutes.ACCOUNT_AUTH) }
                                )
                            }

                            composable(ZabangahRoutes.PATH) {
                                LearningPathScreen(
                                    uiState = uiState,
                                    onSelectLevel = viewModel::selectCefrLevel,
                                    onOpenLesson = { id -> navController.navigate(ZabangahRoutes.lessonStudio(id)) },
                                    onUnlockWithDiamonds = viewModel::unlockLessonWithDiamonds,
                                    onOpenVipStore = { navController.navigate(ZabangahRoutes.VIP_STORE) },
                                    onMarkOfflineReady = viewModel::markLevelOfflineReady
                                )
                            }

                            composable(ZabangahRoutes.REVIEW) {
                                SmartReviewScreen(
                                    uiState = uiState,
                                    onRateCard = viewModel::rateVocabularySrs,
                                    onFinishReviewSession = viewModel::finishReviewSession,
                                    onSpeak = { text, slow -> viewModel.speak(text, slow) },
                                    onStopSpeaking = viewModel::stopSpeaking,
                                    onGoToPath = { navigateTab(ZabangahRoutes.PATH) }
                                )
                            }

                            composable(ZabangahRoutes.COMMUNITY) {
                                CommunityAndLeaguesScreen(
                                    uiState = uiState,
                                    onCreatePost = viewModel::createCommunityPost,
                                    onToggleLike = viewModel::togglePostLike,
                                    onAddReply = viewModel::addCommunityReply,
                                    onRecordSpeedDuelWin = viewModel::recordSpeedDuelScore,
                                    onSpeak = { txt, slow -> viewModel.speak(txt, slow) }
                                )
                            }

                            composable(ZabangahRoutes.PROFILE) {
                                ProfileAndAccountScreen(
                                    uiState = uiState,
                                    onUpdateName = viewModel::updateProfileName,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSetPersianDigits = viewModel::setUsePersianDigits,
                                    onSetEnglishAccent = viewModel::setEnglishAccent,
                                    onOpenLanguageSettings = { navController.navigate(ZabangahRoutes.LANGUAGE_SETTINGS) },
                                    onOpenAccountAuth = { navController.navigate(ZabangahRoutes.ACCOUNT_AUTH) },
                                    onOpenVipStore = { navController.navigate(ZabangahRoutes.VIP_STORE) }
                                )
                            }

                            composable(ZabangahRoutes.PLACEMENT) {
                                AdaptivePlacementScreen(
                                    uiState = uiState,
                                    session = placementSession,
                                    result = placementResult,
                                    onStartTest = { lang -> viewModel.startPlacementTest(lang.code) },
                                    onSubmitAnswer = viewModel::submitPlacementAnswer,
                                    onSpeakText = { txt, slow, lang -> viewModel.speak(txt, slow, lang) },
                                    onStopSpeaking = viewModel::stopSpeaking,
                                    onApplyRecommendedAndContinue = { lang ->
                                        viewModel.setTargetLanguage(lang)
                                        navController.navigate(ZabangahRoutes.PATH) {
                                            popUpTo(ZabangahRoutes.HOME)
                                        }
                                    },
                                    onBack = {
                                        if (!navController.popBackStack()) {
                                            navController.navigate(ZabangahRoutes.HOME)
                                        }
                                    }
                                )
                            }

                            composable(ZabangahRoutes.CEFR_EXPLORER) {
                                CefrExplorerScreen(
                                    uiState = uiState,
                                    onSelectTrackAndGo = { lang, level ->
                                        viewModel.setTargetLanguage(lang)
                                        viewModel.selectCefrLevel(level)
                                        navController.navigate(ZabangahRoutes.PATH) {
                                            popUpTo(ZabangahRoutes.HOME)
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ZabangahRoutes.ACCOUNT_AUTH) {
                                AccountAuthScreen(
                                    uiState = uiState,
                                    onRegister = viewModel::registerAccount,
                                    onLogin = viewModel::loginAccount,
                                    onRecoverPassword = viewModel::recoverPassword,
                                    onSwitchToGuest = viewModel::switchToGuestMode,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(ZabangahRoutes.VIP_STORE) {
                                VipStoreScreen(
                                    uiState = uiState,
                                    billingStatusFa = viewModel.billingStatusFa,
                                    rewardedAdStatusFa = viewModel.rewardedAdStatusFa,
                                    onAttemptVipPurchase = viewModel::attemptVipPurchase,
                                    onAttemptDiamondPurchase = viewModel::attemptDiamondPurchase,
                                    onRestorePurchases = viewModel::restorePurchases,
                                    onAttemptRewardedAd = viewModel::attemptRewardedAd,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = ZabangahRoutes.LESSON_STUDIO,
                                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                            ) { entry ->
                                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                                val lesson = viewModel.getLessonById(lessonId)
                                if (lesson != null) {
                                    LessonStudioScreen(
                                        lesson = lesson,
                                        uiState = uiState,
                                        onSpeak = { txt, slow ->
                                            viewModel.speak(
                                                txt,
                                                slow,
                                                com.example.data.model.TargetLanguage.fromCode(lesson.languageCode)
                                            )
                                        },
                                        onStopSpeaking = viewModel::stopSpeaking,
                                        onStartRecording = viewModel::startRecording,
                                        onStopRecording = viewModel::stopRecording,
                                        onPlayRecorded = viewModel::playRecordedSample,
                                        onStartSpeechRecognition = viewModel::startSpeechRecognition,
                                        onPlayFeedbackChime = viewModel::playFeedbackChime,
                                        onSetEnglishAccent = viewModel::setEnglishAccent,
                                        onRateVocab = { vocab, quality ->
                                            viewModel.rateVocabularySrs(
                                                com.example.data.local.VocabularyMasteryEntity(
                                                    userId = uiState.account?.id ?: uiState.prefs.activeUserId,
                                                    vocabId = vocab.id,
                                                    languageCode = lesson.languageCode,
                                                    cefrLevel = lesson.cefrLevel.code,
                                                    word = vocab.word,
                                                    meaningFa = vocab.meaningFa,
                                                    phonetic = vocab.phonetic,
                                                    exampleTarget = vocab.exampleTarget,
                                                    exampleFa = vocab.exampleFa
                                                ),
                                                quality
                                            )
                                        },
                                        onCompleteLesson = { pct -> viewModel.completeLesson(lesson, pct) },
                                        onBack = { navController.popBackStack() }
                                    )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("درس مورد نظر یافت نشد.")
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
