package com.platform.generated.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.platform.generated.bluetooth.BluetoothManager
import com.platform.generated.storage.AutomationDatabase
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(
    bluetoothManager: BluetoothManager,
    database: AutomationDatabase
) {
    val devicesState by bluetoothManager.connectedDevices.collectAsState(initial = emptyList())
    val rulesState by database.automationDao().getAllRules().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bluetooth Automation Hub") },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Dispositivos Conectados",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (devicesState.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text = "Nenhum dispositivo conectado no momento")
                        }
                    }
                }
            } else {
                items(devicesState) { device ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(