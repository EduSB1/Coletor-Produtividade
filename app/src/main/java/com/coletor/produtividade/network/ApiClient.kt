package com.coletor.produtividade.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    // Backend local de teste, acessível com o celular conectado por USB via
    // `adb reverse tcp:8080 tcp:8080`. Trocar pelo endereço definitivo quando o
    // backend for para a rede da empresa (ver pendências em ARQUITETURA_POSTGRES_AIRFLOW.md).
    private const val BASE_URL = "http://localhost:8080/"

    val scanRecordApi: ScanRecordApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScanRecordApi::class.java)
    }
}
