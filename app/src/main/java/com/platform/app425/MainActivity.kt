package com.platform.app425

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.platform.app425.ui.ChatDashboardScreen
import com.platform.app425.ui.FinancialDashboardScreen
import com.platform.app425.ui.VideoCallScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NexusMainApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusMainApp() {
    val navController = rememberNavController()
    
    val items = listOf(
        Screen.Chat,
        Screen.Video,
        Screen.Finance
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Hide bottom bar during active video call for clean UX
            if (currentRoute != Screen.Video.route) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { 
                                when(screen) {
                                    Screen.Chat -> Icon(Icons.Default.Home, contentDescription = null)
                                    Screen.Video -> Icon(Icons.Default.Call, contentDescription = null)
                                    Screen.Finance -> Icon(Icons.Default.Info, contentDescription = null)
                                }
                            },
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Chat.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Chat.route) {
                ChatDashboardScreen(
                    onStartVideoCall = {
                        navController.navigate(Screen.Video.route)
                    }
                )
            }
            composable(Screen.Video.route) {
                VideoCallScreen(
                    onEndCall = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Finance.route) {
                FinancialDashboardScreen()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String) {
    object Chat : Screen("chat", "Chat Agent")
    object Video : Screen("video", "Video Call")
    object Finance : Screen("finance", "Financeiro")
}