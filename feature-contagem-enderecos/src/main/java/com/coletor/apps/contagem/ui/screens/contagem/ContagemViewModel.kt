package com.coletor.apps.contagem.ui.screens.contagem

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletor.apps.contagem.data.repository.ContagemRepository
import com.coletor.apps.contagem.data.repository.EnderecoRepository
import com.coletor.apps.contagem.data.util.PreferencesManager
import com.coletor.apps.contagem.data.util.SoundFeedback
import com.coletor.apps.contagem.domain.model.Contagem
import com.coletor.apps.contagem.domain.model.Endereco
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContagemUiState(
    val operador: String = "",
    val codigoLido: String = "",
    val enderecoAtual: Endereco? = null,
    val enderecoNaoCadastrado: Boolean = false,
    val contagemEmAndamento: Boolean = false,
    val dataHoraInicio: Long = 0L,
    val tempoGastoSegundos: Int = 0,
    val exibeDialogDivergencia: Boolean = false,
    val exibeDialogOperador: Boolean = false,
    val mensagemFeedback: String? = null
)

@HiltViewModel
class ContagemViewModel @Inject constructor(
    private val enderecoRepository: EnderecoRepository,
    private val contagemRepository: ContagemRepository,
    private val preferencesManager: PreferencesManager,
    private val soundFeedback: SoundFeedback
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContagemUiState())
    val uiState: StateFlow<ContagemUiState> = _uiState.asStateFlow()

    val totalEnderecosCadastrados = enderecoRepository.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val uncountedAddressesCount = enderecoRepository.getUncountedAddressesCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalContados = contagemRepository.getTotalCounted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private var timerJob: Job? = null
    private var searchJob: Job? = null

    init {
        val op = preferencesManager.operatorName
        _uiState.value = _uiState.value.copy(
            operador = op,
            exibeDialogOperador = op.isBlank()
        )
    }

    fun setOperador(nome: String) {
        preferencesManager.operatorName = nome
        _uiState.value = _uiState.value.copy(
            operador = nome,
            exibeDialogOperador = false
        )
    }

    fun openOperadorDialog() {
        _uiState.value = _uiState.value.copy(exibeDialogOperador = true)
    }

    fun dismissOperadorDialog() {
        if (_uiState.value.operador.isNotBlank()) {
            _uiState.value = _uiState.value.copy(exibeDialogOperador = false)
        }
    }

    fun processarCodigoLido(codigo: String) {
        val cleanCode = codigo.trim()
        if (cleanCode.isEmpty()) return

        // Evitar redundância se for o mesmo código já carregado e em contagem
        if (_uiState.value.contagemEmAndamento && _uiState.value.codigoLido == cleanCode) {
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val enderecoEncontrado = enderecoRepository.getByCodigo(cleanCode)

            if (enderecoEncontrado != null) {
                soundFeedback.playBeepAndVibrate()
                _uiState.value = _uiState.value.copy(
                    codigoLido = cleanCode,
                    enderecoAtual = enderecoEncontrado,
                    enderecoNaoCadastrado = false,
                    mensagemFeedback = "Endereço encontrado!"
                )
            } else {
                soundFeedback.playWarningSound()
                _uiState.value = _uiState.value.copy(
                    codigoLido = cleanCode,
                    enderecoAtual = Endereco(
                        codigoBarras = cleanCode,
                        descricaoEndereco = "Endereço Não Cadastrado",
                        dataImportacao = System.currentTimeMillis()
                    ),
                    enderecoNaoCadastrado = true,
                    mensagemFeedback = "Aviso: Código não cadastrado na base."
                )
            }
        }
    }

    fun iniciarContagem() {
        if (_uiState.value.codigoLido.isBlank()) return
        if (_uiState.value.contagemEmAndamento) return

        val agora = System.currentTimeMillis()
        _uiState.value = _uiState.value.copy(
            contagemEmAndamento = true,
            dataHoraInicio = agora,
            tempoGastoSegundos = 0
        )

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.contagemEmAndamento) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    tempoGastoSegundos = _uiState.value.tempoGastoSegundos + 1
                )
            }
        }
    }

    fun solicitarFinalizacaoContagem() {
        if (!_uiState.value.contagemEmAndamento) return
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(exibeDialogDivergencia = true)
    }

    fun salvarContagemFinalizada(
        status: String,
        observacao: String?,
        qtdEsperada: Int?,
        qtdContada: Int?
    ) {
        val currentState = _uiState.value
        val fim = System.currentTimeMillis()
        val tempoRealSegundos = ((fim - currentState.dataHoraInicio) / 1000).toInt().coerceAtLeast(0)

        viewModelScope.launch {
            val novaContagem = Contagem(
                codigoBarras = currentState.codigoLido,
                descricaoEndereco = currentState.enderecoAtual?.descricaoEndereco ?: "Endereço Desconhecido",
                operador = currentState.operador.ifBlank { "Operador Anônimo" },
                dataHoraInicio = currentState.dataHoraInicio,
                dataHoraFim = fim,
                tempoGastoSegundos = tempoRealSegundos,
                status = status,
                observacao = observacao,
                qtdEsperada = qtdEsperada,
                qtdContada = qtdContada,
                enderecoCadastrado = !currentState.enderecoNaoCadastrado
            )

            contagemRepository.salvarContagem(novaContagem)
            soundFeedback.playBeepAndVibrate()

            // Reset state ready for next address scan
            _uiState.value = _uiState.value.copy(
                codigoLido = "",
                enderecoAtual = null,
                enderecoNaoCadastrado = false,
                contagemEmAndamento = false,
                dataHoraInicio = 0L,
                tempoGastoSegundos = 0,
                exibeDialogDivergencia = false,
                mensagemFeedback = "Contagem salva com sucesso!"
            )
        }
    }

    fun cancelarContagemEmAndamento() {
        timerJob?.cancel()
        _uiState.value = _uiState.value.copy(
            contagemEmAndamento = false,
            tempoGastoSegundos = 0,
            dataHoraInicio = 0L,
            exibeDialogDivergencia = false,
            mensagemFeedback = "Contagem cancelada."
        )
    }

    fun dismissDivergenciaDialog() {
        _uiState.value = _uiState.value.copy(exibeDialogDivergencia = false)
    }

    fun clearFeedbackMessage() {
        _uiState.value = _uiState.value.copy(mensagemFeedback = null)
    }
}
