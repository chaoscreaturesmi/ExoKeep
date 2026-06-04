package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExoticPet
import com.example.data.FeederStock
import com.example.ui.SnekUpViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardTab(
    viewModel: SnekUpViewModel,
    pets: List<ExoticPet>,
    feeders: List<FeederStock>,
    onNavigateToTab: (Int) -> Unit,
    onSelectPet: (ExoticPet) -> Unit,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.allLogs.collectAsState()
    val subTier by viewModel.subscriptionTier.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()

    // Determine low feeders
    val lowFeeders = feeders.filter { it.quantity <= it.lowThreshold }

    // Compile "Today's Tasks" items dynamically
    val now = System.currentTimeMillis()
    val dayMillis = 24 * 60 * 60 * 1000L

    val todayTasks = remember(pets, logs, now) {
        val tasksList = mutableListOf<ReptileTask>()
        for (pet in pets) {
            // 1. Feeding Task Check
            val lastFed = pet.lastFedTime ?: 0L
            val feedingDeadline = lastFed + (pet.scheduledFeedingIntervalDays * dayMillis)
            if (now >= feedingDeadline) {
                tasksList.add(ReptileTask(pet, "Feeding", "Due for nutrition. Food: Size-appropriate prey."))
            }

            // 2. Water Change Task Check
            val waterInterval = pet.scheduledWaterIntervalDays * dayMillis
            val lastWaterChange = logs.firstOrNull { it.petId == pet.id && it.type == "Water Change" }?.timestamp ?: 0L
            val waterDeadline = lastWaterChange + waterInterval
            if (now >= waterDeadline) {
                tasksList.add(ReptileTask(pet, "Water Change", "Refresh container & clean bio-slime."))
            }

            // 3. Substrate Clean Task Check
            val cleanInterval = pet.scheduledCleanIntervalDays * dayMillis
            val lastClean = logs.firstOrNull { it.petId == pet.id && it.type == "Substrate" }?.timestamp ?: 0L
            val cleanDeadline = lastClean + cleanInterval
            if (now >= cleanDeadline) {
                tasksList.add(ReptileTask(pet, "Substrate", "Spot clean layout or refresh coco fiber."))
            }
        }
        tasksList
    }

    // Interactive state for logging weight or feeding from task directly
    var loggingTaskTask by remember { mutableStateOf<ReptileTask?>(null) }
    var taskLogNotes by remember { mutableStateOf("") }
    var taskNumericValue by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and tier indicator card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF00E676).copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(this.size.width, 0f),
                                radius = this.size.width * 1.2f
                            )
                            drawRect(brush)
                        }
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ExoKeep Exotics Hub",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Badge(
                                containerColor = when (subTier) {
                                    "Adult" -> MaterialTheme.colorScheme.tertiary
                                    "Juvenile" -> MaterialTheme.colorScheme.secondary
                                    else -> Color.DarkGray
                                },
                                contentColor = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = subTier.uppercase(),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Professional biometrics tracking, health schedules, and genetic calculations for breeders and exotic pet parents.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Stats card flow
        item {
            Column {
                Text(
                    text = "Collection Summary",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 2
                ) {
                    StatCard(
                        title = "Specimens",
                        value = pets.size.toString(),
                        subtitle = "Total in care",
                        icon = Icons.Default.Pets,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(1) } // Go to collection
                    )

                    StatCard(
                        title = "Favorite",
                        value = pets.count { it.isFavorite }.toString(),
                        subtitle = "High focus",
                        icon = Icons.Default.Favorite,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(1) }
                    )

                    StatCard(
                        title = "Quarantined",
                        value = pets.count { it.isQuarantined }.toString(),
                        subtitle = "Isolation check",
                        icon = Icons.Default.HealthAndSafety,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(1) }
                    )

                    StatCard(
                        title = "Low Feeders",
                        value = lowFeeders.size.toString(),
                        subtitle = "Stock warning",
                        icon = Icons.Default.Inventory2,
                        color = if (lowFeeders.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateToTab(3) } // Go to feeders
                    )
                }
            }
        }

        // Low stock alerts banner
        if (lowFeeders.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_low_stock_banner")
                        .clickable { onNavigateToTab(3) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(16.dp),
                    border = CardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.error, CircleShape)
                                .size(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Critical Feeder Stock Alert!",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "${lowFeeders.size} feeder types are below safety threshold levels. Tap to view and restock.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Today's Tasks Component
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Activity Tasks",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Badge(
                    containerColor = if (todayTasks.isNotEmpty()) MaterialTheme.colorScheme.primary else Color.Gray,
                    contentColor = Color.White
                ) {
                    Text(
                        text = "${todayTasks.size} DUE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }
        }

        if (todayTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "All caught up for today!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nice job! Your exotic collection has been completely tended to.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(todayTasks) { task ->
                TaskRowItem(
                    task = task,
                    onLogClick = { loggingTaskTask = task },
                    onCardClick = { onSelectPet(task.pet); onNavigateToTab(1) } // Open Pet profile
                )
            }
        }
    }

    // Dialog for Logging Task Accomplishment
    if (loggingTaskTask != null) {
        val task = loggingTaskTask!!
        AlertDialog(
            onDismissRequest = { loggingTaskTask = null },
            title = {
                Text(
                    text = "Log ${task.type} for ${task.pet.name}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Marking this task complete will automatically log an activity entry and reschedule the event.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = taskLogNotes,
                        onValueChange = { taskLogNotes = it },
                        label = { Text("Log Notes / Details") },
                        placeholder = { Text(if (task.type == "Feeding") "e.g., Frozen-thawed Pinkie Mouse" else "Spot cleaned and refreshed") },
                        modifier = Modifier.fillMaxWidth().testTag("task_log_notes")
                    )

                    if (task.type == "Feeding" || task.type == "Weight") {
                        OutlinedTextField(
                            value = taskNumericValue,
                            onValueChange = { taskNumericValue = it },
                            label = { Text("Weight (Optional $currency / g)") },
                            placeholder = { Text("e.g. 150") },
                            modifier = Modifier.fillMaxWidth().testTag("task_log_weight")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val numVal = taskNumericValue.toDoubleOrNull()
                        viewModel.logActivity(
                            petId = task.pet.id,
                            type = task.type,
                            notes = taskLogNotes.ifEmpty { "Logged core task: ${task.type}" },
                            auxiliaryValue = numVal
                        )
                        taskLogNotes = ""
                        taskNumericValue = ""
                        loggingTaskTask = null
                    }
                ) {
                    Text("Confirm Complete")
                }
            },
            dismissButton = {
                TextButton(onClick = { loggingTaskTask = null; taskLogNotes = ""; taskNumericValue = "" }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(115.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .background(color.copy(alpha = 0.15f), CircleShape)
                        .size(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun TaskRowItem(
    task: ReptileTask,
    onLogClick: () -> Unit,
    onCardClick: () -> Unit
) {
    val themeColor = when (task.type) {
        "Feeding" -> MaterialTheme.colorScheme.primary
        "Water Change" -> Color(0xFF1E88E5)
        else -> MaterialTheme.colorScheme.tertiary
    }

    val taskIcon = when (task.type) {
        "Feeding" -> Icons.Default.Restaurant
        "Water Change" -> Icons.Default.WaterDrop
        else -> Icons.Default.Layers
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.pet.name}_${task.type.lowercase().replace(" ", "_")}")
            .clickable { onCardClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(themeColor.copy(alpha = 0.15f), CircleShape)
                    .size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = taskIcon,
                    contentDescription = null,
                    tint = themeColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = task.pet.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${task.pet.species})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${task.type.uppercase()}: ${task.instruction}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            IconButton(
                onClick = onLogClick,
                modifier = Modifier
                    .background(themeColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .size(36.dp)
                    .testTag("task_complete_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Log task complete",
                    tint = themeColor
                )
            }
        }
    }
}

@Composable
fun CardBorder() = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    color = MaterialTheme.colorScheme.outlineVariant
)

data class ReptileTask(
    val pet: ExoticPet,
    val type: String,
    val instruction: String
)
