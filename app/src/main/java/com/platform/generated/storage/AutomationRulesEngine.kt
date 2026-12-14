package com.platform.generated.storage

import android.content.Context
import com.platform.generated.bluetooth.BluetoothManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AutomationRulesEngine(
    private val context: Context,
    private val database: AutomationDatabase,
    private val bluetoothManager: BluetoothManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun startEngine() {
        scope.launch {
            database.automationRuleDao().getAllRulesFlow().collectLatest { rules ->
                val activeRules = rules.filter { it.isEnabled }
                
                bluetoothManager.scannedDevices.collectLatest { devices ->
                    for (device in devices) {
                        for (rule in activeRules) {
                            if (device.address.equals(rule.targetDeviceAddress, ignoreCase = true)) {
                                if (device.rssi >= rule.rssiThreshold) {
                                    executeAction(rule.actionType, rule.actionPayload)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun executeAction(actionType: String, payload: String) {
        when (actionType.uppercase()) {
            "LOG" -> {
                android.util.Log.d("AutomationRulesEngine", "Rule triggered with payload: $payload")
            }
            "NOTIFICATION" -> {
                // Local notification trigger placeholder
                android.util.Log.i("AutomationRulesEngine", "Triggering local action: $payload")
            }
            else -> {
                android.util.Log.w("AutomationRulesEngine", "Unknown action type: $actionType")
            }
        }
    }
}