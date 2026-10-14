package com.coletor.apps.contagem.data.repository

import com.coletor.apps.contagem.data.local.ContagemDao
import com.coletor.apps.contagem.data.local.entity.ContagemEntity
import com.coletor.apps.contagem.data.util.escapeSqlLike
import com.coletor.apps.contagem.domain.model.Contagem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContagemRepository @Inject constructor(private val contagemDao: ContagemDao) {

    fun getAllContagens(): Flow<List<Contagem>> {
        return contagemDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getAllContagensDirect(): List<Contagem> {
        return contagemDao.getAllDirect().map { it.toDomain() }
    }

    fun getFilteredContagens(operador: String?, status: String?, query: String?): Flow<List<Contagem>> {
        val opFilter = if (operador.isNullOrBlank()) null else escapeSqlLike(operador)
        val statusFilter = if (status.isNullOrBlank() || status == "TODOS") null else status
        val queryFilter = if (query.isNullOrBlank()) null else escapeSqlLike(query)

        return contagemDao.getFiltered(opFilter, statusFilter, queryFilter).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun salvarContagem(contagem: Contagem): Long {
        return contagemDao.insert(contagem.toEntity())
    }

    suspend fun limparHistorico() {
        contagemDao.deleteAll()
    }

    fun getTotalCounted(): Flow<Int> = contagemDao.getTotalCounted()
    fun getTotalOk(): Flow<Int> = contagemDao.getTotalOk()
    fun getTotalDivergencias(): Flow<Int> = contagemDao.getTotalDivergencias()
    fun getTempoMedioSegundos(): Flow<Double?> = contagemDao.getTempoMedioSegundos()

    private fun ContagemEntity.toDomain() = Contagem(
        id = id,
        codigoBarras = codigo_barras,
        descricaoEndereco = descricao_endereco,
        operador = operador,
        dataHoraInicio = data_hora_inicio,
        dataHoraFim = data_hora_fim,
        tempoGastoSegundos = tempo_gasto_segundos,
        status = status,
        observacao = observacao,
        qtdEsperada = qtd_esperada,
        qtdContada = qtd_contada,
        enderecoCadastrado = endereco_cadastrado
    )

    private fun Contagem.toEntity() = ContagemEntity(
        id = id,
        codigo_barras = codigoBarras,
        descricao_endereco = descricaoEndereco,
        operador = operador,
        data_hora_inicio = dataHoraInicio,
        data_hora_fim = dataHoraFim,
        tempo_gasto_segundos = tempoGastoSegundos,
        status = status,
        observacao = observacao,
        qtd_esperada = qtdEsperada,
        qtd_contada = qtdContada,
        endereco_cadastrado = enderecoCadastrado
    )
}
