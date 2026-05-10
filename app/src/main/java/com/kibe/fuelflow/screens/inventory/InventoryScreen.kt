package com.kibe.fuelflow.ui.screens.inventory

// ======================= IMPORTS =======================
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.kibe.fuelflow.data.model.Product
import com.kibe.fuelflow.ui.navigation.Routes

// ======================= MAIN SCREEN =======================
@Composable
fun InventoryScreen(
    navController: NavController,
    viewModel: InventoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val products = if (searchQuery.isEmpty()) uiState.products
    else uiState.products.filter { it.name.contains(searchQuery, ignoreCase = true) }

    val lowStockCount = uiState.products.count { it.quantity <= 5 }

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
                Column {
                    Text(
                        text = "Inventory",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "${products.size} products tracked",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            // ---- Add product shortcut ----
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFF2563EB), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { navController.navigate(Routes.ADD_PRODUCT) }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Product",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ======================= LOW STOCK BANNER =======================
        if (lowStockCount > 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2D1810))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFF97316),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "$lowStockCount product${if (lowStockCount > 1) "s are" else " is"} running low — restock soon",
                        color = Color(0xFFF97316),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // ======================= SEARCH BAR =======================
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search products...", color = Color(0xFF64748B)) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF3B82F6),
                unfocusedBorderColor = Color(0xFF1E293B),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ======================= LOADING STATE =======================
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF3B82F6))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Loading inventory...", color = Color(0xFF94A3B8), fontSize = 13.sp)
                }
            }
        }

        // ======================= ERROR STATE =======================
        else if (uiState.error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "⚠️", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Could not load inventory",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.error ?: "",
                        color = Color(0xFFF97316),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // ======================= EMPTY STATE =======================
        else if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📦", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "No products yet"
                        else "No results for \"$searchQuery\"",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "Tap + to add your first product"
                        else "Try a different search term",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ======================= PRODUCT LIST =======================
        else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(products) { product ->
                    ProductCard(
                        product = product,
                        onDelete = { viewModel.deleteProduct(product.id) }
                    )
                }
            }
        }
    }
}


// ======================= COMPONENT: PRODUCT CARD =======================
@Composable
fun ProductCard(product: Product, onDelete: () -> Unit) {

    val isLowStock = product.quantity <= 5
    val isCritical = product.quantity <= 2
    val stockColor = when {
        isCritical -> Color(0xFFEF4444)
        isLowStock -> Color(0xFFF97316)
        else -> Color(0xFF22C55E)
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ---- Left: icon + name + price ----
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF0F172A), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "📦", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = product.name,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "KES ${product.price}",
                        color = Color(0xFF22C55E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ---- Right: qty + delete ----
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Qty: ${product.quantity}",
                    color = stockColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (isLowStock) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isCritical) "⚠️ Critical" else "Low Stock",
                        color = stockColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (showDeleteConfirm) {
                    Row {
                        TextButton(
                            onClick = { showDeleteConfirm = false },
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Text(text = "Cancel", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                        TextButton(
                            onClick = { onDelete() },
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            Text(text = "Delete", color = Color(0xFFEF4444), fontSize = 11.sp)
                        }
                    }
                } else {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        contentPadding = PaddingValues(4.dp)
                    ) {
                        Text(text = "🗑 Remove", color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}


// ======================= PREVIEW =======================
@Preview(showBackground = true)
@Composable
fun InventoryPreview() {
    InventoryScreen(navController = rememberNavController())
}