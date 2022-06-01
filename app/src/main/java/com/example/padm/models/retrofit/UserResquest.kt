package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*

data class UserResquest(
    @SerializedName("name")
    var name: String,

    @SerializedName("email")
    var email: String,

    @SerializedName("date")
    var birthday: String,

    @SerializedName("password")
    var password: String? = null,
)