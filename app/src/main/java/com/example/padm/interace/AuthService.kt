package com.example.padm.interace

import com.example.padm.models.retrofit.AuthRequest
import com.example.padm.models.retrofit.AuthResponse
import com.example.padm.models.retrofit.RegisterRequest
import com.example.padm.models.retrofit.User
import com.example.padm.utils.Constants
import retrofit2.Call
import retrofit2.http.*

interface AuthService {
    @POST(Constants.API_BASE_URL + "auth/login")
    fun login(@Body req: AuthRequest): Call<AuthResponse>

    @GET(Constants.API_BASE_URL + "auth")
    fun login(@Header("Authorization") token: String): Call<User>

    @POST(Constants.API_BASE_URL + "users")
    fun register(@Body req: RegisterRequest): Call<User>
}