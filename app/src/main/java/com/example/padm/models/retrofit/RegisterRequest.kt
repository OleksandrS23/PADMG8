package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("email")
    var email: String,

    @SerializedName("name")
    var name: String,

    @SerializedName("password")
    var password: String
)
