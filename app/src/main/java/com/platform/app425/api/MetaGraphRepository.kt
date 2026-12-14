package com.platform.app425.api

import android.util.Log
import com.platform.app425.data.MessageDao
import com.platform.app425.data.MessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class MetaGraphRepository(
    private val apiService: WhatsAppApiService,
    private val messageDao: MessageDao
) {

    val allMessages: Flow<List<MessageEntity>> = messageDao.getAllMessages()

    suspend fun getMessagesForConversation(recipientPhone: String): List<MessageEntity> {
        return withContext(Dispatchers.IO) {
            messageDao.getMessagesForConversation(recipientPhone)
        }
    }

    suspend fun sendMessage(phoneNumberId: String, accessToken: String, recipientPhone: String, messageText: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val bearerToken
 = "Bearer $accessToken"
                val request = WhatsAppSendMessageRequest(
                    to = recipientPhone,
                    text = WhatsAppTextMessage(body = messageText)
                )

                val response = apiService.sendMessage(phoneNumberId, bearerToken, request)
                
                if (response.isSuccessful && response.body() != null) {
                    val messageId = response.body()?.messages?.firstOrNull()?.id ?: "local_${System.currentTimeMillis()}"
                    
                    val entity = MessageEntity(
                        messageId = messageId,
                        recipientPhone = recipientPhone,
                        senderPhone = "me",
                        body = messageText,
                        timestamp = System.currentTimeMillis(),
                        isIncoming = false,
                        status = "sent"
                    )
                    messageDao.insertMessage(entity)
                    true
                } else {
                    Log.e("MetaGraphRepository", "Failed to send message: ${response.errorBody()?.string()}")
                    false
                }
            } catch (e: IOException) {
                Log.e("MetaGraphRepository", "Network error sending message", e)
                false
            } catch (e: HttpException) {
                Log.e("MetaGraphRepository", "HTTP error sending message", e)
                false
            } catch (e: Exception) {
                Log.e("MetaGraphRepository", "Unknown error sending message", e)
                false
            }
        }
    }

    suspend fun syncMessages(phoneNumberId: String, accessToken: String, recipientPhone: String) {
        withContext(Dispatchers.IO) {
            try {
                val bearerToken = "Bearer $accessToken"
                val response = apiService.getMessages(phoneNumberId, bearerToken)
                
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    for (item in apiResponse.data) {
                        val textBody = item.text?.body ?: "Media or template message"
                        val isIncoming = item.from != recipientPhone
                        
                        val entity = MessageEntity(
                            messageId = item.id,
                            recipientPhone = recipientPhone,
                            senderPhone = item.from,
                            body = textBody,
                            timestamp = item.timestamp.toLongOrNull() ?: System.currentTimeMillis(),
                            isIncoming = isIncoming,
                            status = "delivered"
                        )
                        messageDao.insertMessage(entity)
                    }
                } else {
                    Log.e("MetaGraphRepository", "Failed to sync messages: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("MetaGraphRepository", "Error syncing messages", e)
            }
        }
    }
}