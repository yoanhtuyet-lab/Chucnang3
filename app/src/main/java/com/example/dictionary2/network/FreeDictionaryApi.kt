package com.example.dictionary2.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface FreeDictionaryApi {
    // ✅ Không thêm lại "api/v2/" vì đã có trong baseUrl
    @GET("entries/en/{word}")
    suspend fun getWord(@Path("word") word: String): Response<List<WordResponse>>
}
