package com.example.padm.interace

import com.example.padm.models.retrofit.*
import com.example.padm.models.retrofit.User
import com.example.padm.utils.Constants
import retrofit2.Call
import retrofit2.http.*

interface AuthService {
    @POST(Constants.API_BASE_URL + "auth/login")
    fun login(@Body req: AuthRequest): Call<AuthResponse>

    @POST(Constants.API_BASE_URL + "auth/resetPassword")
    fun resetPassword(@Body req: AuthResetPassword) : Call<String>

    @GET(Constants.API_BASE_URL + "auth")
    fun login(@Header("Authorization") token: String): Call<User>

    @POST(Constants.API_BASE_URL + "users")
    fun register(@Body req: UserResquest): Call<AuthResponse>
}