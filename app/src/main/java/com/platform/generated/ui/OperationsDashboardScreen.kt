package com.platform.generated.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.platform.generated.bluetooth.BluetoothManager
import com.platform.generated.bridge.WhatsAppBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsDashboardScreen(
    bluetoothManager: BluetoothManager,
    whatsAppBridge: WhatsAppBridge
) {
    val scope = rememberCoroutineScope()
    var isAutomationActive by remember { mutableStateOf(true) }
    var incomingQueueCount by remember { mutableStateOf(3) }
    var activeConnectionsCount by remember { mutableStateOf(5) }
    
    val recentLogs = remember {
        mutableStateListOf(
            "10:42 - WhatsApp Bridge: Dispositivo conectado",
            "10:40 - Regra acionada: 'Boas-vindas' enviada para +5511999998888",
            "10:35 - Bluetooth: Sensor ESP32-Room relata temperatura OK",
            "10:30 - Sistema iniciado com sucesso"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Painel de Operações") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = {
                        recentLogs.add(0, "Manualmente limpa a fila de atendimento.")
                        incomingQueueCount = 0
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status Card Principal
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isAutomationActive) 
                            MaterialTheme.colorScheme.surfaceVariant 
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            alignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (isAutomationActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAutomationActive) "Automação Operacional Ativa" else "Automação Pausada",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Switch(
                                checked = isAutomationActive,
                                onCheckedChange = { 
                                    isAutomationActive = it
                                    scope.launch {
                                        recentLogs.add(0, if (it) "Automação retomada pelo operador" else "Automação pausada pelo operador")
                                    }
                                }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterVertically) {
                                Text(text = "$incomingQueueCount", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Fila WhatsApp", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterVertically) {
                                Text(text = "$activeConnectionsCount", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Dispositivos BT", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Ações Rápidas
            item {
                Text(
                    text = "Ações Rápidas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                whatsAppBridge.sendBroadcastMessage("Aviso do Operador: Sistema operando normalmente.")
                                recentLogs.add(0, "Broadcast enviado via WhatsApp Bridge")
                            }
                        },
                        modifier = Modifier.weight(1.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Aviso Geral", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                bluetoothManager.triggerEmergencyScan()
                                recentLogs.add(0, "Varredura forçada de dispositivos Bluetooth iniciada")
                            }
                        },
                        modifier = Modifier.weight(1.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Varredura BT", fontSize = 12.sp)
                    }
                }
            }

            // Seção de Logs e Atividades
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    alignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Logs de Operação e Automação",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { recentLogs.clear() }) {
                        Text("Limpar")
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(recentLogs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = log,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}