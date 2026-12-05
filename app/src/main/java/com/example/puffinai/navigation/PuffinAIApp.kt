package com.example.puffinai.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.puffinai.analytics.Analytics
import com.example.puffinai.tier.DeviceTier
import com.example.puffinai.ui.components.PuffinBottomNav
import com.example.puffinai.ui.components.PuffinTab
import com.example.puffinai.ui.screens.AgentScreen
import com.example.puffinai.ui.screens.CalendarScreen
import com.example.puffinai.ui.screens.ChatScreen
import com.example.puffinai.ui.screens.EmailDraftScreen
import com.example.puffinai.ui.screens.HomeScreen
import com.example.puffinai.ui.screens.NotificationLogScreen
import com.example.puffinai.ui.screens.SettingsScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingFiveScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingFourScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingOneScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingSixScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingThreeScreen
import com.example.puffinai.ui.screens.onboarding.OnboardingTwoScreen
import com.example.puffinai.ui.screens.VoiceNoteScreen
import com.example.puffinai.ui.viewmodels.CalendarViewModel
import com.example.puffinai.ui.viewmodels.ChatViewModel
import com.example.puffinai.ui.viewmodels.EmailDraftViewModel
import com.example.puffinai.ui.viewmodels.NotificationLogViewModel
import com.example.puffinai.ui.viewmodels.OnboardingViewModel
import com.example.puffinai.ui.viewmodels.VoiceNoteViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    object OnboardingOne : Screen("onboarding_one")
    object OnboardingTwo : Screen("onboarding_two")
    object OnboardingThree : Screen("onboarding_three")
    object OnboardingFour : Screen("onboarding_four")
    object OnboardingFive : Screen("onboarding_five")
    object OnboardingSix : Screen("onboarding_six")

    object Home : Screen("home")
    object Agent : Screen("agent")
    object Activity : Screen("activity")
    object Chat : Screen("chat")
    object Settings : Screen("settings")

    object EmailDraft : Screen("email_draft")
    object VoiceNote : Screen("voice_note")
    object Calendar : Screen("calendar")
}

@Composable
fun PuffinAIApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val chatViewModel: ChatViewModel = hiltViewModel()
    val emailDraftViewModel: EmailDraftViewModel = hiltViewModel()
    val voiceNoteViewModel: VoiceNoteViewModel = hiltViewModel()
    val calendarViewModel: CalendarViewModel = hiltViewModel()
    val notificationViewModel: NotificationLogViewModel = hiltViewModel()

    LaunchedEffect(currentRoute) {
        currentRoute?.let { route ->
            Analytics.screenEntered(route)
            if (route.startsWith("onboarding_")) {
                onboardingViewModel.saveOnboardingStep(route)
            }
        }
    }

    val currentTier by notificationViewModel.currentTier.collectAsState()
    val hasAgentMode = currentTier == DeviceTier.TIER_1

    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val alreadyOnboarded = onboardingViewModel.hasCompletedOnboarding()
        if (alreadyOnboarded) {
            startDestination = Screen.Home.route
        } else {
            val savedStep = onboardingViewModel.getSavedOnboardingStep()
            startDestination = savedStep ?: Screen.OnboardingOne.route
        }
    }

    if (startDestination == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF28638A))
        }
        return
    }

    val isOnboardingRoute = currentRoute?.startsWith("onboarding_") == true

    Scaffold(
        bottomBar = {
            if (!isOnboardingRoute) {
                PuffinBottomNav(
                    currentTab = when (currentRoute) {
                        Screen.Home.route -> PuffinTab.HOME
                        Screen.Agent.route -> PuffinTab.AGENT
                        Screen.Activity.route -> PuffinTab.ACTIVITY
                        Screen.Settings.route -> PuffinTab.SETTINGS
                        else -> PuffinTab.HOME
                    },
                    hasAgentMode = hasAgentMode,
                    tierColor = Color(0xFF28638A),
                    onTabSelected = { tab ->
                        val route = when (tab) {
                            PuffinTab.HOME -> Screen.Home.route
                            PuffinTab.AGENT -> Screen.Agent.route
                            PuffinTab.ACTIVITY -> Screen.Activity.route
                            PuffinTab.SETTINGS -> Screen.Settings.route
                        }
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier.padding(if (isOnboardingRoute) PaddingValues(0.dp) else paddingValues)
        ) {
            composable(Screen.OnboardingOne.route) {
                OnboardingOneScreen(onNext = { navController.navigate(Screen.OnboardingTwo.route) })
            }
            composable(Screen.OnboardingTwo.route) {
                OnboardingTwoScreen(onNext = { navController.navigate(Screen.OnboardingThree.route) })
            }
            composable(Screen.OnboardingThree.route) {
                OnboardingThreeScreen(onNext = { navController.navigate(Screen.OnboardingFour.route) })
            }
            composable(Screen.OnboardingFour.route) {
                OnboardingFourScreen(onNext = { navController.navigate(Screen.OnboardingFive.route) })
            }
            composable(Screen.OnboardingFive.route) {
                val scope = rememberCoroutineScope()
                OnboardingFiveScreen(
                    onFinished = {
                        scope.launch {
                            onboardingViewModel.clearOnboardingStep()
                        }
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.id) {inclusive = true}
                        }
                    },
                    onRunQuickCheck = { onboardingViewModel.runQuickCheck() },
                    onRunFullBenchmark = { onProgress -> onboardingViewModel.runFullBenchmark(onProgress) },
                    onSkip = { onProgress -> onboardingViewModel.skipBenchmark(onProgress) }
                )
            }

            composable(Screen.OnboardingSix.route) {
                OnboardingSixScreen(onNext = { navController.navigate(Screen.Home.route) })
            }

            composable(Screen.Home.route) {
                HomeScreen(viewModel = hiltViewModel(), onChatClick = {navController.navigate(Screen.Chat.route)})
            }
            composable(Screen.Agent.route) {
                AgentScreen(
                    onEmailDraftClick = { navController.navigate(Screen.EmailDraft.route) },
                    onScheduleClick = { navController.navigate(Screen.Calendar.route) },
                    onVoiceNoteClick = { navController.navigate(Screen.VoiceNote.route) }
                )
            }
            composable(Screen.Activity.route) {
                NotificationLogScreen(
                    viewModel = notificationViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Chat.route) {
                ChatScreen(
                    chatViewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.EmailDraft.route) {
                EmailDraftScreen(
                    viewModel = emailDraftViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.VoiceNote.route) {
                VoiceNoteScreen(
                    viewModel = voiceNoteViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    notificationViewModel = notificationViewModel,
                    onRerunBenchmark = { navController.navigate(Screen.OnboardingFive.route)},
                    onShowShareExplainer = { navController.navigate(Screen.OnboardingSix.route) }
                )
            }
        }
    }
}