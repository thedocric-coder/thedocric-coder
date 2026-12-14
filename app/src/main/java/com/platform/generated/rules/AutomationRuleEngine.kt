package com.platform.generated.rules

import android.content.Context
import android.util.Log
import com.platform.generated.storage.AppDatabase
import com.platform.generated.storage.AutomationRuleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AutomationRuleEngine(private val context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val ruleDao = database.automationRuleDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _triggeredEvents = MutableStateFlow<String?>(null)
    val triggeredEvents: StateFlow<String?> = _triggeredEvents.asStateFlow()

    fun evaluateDeviceState(deviceAddress: String, rssi: Int, isConnected: Boolean) {
        scope.launch {
            try {
                val rules = ruleDao.getRulesForDevice(deviceAddress)
                for (rule in rules) {
                    if (!rule.isEnabled) continue

                    val conditionMet = when (rule.conditionType) {
                        "RSSI_LESS_THAN" -> rssi < rule.conditionValue.toIntOrNull() ?: Int.MIN_VALUE
                        "RSSI_GREATER_THAN" -> rssi > rule.conditionValue.toIntOrNull() ?: Int.MAX_VALUE
                        "STATE_CONNECTED" -> isConnected && rule.conditionValue.lowercase() == "true"
                        "STATE_DISCONNECTED" -> !isConnected && rule.conditionValue.lowercase() == "true"
                        else -> false
                    }

                    if (conditionMet) {
                        executeAction(rule.actionType, rule.actionPayload, deviceAddress)
                    }
                }
            } catch (e: Exception) {
                Log.e("AutomationRuleEngine", "Error evaluating rules for device $deviceAddress", e)
            }
        }
    }

    private fun executeAction(actionType: String, actionPayload: String, deviceAddress: String) {
        val eventMessage = "Rule Triggered [$actionType] for device $deviceAddress with payload: $actionPayload"
        Log.i("AutomationRuleEngine", eventMessage)
        
        scope.launch(Dispatchers.Main) {
            _triggeredEvents.value = eventMessage
        }

        if (actionType == "WHATSAPP_NOTIFY") {
            try {
                val whatsAppBridgeClass = Class.forName("com.platform.generated.bridge.WhatsAppBridge")
                val sendMethod = whatsAppBridgeClass.getMethod("sendAlert", Context::class.java, String::class.java, String::class.java)
                val instance = whatsAppBridgeClass.getConstructor(Context::class.java).newInstance(context)
                sendMethod.invoke(instance, context, deviceAddress, actionPayload)
            } catch (e: Exception) {
                Log.w("AutomationRuleEngine", "WhatsAppBridge not available or failed to invoke: ${e.message}")
            }
        }
    }

    fun addRule(rule: AutomationRuleEntity) {
        scope.launch {
            ruleDao.insertRule(rule)
        }
    }

    fun deleteRule(ruleId: Long) {
        scope.launch {
            ruleDao.deleteRuleById(ruleId)
        }
    }
}