package com.coletor.apps.contagem.ui.screens.enderecos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletor.apps.contagem.data.repository.EnderecoRepository
import com.coletor.apps.contagem.domain.model.Endereco
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListaEnderecosViewModel @Inject constructor(
    private val enderecoRepository: EnderecoRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val enderecos: StateFlow<List<Endereco>> = _query.flatMapLatest { q ->
        if (q.isBlank()) {
            enderecoRepository.getAllEnderecos()
        } else {
            enderecoRepository.searchEnderecos(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCount = enderecoRepository.getTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun onSearchQueryChanged(newQuery: String) {
        _query.value = newQuery
    }

    fun limparBase() {
        viewModelScope.launch {
            enderecoRepository.deleteAll()
        }
    }
}
