package com.example.padm.interace

import com.example.padm.models.retrofit.UserResquest
import retrofit2.Call
import retrofit2.http.*
import com.example.padm.models.retrofit.User

interface User {
    @GET("/users")
    fun getAllUsers(@Query("page") page: Int, @Query("perPage") perPage: Int): Call<List<User>>

    @GET("/users/{id}")
    fun getUser(@Path("id") id: String): Call<User>

    @POST("/users")
    fun createUser(@Body req: UserResquest): Call<User>

    @PATCH("/users/{id}")
    fun updateUser(@Path("id") id: String, @Body req: UserResquest): Call<User>

    @PATCH("/users")
    fun updateProfile(@Body req: UserResquest): Call<User>
}