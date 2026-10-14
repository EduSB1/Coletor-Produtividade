package com.coletor.apps.contagem.ui.screens.relatorio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.coletor.apps.contagem.domain.model.Contagem
import com.coletor.apps.contagem.ui.components.BotaoVoltarAoMenu
import com.coletor.apps.contagem.ui.components.isTelaCompacta
import com.coletor.apps.contagem.ui.theme.StatusGreen
import com.coletor.apps.contagem.ui.theme.StatusRed
import com.coletor.apps.contagem.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RelatorioScreen(
    viewModel: RelatorioViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val compacta = isTelaCompacta()
    val uiState by viewModel.uiState.collectAsState()
    val filtros by viewModel.filtros.collectAsState()
    val stats by viewModel.estatisticas.collectAsState()
    val contagensList by viewModel.contagensFiltradas.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.mensagemFeedback) {
        uiState.mensagemFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    if (uiState.exibeDialogLimpezaHistorico) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissLimpezaDialog() },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = StatusRed) },
            title = { Text("Limpar Histórico de Contagens", fontWeight = FontWeight.Bold) },
            text = { Text("Deseja realmente apagar o histórico de contagens para iniciar um novo ciclo de inventário?") },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmarLimpezaHistorico() },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Apagar Histórico")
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
                title = { Text("Relatório e Exportação", fontWeight = FontWeight.Bold) },
                navigationIcon = { BotaoVoltarAoMenu() },
                actions = {
                    IconButton(onClick = { viewModel.solicitarLimpezaHistorico() }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Limpar Histórico", tint = StatusRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        val espacamento = if (compacta) 8.dp else 12.dp
        val margemLateral = if (compacta) 12.dp else 16.dp
        // Tela inteira numa única lista rolável: em 800x480 os filtros e o botão de exportar
        // não cabem acima do histórico e ficavam inacessíveis
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(espacamento),
            contentPadding = PaddingValues(start = margemLateral, end = margemLateral, bottom = 16.dp)
        ) {
            // Summary Cards Carousel Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Total Contados", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${stats.totalContados}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = StatusGreen.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Total OK", style = MaterialTheme.typography.bodySmall, color = StatusGreen)
                            Text(
                                text = "${stats.totalOk}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = StatusRed.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Divergências", style = MaterialTheme.typography.bodySmall, color = StatusRed)
                            Text(
                                text = "${stats.totalDivergencias}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = StatusRed
                            )
                        }
                    }
                }
            }

            // Average Time Badge
            item {
                val avgMin = (stats.tempoMedioSegundos / 60).toInt()
                val avgSec = (stats.tempoMedioSegundos % 60).toInt()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tempo Médio de Contagem por Posição:", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = String.format("%02dm %02ds", avgMin, avgSec),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Search Bar & Status Filter Chips
            item {
                OutlinedTextField(
                    value = filtros.queryBusca,
                    onValueChange = { viewModel.setQueryBusca(it) },
                    placeholder = { Text("Pesquisar por endereço ou código...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = filtros.operadorFiltro,
                    onValueChange = { viewModel.setOperadorFiltro(it) },
                    placeholder = { Text("Filtrar por operador...") },
                    leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statuses = listOf("TODOS", "OK", "DIVERGENCIA")
                    statuses.forEach { st ->
                        val isSelected = filtros.statusFiltro == st
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setStatusFiltro(st) },
                            label = {
                                Text(
                                    text = when (st) {
                                        "TODOS" -> "Todos (${stats.totalContados})"
                                        "OK" -> "OK (${stats.totalOk})"
                                        else -> "Divergência (${stats.totalDivergencias})"
                                    },
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }

            // Export & Share Button
            item {
                Button(
                    onClick = { viewModel.exportarECompartilhar(context) },
                    enabled = contagensList.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("EXPORTAR E COMPARTILHAR (CSV)", fontWeight = FontWeight.Bold)
                }
            }

            // Contagens List
            item {
                Text(
                    text = "Histórico de Registros (${contagensList.size}):",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (contagensList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Nenhuma contagem encontrada para os filtros selecionados.",
                            color = Color.Gray
                        )
                    }
                }
            } else {
                items(contagensList, key = { it.id }) { item ->
                    ItemContagemCard(item)
                }
            }
        }
    }
}

@Composable
fun ItemContagemCard(contagem: Contagem) {
    val dateFormat = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
    val isOk = contagem.status == "OK"

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = contagem.codigoBarras,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )

                Surface(
                    color = if (isOk) StatusGreen.copy(alpha = 0.15f) else StatusRed.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isOk) StatusGreen else StatusRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = contagem.status,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isOk) StatusGreen else StatusRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = contagem.descricaoEndereco,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Op: ${contagem.operador}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                val min = contagem.tempoGastoSegundos / 60
                val sec = contagem.tempoGastoSegundos % 60
                Text(
                    text = "Tempo: ${String.format("%02d:%02d", min, sec)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = dateFormat.format(Date(contagem.dataHoraFim)),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            if (!contagem.observacao.isNullOrBlank() || contagem.qtdContada != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        if (contagem.qtdEsperada != null || contagem.qtdContada != null) {
                            Text(
                                text = "Qtd Esperada: ${contagem.qtdEsperada ?: "-"} | Qtd Contada: ${contagem.qtdContada ?: "-"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarningOrange
                            )
                        }
                        if (!contagem.observacao.isNullOrBlank()) {
                            Text(
                                text = "Obs: ${contagem.observacao}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
