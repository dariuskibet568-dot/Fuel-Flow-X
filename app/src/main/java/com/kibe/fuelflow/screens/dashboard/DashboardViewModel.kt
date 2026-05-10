package com.kibe.fuelflow.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kibe.fuelflow.data.repository.ProductRepository
import com.kibe.fuelflow.data.repository.SalesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ======================= DASHBOARD VIEWMODEL =======================
class DashboardViewModel : ViewModel() {

    private val productRepository = ProductRepository()
    private val salesRepository = SalesRepository()

    private val _totalSales = MutableStateFlow("KES 0")
    val totalSales: StateFlow<String> = _totalSales

    private val _totalProducts = MutableStateFlow("0")
    val totalProducts: StateFlow<String> = _totalProducts

    private val _lowStock = MutableStateFlow("0 items")
    val lowStock: StateFlow<String> = _lowStock

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {

        // ---- Today's sales total ----
        viewModelScope.launch {
            salesRepository.getTodaySalesRealtime().collect { sales ->
                val total = sales.sumOf { it.total }
                _totalSales.value = "KES ${String.format("%,.0f", total)}"
            }
        }

        // ---- Total products + low stock ----
        viewModelScope.launch {
            productRepository.getProductsRealtime().collect { products ->
                _totalProducts.value = "${products.size}"
                val lowStockCount = products.count { it.quantity <= 5 }
                _lowStock.value = "$lowStockCount item${if (lowStockCount != 1) "s" else ""}"
            }
        }
    }
}