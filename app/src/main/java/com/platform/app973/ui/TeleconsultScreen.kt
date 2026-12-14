package com.platform.app973.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class ConsultationSession(
    val id: String,
    val patientName: String,
    val appointmentTime: String,
    val waitingSeconds: Int,
    val status: String // "WAITING", "IN_PROGRESS", "COMPLETED"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeleconsultScreen() {
    var activeTab by remember { mutableStateOf(0) }
    var selectedSession by remember { mutableStateOf<ConsultationSession?>(null) }
    var showMemedModal by remember { mutableStateOf(false) }

    val waitingQueue = remember {
        mutableStateListOf(
            ConsultationSession("1", "Ana Clara Souza", "14:00", 180, "WAITING"),
            ConsultationSession("2", "Carlos Eduardo Mendes", "14:30", 45, "WAITING"),
            ConsultationSession("3", "Mariana Lima", "15:00", 600, "COMPLETED")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teleconsulta & Memed", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { showMemedModal = true }) {
                        Icon(Icons.Default.EditNote, contentDescription = "Memed Integration")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(selectedTabIndex = activeTab) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    text = { Text("Sala de Espera") }
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    text = { Text("Consulta Ativa") }
                )
            }

            when (activeTab) {
                0 -> WaitingRoomTab(
                    queue = waitingQueue,
                    onStartConsultation = { session ->
                        selectedSession = session.copy(status = "IN_PROGRESS")
                        activeTab = 1
                    }
                )
                1 -> ActiveConsultationTab(
                    session = selectedSession,
                    onOpenMemed = { showMemedModal = true },
                    onFinishConsultation = {
                        selectedSession = null
                        activeTab = 0
                    }
                )
            }
        }

        if (showMemedModal) {
            MemedPrescriptionDialog(onDismiss = { showMemedModal = false })
        }
    }
}

@Composable
fun WaitingRoomTab(
    queue: List<ConsultationSession>,
    onStartConsultation: (ConsultationSession) -> Unit
) {
    var currentTime by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            currentTime++
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Fila de Atendimento Digital",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Gerencie o tempo de espera dos pacientes conectados.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(queue) { session ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (session.status == "WAITING")
                        MaterialTheme.colorScheme.surfaceVariant
                    else
                        MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.patientName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Agendado: ${session.appointmentTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Timer logic
                        val totalSeconds = session.waitingSeconds + currentTime
                        val minutes = totalSeconds / 60
                        val seconds = totalSeconds % 60
                        val timerFormatted = String.format("%02d:%02d", minutes, seconds)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Espera: $timerFormatted",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (session.status == "WAITING") {
                        Button(
                            onClick = { onStartConsultation(session) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Iniciar")
                        }
                    } else {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ) {
                            Text("Concluído", modifier = Modifier.padding(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveConsultationTab(
    session: ConsultationSession?,
    onOpenMemed: () -> Unit,
    onFinishConsultation: () -> Unit
) {
    if (session == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.VideoCall,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Nenhuma teleconsulta ativa no momento.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Video Stream Simulation Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = session.patientName,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Conexão Segura - WebRTC Ativo",
                    color = Color.Green,
                    fontSize = 12.sp
                )
            }

            // Floating self-view
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(90.dp, 120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.DarkGray)
                    .border(1.dp, Color.White, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Sua Câmera", color = Color.White, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Mute")
            }

            IconButton(
                onClick = { },
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(Icons.Default.Videocam, contentDescription = "Camera")
            }

            IconButton(
                onClick = onOpenMemed,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialScheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    Icons.Default.Medication,
                    contentDescription = "Memed Presrição",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            IconButton(
                onClick = onFinishConsultation,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialScheme.colorScheme.errorContainer)
            ) {
                Icon(
                    Icons.Default.CallEnd,
                    contentDescription = "Encerrar",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemedPrescriptionDialog(onDismiss: () -> Unit) {
    var medicationSearch by remember { mutableStateOf("") }
    val prescribedList = remember { mutableStateListOf("Dipirona Sódica 500mg - 1 cp 6/6h", "Amoxicilina 875mg - 1 cp 12/12h") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Módulo de Prescrição Memed")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            ) {
                Text(
                    text = "Emita receitas digitais válidas com assinatura ICP-Brasil integradas diretamente na consulta.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = medicationSearch,
                    onValueChange = { medicationSearch = it },
                    label = { Text("Buscar medicamento na base Memed") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            if (medicationSearch.isNotBlank()) {
                                prescribedList.add(medicationSearch)
                                medicationSearch = ""
                            }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Adicionar")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Medicamentos na Receita:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    items(prescribedList) { med ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "• $med", fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { prescribedList.remove(med) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Remover", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                // Simulating prescription dispatch via SMS/WhatsApp
                onDismiss()
            }) {
                Text("Assinar e Enviar por SMS")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}