package com.kibe.fuelflow.ui.screens.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kibe.fuelflow.data.model.CartItem
import com.kibe.fuelflow.data.model.Sale
import com.kibe.fuelflow.data.model.SaleItem
import com.kibe.fuelflow.data.repository.ProductRepository
import com.kibe.fuelflow.data.repository.SalesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PosViewModel : ViewModel() {

    private val productRepository = ProductRepository()
    private val salesRepository = SalesRepository()

    // ---- Load real products from Firestore ----
    private val _products = MutableStateFlow<List<CartItem>>(emptyList())
    val products: StateFlow<List<CartItem>> = _products

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart

    private val _saleComplete = MutableStateFlow(false)
    val saleComplete: StateFlow<Boolean> = _saleComplete

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    val total: Double get() = _cart.value.sumOf { it.unitPrice * it.quantity }

    init {
        loadProducts()
    }

    // ---- Load products from Firestore and convert to CartItems ----
    private fun loadProducts() {
        viewModelScope.launch {
            productRepository.getProductsRealtime().collect { productList ->
                _products.value = productList.map { product ->
                    CartItem(
                        id = product.id,
                        name = product.name,
                        unitPrice = product.price
                    )
                }
            }
        }
    }

    fun addToCart(product: CartItem) {
        val existing = _cart.value.find { it.id == product.id }
        _cart.value = if (existing != null) {
            _cart.value.map {
                if (it.id == product.id) it.copy(quantity = it.quantity + 1) else it
            }
        } else {
            _cart.value + product.copy(quantity = 1)
        }
    }

    fun removeFromCart(product: CartItem) {
        _cart.value = _cart.value.mapNotNull {
            if (it.id == product.id) {
                if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
            } else it
        }
    }

    // ---- Save sale to Firestore ----
    fun completeSale() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val saleItems = _cart.value.map { item ->
                    SaleItem(
                        productId = item.id,
                        productName = item.name,
                        quantity = item.quantity,
                        unitPrice = item.unitPrice,
                        subtotal = item.unitPrice * item.quantity
                    )
                }
                val sale = Sale(
                    items = saleItems,
                    total = total
                )
                salesRepository.saveSale(sale)
                _cart.value = emptyList()
                _saleComplete.value = true
            } catch (e: Exception) {
                // handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetSale() { _saleComplete.value = false }
}


