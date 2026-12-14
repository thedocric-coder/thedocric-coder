package com.platform.app425.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.platform.app425.ui.chat.ChatScreen
import com.platform.app425.ui.dashboard.ConversationListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NexusWhatsAppAgentApp()
                }
            }
        }
    }
}

@Composable
fun NexusWhatsAppAgentApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "conversations"
    ) {
        composable
("conversations") {
            ConversationListScreen(
                onConversationClick = { contactId ->
                    navController.navigate("chat/$contactId")
                }
            )
        }
        
        composable(
            route = "chat/{contactId}",
            arguments = listOf(navArgument("contactId") { type = NavType.StringType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId") ?: ""
            ChatScreen(
                contactId = contactId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}