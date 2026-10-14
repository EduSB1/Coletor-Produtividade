package com.coletor.apps.contagem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coletor.apps.contagem.ui.theme.StatusGreen
import com.coletor.apps.contagem.ui.theme.StatusRed

@Composable
fun DivergenciaDialog(
    codigoBarras: String,
    descricaoEndereco: String,
    tempoGastoSegundos: Int,
    onSave: (status: String, observacao: String?, qtdEsperada: Int?, qtdContada: Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf("OK") } // "OK" ou "DIVERGENCIA"
    var observacao by remember { mutableStateOf("") }
    var qtdEsperadaText by remember { mutableStateOf("") }
    var qtdContadaText by remember { mutableStateOf("") }

    val formattedTime = remember(tempoGastoSegundos) {
        val min = tempoGastoSegundos / 60
        val sec = tempoGastoSegundos % 60
        String.format("%02d:%02d (%ds)", min, sec, tempoGastoSegundos)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.95f),
        title = {
            Column {
                Text(
                    text = "Finalizar Contagem",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$codigoBarras - $descricaoEndereco",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Tempo decorrido: $formattedTime",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Selecione o Status da Posição:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                // Large touch-friendly status selection buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // OK Button
                    val isOkSelected = selectedStatus == "OK"
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(70.dp)
                            .clickable { selectedStatus = "OK" }
                            .border(
                                width = if (isOkSelected) 3.dp else 1.dp,
                                color = if (isOkSelected) StatusGreen else Color.LightGray,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isOkSelected) StatusGreen.copy(alpha = 0.15f) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isOkSelected) StatusGreen else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OK",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isOkSelected) StatusGreen else Color.Gray
                            )
                        }
                    }

                    // DIVERGÊNCIA Button
                    val isDivSelected = selectedStatus == "DIVERGENCIA"
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(70.dp)
                            .clickable { selectedStatus = "DIVERGENCIA" }
                            .border(
                                width = if (isDivSelected) 3.dp else 1.dp,
                                color = if (isDivSelected) StatusRed else Color.LightGray,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDivSelected) StatusRed.copy(alpha = 0.15f) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (isDivSelected) StatusRed else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Divergência",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isDivSelected) StatusRed else Color.Gray
                            )
                        }
                    }
                }

                // If Divergência is selected, show optional fields
                if (selectedStatus == "DIVERGENCIA") {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Detalhes da Divergência (Opcional):",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = qtdEsperadaText,
                                    onValueChange = { qtdEsperadaText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Qtd. Esperada") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = qtdContadaText,
                                    onValueChange = { qtdContadaText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Qtd. Contada") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = observacao,
                                onValueChange = { observacao = it },
                                label = { Text("Observação livre") },
                                placeholder = { Text("Ex: Faltam 2 paletes, produto avariado") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val obs = if (selectedStatus == "DIVERGENCIA" && observacao.isNotBlank()) observacao.trim() else null
                    val esp = if (selectedStatus == "DIVERGENCIA") qtdEsperadaText.toIntOrNull() else null
                    val cont = if (selectedStatus == "DIVERGENCIA") qtdContadaText.toIntOrNull() else null

                    onSave(selectedStatus, obs, esp, cont)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Salvar Registro de Contagem",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar sem Salvar")
            }
        }
    )
}
