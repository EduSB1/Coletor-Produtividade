package com.coletor.apps.contagem.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavItem(val route: String, val title: String, val icon: ImageVector) {
    object Contagem : NavItem("contagem", "Contagem", Icons.Default.QrCodeScanner)
    object Importar : NavItem("importar", "Importar", Icons.Default.FileUpload)
    object Relatorio : NavItem("relatorio", "Relatório", Icons.Default.Assessment)
    object Enderecos : NavItem("enderecos", "Base Endereços", Icons.Default.List)
}
