package com.platform.app973.ui

import androidx.compose.animation.AnimatedVisibility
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

data class ChatMessage(
    val id: String,
    val senderName: String,
    val channel: String, // WhatsApp, SMS, Telegram
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val aiSuggestion: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmnichannelDashboardScreen() {
    var selectedChannel by remember { mutableStateOf("Todos") }
    var searchQuery by remember { mutableStateOf("") }
    var activeChat by remember { mutableStateOf<ChatMessage?>(null) }
    var replyText by remember { mutableStateOf("") }

    val mockChats = listOf(
        ChatMessage(
            id = "1",
            senderName = "Ana Maria Souza",
            channel = "WhatsApp - Matriz",
            lastMessage = "Doutor, posso tomar o antialérgico junto com a dipirona?",
            time = "10:42",
            unreadCount = 2,
            aiSuggestion = "Sim, Ana. Não há contraindicação relatada entre os dois medicamentos no seu histórico."
        ),
        ChatMessage(
            id = "2",
            senderName = "Carlos Eduardo Lima",
            channel = "WhatsApp - Filial Sul",
            lastMessage = "Confirmo minha consulta para amanhã às 14h.",
            time = "09:15",
            unreadCount = 0,
            aiSuggestion = "Ótimo, Carlos! Aguardamos você amanhã. Por favor, traga seus exames recentes."
        ),
        ChatMessage(
            id = "3",
            senderName = "Mariana Costa",
            channel = "Telegram",
            lastMessage = "Meu exame de sangue ficou pronto, enviei em PDF.",
            time = "Ontem",
            unreadCount = 1,
            aiSuggestion = "Recebido, Mariana! Vou analisar os resultados e retorno em breve."
        )
    )

    val filteredChats = mockChats.filter {
        (selectedChannel == "Todos" || it.channel.contains(selectedChannel)) &&
        it.senderName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Omnichannel & IA Sync") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { /* Sync Multi-Contas */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar Contas")
                    }
                }
            )
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Lista de Conversas
            Column(
                modifier = Modifier
                    .weight(if (activeChat != null) 0.5f else 1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Pesquisar pacientes...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Filtros de Canais
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Todos", "WhatsApp", "Telegram").forEach { channel ->
                        FilterChip(
                            selected = selectedChannel == channel,
                            onClick = { selectedChannel = channel },
                            label = { Text(channel, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredChats) { chat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeChat = chat },
                            colors = CardDefaults.cardColors(
                                containerColor = if (activeChat?.id == chat.id)
                                    MaterialTheme.colorScheme.surfaceVariant
                                else
                                    MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chat.senderName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = chat.time,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Text(
                                    text = chat.channel,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = chat.lastMessage,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (chat.unreadCount > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text("${chat.unreadCount} novas")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Painel de Detalhes e Resposta com IA
            AnimatedVisibility(
                visible = activeChat != null,
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxHeight()
            ) {
                activeChat?.let { chat ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = chat.senderName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "Canal: ${chat.channel}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            IconButton(onClick = { activeChat = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Fechar")
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        // Histórico simulado da conversa
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(8.dp)
                                ) {
                                    Text(text = chat.lastMessage, fontSize = 14.sp)
                                }
                            }
                        }

                        // Sugestão Inteligente da IA
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Sugestão de Resposta por IA",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = chat.aiSuggestion,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = { replyText = chat.aiSuggestion },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Usar Sugestão", fontSize = 11.sp)
                                }
                            }
                        }

                        // Caixa de Envio de Mensagem
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Digite sua resposta...") },
                                maxLines = 3
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            FloatingActionButton(
                                onClick = {
                                    if (replyText.isNotBlank()) {
                                        replyText = ""
                                    }
                                },
                                modifier = Modifier.size(48.dp),
                                containerColor = MaterialTheme.colorScheme.primary
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Enviar", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}