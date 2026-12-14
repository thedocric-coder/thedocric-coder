package com.platform.app973.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val age: Int,
    val gender: String,
    val phone: String,
    val email: String,
    val medicalHistory: String,
    val lastVisitDate: String,
    val crmStatus: String, // e.g., "Active", "Pending Follow-up", "Inactive"
    val assignedDoctor: String,
    val balanceDue: Double
)