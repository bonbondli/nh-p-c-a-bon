package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.repository.MathRepository
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MathViewModel
import com.example.ui.viewmodel.MathViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database, DAO and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = MathRepository(database.appDao())

        // Initialize Combined ViewModel with Custom Factory
        val viewModel: MathViewModel by viewModels {
            MathViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_AI_TUTOR = "ai_tutor"
const val ROUTE_STATS = "stats"

@Composable
fun MainAppScreen(viewModel: MathViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide Bottom Navigation when in the Quiz Screen to keep focus high-fidelity
    val showBottomBar = currentRoute != ROUTE_QUIZ

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentRoute == ROUTE_DASHBOARD,
                        onClick = {
                            if (currentRoute != ROUTE_DASHBOARD) {
                                navController.navigate(ROUTE_DASHBOARD) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Trang chủ") },
                        label = { Text("Lộ Trình") },
                        modifier = Modifier.testTag("nav_home_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == ROUTE_AI_TUTOR,
                        onClick = {
                            if (currentRoute != ROUTE_AI_TUTOR) {
                                navController.navigate(ROUTE_AI_TUTOR) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.Chat, contentDescription = "Gia sư AI") },
                        label = { Text("Gia Sư AI") },
                        modifier = Modifier.testTag("nav_ai_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == ROUTE_STATS,
                        onClick = {
                            if (currentRoute != ROUTE_STATS) {
                                navController.navigate(ROUTE_STATS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Hồ sơ") },
                        label = { Text("Thống Kê") },
                        modifier = Modifier.testTag("nav_stats_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_DASHBOARD) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToQuiz = { navController.navigate(ROUTE_QUIZ) },
                    onNavigateToAiTutor = { navController.navigate(ROUTE_AI_TUTOR) },
                    onNavigateToStats = { navController.navigate(ROUTE_STATS) }
                )
            }

            composable(ROUTE_QUIZ) {
                QuizScreen(
                    viewModel = viewModel,
                    onNavigateToAiTutor = {
                        // Navigate to AI tutor and clear current quiz states if completed
                        navController.navigate(ROUTE_AI_TUTOR) {
                            popUpTo(ROUTE_DASHBOARD) { saveState = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ROUTE_AI_TUTOR) {
                AiTutorScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ROUTE_STATS) {
                StatsScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
