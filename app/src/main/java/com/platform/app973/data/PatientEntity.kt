package com.platform.app973.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val age: Int,
    val condition: String,
    val financialStatus: String,
    val balance: Double,
    val lastInteraction: String,
    val conversationHistory: String,
    val teleconsultLink: String,
    val aiRiskAssessment: String
)