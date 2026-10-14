package com.coletor.apps.contagem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.coletor.apps.contagem.data.local.entity.EnderecoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EnderecoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(endereco: EnderecoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAll(enderecos: List<EnderecoEntity>)

    @Query("SELECT * FROM enderecos WHERE codigo_barras = :codigo LIMIT 1")
    suspend fun getByCodigo(codigo: String): EnderecoEntity?

    @Query("SELECT codigo_barras FROM enderecos WHERE codigo_barras IN (:codigos)")
    suspend fun getExistingCodigos(codigos: List<String>): List<String>

    @Query("SELECT * FROM enderecos ORDER BY codigo_barras ASC")
    fun getAll(): Flow<List<EnderecoEntity>>

    @Query("SELECT * FROM enderecos WHERE codigo_barras LIKE '%' || :query || '%' ESCAPE '\\' OR descricao_endereco LIKE '%' || :query || '%' ESCAPE '\\' ORDER BY codigo_barras ASC")
    fun search(query: String): Flow<List<EnderecoEntity>>

    @Query("SELECT COUNT(*) FROM enderecos")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM enderecos")
    suspend fun getTotalCountDirect(): Int

    @Query("DELETE FROM enderecos")
    suspend fun deleteAll()

    @Query("SELECT COUNT(DISTINCT codigo_barras) FROM enderecos WHERE codigo_barras NOT IN (SELECT DISTINCT codigo_barras FROM contagens)")
    fun getUncountedAddressesCount(): Flow<Int>
}
