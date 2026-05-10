package  com.kibe.fuelflow.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import  com.kibe.fuelflow.data.model.Product
import  com.kibe.fuelflow.data.repository.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class InventoryViewModel : ViewModel() {

    private val repository = ProductRepository()

    // ======================= UI STATE =======================
    data class UiState(
        val products: List<Product> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // ======================= INIT (REALTIME LISTENER) =======================
    init {
        observeProducts()
    }

    private fun observeProducts() {
        viewModelScope.launch {
            repository.getProductsRealtime()
                .onStart {
                    _uiState.update { it.copy(isLoading = true) }
                }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message
                        )
                    }
                }
                .collect { products ->
                    _uiState.update {
                        it.copy(
                            products = products,
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    // ======================= ADD PRODUCT =======================
    fun addProduct(name: String, price: Double, quantity: Int) {
        viewModelScope.launch {
            try {
                val product = Product(
                    name = name,
                    price = price,
                    quantity = quantity
                )
                repository.addProduct(product)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    // ======================= DELETE PRODUCT =======================
    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(productId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}