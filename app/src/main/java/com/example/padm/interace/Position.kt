package com.example.padm.interace
import com.example.padm.models.retrofit.Position
import com.example.padm.models.retrofit.PositionRequest
import com.example.padm.models.retrofit.Route
import retrofit2.Call
import retrofit2.http.*

interface Position {
    @GET("/positions")
    fun getLocationsByRoute(@Query("rote") route: String): Call<Position>

    @POST("/positions")
    fun saveLocations(@Body req: PositionRequest): Call<Route>

}