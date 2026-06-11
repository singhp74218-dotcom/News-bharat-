package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.NewsViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.BrandDarkNeutral
import com.example.ui.theme.BrandLightMuted
import com.example.ui.theme.BrandRed

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val viewModel: NewsViewModel = viewModel()

                // Track active navigation entry
                val activeBackStackEntry by navController.currentBackStackEntryAsState()
                val activeRoute = activeBackStackEntry?.destination?.route ?: "dashboard"

                // Hide standard navigation bar purely when viewing active teleprompter reads
                val showBottomNav = !activeRoute.contains("teleprompter")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomNav) {
                            NavigationBar(
                                containerColor = BrandLightMuted,
                                contentColor = BrandDarkNeutral,
                                modifier = Modifier.navigationBarsPadding()
                            ) {
                                NavigationBarItem(
                                    selected = activeRoute == "dashboard",
                                    onClick = { 
                                        navController.navigate("dashboard") {
                                            popUpTo("dashboard") { inclusive = false }
                                            launchSingleTop = true
                                        } 
                                    },
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                    label = { Text("HOME") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandDarkNeutral,
                                        selectedTextColor = BrandDarkNeutral,
                                        indicatorColor = Color(0xFFEADDFF),
                                        unselectedIconColor = BrandDarkNeutral.copy(alpha = 0.5f),
                                        unselectedTextColor = BrandDarkNeutral.copy(alpha = 0.5f)
                                    )
                                )

                                NavigationBarItem(
                                    selected = activeRoute == "scripts",
                                    onClick = { 
                                        navController.navigate("scripts") {
                                            popUpTo("dashboard")
                                            launchSingleTop = true
                                        } 
                                    },
                                    icon = { Icon(Icons.Default.GridView, contentDescription = "Segments") },
                                    label = { Text("SEGMENTS") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandDarkNeutral,
                                        selectedTextColor = BrandDarkNeutral,
                                        indicatorColor = Color(0xFFEADDFF),
                                        unselectedIconColor = BrandDarkNeutral.copy(alpha = 0.5f),
                                        unselectedTextColor = BrandDarkNeutral.copy(alpha = 0.5f)
                                    )
                                )

                                NavigationBarItem(
                                    selected = activeRoute == "stats",
                                    onClick = { 
                                        navController.navigate("stats") {
                                            popUpTo("dashboard")
                                            launchSingleTop = true
                                        } 
                                    },
                                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Stats") },
                                    label = { Text("STATS") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandDarkNeutral,
                                        selectedTextColor = BrandDarkNeutral,
                                        indicatorColor = Color(0xFFEADDFF),
                                        unselectedIconColor = BrandDarkNeutral.copy(alpha = 0.5f),
                                        unselectedTextColor = BrandDarkNeutral.copy(alpha = 0.5f)
                                    )
                                )

                                NavigationBarItem(
                                    selected = activeRoute == "me",
                                    onClick = { 
                                        navController.navigate("me") {
                                            popUpTo("dashboard")
                                            launchSingleTop = true
                                        } 
                                    },
                                    icon = { Icon(Icons.Default.PersonPin, contentDescription = "Me") },
                                    label = { Text("ME") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandDarkNeutral,
                                        selectedTextColor = BrandDarkNeutral,
                                        indicatorColor = Color(0xFFEADDFF),
                                        unselectedIconColor = BrandDarkNeutral.copy(alpha = 0.5f),
                                        unselectedTextColor = BrandDarkNeutral.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToScripts = { navController.navigate("scripts") },
                                onNavigateToLive = { navController.navigate("live") },
                                onNavigateToStats = { navController.navigate("stats") },
                                onNavigateToMe = { navController.navigate("me") }
                            )
                        }

                        composable("scripts") {
                            ScriptsScreen(
                                viewModel = viewModel,
                                onNavigateToTeleprompter = { scriptId ->
                                    navController.navigate("teleprompter/$scriptId")
                                },
                                onNavigateToLiveWithScript = { scriptId ->
                                    val script = viewModel.scripts.value.find { it.id == scriptId }
                                    if (script != null) {
                                        viewModel.selectedStreamScript = script
                                        navController.navigate("live")
                                    }
                                }
                            )
                        }

                        composable(
                            route = "teleprompter/{scriptId}",
                            arguments = listOf(navArgument("scriptId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val sId = backStackEntry.arguments?.getInt("scriptId") ?: 0
                            TeleprompterScreen(
                                scriptId = sId,
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("live") {
                            LiveBroadcastScreen(
                                viewModel = viewModel,
                                onNavigateToScripts = { navController.navigate("scripts") },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("stats") {
                            StatsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        composable("me") {
                            MeScreen(
                                viewModel = viewModel,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
