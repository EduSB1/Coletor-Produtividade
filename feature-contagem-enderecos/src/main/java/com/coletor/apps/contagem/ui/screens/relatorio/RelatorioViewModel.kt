package com.coletor.apps.contagem.ui.screens.relatorio

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletor.apps.contagem.data.repository.ContagemRepository
import com.coletor.apps.contagem.data.repository.EnderecoRepository
import com.coletor.apps.contagem.data.util.CsvHelper
import com.coletor.apps.contagem.domain.model.Contagem
import com.coletor.apps.contagem.domain.model.EstatisticaResumo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RelatorioFiltros(
    val queryBusca: String = "",
    val operadorFiltro: String = "",
    val statusFiltro: String = "TODOS" // "TODOS", "OK", "DIVERGENCIA"
)

data class RelatorioUiState(
    val exibeDialogLimpezaHistorico: Boolean = false,
    val mensagemFeedback: String? = null
)

@HiltViewModel
class RelatorioViewModel @Inject constructor(
    private val contagemRepository: ContagemRepository,
    private val enderecoRepository: EnderecoRepository
) : ViewModel() {

    private val _filtros = MutableStateFlow(RelatorioFiltros())
    val filtros: StateFlow<RelatorioFiltros> = _filtros.asStateFlow()

    private val _uiState = MutableStateFlow(RelatorioUiState())
    val uiState: StateFlow<RelatorioUiState> = _uiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val contagensFiltradas: StateFlow<List<Contagem>> = _filtros.flatMapLatest { f ->
        contagemRepository.getFilteredContagens(
            operador = f.operadorFiltro,
            status = f.statusFiltro,
            query = f.queryBusca
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estatisticas: StateFlow<EstatisticaResumo> = combine(
        contagemRepository.getTotalCounted(),
        contagemRepository.getTotalOk(),
        contagemRepository.getTotalDivergencias(),
        contagemRepository.getTempoMedioSegundos(),
        enderecoRepository.getTotalCount()
    ) { total, ok, div, avgSec, totalBase ->
        EstatisticaResumo(
            totalCadastrado = totalBase,
            totalContados = total,
            totalOk = ok,
            totalDivergencias = div,
            tempoMedioSegundos = avgSec ?: 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EstatisticaResumo())

    fun setQueryBusca(query: String) {
        _filtros.value = _filtros.value.copy(queryBusca = query)
    }

    fun setOperadorFiltro(op: String) {
        _filtros.value = _filtros.value.copy(operadorFiltro = op)
    }

    fun setStatusFiltro(status: String) {
        _filtros.value = _filtros.value.copy(statusFiltro = status)
    }

    fun exportarECompartilhar(context: Context) {
        viewModelScope.launch {
            val lista = contagemRepository.getAllContagensDirect()
            if (lista.isEmpty()) {
                _uiState.value = _uiState.value.copy(mensagemFeedback = "Nenhuma contagem realizada para exportar.")
                return@launch
            }

            val fileUri = CsvHelper.exportContagensToCsv(context, lista)
            if (fileUri != null) {
                CsvHelper.shareCsvFile(context, fileUri)
            } else {
                _uiState.value = _uiState.value.copy(mensagemFeedback = "Erro ao gerar arquivo CSV.")
            }
        }
    }

    fun solicitarLimpezaHistorico() {
        _uiState.value = _uiState.value.copy(exibeDialogLimpezaHistorico = true)
    }

    fun dismissLimpezaDialog() {
        _uiState.value = _uiState.value.copy(exibeDialogLimpezaHistorico = false)
    }

    fun confirmarLimpezaHistorico() {
        viewModelScope.launch {
            contagemRepository.limparHistorico()
            _uiState.value = _uiState.value.copy(
                exibeDialogLimpezaHistorico = false,
                mensagemFeedback = "Histórico de contagens zerado com sucesso."
            )
        }
    }

    fun clearFeedbackMessage() {
        _uiState.value = _uiState.value.copy(mensagemFeedback = null)
    }
}
