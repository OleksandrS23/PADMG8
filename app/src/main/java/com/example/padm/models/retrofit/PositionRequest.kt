package com.example.padm.models.retrofit

import com.google.gson.annotations.SerializedName

data class PositionRequest(

    @SerializedName("location")
    var locations: ArrayList<Location>,

    @SerializedName("rote")
    var routeId: String,

    @SerializedName("pushNotificationToken")
    var token: String?
)