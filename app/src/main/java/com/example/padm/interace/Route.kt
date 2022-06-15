package com.example.padm.interace

import com.example.padm.models.retrofit.*
import com.example.padm.models.retrofit.Route
import retrofit2.Call
import retrofit2.http.*

interface Route {
    @GET("/rotes")
    fun getAllRoutes(@Query("page") page: Int, @Query("perPage") perPage: Int): Call<List<Route>>

    @GET("/rotes/{id}")
    fun getRoute(@Path("id") id: String): Call<Route>

    @GET("/positions")
    fun getRoutePositions(@Query("rote") idRoute: String): Call<Locations>

    @POST("/rotes")
    fun createRoute(@Body req: RouteRequest): Call<Route>

    @DELETE("/rotes/{id}")
    fun deleteRoute(@Path("id") id: String): Call<Route>

    @PUT("/rotes/{id}/close")
    fun closeRoute(@Path("id") id: String, @Body req: PositionRequest) : Call<Any>
}