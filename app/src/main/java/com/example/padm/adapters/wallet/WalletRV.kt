package com.example.padm.adapters.wallet

data class WalletRV (
    val id: String,
    val cardNumber: Long,
    val name: String,
    val default: Boolean,
    val value: String?,
    val date: String?
)