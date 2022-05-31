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
    val user: User,

    @SerializedName("vehicle")
    val vehicle: Vehicle,

    @SerializedName("distance")
    val distance: Number?,

    @SerializedName("duration")
    val duration: Number?,

    @SerializedName("cost")
    val cost: Number?,

    @SerializedName("createdAt")
    val initialDateRote: Date,

    @SerializedName("finalDateRote")
    val finalDateRote: Date?
)
