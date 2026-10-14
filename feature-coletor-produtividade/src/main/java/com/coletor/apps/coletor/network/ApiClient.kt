package com.coletor.apps.coletor.network

import com.coletor.apps.coletor.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Retrofit entry point for the scan-sync backend.
 *
 * The base URL is injected at build time from the `coletorApiBaseUrl` Gradle
 * property (see gradle.properties), so no environment is hard-coded here.
 */
object ApiClient {
    private val BASE_URL = BuildConfig.API_BASE_URL

    val scanRecordApi: ScanRecordApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScanRecordApi::class.java)
    }
}
