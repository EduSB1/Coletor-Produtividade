package com.coletor.apps.contagem.data.repository

import com.coletor.apps.contagem.data.local.EnderecoDao
import com.coletor.apps.contagem.data.local.entity.EnderecoEntity
import com.coletor.apps.contagem.data.util.escapeSqlLike
import com.coletor.apps.contagem.domain.model.Endereco
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class EnderecoRepository @Inject constructor(private val enderecoDao: EnderecoDao) {

    fun getAllEnderecos(): Flow<List<Endereco>> {
        return enderecoDao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    fun searchEnderecos(query: String): Flow<List<Endereco>> {
        return enderecoDao.search(escapeSqlLike(query)).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getByCodigo(codigo: String): Endereco? {
        return enderecoDao.getByCodigo(codigo)?.toDomain()
    }

    suspend fun getExistingCodigos(codigos: List<String>): Set<String> {
        if (codigos.isEmpty()) return emptySet()
        // SQLite antigo (Android <= 10) limita a 999 parâmetros por consulta
        return codigos.chunked(500).flatMapTo(mutableSetOf()) { lote ->
            enderecoDao.getExistingCodigos(lote)
        }
    }

    suspend fun insertOrUpdateAll(enderecos: List<Endereco>) {
        enderecoDao.insertOrUpdateAll(enderecos.map { it.toEntity() })
    }

    suspend fun deleteAll() {
        enderecoDao.deleteAll()
    }

    fun getTotalCount(): Flow<Int> = enderecoDao.getTotalCount()

    fun getUncountedAddressesCount(): Flow<Int> = enderecoDao.getUncountedAddressesCount()

    private fun EnderecoEntity.toDomain() = Endereco(
        codigoBarras = codigo_barras,
        descricaoEndereco = descricao_endereco,
        dataImportacao = data_importacao
    )

    private fun Endereco.toEntity() = EnderecoEntity(
        codigo_barras = codigoBarras,
        descricao_endereco = descricaoEndereco,
        data_importacao = if (dataImportacao == 0L) System.currentTimeMillis() else dataImportacao
    )
}
