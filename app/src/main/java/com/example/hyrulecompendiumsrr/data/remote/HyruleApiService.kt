package com.example.hyrulecompendiumsrr.data.remote

import com.example.hyrulecompendiumsrr.data.model.CompendiumResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface HyruleApiService {
    @GET("all")
    suspend fun getAllEntries(): CompendiumResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://api.hyrule-compendium.com/v3/compendium/"

    val api: HyruleApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HyruleApiService::class.java)
    }
}