package com.kibe.fuelflow.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.kibe.fuelflow.data.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ProductRepository {

    private val db = FirebaseFirestore.getInstance()

    private val uid
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val collection
        get() = db.collection("users")
            .document(uid)
            .collection("products")

    // ======================= ADD PRODUCT =======================
    suspend fun addProduct(product: Product) {
        val docRef = collection.document()

        val newProduct = product.copy(
            id = docRef.id
        )

        docRef.set(newProduct).await()
    }

    // ======================= GET PRODUCTS =======================
    suspend fun getProducts(): List<Product> {
        val snapshot = collection.get().await()
        return snapshot.toObjects(Product::class.java)
    }

    // ======================= REALTIME PRODUCTS =======================
    fun getProductsRealtime(): Flow<List<Product>> = callbackFlow {

        val listener: ListenerRegistration =
            collection.addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val products =
                    snapshot?.toObjects(Product::class.java)
                        ?: emptyList()

                trySend(products)
            }

        awaitClose {
            listener.remove()
        }
    }

    // ======================= UPDATE PRODUCT =======================
    suspend fun updateProduct(product: Product) {
        collection.document(product.id)
            .set(product)
            .await()
    }

    // ======================= DELETE PRODUCT =======================
    suspend fun deleteProduct(productId: String) {
        collection.document(productId)
            .delete()
            .await()
    }
}