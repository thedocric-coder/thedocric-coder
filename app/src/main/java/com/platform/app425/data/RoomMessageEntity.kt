package com.platform.app425.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nexus_messages")
data class RoomMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val chatId: String,
    val senderName: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isIncoming: Boolean = true,
    val messageType: String = "TEXT", // TEXT, AUDIO, VIDEO, METADATA
    val status: String = "SENT" // SENT, DELIVERED, READ, SYNCED
)