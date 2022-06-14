package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class Vehicle(
    @SerializedName("_id")
    val id: String,

    @SerializedName("nQuadro")
    val nQuadro: String,

    @SerializedName("tipo")
    val type: VehicleType,

    @SerializedName("estado")
    val state: String,

    @SerializedName("utilizadorReserva")
    val user: User?,

    @SerializedName("lastPosition")
    val lastLocation: Location?
)
