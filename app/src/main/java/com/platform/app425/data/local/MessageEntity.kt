package com.platform.app425.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val messageId: String,
    val conversationId: String,
    val senderName: String,
    val content: String,
    val timestamp: Long,
    val isIncoming: Boolean,
    val status: String = "SENT"
)