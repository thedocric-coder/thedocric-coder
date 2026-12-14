package com.platform.app425

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.platform.app425.ui.ChatScreen
import com.platform.app425.ui.ConversationListScreen
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val lightColors = lightColorScheme(
                primary = Color(0xFF075E54),
                onPrimary = Color.White,
                secondary = Color(0xFF128C7E),
                onSecondary = Color.White,
                background = Color(0xFFECE5DD),
                surface = Color.White,
                onSurface = Color.Black
            )

            MaterialTheme(colorScheme = lightColors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "conversation_list"
                    ) {
                        composable("conversation_list") {
                            ConversationListScreen(
                                onNavigateToChat = { contactPhone ->
                                    navController.navigate("chat/$contactPhone")
                                }
                            )
                        }
                        composable("chat/{contactPhone}") { backStackEntry ->
                            val contactPhone = backStackEntry.arguments?.getString("contactPhone") ?: ""
                            ChatScreen(
                                contactPhone = contactPhone,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}