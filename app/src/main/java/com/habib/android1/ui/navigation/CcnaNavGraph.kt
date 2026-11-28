package com.habib.android1.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.habib.android1.ui.screens.*
import com.habib.android1.ui.viewmodel.CcnaViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object Practice : Screen("practice", "Practice", Icons.Default.CheckCircle)
    object Cards : Screen("cards", "Cards", Icons.Default.DateRange)
    object Tools : Screen("tools", "Tools", Icons.Default.Build)
    object Labs : Screen("labs", "Labs", Icons.Default.List)
    object More : Screen("more", "More", Icons.Default.Menu)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CcnaNavGraph(viewModel: CcnaViewModel) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Dashboard,
        Screen.Practice,
        Screen.Cards,
        Screen.Tools,
        Screen.Labs,
        Screen.More
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentScreen = items.find { it.route == currentRoute } ?: Screen.Dashboard

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentScreen.title) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToPractice = { navController.navigate(Screen.Practice.route) },
                    onNavigateToCards = { navController.navigate(Screen.Cards.route) },
                    onNavigateToLabs = { navController.navigate(Screen.Labs.route) }
                )
            }
            composable(Screen.Practice.route) {
                PracticeScreen(viewModel = viewModel)
            }
            composable(Screen.Cards.route) {
                CardsScreen(viewModel = viewModel)
            }
            composable(Screen.Tools.route) {
                ToolsScreen(viewModel = viewModel)
            }
            composable(Screen.Labs.route) {
                LabsScreen(viewModel = viewModel)
            }
            composable(Screen.More.route) {
                MoreScreen(viewModel = viewModel)
            }
        }
    }
}
