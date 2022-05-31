package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*

data class Route(
    @SerializedName("_id")
    val id: String,

    @SerializedName("year")
    val year: Int,

    @SerializedName("month")
    val month: Int,

    @SerializedName("day")
    val day: Int,

    @SerializedName("finish_flag")
    val finish: Boolean,

    @SerializedName("user")
    val userId: String,

    @SerializedName("createdAt")
    val createdAt: Date
)
