package com.kibe.fuelflow.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kibe.fuelflow.data.model.Sale
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class SalesRepository {

    private val db = FirebaseFirestore.getInstance()
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    private val collection get() = db.collection("users").document(uid).collection("sales")

    // ======================= SAVE SALE =======================
    suspend fun saveSale(sale: Sale) {
        val docRef = collection.document()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val newSale = sale.copy(id = docRef.id, date = date)
        docRef.set(newSale).await()
    }

    // ======================= GET ALL SALES REALTIME =======================
    fun getSalesRealtime(): Flow<List<Sale>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val sales = snapshot?.toObjects(Sale::class.java) ?: emptyList()
                trySend(sales)
            }
        awaitClose { listener.remove() }
    }
    // ======================= GET TODAY'S SALES =======================
    fun getTodaySalesRealtime(): Flow<List<Sale>> = callbackFlow {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val listener = collection
            .whereEqualTo("date", today)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val sales = snapshot?.toObjects(Sale::class.java) ?: emptyList()
                trySend(sales)
            }
        awaitClose { listener.remove() }
    }
}