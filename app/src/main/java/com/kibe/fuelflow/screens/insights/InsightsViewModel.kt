package com.kibe.fuelflow.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kibe.fuelflow.data.repository.ProductRepository
import com.kibe.fuelflow.data.repository.SalesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ======================= DATA MODEL =======================
data class Insight(
    val id: Int,
    val icon: String,
    val message: String,
    val type: InsightType
)

enum class InsightType { WARNING, SUCCESS, INFO }

// ======================= INSIGHTS VIEWMODEL =======================
class InsightsViewModel : ViewModel() {

    private val salesRepository = SalesRepository()
    private val productRepository = ProductRepository()

    private val _insights = MutableStateFlow<List<Insight>>(emptyList())
    val insights: StateFlow<List<Insight>> = _insights

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        generateInsights()
    }

    private fun generateInsights() {
        viewModelScope.launch {
            _isLoading.value = true

            // ---- Collect both streams together ----
            combine(
                salesRepository.getSalesRealtime(),
                productRepository.getProductsRealtime()
            ) { sales, products ->

                val insights = mutableListOf<Insight>()
                var id = 1

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val today = dateFormat.format(Date())

                val calendar = Calendar.getInstance()
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                val yesterday = dateFormat.format(calendar.time)

                val todaySales = sales.filter { it.date == today }
                val yesterdaySales = sales.filter { it.date == yesterday }

                val todayTotal = todaySales.sumOf { it.total }
                val yesterdayTotal = yesterdaySales.sumOf { it.total }

                // ======================= SALES INSIGHTS =======================

                // Today vs yesterday
                if (todayTotal > 0 && yesterdayTotal > 0) {
                    val diff = ((todayTotal - yesterdayTotal) / yesterdayTotal * 100).toInt()
                    when {
                        diff > 15 -> insights.add(
                            Insight(id++, "🔥",
                                "Sales are up ${diff}% compared to yesterday — great performance!",
                                InsightType.SUCCESS)
                        )
                        diff > 0 -> insights.add(
                            Insight(id++, "📈",
                                "Sales improved by ${diff}% today. Keep it up!",
                                InsightType.SUCCESS)
                        )
                        diff < -15 -> insights.add(
                            Insight(id++, "📉",
                                "Sales dropped ${Math.abs(diff)}% compared to yesterday. Check your stock and pricing.",
                                InsightType.WARNING)
                        )
                        diff < 0 -> insights.add(
                            Insight(id++, "📉",
                                "Sales are slightly down today (${Math.abs(diff)}%). Monitor closely.",
                                InsightType.INFO)
                        )
                    }
                }

                // Today's revenue
                if (todayTotal > 0) {
                    insights.add(
                        Insight(id++, "💰",
                            "Today's revenue so far: KES ${String.format("%,.0f", todayTotal)}",
                            InsightType.INFO)
                    )
                } else {
                    insights.add(
                        Insight(id++, "🛒",
                            "No sales recorded today yet. Start recording transactions.",
                            InsightType.INFO)
                    )
                }

                // Best selling product today
                val productSales = mutableMapOf<String, Double>()
                todaySales.forEach { sale ->
                    sale.items.forEach { item ->
                        productSales[item.productName] =
                            (productSales[item.productName] ?: 0.0) + item.subtotal
                    }
                }
                val bestProduct = productSales.maxByOrNull { it.value }
                if (bestProduct != null) {
                    insights.add(
                        Insight(id++, "⭐",
                            "${bestProduct.key} is your best selling product today — KES ${
                                String.format("%,.0f", bestProduct.value)}",
                            InsightType.SUCCESS)
                    )
                }

                // Weekly best day
                val salesByDay = sales.groupBy { it.date }
                    .mapValues { it.value.sumOf { s -> s.total } }
                val bestDay = salesByDay.maxByOrNull { it.value }
                if (bestDay != null && sales.isNotEmpty()) {
                    val dayName = try {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
                        dayFormat.format(sdf.parse(bestDay.key)!!)
                    } catch (e: Exception) { bestDay.key }
                    insights.add(
                        Insight(id++, "🏆",
                            "$dayName is your best sales day — KES ${
                                String.format("%,.0f", bestDay.value)}",
                            InsightType.SUCCESS)
                    )
                }

                // ======================= STOCK INSIGHTS =======================

                // Critical stock
                val criticalProducts = products.filter { it.quantity <= 2 }
                criticalProducts.forEach { product ->
                    insights.add(
                        Insight(id++, "🚨",
                            "${product.name} is critically low — only ${product.quantity} left. Restock immediately!",
                            InsightType.WARNING)
                    )
                }

                // Low stock
                val lowStockProducts = products.filter { it.quantity in 3..5 }
                lowStockProducts.forEach { product ->
                    insights.add(
                        Insight(id++, "⚠️",
                            "${product.name} stock is running low — ${product.quantity} remaining.",
                            InsightType.WARNING)
                    )
                }

                // Healthy stock
                val healthyCount = products.count { it.quantity > 5 }
                if (healthyCount > 0) {
                    insights.add(
                        Insight(id++, "✅",
                            "$healthyCount product${if (healthyCount > 1) "s are" else " is"} well stocked.",
                            InsightType.SUCCESS)
                    )
                }

                // No products yet
                if (products.isEmpty()) {
                    insights.add(
                        Insight(id++, "📦",
                            "No products in inventory. Add products to start tracking stock.",
                            InsightType.INFO)
                    )
                }

                insights

            }.catch {
                _isLoading.value = false
            }.collect { generatedInsights ->
                _insights.value = generatedInsights
                _isLoading.value = false
            }
        }
    }

    fun refresh() {
        generateInsights()
    }
}