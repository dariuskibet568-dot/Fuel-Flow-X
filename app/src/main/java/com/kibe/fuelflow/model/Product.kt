package com.kibe.fuelflow.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val unit: String = "Pieces"
)