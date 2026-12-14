package com.example.ev2_master_martini.data.remote

import com.example.ev2_master_martini.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object SpringApiClient {

    // En desarrollo se usa el túnel ADB configurado en las instrucciones del API.
    // Release conserva la dirección especial del emulador Android.
    val BASE_URL = if (BuildConfig.DEBUG) {
        "http://127.0.0.1:8080/"
    } else {
        "http://10.0.2.2:8080/"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(NetworkLogInterceptor())
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(
            json.asConverterFactory("application/json; charset=utf-8".toMediaType())
        )
        .build()

    val productApiService: ProductApiService =
        retrofit.create(ProductApiService::class.java)

    val eventApiService: EventApiService =
        retrofit.create(EventApiService::class.java)
}
