package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*

data class User(
    @SerializedName("_id")
    var id: String,

    @SerializedName("admin")
    var admin: Boolean?,

    @SerializedName("name")
    var name: String,

    @SerializedName("email")
    var email: String,

    @SerializedName("date")
    var birthday: String?
)