package com.platform.generated.engine

import android.util.Log
import com.platform.generated.bluetooth.BluetoothManagerService
import com.platform.generated.data.AutomationDao
import com.platform.generated.data.AutomationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AutomationEngine(
    private val bluetoothManagerService: BluetoothManagerService,
    private val automationDao: AutomationDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _engineStatus = MutableStateFlow("Engine Idle")
    val engineStatus: StateFlow<String> = _engineStatus.asStateFlow()

    private val _lastAlert = MutableStateFlow<String?>(null)
    val lastAlert: StateFlow<String?> = _lastAlert.asStateFlow()

    init {
        startEngine()
    }

    private fun startEngine() {
        _engineStatus.value = "Engine Running"
        Log.d(TAG, "AutomationEngine started monitoring Bluetooth scans.")

        scope.launch {
            bluetoothManagerService.scannedDevices.collectLatest { devices ->
                if (devices.isNotEmpty()) {
                    evaluateDevices(devices)
                }
            }
        }
    }

    private suspend fun evaluateDevices(devices: List<BluetoothManagerService.ScannedDevice>) {
        val rules = automationDao.getAllAutomationsSync()
        if (rules.isEmpty()) return

        for (device in devices) {
            for (rule in rules) {
                if (rule.isEnabled && device.address.equals(rule.deviceAddress, ignoreCase = true)) {
                    checkRssiThreshold(device, rule)
                }
            }
        }
    }

    private suspend fun checkRssiThreshold(device: BluetoothManagerService.ScannedDevice, rule: AutomationEntity) {
        val currentRssi = device.rssi
        val threshold = rule.rssiThreshold

        Log.d(TAG, "Evaluating device: ${device.name ?: device.address} with RSSI $currentRssi against threshold $threshold")

        if (currentRssi >= threshold) {
            triggerAlert(rule, currentRssi)
        }
    }

    private suspend fun triggerAlert(rule: AutomationEntity, rssi: Int) {
        val alertMessage = "Triggered rule '${rule.name}' for device ${rule.deviceAddress} (RSSI: $rssi >= ${rule.rssiThreshold})"
        Log.w(TAG, alertMessage)
        _lastAlert.value = alertMessage

        val updatedRule = rule.copy(lastTriggered = System.currentTimeMillis())
        automationDao.insertAutomation(updatedRule)
    }

    companion object {
        private const val TAG = "AutomationEngine"
    }
}