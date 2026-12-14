package com.platform.generated.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.platform.generated.bluetooth.BluetoothManager
import com.platform.generated.storage.AppDatabase
import com.platform.generated.storage.DeviceEntity
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDashboardScreen(
    bluetoothManager: BluetoothManager,
    database: AppDatabase
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var isScanning by remember { mutableStateOf(false) }
    val discoveredDevices = remember { bluetoothManager.discoveredDevices }
    val connectedDevices = remember { bluetoothManager.connectedDevices }

    val savedDevicesFlow = remember {
        database.deviceDao().getAllDevices()
    }
    val savedDevices by savedDevicesFlow.collectAsState(initial = emptyList())

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            bluetoothManager.startScan()
            isScanning = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Dashboard") },
                actions = {
                    IconButton(onClick = {
                        val permissions = arrayOf(
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                        val hasPermissions = permissions.all {
                            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                        }
                        if (hasPermissions) {
                            if (isScanning) {
                                bluetoothManager.stopScan()
                                isScanning = false
                            } else {
                                bluetoothManager.startScan()
                                isScanning = true
                            }
                        } else {
                            permissionLauncher.launch(permissions)
                        }
                    }) {
                        Icon(
                            imageVector = if (isScanning) Icons.Default.BluetoothSearching else Icons.Default.Refresh,
                            contentDescription = "Toggle Scan"
                        )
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
                    text = "Connected Devices",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (connectedDevices.isEmpty()) {
                item {
                    Text(
                        text = "No active connections.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(connectedDevices) { device ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = device.name ?: "Unknown Device",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = device.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = {
                                bluetoothManager.disconnectDevice(device)
                            }) {
                                Text("Disconnect")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Discovered Bluetooth Devices",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (discoveredDevices.isEmpty()) {
                item {
                    Text(
                        text = "Tap the scan icon above to discover nearby devices.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(discoveredDevices) { device ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = device.name ?: "Unknown Device",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = device.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = {
                                coroutineScope.launch {
                                    bluetoothManager.connectToDevice(device)
                                    database.deviceDao().insertDevice(
                                        DeviceEntity(
                                            address = device.address,
                                            name = device.name ?: "Unknown",
                                            lastConnected = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }) {
                                Text("Connect")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Saved Devices History",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(savedDevices) { saved ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = saved.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Address: ${saved.address}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Last Connected: ${java.util.Date(saved.lastConnected)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}