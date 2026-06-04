package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FeederStock
import com.example.ui.SnekUpViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedersTab(
    viewModel: SnekUpViewModel,
    feeders: List<FeederStock>,
    modifier: Modifier = Modifier
) {
    val currency by viewModel.currencySymbol.collectAsState()

    // Add feeder dialog form visibility
    var showAddFeeder by remember { mutableStateOf(false) }
    var feederName by remember { mutableStateOf("") }
    var feederSize by remember { mutableStateOf("Medium") }
    var feederQty by remember { mutableStateOf("") }
    var feederThresh by remember { mutableStateOf("") }
    var feederPrice by remember { mutableStateOf("") }

    // Bulk calculator states
    var calcSelectedFeeder by remember { mutableStateOf<FeederStock?>(null) }
    if (calcSelectedFeeder == null && feeders.isNotEmpty()) {
        calcSelectedFeeder = feeders.first()
    }

    var calcBulkQty by remember { mutableStateOf("50") }
    var calcBulkPrice by remember { mutableStateOf("35.00") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("feeders_management_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Active Stock Management",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        text = "Track live feedstock levels, price stats, and purchase discounts.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                IconButton(
                    onClick = { showAddFeeder = true },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Feeder Type", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // List feed inventory cards
        if (feeders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No feeders registered. Add some to track stock levels.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        } else {
            items(feeders) { feeder ->
                FeederInventoryCard(
                    feeder = feeder,
                    currency = currency,
                    onRestock = { addQty -> viewModel.restockFeeder(feeder.id, addQty) },
                    onDelete = { viewModel.deleteFeeder(feeder) }
                )
            }
        }

        // Bulk purchase discount calculator header
        item {
            Text(
                text = "Bulk Purchase Savings Tool",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (feeders.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "Calculate exact savings on buying in volume compared to single restocks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Select feeder template dropdown simulation
                        Column {
                            Text(text = "Choose Stock Reference", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                feeders.forEach { f ->
                                    val isSel = calcSelectedFeeder?.id == f.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                                            .border(1.dp, if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(8.dp))
                                            .clickable { calcSelectedFeeder = f }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(text = "${f.name} (${f.size})", style = MaterialTheme.typography.labelSmall, color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                        
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = calcBulkQty,
                                onValueChange = { calcBulkQty = it },
                                label = { Text("Bulk Quantity") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("bulk_calc_qty")
                            )

                            OutlinedTextField(
                                value = calcBulkPrice,
                                onValueChange = { calcBulkPrice = it },
                                label = { Text("Bulk Price ($currency)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("bulk_calc_price")
                            )
                        }

                        // Compute savings live!
                        val qty = calcBulkQty.toIntOrNull() ?: 0
                        val priceCombined = calcBulkPrice.toDoubleOrNull() ?: 0.0
                        val selectedPrice = calcSelectedFeeder?.unitPrice ?: 0.0

                        if (qty > 0 && priceCombined > 0.0 && selectedPrice > 0.0) {
                            val standardPriceTotal = qty * selectedPrice
                            val deltaInCurrency = standardPriceTotal - priceCombined
                            val savingsPercentage = (deltaInCurrency / standardPriceTotal) * 100.0

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Estimated Net Savings",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = String.format("%s%.2f Saved", currency, deltaInCurrency.coerceAtLeast(0.0)),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = String.format("%.1f%% OFF", savingsPercentage.coerceAtLeast(0.0)),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to add a new feeder type
    if (showAddFeeder) {
        AlertDialog(
            onDismissRequest = { showAddFeeder = false },
            title = { Text(text = "Add Feeder stock item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = feederName,
                        onValueChange = { feederName = it },
                        label = { Text("Feeder Name") },
                        placeholder = { Text("e.g. Mice / Dubia Roaches") },
                        modifier = Modifier.fillMaxWidth().testTag("add_feeder_name")
                    )

                    OutlinedTextField(
                        value = feederSize,
                        onValueChange = { feederSize = it },
                        label = { Text("Prey Size / Dimension") },
                        placeholder = { Text("e.g. Pinkie / Fuzzy / Small") },
                        modifier = Modifier.fillMaxWidth().testTag("add_feeder_size")
                    )

                    OutlinedTextField(
                        value = feederQty,
                        onValueChange = { feederQty = it },
                        label = { Text("Initial Stock Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("add_feeder_qty")
                    )

                    OutlinedTextField(
                        value = feederThresh,
                        onValueChange = { feederThresh = it },
                        label = { Text("Low Stock Alert Threshold") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("add_feeder_thresh")
                    )

                    OutlinedTextField(
                        value = feederPrice,
                        onValueChange = { feederPrice = it },
                        label = { Text("Single Unit Retail Price ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("add_feeder_price")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (feederName.isNotEmpty()) {
                            val qty = feederQty.toIntOrNull() ?: 0
                            val t = feederThresh.toIntOrNull() ?: 10
                            val p = feederPrice.toDoubleOrNull() ?: 1.0

                            viewModel.addFeederStock(
                                FeederStock(
                                    name = feederName,
                                    size = feederSize,
                                    quantity = qty,
                                    lowThreshold = t,
                                    unitPrice = p
                                )
                            )

                            // Reset form
                            feederName = ""
                            feederSize = "Medium"
                            feederQty = ""
                            feederThresh = ""
                            feederPrice = ""
                            showAddFeeder = false
                        }
                    }
                ) {
                    Text("Register Stock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFeeder = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FeederInventoryCard(
    feeder: FeederStock,
    currency: String,
    onRestock: (Int) -> Unit,
    onDelete: () -> Unit
) {
    val isLow = feeder.quantity <= feeder.lowThreshold
    val levelFraction = when {
        feeder.quantity > 100 -> 1.0f
        else -> feeder.quantity / 100.0f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feeder_stock_item_${feeder.name.lowercase().replace(" ", "_")}")
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = feeder.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(text = feeder.size, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold))
                        }
                    }
                    Text(text = "Unit Cost: $currency${feeder.unitPrice}  •  Low Alert at: ${feeder.lowThreshold}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                // Delete button
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove Feeder", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stock progress indicator bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { levelFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(CircleShape),
                    color = if (isLow) Color.Red else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "${feeder.quantity} Left",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                    color = if (isLow) Color.Red else MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Restocks buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onRestock(10) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp).testTag("restock_10_btn")
                    ) {
                        Text(text = "+10 Stock", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                    }

                    Button(
                        onClick = { onRestock(50) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(text = "+50 Stock", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
