package com.coletor.apps.contagem.ui.screens.contagem

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Stop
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
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.coletor.apps.contagem.ui.components.BotaoVoltarAoMenu
import com.coletor.apps.contagem.ui.components.CameraPreviewScanner
import com.coletor.apps.contagem.ui.components.DivergenciaDialog
import com.coletor.apps.contagem.ui.components.OperatorDialog
import com.coletor.apps.contagem.ui.components.isTelaCompacta
import com.coletor.apps.contagem.ui.theme.StatusGreen
import com.coletor.apps.contagem.ui.theme.StatusRed
import com.coletor.apps.contagem.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContagemScreen(
    viewModel: ContagemViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val compacta = isTelaCompacta()
    val uiState by viewModel.uiState.collectAsState()
    val uncountedCount by viewModel.uncountedAddressesCount.collectAsState()
    val totalContados by viewModel.totalContados.collectAsState()

    var manualCodeInput by remember { mutableStateOf("") }
    var isCameraVisible by remember { mutableStateOf(true) }

    // Camera permission handler
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasCameraPermission = isGranted }
    )

    // Handle operator dialog
    if (uiState.exibeDialogOperador) {
        OperatorDialog(
            currentOperator = uiState.operador,
            onSave = { viewModel.setOperador(it) },
            onDismiss = { viewModel.dismissOperadorDialog() }
        )
    }

    // Handle divergence form modal
    if (uiState.exibeDialogDivergencia && uiState.enderecoAtual != null) {
        DivergenciaDialog(
            codigoBarras = uiState.codigoLido,
            descricaoEndereco = uiState.enderecoAtual?.descricaoEndereco ?: "",
            tempoGastoSegundos = uiState.tempoGastoSegundos,
            onSave = { status, obs, esp, cont ->
                viewModel.salvarContagemFinalizada(status, obs, esp, cont)
                manualCodeInput = ""
            },
            onDismiss = { viewModel.dismissDivergenciaDialog() }
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.mensagemFeedback) {
        uiState.mensagemFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Contagem de Endereços",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.openOperadorDialog() }
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Operador: ${uiState.operador.ifBlank { "Definir" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = { BotaoVoltarAoMenu() },
                actions = {
                    IconButton(onClick = { isCameraVisible = !isCameraVisible }) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Alternar Câmera",
                            tint = if (isCameraVisible) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
            // Inventory Progress Header Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Falta Contar", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "$uncountedCount posições",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarningOrange
                        )
                    }
                    Divider(
                        modifier = Modifier
                            .height(30.dp)
                            .width(1.dp)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Contados", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "$totalContados contagens",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusGreen
                        )
                    }
                }
            }

            // Camera View section
            if (isCameraVisible) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compacta) 140.dp else 200.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (hasCameraPermission) {
                        CameraPreviewScanner(
                            onBarcodeScanned = { code ->
                                viewModel.processarCodigoLido(code)
                                manualCodeInput = code
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.DarkGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Permissão de câmera necessária",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                    Text("Conceder Permissão")
                                }
                            }
                        }
                    }
                }
            }

            // Manual Code Entry Field
            OutlinedTextField(
                value = manualCodeInput,
                onValueChange = {
                    manualCodeInput = it
                },
                label = { Text("Digitar Código de Barras") },
                placeholder = { Text("Ex: END-A-102") },
                trailingIcon = {
                    IconButton(onClick = { viewModel.processarCodigoLido(manualCodeInput) }) {
                        Icon(Icons.Default.QrCode, contentDescription = "Buscar Código")
                    }
                },
                enabled = !uiState.contagemEmAndamento,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Scanned Address Card & Status
            if (uiState.codigoLido.isNotBlank() || uiState.enderecoAtual != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.enderecoNaoCadastrado)
                            WarningOrange.copy(alpha = 0.15f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Código: ",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = uiState.codigoLido,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = uiState.enderecoAtual?.descricaoEndereco ?: "Endereço Desconhecido",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (uiState.enderecoNaoCadastrado) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = WarningOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Endereço não cadastrado na base (será registrado assim mesmo)",
                                    fontSize = 13.sp,
                                    color = WarningOrange,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Running Timer Card (When Counting is Active)
            AnimatedVisibility(visible = uiState.contagemEmAndamento) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CONTAGEM EM ANDAMENTO",
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        val min = uiState.tempoGastoSegundos / 60
                        val sec = uiState.tempoGastoSegundos % 60
                        val timerStr = String.format("%02d:%02d", min, sec)

                        Text(
                            text = timerStr,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 44.sp
                        )

                        Text(
                            text = "Posição: ${uiState.codigoLido}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // BIG Touch-Friendly Control Buttons (Iniciar / Finalizar / Cancelar)
            if (!uiState.contagemEmAndamento) {
                Button(
                    onClick = { viewModel.iniciarContagem() },
                    enabled = uiState.codigoLido.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compacta) 56.dp else 64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INICIAR CONTAGEM",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.cancelarContagemEmAndamento() },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = StatusRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compacta) 56.dp else 64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancelar", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.solicitarFinalizacaoContagem() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarningOrange
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(2f)
                            .height(if (compacta) 56.dp else 64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FINALIZAR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}
