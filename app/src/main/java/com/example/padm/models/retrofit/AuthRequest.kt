package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    @SerializedName("email")
    var email: String,

    @SerializedName("password")
    var password: String
)
