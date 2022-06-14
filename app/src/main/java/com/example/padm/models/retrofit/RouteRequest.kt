package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*

data class RouteRequest(
    @SerializedName("vehicle")
    val vehicle: String
)