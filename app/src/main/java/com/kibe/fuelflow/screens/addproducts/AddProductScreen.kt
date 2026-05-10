package com.kibe.fuelflow.ui.screens.addproduct

// ======================= IMPORTS =======================
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

// ======================= MAIN SCREEN =======================
@Composable
fun AddProductScreen(
    navController: NavController,
    viewModel: AddProductViewModel = viewModel()
) {

    val name by viewModel.productName.collectAsState()
    val price by viewModel.price.collectAsState()
    val quantity by viewModel.quantity.collectAsState()
    val unit by viewModel.unit.collectAsState()
    val message by viewModel.successMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var unitDropdownExpanded by remember { mutableStateOf(false) }

    // ======================= AUTO RESET LOADING FIX =======================
    LaunchedEffect(message) {
        if (message.startsWith("✅")) {
            delay(1200)

            // Clear form after successful save
            viewModel.onNameChange("")
            viewModel.onPriceChange("")
            viewModel.onQuantityChange("")
            viewModel.onUnitChange("PCS")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0B1220),
                        Color(0xFF111827),
                        Color(0xFF172033)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {

        // ======================= HEADER =======================
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B)
                )
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Add Product",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "Add inventory for your business",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // ======================= TOP BANNER =======================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {

            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF2563EB),
                                Color(0xFF4F46E5)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(
                                Color.White.copy(alpha = 0.18f),
                                RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Keep your stock updated",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Well organized inventory helps you track profits and avoid losses.",
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ======================= FORM CARD =======================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF162033)
            ),
            elevation = CardDefaults.cardElevation(10.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {

                Text(
                    text = "Product Information",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Fill in the details below",
                    color = Color(0xFF94A3B8),
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ======================= PRODUCT NAME =======================
                BusinessTextField(
                    label = "Product Name",
                    value = name,
                    onValueChange = { viewModel.onNameChange(it) },
                    icon = Icons.Default.Inventory
                )

                Spacer(modifier = Modifier.height(18.dp))

                // ======================= PRICE =======================
                BusinessTextField(
                    label = "Price (KES)",
                    value = price,
                    onValueChange = { viewModel.onPriceChange(it) },
                    keyboardType = KeyboardType.Number,
                    icon = Icons.Default.AttachMoney
                )

                Spacer(modifier = Modifier.height(18.dp))

                // ======================= QUANTITY + UNIT =======================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    BusinessTextField(
                        label = "Quantity",
                        value = quantity,
                        onValueChange = { viewModel.onQuantityChange(it) },
                        keyboardType = KeyboardType.Number,
                        icon = Icons.Default.Numbers,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier.weight(1f)
                    ) {

                        OutlinedTextField(
                            value = unit,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            label = {
                                Text("Unit")
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.clickable {
                                        unitDropdownExpanded = true
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    unitDropdownExpanded = true
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF3B82F6),
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = Color(0xFF60A5FA),
                                unfocusedLabelColor = Color(0xFF94A3B8),
                                cursorColor = Color.White
                            )
                        )

                        DropdownMenu(
                            expanded = unitDropdownExpanded,
                            onDismissRequest = {
                                unitDropdownExpanded = false
                            },
                            modifier = Modifier.background(
                                Color(0xFF1E293B)
                            )
                        ) {

                            viewModel.unitOptions.forEach { option ->

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option,
                                            color = if (option == unit)
                                                Color(0xFF60A5FA)
                                            else
                                                Color.White
                                        )
                                    },
                                    onClick = {
                                        viewModel.onUnitChange(option)
                                        unitDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // ======================= SAVE BUTTON =======================
                Button(
                    onClick = {
                        viewModel.saveProduct()
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    contentPadding = PaddingValues()
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF2563EB),
                                        Color(0xFF4F46E5)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )

                        } else {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector = Icons.Default.AddShoppingCart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Text(
                                    text = "Save Product",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                // ======================= MESSAGE =======================
                if (message.isNotEmpty()) {

                    Spacer(modifier = Modifier.height(18.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                if (message.startsWith("✅"))
                                    Color(0xFF123524)
                                else
                                    Color(0xFF3A1717)
                        )
                    ) {

                        Text(
                            text = message,
                            color =
                                if (message.startsWith("✅"))
                                    Color(0xFF4ADE80)
                                else
                                    Color(0xFFF87171),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ======================= COMPONENT: BUSINESS TEXT FIELD =======================
@Composable
fun BusinessTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        label = {
            Text(label)
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF3B82F6),
            unfocusedBorderColor = Color(0xFF334155),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = Color(0xFF60A5FA),
            unfocusedLabelColor = Color(0xFF94A3B8),
            focusedLeadingIconColor = Color(0xFF60A5FA),
            unfocusedLeadingIconColor = Color(0xFF94A3B8),
            cursorColor = Color.White
        )
    )
}

// ======================= PREVIEW =======================
@Preview(showBackground = true)
@Composable
fun AddProductPreview() {
    AddProductScreen(
        navController = rememberNavController()
    )
}