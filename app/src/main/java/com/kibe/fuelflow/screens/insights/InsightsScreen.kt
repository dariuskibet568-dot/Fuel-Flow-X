package com.kibe.fuelflow.ui.screens.insights

// ======================= IMPORTS =======================
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// ======================= MAIN SCREEN =======================
@Composable
fun InsightsScreen(
    navController: NavController,
    viewModel: InsightsViewModel = viewModel()
) {
    val insights by viewModel.insights.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val warnings = insights.filter { it.type == InsightType.WARNING }
    val successes = insights.filter { it.type == InsightType.SUCCESS }
    val infos = insights.filter { it.type == InsightType.INFO }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0F172A), Color(0xFF111827), Color(0xFF172033))
                )
            )
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {

        // ======================= HEADER =======================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF94A3B8)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Insights",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "What your business is telling you",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            // ---- Refresh button ----
            IconButton(onClick = { viewModel.refresh() }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = Color(0xFF3B82F6)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ======================= LOADING STATE =======================
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF3B82F6))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Analysing your business...",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ======================= EMPTY STATE =======================
        else if (insights.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🧠", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No insights yet",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Add products and record sales to get smart insights",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // ======================= INSIGHTS LIST =======================
        else {

            // ---- Summary strip ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InsightSummaryChip(
                    modifier = Modifier.weight(1f),
                    label = "Warnings",
                    count = warnings.size,
                    color = Color(0xFFF97316)
                )
                InsightSummaryChip(
                    modifier = Modifier.weight(1f),
                    label = "Good News",
                    count = successes.size,
                    color = Color(0xFF22C55E)
                )
                InsightSummaryChip(
                    modifier = Modifier.weight(1f),
                    label = "Tips",
                    count = infos.size,
                    color = Color(0xFF3B82F6)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                // ---- Warnings first ----
                if (warnings.isNotEmpty()) {
                    item {
                        SectionLabel(text = "⚠️  Needs Attention")
                    }
                    items(warnings) { insight ->
                        InsightCard(insight = insight)
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }

                // ---- Successes ----
                if (successes.isNotEmpty()) {
                    item {
                        SectionLabel(text = "✅  Going Well")
                    }
                    items(successes) { insight ->
                        InsightCard(insight = insight)
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }

                // ---- Info tips ----
                if (infos.isNotEmpty()) {
                    item {
                        SectionLabel(text = "💡  For Your Info")
                    }
                    items(infos) { insight ->
                        InsightCard(insight = insight)
                    }
                }
            }
        }
    }
}


// ======================= COMPONENT: SECTION LABEL =======================
@Composable
fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color(0xFF94A3B8),
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}


// ======================= COMPONENT: SUMMARY CHIP =======================
@Composable
fun InsightSummaryChip(
    modifier: Modifier = Modifier,
    label: String,
    count: Int,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
            Text(
                text = label,
                color = Color(0xFF94A3B8),
                fontSize = 11.sp
            )
        }
    }
}


// ======================= COMPONENT: INSIGHT CARD =======================
@Composable
fun InsightCard(insight: Insight) {

    val accentColor = when (insight.type) {
        InsightType.WARNING -> Color(0xFFF97316)
        InsightType.SUCCESS -> Color(0xFF22C55E)
        InsightType.INFO -> Color(0xFF3B82F6)
    }

    val bgColor = when (insight.type) {
        InsightType.WARNING -> Color(0xFF1C1108)
        InsightType.SUCCESS -> Color(0xFF0A1F0F)
        InsightType.INFO -> Color(0xFF0A1020)
    }

    val typeLabel = when (insight.type) {
        InsightType.WARNING -> "Action needed"
        InsightType.SUCCESS -> "Positive trend"
        InsightType.INFO -> "For your info"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ---- Accent bar ----
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .background(accentColor, RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(text = insight.icon, fontSize = 26.sp)

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = insight.message,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = typeLabel,
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


// ======================= PREVIEW =======================
@Preview(showBackground = true)
@Composable
fun InsightsPreview() {
    InsightsScreen(navController = rememberNavController())
}