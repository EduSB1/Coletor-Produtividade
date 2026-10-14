package com.coletor.apps.contagem.di

import android.content.Context
import androidx.room.Room
import com.coletor.apps.contagem.data.local.AppDatabase
import com.coletor.apps.contagem.data.local.ContagemDao
import com.coletor.apps.contagem.data.local.EnderecoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Cada módulo do ColetorApps tem seu próprio banco Room — não há schema
 * compartilhado entre "Contagem de Endereços" e os demais módulos.
 */
@Module
@InstallIn(SingletonComponent::class)
object ContagemModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "contagem_enderecos_db"
        ).build()
    }

    @Provides
    fun provideEnderecoDao(database: AppDatabase): EnderecoDao = database.enderecoDao()

    @Provides
    fun provideContagemDao(database: AppDatabase): ContagemDao = database.contagemDao()
}
