package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*
import kotlin.collections.ArrayList

data class LocationsPart(
    @SerializedName("timestamp")
    val timestamp: Date,
    @SerializedName("point")
    val point: DoubleArray
)

data class Locations(
    @SerializedName("locations")
    val locations: ArrayList<LocationsPart>,
)
