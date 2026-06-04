package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SnekUpViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsTab(
    viewModel: SnekUpViewModel,
    modifier: Modifier = Modifier
) {
    val subTier by viewModel.subscriptionTier.collectAsState()
    val measurementUnit by viewModel.measurementUnit.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    val limitThresh by viewModel.globalLowFeederThreshold.collectAsState()

    var showUpgradeSuccess by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Header
        item {
            Column {
                Text(
                    text = "Account Plan & Biometrics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = "Configure app parameters, plans, and enjoy fun reptile trivia content.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }

        // Section: Subscriptions Plan Setup
        item {
            Text(
                text = "My Subscription Options",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Current Active Plan", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ) {
                            Text(
                                text = subTier.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Subscription tiers cards side by side / flowing
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SubscriptionPlanRow(
                            name = "Hatchling [Free]",
                            price = "Free for life",
                            limits = "Manage up to 1 snake profile • Basic genetics",
                            isActive = subTier == "Hatchling",
                            onSelect = {
                                viewModel.setSubscriptionTier("Hatchling")
                                showUpgradeSuccess = "Hatchling Plan Activated"
                            }
                        )

                        SubscriptionPlanRow(
                            name = "Juvenile Plan",
                            price = "£4.99/mo  •  £49.99/yr",
                            limits = "Manage up to 50 snake profiles • Unlimited Genetics & Reports • Double moths Free on annual billing!",
                            isActive = subTier == "Juvenile",
                            onSelect = {
                                viewModel.setSubscriptionTier("Juvenile")
                                showUpgradeSuccess = "Successfully Subscribed to Juvenile Tier! All 50-specimen capabilities unlocked."
                            }
                        )

                        SubscriptionPlanRow(
                            name = "Adult Plan",
                            price = "£9.99/mo  •  £99.99/yr",
                            limits = "Manage UNLIMITED exotic pet profiles • Unlimited genetics • Priority support • Double months Free on annual billing!",
                            isActive = subTier == "Adult",
                            onSelect = {
                                viewModel.setSubscriptionTier("Adult")
                                showUpgradeSuccess = "Successfully Subscribed to Adult PRO Tier! All unlimited exotics database capabilities unlocked."
                            }
                        )
                    }
                }
            }
        }

        // Section: Production Setup Guide
        item {
            Text(
                text = "Billing Production Guide",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "To deploy real-money billing in ExoKeep, integrate one of the standard SDK solutions outlined below:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    // Option A: RevenueCat wrapper
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f), CircleShape)
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Solution A: RevenueCat SDK (Recommended)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "1. Sign up on revenuecat.com and create an Android project application.\n" +
                                       "2. Add active subscription entitlement identifiers corresponding to Google Play products (e.g. 'hatchling_free', 'juvenile_499', 'adult_999').\n" +
                                       "3. Import target package 'com.revenuecat.purchases:purchases' in build.gradle.kts.\n" +
                                       "4. Call Purchases.configure(context, \"apiKey\") inside MainActivity.\n" +
                                       "5. Listen to CustomerInfo changes dynamically to update user plan capabilities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Option B: Native Google Play Billing
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Shop, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Solution B: Native Play Billing Library", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "1. Register subscription products inside Google Play Console.\n" +
                                       "2. Import native dependency 'com.android.billingclient:billing-ktx:6.1.0'.\n" +
                                       "3. Instantiate a BillingClient, query user purchases using queryPurchasesAsync(), launch standard buy/checkout flows, and call acknowledgePurchase() for successful validation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Option C: Stripe webhooks
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), CircleShape)
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.CreditCard, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Solution C: Stripe Mobile Payments", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "1. Set up a secure server listener responding to Stripe webhooks (e.g. invoice.paid, customer.subscription.deleted).\n" +
                                       "2. Import Stripe Android SDK 'com.stripe:stripe-android:20.37.1'.\n" +
                                       "3. Trigger Stripe PaymentSheet on click, receive client payment intents, and coordinate local ExoKeep profile states with backend SQLite databases.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Section: System Configuration Settings
        item {
            Text(
                text = "Biometric Preferences",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Measurement unit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Measurement Standard", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "Metric (g, cm) vs Imperial (oz, inches)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(2.dp)
                        ) {
                            listOf("Metric", "Imperial").forEach { unit ->
                                val isSel = measurementUnit == unit
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { viewModel.setMeasurementUnit(unit) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = unit,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Currency Symbol
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Local Currency Symbol", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "Used for bulk calculations & prices", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("£", "$", "€").forEach { symb ->
                                val isSel = currency == symb
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { viewModel.setCurrencySymbol(symb) }
                                        .size(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = symb,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                        color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Factory Reset Data Seeding button
                    Button(
                        onClick = { viewModel.resetToFactoryData() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Reset DB & Reseed Sample Data", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        // Section: Fun content of Exotic enthusiasts
        item {
            Text(
                text = "Reptile Enthusiast Corner",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Fact 2: Fun reptile fact
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape).size(36.dp), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(text = "Sensory Biometrics", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                            Text(text = "Snakes do not have external ears or eyelids. They utilize their flickering tongue to catch scent particles in the air, matching them into the 'Jacobson's organ' at the roof of their mouth to sense environment biometrics!", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f))

                    // Fact 3: Famous quote
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "\"Even a tiny cute gecko sheds its cells to survive and grow more beautiful.\"",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "- Exotic Husbandry Proverb",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f))

                    // Fact 4: Featured Meme layout
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "FEATURED MEME OF THE MONTH", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black))
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black)
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "ME: *Mistakes my finger for a juicy Dubia Roach*",
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "MY GECKO: \"Target acquired. Initiate absolute leap of faith!\"",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "[ Cute, harmless nibbles ensue ]",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUpgradeSuccess != null) {
        AlertDialog(
            onDismissRequest = { showUpgradeSuccess = null },
            icon = { Icon(imageVector = Icons.Default.MilitaryTech, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) },
            title = { Text(text = "Subscription Updated!") },
            text = { Text(text = showUpgradeSuccess ?: "") },
            confirmButton = {
                Button(onClick = { showUpgradeSuccess = null }) {
                    Text("Awesome")
                }
            }
        )
    }
}

@Composable
fun SubscriptionPlanRow(
    name: String,
    price: String,
    limits: String,
    isActive: Boolean,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            .border(
                1.dp,
                if (isActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .clickable { onSelect() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isActive,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = price, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.secondary)
                Text(text = limits, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}
