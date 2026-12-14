package com.platform.app973.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class CoreAiEngine {

    data class TriageResult(
        val priorityLevel: PriorityLevel,
        val suggestedAction: String,
        val confidenceScore: Float
    )

    enum class PriorityLevel {
        ROUTINE, URGENT, EMERGENCY
    }

    private val _aiStatus = MutableStateFlow("CoreAiEngine Online & Ready")
    val aiStatus: StateFlow<String> = _aiStatus.asStateFlow()

    fun performMessageTriage(messageContent: String): TriageResult {
        val lowerCaseMessage = messageContent.lowercase(Locale.getDefault())
        
        return when {
            lowerCaseMessage.contains("chest pain") || 
            lowerCaseMessage.contains("severe bleeding") || 
            lowerCaseMessage.contains("unconscious") ||
            lowerCaseMessage.contains("dor no peito") ||
            lowerCaseMessage.contains("falta de ar severa") -> {
                TriageResult(
                    priorityLevel = PriorityLevel.EMERGENCY,
                    suggestedAction = "Immediate physician alert triggered. Dispatch emergency protocol.",
                    confidenceScore = 0.98f
                )
            }
            lowerCaseMessage.contains("fever") || 
            lowerCaseMessage.contains("pain") || 
            lowerCaseMessage.contains("dizzy") ||
            lowerCaseMessage.contains("febre") ||
            lowerCaseMessage.contains("dor") -> {
                TriageResult(
                    priorityLevel = PriorityLevel.URGENT,
                    suggestedAction = "Schedule priority consultation within 2 to 4 hours.",
                    confidenceScore = 0.85f
                )
            }
            else -> {
                TriageResult(
                    priorityLevel = PriorityLevel.ROUTINE,
                    suggestedAction = "Log message in patient omnichannel feed. Standard follow-up.",
                    confidenceScore = 0.90f
                )
            }
        }
    }

    fun analyzeTemperature(celsius: Float): String {
        return when {
            celsius >= 39.0f -> "Critical Hyperthermia: Immediate medical intervention required."
            celsius >= 37.5f -> "Elevated Temperature (Fever detected): Monitor closely and hydrate."
            celsius < 35.0f -> "Hypothermia risk: Warm patient and evaluate vitals."
            else -> "Normal body temperature range."
        }
    }

    fun generateSchedulingAutomation(patientName: String, reason: String): String {
        val triage = performMessageTriage(reason)
        return when (triage.priorityLevel) {
            PriorityLevel.EMERGENCY -> "EMERGENCY SLOT BOOKED NOW for $patientName. Reason: $reason"
            PriorityLevel.URGENT -> "Priority slot reserved today for $patientName based on AI triage."
            PriorityLevel.ROUTINE -> "Routine appointment suggestion queued for next available opening for $patientName."
        }
    }
}