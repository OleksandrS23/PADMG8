package com.example.padm.models.retrofit

import com.example.padm.models.retrofit.User
import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("token")
    val token: String,

    /*
    @SerializedName("user")
    var user: User?
    */
)
