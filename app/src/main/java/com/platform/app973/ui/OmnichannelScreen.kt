package com.platform.app973.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OmniMessage(
    val id: String,
    val senderName: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val channel: String, // "WhatsApp 1", "WhatsApp 2", "Telegram"
    val aiSuggestion: String
)

class OmnichannelViewModel {
    private val _messages = MutableStateFlow(
        listOf(
            OmniMessage(
                "1", "Dr. Carlos Silva", "Confirmo a consulta de amanhã às 14h.", "10:42", 2, "WhatsApp 1",
                "Sugestão IA: Enviar link de confirmação do prontuário eletrônico."
            ),
            OmniMessage(
                "2", "Ana Paula Souza", "Preciso renovar minha receita de losartana.", "09:15", 0, "WhatsApp 2",
                "Sugestão IA: Verificar histórico de prescrições antes de aprovar."
            ),
            OmniMessage(
                "3", "Hospital Central", "Leito 304 liberado para internação.", "Ontem", 1, "Telegram",
                "Sugestão IA: Notificar equipe de enfermagem imediatamente."
            )
        )
    )
    val messages: StateFlow<List<OmniMessage>> = _messages.asStateFlow()

    private val _selectedAccount = MutableStateFlow("Todas")
    val selectedAccount: StateFlow<String> = _selectedAccount.asStateFlow()

    fun selectAccount(account: String) {
        _selectedAccount.value = account
    }

    fun markAsRead(id: String) {
        _messages.value = _messages.value.map {
            if (it.id == id) it.copy(unreadCount = 0) else it
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
OmnichannelScreen(
    viewModel: OmnichannelViewModel = remember { OmnichannelViewModel() }
) {
    val messages by viewModel.messages.collectAsState()
    val selectedAccount by viewModel.selectedAccount.collectAsState()
    val scope = rememberCoroutineScope()

    var activeChat by remember { mutableStateOf<OmniMessage?>(null) }
    var replyText by remember { mutableStateOf("") }

    val filteredMessages = if (selectedAccount == "Todas") {
        messages
    } else {
        messages.filter { it.channel == selectedAccount }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Omnichannel CRM & IA", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Sync accounts */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Account Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val accounts = listOf("Todas", "WhatsApp 1", "WhatsApp 2", "Telegram")
                accounts.forEach { acc ->
                    FilterChip(
                        selected = selectedAccount == acc,
                        onClick = { viewModel.selectAccount(acc) },
                        label = { Text(acc) },
                        leadingIcon = {
                            Icon(
                                imageVector = when(acc) {
                                    "Telegram" -> Icons.Default.Send
                                    else -> Icons.Default.Phone
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Divider()

            if (activeChat == null) {
                // Conversation List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredMessages) { msg ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeChat = msg
                                    viewModel.markAsRead(msg.id)
                                },
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = msg.senderName.take(1),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = msg.senderName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text(text = msg.channel, fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(text = msg.time, fontSize = 12.sp, color = Color.Gray)
                                        if (msg.unreadCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                                Text(text = msg.unreadCount.toString(), color = Color.White)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = msg.lastMessage, fontSize = 14.sp, maxLines = 1)

                                // AI Suggestion Box
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "IA",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = msg.aiSuggestion,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Active Chat View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Chat Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { activeChat = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = activeChat!!.senderName, fontWeight = FontWeight.Bold)
                            Text(text = "Canal: ${activeChat!!.channel}", fontSize = 12.sp, color = Color.Gray)
                        }
                        IconButton(onClick = { /* Opções do chat */ }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                        }
                    }

                    // Chat History Simulation
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Start)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(text = activeChat!!.lastMessage)
                        }
                    }

                    // AI Quick Reply Suggestion Bar
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Usar sugestão da IA: 'Confirmado, vejo você em breve!'",
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        replyText = "Confirmado, vejo você em breve!"
                                    },
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Message Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text("Digite sua resposta...") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            shape = RoundedCornerShape(24.dp)
                        )
                        FloatingActionButton(
                            onClick = {
                                if (replyText.isNotBlank()) {
                                    replyText = ""
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}