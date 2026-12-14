package com.platform.app425

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.room.Room
import com.platform.app425.data.AppDatabase
import com.platform.app425.data.MetaGraphApiBridge
import com.platform.app425.ui.ConversationListScreen
import com.platform.app425.ui.InteractiveChatScreen
import com.platform.app425.ui.VideoConsultationScreen

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permissions if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkAndRequestPermissions()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "nexus_whatsapp_db"
        ).fallbackToDestructiveMigration().build()

        val apiBridge = MetaGraphApiBridge(db.messageDao())

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf("conversations") }
                    var activeChatId by remember { mutableStateOf<String?>(null) }

                    when (currentScreen) {
                        "conversations" -> {
                            ConversationListScreen(
                                messageDao = db.messageDao(),
                                onSelectConversation = { chatId ->
                                    activeChatId = chatId
                                    currentScreen = "chat"
                                },
                                onStartVideo = {
                                    currentScreen = "video"
                                }
                            )
                        }
                        "chat" -> {
                            InteractiveChatScreen(
                                chatId = activeChatId ?: "default_chat",
                                messageDao = db.messageDao(),
                                apiBridge = apiBridge,
                                onBack = { currentScreen = "conversations" },
                                onOpenVideo = { currentScreen = "video" }
                            )
                        }
                        "video" -> {
                            VideoConsultationScreen(
                                onEndCall = { currentScreen = "conversations" }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val requiredPermissions = mutableListOf(
            Manifest.
permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )

        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }
}