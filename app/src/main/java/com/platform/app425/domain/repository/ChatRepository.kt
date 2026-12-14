package com.platform.app425.domain.repository

import com.platform.app425.data.local.MessageEntity
import com.platform.app425.data.local.WhatsAppDatabase
import com.platform.app425.data.remote.MetaApiService
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    private val database: WhatsAppDatabase,
    private val apiService: MetaApiService
) {
    private val messageDao = database.messageDao()

    fun getAllMessages(): Flow<List<MessageEntity>> {
        return messageDao.getAllMessages()
    }

    suspend fun sendMessage(recipient: String, body: String) {
        val messageId = "msg_" + UUID.randomUUID().toString()
        val localMessage = MessageEntity(
            messageId = messageId,
            sender = "Me",
            recipient = recipient,
            body = body,
            timestamp = System.currentTimeMillis(),
            isOutgoing = true,
            status = "SENT"
        )
        
        messageDao.insertMessage(localMessage)
        
        try {
            apiService.sendMessage(recipient, body)
            messageDao.updateStatus(messageId, "DELIVERED")
        } catch (e: Exception) {
            messageDao.updateStatus(messageId, "FAILED")
        }
    }

    suspend fun syncRemoteMessages() {
        try {
            val remoteMessages = apiService.fetchRecentMessages()
            for (msg in remoteMessages) {
                val entity = MessageEntity(
                    messageId = msg.id,
                    sender = msg.sender,
                    recipient = "Me",
                    body = msg.text,
                    timestamp = msg.timestamp,
                    isOutgoing = false,
                    status = "RECEIVED"
                )
                messageDao.insertMessage(entity)
            }
        } catch (e: Exception) {
            // Fallback to local data if network fails
        }
    }
}