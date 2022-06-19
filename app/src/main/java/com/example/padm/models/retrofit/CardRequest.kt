package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

class CardRequest (
    @SerializedName("name")
    val name: String,

    @SerializedName("cardNumber")
    val cardNumber : String,

    @SerializedName("validDate")
    var validDate: String,

    @SerializedName("cvc")
    var cvc:String,

    @SerializedName("value")
    val value: String,

    @SerializedName("user")
    val user: String,

    )