package com.platform.app973.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class FinancialItem(
    val id: String,
    val title: String,
    val value: Double,
    val type: FinancialType
)

enum class FinancialType {
    CASH_FLOW, TISS_GUIDE, TEAM_PAYOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialScreen() {
    var items by remember {
        mutableStateOf(
            listOf(
                FinancialItem("1", "Fluxo de Caixa PJ - Entrada Consulta", 450.0, FinancialType.CASH_FLOW),
                FinancialItem("2", "Guia TISS #89234 - Convênio Sul", 1200.0, FinancialType.TISS_GUIDE),
                FinancialItem("3", "Repasse Equipe Médica - Dr. Silva", 3500.0, FinancialType.TEAM_PAYOUT),
                FinancialItem("4", "Fluxo de Caixa PJ - Aluguel Sala", 2500.0, FinancialType.CASH_FLOW)
            )
        )
    }

    var selectedTab by remember { mutableStateOf(FinancialType.CASH_FLOW) }

    val filteredItems = items.filter { it.type == selectedTab }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MedSyncPro Financeiro & TISS") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val newItem = FinancialItem(
                    id = (items.size + 1).toString(),
                    title = "Novo Lançamento ${selectedTab.name}",
                    value = 500.0,
                    type = selectedTab
                )
                items = items + newItem
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { selectedTab = FinancialType.CASH_FLOW },
                    modifier = Modifier.weight(1.8f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.AttachMoney, contentDescription = null)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Fluxo PJ")
                }
                Button(
                    onClick = { selectedTab = FinancialType.TISS_GUIDE },
                    modifier = Modifier.weight(1.8f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Guia TISS")
                }
                Button(
                    onClick = { selectedTab = FinancialType.TEAM_PAYOUT },
                    modifier = Modifier.weight(1.8f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.People, contentDescription = null)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Repasses")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Registros: ${selectedTab.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "ID: ${item.id}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "R$ ${item.value}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}