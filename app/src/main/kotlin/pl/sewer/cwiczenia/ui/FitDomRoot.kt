package pl.sewer.cwiczenia.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pl.sewer.cwiczenia.ui.screens.library.ExerciseDetailScreen
import pl.sewer.cwiczenia.ui.screens.library.LibraryScreen
import pl.sewer.cwiczenia.ui.screens.onboarding.OnboardingScreen
import pl.sewer.cwiczenia.ui.screens.plans.PlansScreen
import pl.sewer.cwiczenia.ui.screens.profile.ProfileScreen
import pl.sewer.cwiczenia.ui.screens.progress.ProgressScreen
import pl.sewer.cwiczenia.ui.screens.today.TodayScreen
import pl.sewer.cwiczenia.ui.screens.workout.WorkoutScreen

sealed class FitDomRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Today : FitDomRoute("today", "Dziś", Icons.Default.Home)
    data object Plans : FitDomRoute("plans", "Plany", Icons.Default.CalendarMonth)
    data object Library : FitDomRoute("library", "Biblioteka", Icons.Default.FitnessCenter)
    data object Progress : FitDomRoute("progress", "Postępy", Icons.AutoMirrored.Filled.TrendingUp)
    data object Profile : FitDomRoute("profile", "Profil", Icons.Default.Person)
}

private val bottomTabs = listOf(
    FitDomRoute.Today,
    FitDomRoute.Plans,
    FitDomRoute.Library,
    FitDomRoute.Progress,
    FitDomRoute.Profile
)

@Composable
fun FitDomRoot(
    startViewModel: AppStartViewModel = hiltViewModel()
) {
    val startState by startViewModel.state.collectAsStateWithLifecycle()

    if (!startState.ready) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        return
    }

    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(FitDomRoute.Today.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (startState.showOnboarding) "onboarding" else FitDomRoute.Today.route,
            modifier = Modifier.padding(padding)
        ) {
            composable("onboarding") {
                OnboardingScreen(
                    onFinished = {
                        navController.navigate(FitDomRoute.Today.route) {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }
            composable(FitDomRoute.Today.route) {
                TodayScreen(
                    onStartWorkout = { dayId, readiness ->
                        navController.navigate("workout/$dayId/$readiness")
                    },
                    onOpenExercise = { exId ->
                        navController.navigate("exercise/$exId")
                    }
                )
            }
            composable(FitDomRoute.Plans.route) {
                PlansScreen(
                    onStartWorkout = { dayId, readiness ->
                        navController.navigate("workout/$dayId/$readiness")
                    },
                    onOpenExercise = { exId ->
                        navController.navigate("exercise/$exId")
                    }
                )
            }
            composable(FitDomRoute.Library.route) {
                LibraryScreen(
                    onOpenExercise = { exId ->
                        navController.navigate("exercise/$exId")
                    }
                )
            }
            composable(FitDomRoute.Progress.route) {
                ProgressScreen()
            }
            composable(FitDomRoute.Profile.route) {
                ProfileScreen()
            }
            composable(
                route = "exercise/{exerciseId}",
                arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
            ) {
                ExerciseDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = "workout/{planDayId}/{readiness}",
                arguments = listOf(
                    navArgument("planDayId") { type = NavType.LongType },
                    navArgument("readiness") { type = NavType.IntType }
                )
            ) {
                WorkoutScreen(onExit = { navController.popBackStack() })
            }
        }
    }
}
