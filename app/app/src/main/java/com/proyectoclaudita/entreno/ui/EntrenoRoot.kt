package com.proyectoclaudita.entreno.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.proyectoclaudita.entreno.ui.home.HomeScreen
import com.proyectoclaudita.entreno.ui.theme.Lavender
import com.proyectoclaudita.entreno.ui.theme.Night
import com.proyectoclaudita.entreno.ui.profile.ProfileScreen
import com.proyectoclaudita.entreno.ui.session.SessionScreen
import com.proyectoclaudita.entreno.ui.summary.SummaryScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Inicio", Icons.Filled.Home),
    Tab("summary", "Resumen", Icons.Filled.DateRange),
    Tab("profile", "Perfil", Icons.Filled.Person),
)

@Composable
fun EntrenoRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = tabs.any { it.route == route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = Lavender) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Night,
                                selectedIconColor = Lavender,
                                selectedTextColor = Night,
                                unselectedIconColor = Night.copy(alpha = 0.6f),
                                unselectedTextColor = Night.copy(alpha = 0.6f),
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(onStart = { routineId -> nav.navigate("session/$routineId") })
            }
            composable("summary") { SummaryScreen() }
            composable("profile") { ProfileScreen() }
            composable(
                route = "session/{routineId}",
                arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
            ) {
                SessionScreen(onExit = { nav.popBackStack() })
            }
        }
    }
}
