package com.coletor.apps.contagem.ui.screens.enderecos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.coletor.apps.contagem.domain.model.Endereco
import com.coletor.apps.contagem.ui.components.isTelaCompacta
import com.coletor.apps.contagem.ui.theme.StatusRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEnderecosScreen(
    onNavigateBack: () -> Unit,
    viewModel: ListaEnderecosViewModel = hiltViewModel()
) {
    val compacta = isTelaCompacta()
    val query by viewModel.query.collectAsState()
    val list by viewModel.enderecos.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()

    var showConfirmDelete by remember { mutableStateOf(false) }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Limpar Toda a Base?") },
            text = { Text("Esta ação apagará os $totalCount endereços cadastrados.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.limparBase()
                        showConfirmDelete = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Apagar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmDelete = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Base de Endereços ($totalCount)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (totalCount > 0) {
                        IconButton(onClick = { showConfirmDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Limpar Base", tint = StatusRed)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = if (compacta) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compacta) 8.dp else 12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Pesquisar endereço ou código...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (list.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (query.isBlank()) "Nenhum endereço importado na base." else "Nenhum endereço encontrado para \"$query\".",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(list, key = { it.codigoBarras }) { item ->
                        ItemEnderecoCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun ItemEnderecoCard(endereco: Endereco) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = endereco.codigoBarras,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = endereco.descricaoEndereco,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
