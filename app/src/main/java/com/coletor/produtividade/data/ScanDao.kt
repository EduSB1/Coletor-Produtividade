package com.coletor.produtividade.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ScanDao {

    @Insert
    suspend fun insert(record: ScanRecord)

    @Update
    suspend fun update(record: ScanRecord)

    @Delete
    suspend fun delete(record: ScanRecord)

    @Query("DELETE FROM scan_records")
    suspend fun deleteAll()

    @Query("SELECT * FROM scan_records WHERE timestamp >= :inicioDoDia ORDER BY timestamp DESC")
    suspend fun getRegistrosDoDia(inicioDoDia: Long): List<ScanRecord>

    @Query("SELECT COALESCE(SUM(quantidadeCaixas), 0) FROM scan_records WHERE timestamp >= :inicioDoDia")
    suspend fun getTotalDoDia(inicioDoDia: Long): Int

    @Query("SELECT COUNT(DISTINCT cdb) FROM scan_records WHERE timestamp >= :inicioDoDia")
    suspend fun getEnderecosDistintosDoDia(inicioDoDia: Long): Int

    @Query("SELECT * FROM scan_records ORDER BY timestamp DESC LIMIT :limite")
    suspend fun getUltimosRegistros(limite: Int): List<ScanRecord>
}
