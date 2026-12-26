package pl.sewer.cwiczenia.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

sealed class FitDomRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Today : FitDomRoute("today", "Dziś", Icons.Default.Home)
    data object Plans : FitDomRoute("plans", "Plany", Icons.Default.CalendarMonth)
    data object Library : FitDomRoute("library", "Biblioteka", Icons.Default.FitnessCenter)
    data object Progress : FitDomRoute("progress", "Postępy", Icons.Default.TrendingUp)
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
fun FitDomRoot() {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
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
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = FitDomRoute.Today.route,
            modifier = Modifier.padding(padding)
        ) {
            bottomTabs.forEach { tab ->
                composable(tab.route) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("FitDom — ${tab.label}")
                    }
                }
            }
        }
    }
}
