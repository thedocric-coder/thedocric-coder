package com.platform.generated.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "automations")
data class AutomationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val deviceName: String,
    val deviceAddress: String,
    val ruleDescription: String,
    val isEnabled: Boolean,
    val lastTriggered: Long
)