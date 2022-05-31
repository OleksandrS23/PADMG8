package com.example.padm.interace

import com.example.padm.models.retrofit.Route
import retrofit2.Call
import retrofit2.http.GET

interface Route {

    @GET("/rotes")
    fun getAllRoutes(): Call<List<Route>>

}