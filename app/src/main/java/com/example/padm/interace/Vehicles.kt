package com.example.padm.interace

import com.example.padm.models.retrofit.Vehicle
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface Vehicles {
    @GET("/vehicles/range")
    fun getVehiclesPerArea(@Query("latitude") latitude: String,
                           @Query("longitude") longitude: String,
                           @Query("maxDistance") maxDistance: String): Call<List<Vehicle>>
}