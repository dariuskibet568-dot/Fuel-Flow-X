package com.kibe.fuelflow.ui.screens.addproduct

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ======================= VIEWMODEL =======================
class AddProductViewModel : ViewModel() {

    // ======================= FIREBASE =======================
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ======================= STATES =======================
    private val _productName = MutableStateFlow("")
    val productName: StateFlow<String> = _productName

    private val _price = MutableStateFlow("")
    val price: StateFlow<String> = _price

    private val _quantity = MutableStateFlow("")
    val quantity: StateFlow<String> = _quantity

    private val _unit = MutableStateFlow("PCS")
    val unit: StateFlow<String> = _unit

    private val _successMessage = MutableStateFlow("")
    val successMessage: StateFlow<String> = _successMessage

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // ======================= UNIT OPTIONS =======================
    val unitOptions = listOf(
        "PCS",
        "KG",
        "LITRE",
        "BOX",
        "PACKET",
        "BOTTLE"
    )

    // ======================= INPUT CHANGES =======================
    fun onNameChange(value: String) {
        _productName.value = value
    }

    fun onPriceChange(value: String) {
        _price.value = value
    }

    fun onQuantityChange(value: String) {
        _quantity.value = value
    }

    fun onUnitChange(value: String) {
        _unit.value = value
    }

    // ======================= SAVE PRODUCT =======================
    fun saveProduct() {

        val userId = auth.currentUser?.uid

        if (userId == null) {
            _successMessage.value = "❌ User not logged in"
            return
        }

        if (
            _productName.value.isBlank() ||
            _price.value.isBlank() ||
            _quantity.value.isBlank()
        ) {
            _successMessage.value = "❌ Fill all fields"
            return
        }

        viewModelScope.launch {

            _isLoading.value = true

            try {

                val product = hashMapOf(
                    "name" to _productName.value,
                    "price" to (_price.value.toDoubleOrNull() ?: 0.0),
                    "quantity" to (_quantity.value.toIntOrNull() ?: 0),
                    "unit" to _unit.value,
                    "createdAt" to System.currentTimeMillis()
                )

                firestore
                    .collection("users")
                    .document(userId)
                    .collection("products")
                    .add(product)
                    .await()

                // ======================= SUCCESS =======================
                _successMessage.value = "✅ Product saved successfully"

                // CLEAR FORM
                _productName.value = ""
                _price.value = ""
                _quantity.value = ""
                _unit.value = "PCS"

            } catch (e: Exception) {

                _successMessage.value = "❌ ${e.message}"

            } finally {

                // IMPORTANT FIX
                _isLoading.value = false
            }
        }
    }
}