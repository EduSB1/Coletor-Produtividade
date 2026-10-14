package com.coletor.apps.contagem.ui.screens.importacao

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletor.apps.contagem.data.repository.EnderecoRepository
import com.coletor.apps.contagem.data.util.CsvHelper
import com.coletor.apps.contagem.data.util.CsvImportResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class ImportUiState(
    val isImporting: Boolean = false,
    val ultimoResultado: CsvImportResult? = null,
    val mensagemErro: String? = null,
    val exibeDialogLimpeza: Boolean = false
)

@HiltViewModel
class ImportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val enderecoRepository: EnderecoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    val totalEnderecosCadastrados = enderecoRepository.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun importarArquivoCsv(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isImporting = true, mensagemErro = null)

            try {
                val result = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        val csvResult = CsvHelper.parseCsv(inputStream)
                        val codigos = csvResult.listaEnderecos.map { it.codigoBarras }
                        val existentes = enderecoRepository.getExistingCodigos(codigos)
                        enderecoRepository.insertOrUpdateAll(csvResult.listaEnderecos)
                        csvResult.copy(
                            novosInseridos = csvResult.listaEnderecos.count { it.codigoBarras !in existentes },
                            atualizados = csvResult.listaEnderecos.count { it.codigoBarras in existentes }
                        )
                    }
                }

                if (result != null) {
                    _uiState.value = _uiState.value.copy(
                        isImporting = false,
                        ultimoResultado = result
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isImporting = false,
                        mensagemErro = "Não foi possível abrir o arquivo selecionado."
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    isImporting = false,
                    mensagemErro = "Erro ao processar o arquivo: ${e.localizedMessage}"
                )
            }
        }
    }

    fun solicitarLimpezaBase() {
        _uiState.value = _uiState.value.copy(exibeDialogLimpeza = true)
    }

    fun dismissLimpezaDialog() {
        _uiState.value = _uiState.value.copy(exibeDialogLimpeza = false)
    }

    fun confirmarLimpezaBase() {
        viewModelScope.launch {
            enderecoRepository.deleteAll()
            _uiState.value = _uiState.value.copy(
                exibeDialogLimpeza = false,
                ultimoResultado = null,
                mensagemErro = null
            )
        }
    }
}
