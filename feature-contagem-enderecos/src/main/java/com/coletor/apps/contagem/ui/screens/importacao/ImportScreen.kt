package com.coletor.apps.contagem.ui.screens.importacao

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.coletor.apps.contagem.ui.components.BotaoVoltarAoMenu
import com.coletor.apps.contagem.ui.components.isTelaCompacta
import com.coletor.apps.contagem.ui.theme.StatusGreen
import com.coletor.apps.contagem.ui.theme.StatusRed
import com.coletor.apps.contagem.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    onNavigateToEnderes: () -> Unit,
    viewModel: ImportViewModel = hiltViewModel()
) {
    val compacta = isTelaCompacta()
    val uiState by viewModel.uiState.collectAsState()
    val totalCadastrados by viewModel.totalEnderecosCadastrados.collectAsState()

    // SAF Document Picker launcher for CSV or XLS
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.importarArquivoCsv(it) }
        }
    )

    // Confirmation dialog to clear address database
    if (uiState.exibeDialogLimpeza) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissLimpezaDialog() },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = StatusRed) },
            title = { Text("Limpar Base de Endereços", fontWeight = FontWeight.Bold) },
            text = {
                Text("Tem certeza de que deseja apagar todos os $totalCadastrados endereços da base local? Esta ação não afetará o histórico de contagens já realizadas.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarLimpezaBase() },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Sim, Limpar Base")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.dismissLimpezaDialog() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Importação de Endereços", fontWeight = FontWeight.Bold) },
                navigationIcon = { BotaoVoltarAoMenu() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        val espacamento = if (compacta) 12.dp else 16.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(espacamento),
            verticalArrangement = Arrangement.spacedBy(espacamento)
        ) {
            // Status Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total na Base Local", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "$totalCadastrados Posições",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToEnderes,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver Base")
                    }
                }
            }

            // Instructions Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Formato de Arquivo Suportado",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selecione um arquivo CSV ou XLS contendo as colunas:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "• CODIGO_ENDERECO ou codigo_barras\n• DEPOSITO, RUA, PREDIO, NIVEL, APTO ou descricao_endereco",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Big Import Button
            Button(
                onClick = {
                    filePickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/vnd.ms-excel"))
                },
                enabled = !uiState.isImporting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compacta) 56.dp else 64.dp)
            ) {
                if (uiState.isImporting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Importando Arquivo...", fontSize = 16.sp)
                } else {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SELECIONAR ARQUIVO (CSV / XLS)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // Import Result Card
            AnimatedVisibility(visible = uiState.ultimoResultado != null) {
                uiState.ultimoResultado?.let { res ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = StatusGreen.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Importação Concluída com Sucesso!",
                                    fontWeight = FontWeight.Bold,
                                    color = StatusGreen
                                )
                            }
                            Divider()
                            Text("• Linhas processadas: ${res.totalProcessados}")
                            Text("• Novos endereços gravados: ${res.novosInseridos}")
                            Text("• Endereços atualizados: ${res.atualizados}")
                            if (res.errosLinha > 0) {
                                Text(
                                    text = "• Linhas com erro/ignoradas: ${res.errosLinha}",
                                    color = WarningOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Error Message
            AnimatedVisibility(visible = uiState.mensagemErro != null) {
                uiState.mensagemErro?.let { err ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusRed.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusRed)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(err, color = StatusRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Clear Base Button
            OutlinedButton(
                onClick = { viewModel.solicitarLimpezaBase() },
                enabled = totalCadastrados > 0,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Limpar Base de Endereços", fontWeight = FontWeight.Bold)
            }
        }
    }
}
