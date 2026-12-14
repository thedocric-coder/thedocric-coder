package com.platform.generated.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey
    val address: String,
    val name: String,
    val rssi: Int,
    val isConnected: Boolean,
    val isAutomationEnabled: Boolean,
    val lastSeen: Long
)