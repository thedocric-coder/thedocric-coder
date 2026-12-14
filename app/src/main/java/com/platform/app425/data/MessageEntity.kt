package com.platform.app425.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sender: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val category: String = "General"
)