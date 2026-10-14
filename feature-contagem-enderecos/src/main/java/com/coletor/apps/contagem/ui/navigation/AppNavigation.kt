package com.coletor.apps.contagem.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.coletor.apps.contagem.ui.screens.contagem.ContagemScreen
import com.coletor.apps.contagem.ui.screens.enderecos.ListaEnderecosScreen
import com.coletor.apps.contagem.ui.screens.importacao.ImportScreen
import com.coletor.apps.contagem.ui.screens.relatorio.RelatorioScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val navItems = listOf(
        NavItem.Contagem,
        NavItem.Importar,
        NavItem.Relatorio
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != NavItem.Enderecos.route) {
                NavigationBar {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = {
                                Text(
                                    text = item.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavItem.Contagem.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavItem.Contagem.route) {
                ContagemScreen()
            }

            composable(NavItem.Importar.route) {
                ImportScreen(
                    onNavigateToEnderes = {
                        navController.navigate(NavItem.Enderecos.route)
                    }
                )
            }

            composable(NavItem.Relatorio.route) {
                RelatorioScreen()
            }

            composable(NavItem.Enderecos.route) {
                ListaEnderecosScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
