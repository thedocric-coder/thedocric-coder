package com.platform.app973.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.NumberFormat
import java.util.Locale

data class TissGlosaItem(
    val id: String,
    val patientName: String,
    val convenio: String,
    val value: Double,
    val status: GlosaStatus,
    val motivo: String
)

enum class GlosaStatus {
    PENDENTE, RECURSO_ENVIADO, RESOLVIDO
}

class FinancialViewModel {
    private val _revenue = MutableStateFlow(142500.00)
    val revenue: StateFlow<Double> = _revenue.asStateFlow()

    private val _glosasTotal = MutableStateFlow(12300.50)
    val glosasTotal: StateFlow<Double> = _glosasTotal.asStateFlow()

    private val _netCash = MutableStateFlow(130199.50)
    val netCash: StateFlow<Double> = _netCash.asStateFlow()

    private val _glosasList = MutableStateFlow(
        listOf(
            TissGlosaItem("1", "Carlos Silva", "Unimed", 1250.00, GlosaStatus.PENDENTE, "Código TUSS incompatível com procedimento"),
            TissGlosaItem("2", "Ana Oliveira", "Bradesco Saúde", 4300.00, GlosaStatus.RECURSO_ENVIADO, "Ausência de justificativa médica (evolução)"),
            TissGlosaItem("3", "Marcos Souza", "Amil", 6750.50, GlosaStatus.RESOLVIDO, "Documentação complementar anexada com sucesso")
        )
    )
    val glosasList: StateFlow<List<TissGlosaItem>> = _glosasList.asStateFlow()

    fun addGlosa(item: TissGlosaItem) {
        _glosasList.value = _glosasList.value + item
        _glosasTotal.value = _glosasTotal.value + item.value
        _netCash.value = _revenue.value - _glosasTotal.value
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancialDashboardScreen(viewModel: FinancialViewModel = remember { FinancialViewModel() }) {
    val revenue by viewModel.revenue.collectAsState()
    val glosasTotal by viewModel.glosasTotal.collectAsState()
    val netCash by viewModel.netCash.collectAsState()
    val glosasList by viewModel.glosasList.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var patientNameInput by remember { mutableStateOf("") }
    var convenioInput by remember { mutableStateOf("") }
    var valueInput by remember { mutableStateOf("") }
    var motivoInput by remember { mutableStateOf("") }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestão Financeira & Glosas TISS", fontWeight = FontWeight.Bold) },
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
                Icon(Icons.Default.Add, contentDescription = "Adicionar Glosa / Lançamento")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Fluxo de Caixa & TISS",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FinancialCard(
                        modifier = Modifier.weight(1f),
                        title = "Faturamento",
                        value = currencyFormat.format(revenue),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = Icons.Default.AttachMoney
                    )
                    FinancialCard(
                        modifier = Modifier.weight(1f),
                        title = "Glosas TISS",
                        value = currencyFormat.format(glosasTotal),
                        color = MaterialTheme.colorScheme.errorContainer,
                        textColor = MaterialTheme.colorScheme.onErrorContainer,
                        icon = Icons.Default.Warning
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Caixa Líquido Estimado", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currencyFormat.format(netCash),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Auditoria de Glosas Recentes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(glosasList) { glosa ->
                GlosaCard(glosa = glosa, currencyFormat = currencyFormat)
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registrar Nova Glosa / Recurso") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = patientNameInput,
                        onValueChange = { patientNameInput = it },
                        label = { Text("Nome do Paciente") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = convenioInput,
                        onValueChange = { convenioInput = it },
                        label = { Text("Convênio (Operadora)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = valueInput,
                        onValueChange = { valueInput = it },
                        label = { Text("Valor (R$)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = motivoInput,
                        onValueChange = { motivoInput = it },
                        label = { Text("Motivo da Glosa") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsedVal = valueInput.toDoubleOrNull() ?: 0.0
                        if (patientNameInput.isNotBlank() && parsedVal > 0) {
                            viewModel.addGlosa(
                                TissGlosaItem(
                                    id = System.currentTimeMillis().toString(),
                                    patientName = patientNameInput,
                                    convenio = convenioInput.ifBlank { "Particular/Outros" },
                                    value = parsedVal,
                                    status = GlosaStatus.PENDENTE,
                                    motivo = motivoInput.ifBlank { "Não especificado" }
                                )
                            )
                            patientNameInput = ""
                            convenioInput = ""
                            valueInput = ""
                            motivoInput = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("Adicionar")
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

@Composable
fun FinancialCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    color: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = textColor)
                Text(text = title, style = MaterialTheme.typography.bodySmall, color = textColor)
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun GlosaCard(glosa: TissGlosaItem, currencyFormat: NumberFormat) {
    val statusColor = when (glosa.status) {
        GlosaStatus.PENDENTE -> MaterialTheme.colorScheme.error
        GlosaStatus.RECURSO_ENVIADO -> MaterialTheme.colorScheme.tertiary
        GlosaStatus.RESOLVIDO -> MaterialTheme.colorScheme.primary
    }

    val statusText = when (glosa.status) {
        GlosaStatus.PENDENTE -> "Pendente"
        GlosaStatus.RECURSO_ENVIADO -> "Recurso Enviado"
        GlosaStatus.RESOLVIDO -> "Resolvido"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = glosa.patientName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currencyFormat.format(glosa.value),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Convênio: ${glosa.convenio}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = statusColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Motivo: ${glosa.motivo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}