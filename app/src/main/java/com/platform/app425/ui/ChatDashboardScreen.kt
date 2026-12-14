package com.platform.app425.ui

import android.app.Application
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.platform.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.*
import com.platform.app425.data.AppDatabase
import com.platform.app425.data.MessageEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val messageDao = database.messageDao()

    val allMessages: Flow<List<MessageEntity>> = messageDao.getAllMessages()

    private val _selectedChat = MutableStateFlow<String?>(null)
    val selectedChat: StateFlow<String?> = _selectedChat.asStateFlow()

    private val _chatFilter = MutableStateFlow("All")
    val chatFilter: StateFlow<String> = _chatFilter.asStateFlow()

    init {
        // Seed initial data if empty
        viewModelScope.launch {
            if (messageDao.getMessageCount() == 0) {
                val now = System.currentTimeMillis()
                messageDao.insertMessage(MessageEntity(sender = "Nexus Bot", message = "Hello! I am your AI financial and WhatsApp agent assistant.", timestamp = now - 3600000, isIncoming = true))
                messageDao.insertMessage(MessageEntity(sender = "Alice Smith", message = "Can you check the portfolio status?", timestamp = now - 1800000, isIncoming = true))
                messageDao.insertMessage(MessageEntity(sender = "Alice Smith", message = "Sure, checking right now.", timestamp = now - 900000, isIncoming = false))
            }
        }
    }

    fun selectChat(chatName: String?) {
        _selectedChat.value = chatName
    }

    fun setFilter(filter: String) {
        _chatFilter.value = filter
    }

    fun sendMessage(recipient: String, text: String) {
        viewModelScope.launch {
            val msg = MessageEntity(
                sender = recipient,
                message = text,
                timestamp = System.currentTimeMillis(),
                isIncoming = false
            )
            messageDao.insertMessage(msg)

            // Simulate auto-reply from Agent
            kotlinx.coroutines.delay(1200)
            val reply = MessageEntity(
                sender = recipient,
                message = "Received your message regarding '$text'. Processing via Nexus Engine.",
                timestamp = System.currentTimeMillis(),
                isIncoming = true
            )
            messageDao.insertMessage(reply)
        }
    }
}

data class ChatSummary(
    val name: String,
    val lastMessage: String,
    val timestamp: Long,
    val unreadCount: Int,
    val isOnline: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDashboardScreen(
    onNavigateToVideoCall: () -> Unit = {},
    onNavigateToFinancial: () -> Unit = {},
    viewModel: ChatViewModel = viewModel()
) {
    val messages by viewModel.allMessages.collectAsState(initial = emptyList())
    val selectedChat by viewModel.selectedChat.collectAsState()
    val filter by viewModel.chatFilter.collectAsState()

    val chats = remember(messages) {
        messages.groupBy { it.sender }.map { (sender, list) ->
            val last = list.maxByOrNull { it.timestamp }
            ChatSummary(
                name = sender,
                lastMessage = last?.message ?: "",
                timestamp = last?.timestamp ?: 0L,
                unreadCount = list.count { it.isIncoming },
                isOnline = true
            )
        }.sortedByDescending { it.timestamp }
    }

    val filteredChats = remember(chats, filter) {
        when (filter) {
            "Unread" -> chats.filter { it.unreadCount > 0 }
            "Groups" -> chats.filter { it.name.contains("Group", true) || it.name.contains("Bot", true) }
            else -> chats
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedChat == null) "Nexus WhatsApp Agent" else selectedChat!!,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (selectedChat != null) {
                        IconButton(onClick = { viewModel.selectChat(null) }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (selectedChat != null) {
                        IconButton(onClick = onNavigateToVideoCall) {
                            Icon(Icons.Default.Videocam, contentDescription = "Video Call")
                        }
                        IconButton(onClick = onNavigateToFinancial) {
                            Icon(Icons.Default.AttachMoney, contentDescription = "Financial Engine")
                        }
                    } else {
                        IconButton(onClick = onNavigateToFinancial) {
                            Icon(Icons.Default.Analytics, contentDescription = "Dashboard")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (selectedChat == null) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Unread", "Groups").forEach { f ->
                            FilterChip(
                                selected = filter == f,
                                onClick = { viewModel.setFilter(f) },
                                label = { Text(f) }
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(filteredChats, key = { it.name }) { chat ->
                            ChatListItem(chat = chat, onClick = { viewModel.selectChat(chat.name) })
                            Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
                        }
                    }
                }
            } else {
                val currentChatMessages = messages.filter { it.sender == selectedChat }
                ChatConversationView(
                    chatName = selectedChat!!,
                    messages = currentChatMessages,
                    onSendMessage = { text -> viewModel.sendMessage(selectedChat!!, text) }
                )
            }
        }
    }
}

@Composable
fun ChatListItem(chat: ChatSummary, onClick: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeString = remember(chat.timestamp) { dateFormat.format(Date(chat.timestamp)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = chat.name.take(1).uppercase(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = chat.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = timeString,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.lastMessage,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1.dp)
                )

                if (chat.unreadCount > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(text = chat.unreadCount.toString())
                    }
                }
            }
        }
    }
}

@Composable
fun ChatConversationView(
    chatName: String,
    messages: List<MessageEntity>,
    onSendMessage: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingVertical(vertical = 16.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(message = msg)
            }
        }

        Surface(
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Attachment action */ }) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Attach")
                }

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Type a message...") },
                    modifier = Modifier
                        .weight(1.dp)
                        .padding(horizontal = 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4
                )

                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onSendMessage(textInput.trim())
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: MessageEntity) {
    val isOutgoing = !message.isIncoming
    val alignment = if (isOutgoing) Alignment.End else Alignment.Start
    val bubbleColor = if (isOutgoing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isOutgoing) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeString = remember(message.timestamp) { dateFormat.format(Date(message.timestamp)) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isOutgoing) 16.dp else 4.dp,
                bottomEnd = if (isOutgoing) 4.dp else 16.dp
            ),
            color = bubbleColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = message.message,
                    color = textColor,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeString,
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    if (isOutgoing) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = "Read",
                            modifier = Modifier.size(12.dp),
                            tint = textColor.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaddingVertical(vertical: androidx.compose.ui.unit.Dp): PaddingValues {
    return PaddingValues(top = vertical, bottom = vertical)
}