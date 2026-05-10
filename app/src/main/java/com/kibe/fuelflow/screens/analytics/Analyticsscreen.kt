package com.kibe.fuelflow.ui.screens.analytics

// ======================= IMPORTS =======================
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// ======================= MAIN SCREEN =======================
@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: AnalyticsViewModel = viewModel()
) {
    val weeklySales by viewModel.weeklySales.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val maxValue = weeklySales.maxOfOrNull { it.amount } ?: 1

    val trend = if (weeklySales.size >= 2) {
        val last = weeklySales[weeklySales.size - 1].amount
        val prev = weeklySales[weeklySales.size - 2].amount
        when {
            last > prev -> "up"
            last < prev -> "down"
            else -> "flat"
        }
    } else "flat"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF081120), Color(0xFF101A2E), Color(0xFF162033))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {

        // ======================= HEADER =======================
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1C2740)
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = "Business Analytics",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Understand how your business is performing",
                    color = Color(0xFF9FB0D0),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // ======================= LOADING STATE =======================
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF3B82F6))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading analytics...",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ======================= EMPTY STATE =======================
        else if (weeklySales.all { it.amount == 0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📊", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No sales data yet",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Record sales to see your analytics here",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ======================= MAIN CONTENT =======================
        else {

            // ---- Trend banner ----
            val trendColor = if (trend == "up") Color(0xFF4CAF50) else Color(0xFFFF7043)
            val trendIcon = if (trend == "up") Icons.Default.TrendingUp else Icons.Default.TrendingDown
            val trendTitle = if (trend == "up") "Business is growing"
            else if (trend == "down") "Sales need attention"
            else "Business is stable"
            val trendMessage = if (trend == "up") "Great work — your sales improved compared to yesterday."
            else if (trend == "down") "Your sales dropped slightly. Review stock and pricing."
            else "Your business performance is steady today."

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(trendColor.copy(alpha = 0.20f), trendColor.copy(alpha = 0.08f))
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(trendColor.copy(alpha = 0.18f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = trendTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trendMessage,
                            color = Color(0xFFB8C6E3),
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ---- Summary cards ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    label = "Week Total",
                    value = "KES ${String.format("%,d", viewModel.totalWeekSales)}",
                    sublabel = "Last 7 days"
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    label = "Best Day",
                    value = viewModel.bestDay.day,
                    sublabel = "KES ${String.format("%,d", viewModel.bestDay.amount)}"
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ---- Chart title ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Sales",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(text = "This week", color = Color(0xFF9FB0D0), fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ---- Bar chart ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1A2740), Color(0xFF121B2D))),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklySales.forEach { point ->
                        BarColumn(
                            label = point.day,
                            value = point.amount,
                            maxValue = maxValue,
                            isHighest = point.amount == viewModel.bestDay.amount
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ---- Weekly breakdown ----
            Text(
                text = "Weekly Performance",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            weeklySales.forEachIndexed { index, point ->
                val isToday = index == weeklySales.size - 1
                val isHighest = point.amount == viewModel.bestDay.amount

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isToday) Color(0xFF1E2A1E) else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .padding(vertical = 12.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = point.day,
                            color = if (isToday) Color.White else Color(0xFFB0B0C8),
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                        if (isToday) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "today",
                                color = Color(0xFF60A5FA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (isHighest && point.amount > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "🏆 best",
                                fontSize = 10.sp,
                                color = Color(0xFF4ADE80),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = if (point.amount > 0) "KES ${String.format("%,d", point.amount)}" else "—",
                        color = if (isHighest && point.amount > 0) Color(0xFF4ADE80) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ---- Smart recommendation ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Smart Recommendation",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = viewModel.smartInsight,
                        color = Color(0xFFE0E7FF),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


// ======================= COMPONENT: SUMMARY CARD =======================
@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sublabel: String = ""
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1A2740), Color(0xFF131D31)))
                )
                .padding(18.dp)
        ) {
            Column {
                Text(text = label, color = Color(0xFF9FB0D0), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = value,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
                if (sublabel.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = sublabel,
                        color = Color(0xFF4CAF50),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}


// ======================= COMPONENT: BAR COLUMN =======================
@Composable
fun BarColumn(label: String, value: Int, maxValue: Int, isHighest: Boolean) {
    val barColor = if (isHighest) Color(0xFF4ADE80) else Color(0xFF60A5FA)
    val heightFraction = if (maxValue > 0) value.toFloat() / maxValue else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.width(40.dp)
    ) {
        Text(
            text = if (value > 0) "${value / 1000}k" else "—",
            color = if (isHighest) Color(0xFF4ADE80) else Color(0xFF9FB0D0),
            fontSize = 10.sp,
            fontWeight = if (isHighest) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .width(30.dp)
                .fillMaxHeight(if (heightFraction > 0) heightFraction else 0.02f)
                .background(
                    Brush.verticalGradient(listOf(barColor, barColor.copy(alpha = 0.45f))),
                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, color = Color(0xFF9FB0D0), fontSize = 11.sp)
    }
}


// ======================= PREVIEW =======================
@Preview(showBackground = true)
@Composable
fun AnalyticsPreview() {
    AnalyticsScreen(navController = rememberNavController())
}