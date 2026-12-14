package com.platform.app425.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class SurgeryItem(
    val id: String,
    val title: String,
    val category: String,
    val cost: Double,
    val isPaid: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurgeryFinancialScreen() {
    var itemsList by remember {
        mutableStateOf(
            listOf(
                SurgeryItem("1", "Honorários Cirurgião Principal", "Equipe Médica", 12500.0, true),
                SurgeryItem("2", "Instrumentador Cirúrgico", "Equipe Médica", 1800.0, false),
                SurgeryItem("3", "Locação Sala Cirúrgica (Hospital Santa Maria)", "Hospitalar", 8500.0, true),
                SurgeryItem("4", "Materiais Especiais (OPME)", "Insumos", 15400.0, false),
                SurgeryItem("5", "Anestesiologista", "Equipe Médica", 4000.0, false)
            )
        )
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("") }
    var newCostStr by remember { mutableStateOf("") }

    val totalCost = itemsList.sumOf { it.cost }
    val paidCost = itemsList.filter { it.isPaid }.sumOf { it.cost }
    val pendingCost = totalCost - paidCost

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Controle Financeiro de Cirurgias") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Custo")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Resumo Orçamentário",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total", style = MaterialTheme.typography.bodySmall)
                            Text("R$ %.2f".format(totalCost), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Pago", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text("R$ %.2f".format(paidCost), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Pendente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            Text("R$ %.2f".format(pendingCost), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Itens da Cirurgia",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(itemsList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (item.isPaid) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (item.isPaid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(item.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(item.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("R$ %.2f".format(item.cost), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                TextButton(
                                    onClick = {
                                        itemsList = itemsList.map {
                                            if (it.id == item.id) it.copy(isPaid = !it.isPaid) else it
                                        }
                                    }
                                ) {
                                    Text(if (item.isPaid) "Marcar Pendente" else "Marcar Pago")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Adicionar Novo Custo") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Descrição do Custo") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newCategory,
                            onValueChange = { newCategory = it },
                            label = { Text("Categoria") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newCostStr,
                            onValueChange = { newCostStr = it },
                            label = { Text("Valor (R$)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val costVal = newCostStr.toDoubleOrNull() ?: 0.0
                            if (newTitle.isNotBlank() && costVal > 0.0) {
                                val newItem = SurgeryItem(
                                    id = (itemsList.size + 1).toString(),
                                    title = newTitle,
                                    category = if (newCategory.isBlank()) "Geral" else newCategory,
                                    cost = costVal,
                                    isPaid = false
                                )
                                itemsList = itemsList + newItem
                                newTitle = ""
                                newCategory = ""
                                newCostStr = ""
                                showAddDialog = false
                            }
                        }
                    ) {
                        Text("Salvar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}