package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class AuthResetPassword(
    @SerializedName("email")
    var email: String,
)
