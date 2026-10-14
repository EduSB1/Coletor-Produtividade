package com.coletor.apps.contagem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.coletor.apps.contagem.data.local.entity.ContagemEntity
import com.coletor.apps.contagem.data.local.entity.EnderecoEntity

@Database(
    entities = [EnderecoEntity::class, ContagemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun enderecoDao(): EnderecoDao
    abstract fun contagemDao(): ContagemDao
}
