package com.example.padm.interace

import android.text.BoringLayout
import com.example.padm.models.retrofit.CardRequest
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.UserResquest
import com.example.padm.models.retrofit.Wallet
import com.example.padm.utils.Constants
import retrofit2.Call
import retrofit2.http.*

interface Wallet {
    @GET("/wallets/user/{id}")
    fun getAllWallets(@Path("id")id: String): Call<List<Wallet>>

    @POST( "/wallets")
    fun registerCard(@Body req: CardRequest): Call<Wallet>

    @PATCH( "/wallets/{id}")
    fun updateCard(@Path("id")id: String,@Body req: Wallet,@Query("balance")balance: Boolean): Call<Wallet>

    @DELETE( "/wallets/{id}")
    fun deleteCard(@Path("id")id: String): Call<Wallet>

}