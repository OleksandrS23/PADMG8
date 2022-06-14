package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class Position(
    @SerializedName("_id")
    val id: String,

    @SerializedName("location")
    var locations: ArrayList<Location>,

    @SerializedName("rote")
    var rote: Route
)