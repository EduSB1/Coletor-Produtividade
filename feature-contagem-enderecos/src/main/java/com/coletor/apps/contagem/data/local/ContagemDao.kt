package com.coletor.apps.contagem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.coletor.apps.contagem.data.local.entity.ContagemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContagemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contagem: ContagemEntity): Long

    @Query("SELECT * FROM contagens ORDER BY data_hora_fim DESC")
    fun getAll(): Flow<List<ContagemEntity>>

    @Query("SELECT * FROM contagens ORDER BY data_hora_fim DESC")
    suspend fun getAllDirect(): List<ContagemEntity>

    @Query("""
        SELECT * FROM contagens
        WHERE (:operador IS NULL OR operador LIKE '%' || :operador || '%' ESCAPE '\')
          AND (:status IS NULL OR status = :status)
          AND (:query IS NULL OR codigo_barras LIKE '%' || :query || '%' ESCAPE '\' OR descricao_endereco LIKE '%' || :query || '%' ESCAPE '\')
        ORDER BY data_hora_fim DESC
    """)
    fun getFiltered(operador: String?, status: String?, query: String?): Flow<List<ContagemEntity>>

    @Query("SELECT COUNT(*) FROM contagens")
    fun getTotalCounted(): Flow<Int>

    @Query("SELECT COUNT(*) FROM contagens WHERE status = 'OK'")
    fun getTotalOk(): Flow<Int>

    @Query("SELECT COUNT(*) FROM contagens WHERE status = 'DIVERGENCIA'")
    fun getTotalDivergencias(): Flow<Int>

    @Query("SELECT AVG(tempo_gasto_segundos) FROM contagens")
    fun getTempoMedioSegundos(): Flow<Double?>

    @Query("DELETE FROM contagens")
    suspend fun deleteAll()
}
