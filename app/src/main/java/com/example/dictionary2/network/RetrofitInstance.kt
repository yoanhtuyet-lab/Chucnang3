package com.example.dictionary2.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private val client by lazy {
        // Bộ ghi log giúp bạn theo dõi request/response trong Logcat
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    val api: FreeDictionaryApi by lazy {
        Retrofit.Builder()
            // ⚠️ Base URL phải kết thúc bằng dấu "/"
            .baseUrl("https://api.dictionaryapi.dev/api/v2/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FreeDictionaryApi::class.java)
    }
}
