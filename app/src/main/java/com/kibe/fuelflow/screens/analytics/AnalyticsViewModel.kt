package com.kibe.fuelflow.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kibe.fuelflow.data.repository.SalesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ======================= DATA MODEL =======================
data class SalesDataPoint(
    val day: String,
    val amount: Int
)

// ======================= ANALYTICS VIEWMODEL =======================
class AnalyticsViewModel : ViewModel() {

    private val salesRepository = SalesRepository()

    private val _weeklySales = MutableStateFlow<List<SalesDataPoint>>(emptyList())
    val weeklySales: StateFlow<List<SalesDataPoint>> = _weeklySales

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadWeeklySales()
    }

    private fun loadWeeklySales() {
        viewModelScope.launch {
            salesRepository.getSalesRealtime()
                .catch { _isLoading.value = false }
                .collect { sales ->
                    _isLoading.value = false

                    // ---- Group sales by day of week ----
                    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                    // ---- Build last 7 days ----
                    val calendar = Calendar.getInstance()
                    val last7Days = (6 downTo 0).map { daysAgo ->
                        calendar.time = Date()
                        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
                        val date = dateFormat.format(calendar.time)
                        val day = dayFormat.format(calendar.time)
                        date to day
                    }

                    // ---- Sum sales per day ----
                    val salesByDate = sales.groupBy { it.date }
                        .mapValues { entry -> entry.value.sumOf { it.total }.toInt() }

                    _weeklySales.value = last7Days.map { (date, day) ->
                        SalesDataPoint(
                            day = day,
                            amount = salesByDate[date] ?: 0
                        )
                    }
                }
        }
    }

    // ======================= COMPUTED STATS =======================
    val totalWeekSales: Int
        get() = _weeklySales.value.sumOf { it.amount }

    val bestDay: SalesDataPoint
        get() = _weeklySales.value.maxByOrNull { it.amount }
            ?: SalesDataPoint("N/A", 0)

    val lowestDay: SalesDataPoint
        get() = _weeklySales.value.minByOrNull { it.amount }
            ?: SalesDataPoint("N/A", 0)

    val averageDailySales: Int
        get() = if (_weeklySales.value.isEmpty()) 0
        else totalWeekSales / _weeklySales.value.size

    val growthPercentage: Int
        get() {
            val sales = _weeklySales.value
            if (sales.size < 2) return 0
            val previous = sales[sales.size - 2].amount
            val current = sales.last().amount
            if (previous == 0) return 0
            return (((current - previous).toFloat() / previous) * 100).toInt()
        }

    val businessStatus: String
        get() = when {
            growthPercentage > 15 -> "Excellent Growth"
            growthPercentage > 0 -> "Growing"
            growthPercentage < 0 -> "Needs Attention"
            else -> "Stable"
        }

    val smartInsight: String
        get() = when {
            growthPercentage > 15 ->
                "Your business is growing fast. Consider increasing stock for popular products."
            growthPercentage > 0 ->
                "Sales are improving steadily. Keep monitoring your best-selling items."
            growthPercentage < 0 ->
                "Sales dropped recently. Check pricing, inventory, and customer activity."
            else ->
                "Your business is stable. Focus on consistency and customer retention."
        }

    fun refreshAnalytics() {
        loadWeeklySales()
    }
}