package com.coletor.apps.contagem

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.coletor.apps.contagem.ui.navigation.AppNavigation
import com.coletor.apps.contagem.ui.theme.ContagemEnderecosTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ContagemEnderecosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Impede captura de tela/miniatura no app recentes: a tela mostra
        // endereços e dados de contagem do inventário.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContent {
            ContagemEnderecosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}
