package com.example.padm.interace

import com.example.padm.models.retrofit.CardRequest
import com.example.padm.models.retrofit.Wallet
import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.http.*

data class WalletUpdateDefault (
    @SerializedName("default")
    val default: Boolean
)

interface Wallet {
    @GET("/wallets")
    fun getAllWallets(): Call<List<Wallet>>

    @POST("/wallets")
    fun registerCard(@Body req: CardRequest): Call<Wallet>

    @PATCH("/wallets/{id}")
    fun updateCard(
        @Path("id") id: String,
        @Body req: Wallet,
        @Query("balance") balance: Boolean
    ): Call<Wallet>

    @PATCH("/wallets/{id}")
    fun updateCard(
        @Path("id") id: String,
        @Body req: WalletUpdateDefault
    ): Call<Wallet>

    @DELETE("/wallets/{id}")
    fun deleteCard(@Path("id") id: String): Call<Wallet>
}