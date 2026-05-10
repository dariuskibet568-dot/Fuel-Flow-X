package com.kibe.fuelflow.data.model

data class Sale(
    val id: String = "",
    val items: List<SaleItem> = emptyList(),
    val total: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = ""
)

data class SaleItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val unitPrice: Double = 0.0,
    val subtotal: Double = 0.0
)