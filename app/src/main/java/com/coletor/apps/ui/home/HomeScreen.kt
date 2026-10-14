package com.coletor.apps.ui.home

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coletor.apps.coletor.ColetorProdutividadeActivity
import com.coletor.apps.contagem.ContagemEnderecosActivity
import com.coletor.apps.contagem.ui.components.isTelaCompacta

/**
 * Representa um módulo do app-casca. `onAbrir` é nulo enquanto o módulo
 * ainda não foi portado para dentro do ColetorApps.
 */
data class ModuloApp(
    val titulo: String,
    val descricao: String,
    val icone: ImageVector,
    val onAbrir: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val compacta = isTelaCompacta()
    val snackbarHostState = remember { SnackbarHostState() }

    val modulos = listOf(
        ModuloApp(
            titulo = "Contagem de Endereços",
            descricao = "Inventário de posições de armazenagem",
            icone = Icons.Default.Inventory2,
            onAbrir = { context.startActivity(Intent(context, ContagemEnderecosActivity::class.java)) }
        ),
        ModuloApp(
            titulo = "Coletor de Produtividade",
            descricao = "Produtividade de separação por bipagem",
            icone = Icons.Default.QrCodeScanner,
            onAbrir = { context.startActivity(Intent(context, ColetorProdutividadeActivity::class.java)) }
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Coletor Apps", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        val espacamento = if (compacta) 8.dp else 12.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(if (compacta) 12.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(espacamento),
            verticalArrangement = Arrangement.spacedBy(espacamento),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(modulos) { modulo ->
                ModuloCard(modulo = modulo)
            }
        }
    }
}

@Composable
private fun ModuloCard(modulo: ModuloApp) {
    val disponivel = modulo.onAbrir != null

    Card(
        onClick = { modulo.onAbrir?.invoke() },
        enabled = disponivel,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = modulo.icone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column {
                Text(
                    text = modulo.titulo,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = modulo.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                if (!disponivel) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Em breve",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}
