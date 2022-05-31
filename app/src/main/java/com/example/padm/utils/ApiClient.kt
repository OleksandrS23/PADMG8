package com.example.padm.utils

import com.example.padm.interace.AuthService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiClient {
    private lateinit var apiService: AuthService

    fun getApiService(): AuthService {
        if(!::apiService.isInitialized){
            val retrofit = Retrofit.Builder()
                .baseUrl(Constants.API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiService = retrofit.create(AuthService::class.java)
        }
        return apiService
    }
}