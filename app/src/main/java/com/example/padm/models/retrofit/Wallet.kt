package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName
import java.util.*

data class Wallet (
    @SerializedName("_id")
    val id: String?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("cardNumber")
    val cardNumber : Long?,

    @SerializedName("validDate")
    var validDate: String?,

    @SerializedName("cvc")
    var cvc:Int?,

    @SerializedName("value")
    val value: String?,

    @SerializedName("default")
    val default: Boolean?,

    @SerializedName("user")
    val user: String?,

)