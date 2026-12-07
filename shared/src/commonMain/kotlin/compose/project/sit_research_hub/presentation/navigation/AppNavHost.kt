
package compose.project.sit_research_hub.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import compose.project.sit_research_hub.ui.screens.HomeScreen
import compose.project.sit_research_hub.ui.screens.SettingsScreen
import compose.project.sit_research_hub.ui.screens.StudyDetailScreen
import compose.project.sit_research_hub.ui.screens.YourResearchesScreen
import compose.project.sit_research_hub.ui.screens.AddResearchScreen
import compose.project.sit_research_hub.ui.screens.ResearchSummaryScreen
import compose.project.sit_research_hub.ui.screens.MyResponsesScreen
import compose.project.sit_research_hub.ui.screens.AccountScreen
import compose.project.sit_research_hub.ui.screens.InterviewSchedulesScreen
import compose.project.sit_research_hub.presentation.settings.SettingsViewModel
import compose.project.sit_research_hub.presentation.home.HomeViewModel
import compose.project.sit_research_hub.domain.model.User
import compose.project.sit_research_hub.domain.model.StudentProfile
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp

@Composable
fun AppNavHost(
    settingsViewModel: SettingsViewModel,
    homeViewModel: HomeViewModel,
    user: User,
    profile: StudentProfile,
    onSignOut: () -> Unit,
    onSaveProfile: (StudentProfile) -> Unit
) {
    val navController = rememberNavController()
    var selectedResearchId by remember { mutableStateOf("") }

    // Shared notification host for all app screens.
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                SnackbarHost(
                    hostState = snackbarHostState
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Destination.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            // Home / Research Hub Screen
            composable(Destination.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    userId = user.id,
                    profile = profile,
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    onResearchClick = { researchId ->
                        selectedResearchId = researchId
                        navController.navigate(
                            Destination.researchDetails(researchId)
                        )
                    },
                    onProfileClick = {
                        navController.navigate(Destination.ACCOUNT)
                    },
                    onYourResearchesClick = {
                        navController.navigate(Destination.YOUR_RESEARCHES)
                    },
                    onSettingsClick = {
                        navController.navigate(Destination.SETTINGS)
                    }
                )
            }

            composable(Destination.ADD_RESEARCH) {
                AddResearchScreen(
                    ownerId = user.id,
                    ownerName = user.displayName ?: user.email,
                    onBack = {
                        navController.popBackStack()
                    },
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                )
            }

            composable(Destination.YOUR_RESEARCHES) {
                YourResearchesScreen(
                    userId = user.id,
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    },
                    onBack = {
                        navController.navigate(Destination.HOME)
                    },
                    onAddResearch = {
                        navController.navigate(Destination.ADD_RESEARCH)
                    },
                    onSettingsClick = {
                        navController.navigate(Destination.SETTINGS)
                    },
                    onStudyClick = { id ->
                        selectedResearchId = id
                        navController.navigate(
                            Destination.researchDetails(id)
                        )
                    },
                    onResultsClick = { id ->
                        selectedResearchId = id
                        navController.navigate(Destination.RESEARCH_SUMMARY)
                    }
                )
            }

            composable(Destination.RESEARCH_SUMMARY) {
                ResearchSummaryScreen(
                    studyId = selectedResearchId,
                    onBack = {
                        navController.popBackStack()
                    },
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                )
            }

            composable(Destination.MY_RESPONSES) {
                MyResponsesScreen(
                    onBack = {
                        navController.popBackStack()
                    },
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                )
            }

            composable(Destination.INTERVIEW_SCHEDULES) {
                InterviewSchedulesScreen(
                    user.id,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Destination.ACCOUNT) {
                AccountScreen(
                    user = user,
                    profile = profile,
                    onBack = {
                        navController.navigate(Destination.HOME) {
                            popUpTo(Destination.HOME) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    onSaveProfile = onSaveProfile,
                    onMyResponses = {
                        navController.navigate(Destination.MY_RESPONSES)
                    },
                    onInterviewSchedules = {
                        navController.navigate(Destination.INTERVIEW_SCHEDULES)
                    },
                    onSignOut = onSignOut
                )
            }

            // Research Details Screen
            composable(Destination.RESEARCH_DETAILS) {
                StudyDetailScreen(
                    researchId = selectedResearchId,
                    userId = user.id,
                    profile = profile,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNotify = { message ->
                        scope.launch {
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                )
            }

            // Settings Screen
            composable(Destination.SETTINGS) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onBackClick = {
                        navController.navigate(Destination.HOME)
                    },
                    onYourResearches = {
                        navController.navigate(Destination.YOUR_RESEARCHES)
                    }
                )
            }
        }
    }
}
