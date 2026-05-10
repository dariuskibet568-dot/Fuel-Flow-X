package com.kibe.fuelflow.data.model



data class CartItem(
    val id: String = "",
    val name: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Int = 1
)