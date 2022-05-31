package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class VehicleType(
    @SerializedName("_id")
    val id: String,

    @SerializedName("year")
    val name: String,

    @SerializedName("descricao")
    val description: String,

    @SerializedName("valor")
    val price: Number
)
