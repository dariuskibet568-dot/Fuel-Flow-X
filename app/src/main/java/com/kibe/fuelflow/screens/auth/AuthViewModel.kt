package  com.kibe.fuelflow.ui.screens.auth



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ======================= AUTH VIEWMODEL =======================
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    private val _isLoggedIn = MutableStateFlow(auth.currentUser != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    // ======================= LOGIN =======================
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "❌ Please fill all fields"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _isLoggedIn.value = true
                _errorMessage.value = ""
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "❌ ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ======================= REGISTER =======================
    fun register(
        businessName: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        if (businessName.isBlank() || email.isBlank() || password.isBlank()) {
            _errorMessage.value = "❌ Please fill all fields"
            return
        }
        if (password != confirmPassword) {
            _errorMessage.value = "❌ Passwords do not match"
            return
        }
        if (password.length < 6) {
            _errorMessage.value = "❌ Password must be at least 6 characters"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                // ---- Save display name as business name ----
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest
                    .Builder()
                    .setDisplayName(businessName)
                    .build()
                result.user?.updateProfile(profileUpdates)?.await()
                _isLoggedIn.value = true
                _errorMessage.value = ""
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "❌ ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ======================= LOGOUT =======================
    fun logout() {
        auth.signOut()
        _isLoggedIn.value = false
    }

    fun clearError() { _errorMessage.value = "" }
}