package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SnekUpViewModel
import com.example.ui.components.ExoticGrowthChart
import com.example.ui.components.EnclosureLabelComponent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollectionTab(
    viewModel: SnekUpViewModel,
    pets: List<ExoticPet>,
    selectedPetState: MutableState<ExoticPet?>,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allLogs by viewModel.allLogs.collectAsState()
    val subTier by viewModel.subscriptionTier.collectAsState()
    val unit by viewModel.measurementUnit.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") } // All, Snake, Gecko, Other

    // Add pet form visibility
    var showAddForm by remember { mutableStateOf(false) }
    var showUpgradeBlockAlert by remember { mutableStateOf(false) }

    // Form fields
    var formName by remember { mutableStateOf("") }
    var formSpecies by remember { mutableStateOf("Ball Python") }
    var customSpeciesMode by remember { mutableStateOf(false) }
    var formCustomSpecies by remember { mutableStateOf("") }
    var formMorph by remember { mutableStateOf("") }
    var formGender by remember { mutableStateOf("Male") }
    var formWeight by remember { mutableStateOf("") }
    var formLength by remember { mutableStateOf("") }
    var formImageUri by remember { mutableStateOf("") }
    var formNotes by remember { mutableStateOf("") }
    var formIsQuarantine by remember { mutableStateOf(false) }
    var formFeedDays by remember { mutableStateOf("7") }

    val standardSpeciesList = listOf(
        "Ball Python", "Blood Python", "Reticulated Python", "Burmese Python",
        "Leopard Gecko", "Bearded Dragon", "Crested Gecko", "Jumping Spider",
        "Boa Constrictor", "Chilean Rose Tarantula", "Dairy Cow Isopod"
    )

    // Filter pets
    val filteredPets = remember(pets, searchQuery, selectedCategory) {
        pets.filter { pet ->
            val matchQuery = pet.name.contains(searchQuery, ignoreCase = true) ||
                    pet.species.contains(searchQuery, ignoreCase = true) ||
                    pet.notes.contains(searchQuery, ignoreCase = true)

            val matchCategory = when (selectedCategory) {
                "Snake" -> pet.species.contains("python", ignoreCase = true) || pet.species.contains("boa", ignoreCase = true)
                "Gecko" -> pet.species.contains("gecko", ignoreCase = true)
                "Other" -> !pet.species.contains("python", ignoreCase = true) && !pet.species.contains("boa", ignoreCase = true) && !pet.species.contains("gecko", ignoreCase = true)
                else -> true
            }

            matchQuery && matchCategory
        }
    }

    val selectedPet = selectedPetState.value

    AnimatedContent(targetState = selectedPet != null, label = "ScreenTransition") { isDetailActive ->
        if (isDetailActive && selectedPet != null) {
            // SPECIMEN PROFILE VIEW SCREEN
            val pet = pets.find { it.id == selectedPet.id } ?: selectedPet // keep reactive sync
            val petLogs = allLogs.filter { it.petId == pet.id }

            // Care Report State
            var careGuideText by remember { mutableStateOf<String?>(null) }
            var isGeneratingCareGuide by remember { mutableStateOf(false) }

            // Simulated Quick Log Quick Actions Overlay Screen
            var showQuickLogOverlay by remember { mutableStateOf(false) }
            var logActionType by remember { mutableStateOf("Feeding") }
            var logActionNotes by remember { mutableStateOf("") }
            var logActionValue by remember { mutableStateOf("") }

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .testTag("pet_detail_screen"),
                contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Profile back arrow heading
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { selectedPetState.value = null; careGuideText = null }) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back", tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = "${pet.name}'s Profile",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black)
                        )
                        IconButton(onClick = { viewModel.toggleFavorite(pet) }) {
                            Icon(
                                imageVector = if (pet.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (pet.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Main metadata card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            if (!pet.imageUri.isNullOrEmpty()) {
                                coil.compose.AsyncImage(
                                    model = pet.imageUri,
                                    contentDescription = "Specimen Profile Banner",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = pet.species.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Black),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = pet.name,
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                                        )
                                        if (pet.morph.isNotEmpty()) {
                                            Text(
                                                text = "Morph: ${pet.morph}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (pet.isQuarantined) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (pet.isQuarantined) "QUARANTINED" else "HEALTH CLEAR",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (pet.isQuarantined) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InfoPill(label = "Gender", value = pet.gender, icon = Icons.Default.Wc, modifier = Modifier.weight(1f))
                                InfoPill(label = "Weight", value = "${pet.weightGrams}g", icon = Icons.Default.Scale, modifier = Modifier.weight(1f))
                                InfoPill(label = "Length", value = "${pet.lengthInches}\"", icon = Icons.Default.Straighten, modifier = Modifier.weight(1f))
                            }

                            if (pet.notes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "Specimen Notes", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = pet.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

                // Growth Canvas Chart Plotting
                item {
                    ExoticGrowthChart(weightLogs = petLogs, modifier = Modifier.fillMaxWidth(), unit = if (unit == "Metric") "g" else "oz")
                }

                // Quick Activity Scan Logger block
                item {
                    Column {
                        Text(
                            text = "Quick Logging Panel",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickLogActionBtn(text = "Fed Meal", icon = Icons.Default.Restaurant, onClick = { logActionType = "Feeding"; showQuickLogOverlay = true }, modifier = Modifier.weight(1f))
                            QuickLogActionBtn(text = "Weighed", icon = Icons.Default.Scale, onClick = { logActionType = "Weight"; showQuickLogOverlay = true }, modifier = Modifier.weight(1f))
                            QuickLogActionBtn(text = "Shed", icon = Icons.Default.Layers, onClick = { logActionType = "Shed"; showQuickLogOverlay = true }, modifier = Modifier.weight(1f))
                            QuickLogActionBtn(text = "Interact", icon = Icons.Default.WavingHand, onClick = { logActionType = "Handling"; showQuickLogOverlay = true }, modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Printable QR Husbandry Label Module
                item {
                    Column {
                        Text(
                            text = "Generated Enclosure Tag",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        EnclosureLabelComponent(pet = pet, onSimulateScan = {
                            logActionType = "Feeding"
                            showQuickLogOverlay = true
                        })
                    }
                }

                // Species care guidelines & Consult Gemini AI care advisement reports
                item {
                    val staticCare = CareDatabase.getForSpecies(pet.species)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "CARE SHEET SPECIFICATION", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(
                                        text = "${staticCare.speciesName} Requirements",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = staticCare.scientificName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Serif),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (subTier == "Hatchling" && petLogs.size > 1) {
                                            // Free limits excessive AI care generation query
                                            careGuideText = "Care Report Limit: Hatchling free accounts only support static husbandry sheets. Please upgrade ExoKeep to Juvenile or Adult subscription to unlock unlimited custom Gemini AI Care Reports!"
                                        } else {
                                            isGeneratingCareGuide = true
                                            coroutineScope.launch {
                                                careGuideText = GeminiClient.fetchExoticCareGuide(pet.species, pet.name)
                                                isGeneratingCareGuide = false
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    if (isGeneratingCareGuide) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Consult AI", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Care requirements grids
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "DAY TEMPS", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(text = staticCare.tempDay, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "HUMIDITY RANGE", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text(text = "${staticCare.humidityMinimum}% - ${staticCare.humidityMaximum}%", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "CONSERVATION STATUS (IUCN)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(text = staticCare.iucnClassification, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary)

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "BACKGROUND INFO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Text(text = staticCare.backgroundInfo, style = MaterialTheme.typography.bodySmall)

                            // Animated AI advice block
                            AnimatedVisibility(
                                visible = careGuideText != null,
                                enter = fadeIn() + expandVertically()
                            ) {
                                Column {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Gemini AI Custom Biometric Insights", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = careGuideText ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                                            .padding(12.dp)
                                            .fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Historic Activity Log list feed
                item {
                    Text(
                        text = "Husbandry Activity Feed Logs",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (petLogs.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No recorded logs for this specimen.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                } else {
                    items(petLogs) { log ->
                        ActivityLogFeedRow(log = log, onDelete = { viewModel.deleteLog(log) })
                    }
                }

                // Danger delete button
                item {
                    Button(
                        onClick = {
                            viewModel.deletePet(pet)
                            selectedPetState.value = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Remove Pet Profile")
                    }
                }
            }

            // Quick Scan Logging Modal Dialog Overlay
            if (showQuickLogOverlay) {
                AlertDialog(
                    onDismissRequest = { showQuickLogOverlay = false },
                    title = { Text(text = "Enclosure Activity Scan: $logActionType") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(text = "Adding direct activity check-in parameters for ${pet.name}.")
                            OutlinedTextField(
                                value = logActionNotes,
                                onValueChange = { logActionNotes = it },
                                label = { Text("Log notes / context") },
                                placeholder = { Text("e.g. Fed standard prey / clean water") },
                                modifier = Modifier.fillMaxWidth().testTag("scan_log_notes")
                            )

                            if (logActionType == "Weight") {
                                OutlinedTextField(
                                    value = logActionValue,
                                    onValueChange = { logActionValue = it },
                                    label = { Text("Numeric Weight Value ($unit / g)") },
                                    placeholder = { Text("e.g. 35") },
                                    modifier = Modifier.fillMaxWidth().testTag("scan_log_weight")
                                )
                            } else if (logActionType == "Handling") {
                                OutlinedTextField(
                                    value = logActionValue,
                                    onValueChange = { logActionValue = it },
                                    label = { Text("Duration (Minutes Managed)") },
                                    placeholder = { Text("e.g. 15") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val num = logActionValue.toDoubleOrNull()
                                viewModel.logActivity(
                                    petId = pet.id,
                                    type = logActionType,
                                    notes = logActionNotes.ifEmpty { "Quick log: $logActionType" },
                                    auxiliaryValue = num
                                )
                                logActionNotes = ""
                                logActionValue = ""
                                showQuickLogOverlay = false
                            }
                        ) {
                            Text("Record Entry")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showQuickLogOverlay = false; logActionNotes = ""; logActionValue = "" }) {
                            Text("Discard")
                        }
                    }
                )
            }

        } else {
            // COMPREHENSIVE MAIN EXOTICS LIST WITH SEARCH/FILTER
            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Column {
                            Text(
                                text = "Specimens Catalog",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                text = "Manage your active individual holdings, health charts, and logs.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                        }
                    }

                    // Search component
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search by name, species or notes") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_field_exotics"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Filter chips row
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("All", "Snake", "Gecko", "Other").forEach { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category },
                                    label = { Text(category) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }

                    // Collection elements list
                    if (filteredPets.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(text = "No compatible specimens found.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                                }
                            }
                        }
                    } else {
                        items(filteredPets) { pet ->
                            CollectionRowCard(
                                pet = pet,
                                onClick = { selectedPetState.value = pet },
                                onFavoriteToggle = { viewModel.toggleFavorite(pet) }
                            )
                        }
                    }
                }

                // Add FAB Float button
                FloatingActionButton(
                    onClick = {
                        // Plan tier check: Hatchling limits to 1 snake profile
                        if (subTier == "Hatchling" && pets.size >= 1) {
                            // Show Upgrade warning dialog
                            showAddForm = false
                            showUpgradeBlockAlert = true
                        } else {
                            showAddForm = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(24.dp)
                        .testTag("add_pet_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add new Specimen")
                }
            }
        }
    }

    if (showUpgradeBlockAlert) {
// User profile limit warning
        AlertDialog(
            onDismissRequest = { showUpgradeBlockAlert = false },
            title = { Text("ExoKeep Pricing Limitation") },
            text = {
                Text("Hatchling Free Tier allows managing exactly 1 exotic specimen profile. Upgrade to ExoKeep Juvenile (£4.99/mo, 50 specimens limits) or ExoKeep Adult (£9.99/mo, unlimited specimens limits) to add this beautiful specimen!")
            },
            confirmButton = {
                Button(onClick = { showUpgradeBlockAlert = false }) {
                    Text("I understand")
                }
            }
        )
    }

    // Modal Sheet Add Specimen Form Dialog
    if (showAddForm) {
        AlertDialog(
            onDismissRequest = { showAddForm = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Add Specimen Profile", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = formName,
                            onValueChange = { formName = it },
                            label = { Text("Pet Name") },
                            placeholder = { Text("e.g. Monty") },
                            modifier = Modifier.fillMaxWidth().testTag("add_pet_name")
                        )
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Custom Species specimen?", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Switch(checked = customSpeciesMode, onCheckedChange = { customSpeciesMode = it })
                        }
                    }

                    item {
                        if (customSpeciesMode) {
                            OutlinedTextField(
                                value = formCustomSpecies,
                                onValueChange = { formCustomSpecies = it },
                                label = { Text("Custom Species Name") },
                                placeholder = { Text("e.g. Tarantula Grammostola") },
                                modifier = Modifier.fillMaxWidth().testTag("add_pet_custom_species")
                            )
                        } else {
                            // Standard dropdown simulation
                            Column {
                                Text(text = "Select Species Template", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    standardSpeciesList.forEach { s ->
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (formSpecies == s) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (formSpecies == s) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable { formSpecies = s }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = s,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = if (formSpecies == s) FontWeight.Bold else FontWeight.Normal),
                                                color = if (formSpecies == s) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = formMorph,
                            onValueChange = { formMorph = it },
                            label = { Text("Morph / Genetics (Sequence)") },
                            placeholder = { Text("e.g. Banana Pastel / Hypo Trans / Flame") },
                            modifier = Modifier.fillMaxWidth().testTag("add_pet_morph")
                        )
                    }

                    item {
                        Column {
                            Text(text = "Gender", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                listOf("Male", "Female", "Unknown").forEach { g ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { formGender = g }
                                    ) {
                                        RadioButton(selected = formGender == g, onClick = { formGender = g })
                                        Text(text = g, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = formWeight,
                            onValueChange = { formWeight = it },
                            label = { Text("Current Weight ($unit / g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("e.g. 150") },
                            modifier = Modifier.fillMaxWidth().testTag("add_pet_weight")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = formLength,
                            onValueChange = { formLength = it },
                            label = { Text("Current Length (Inches/cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("e.g. 12") },
                            modifier = Modifier.fillMaxWidth().testTag("add_pet_length")
                        )
                    }

                    item {
                        Column {
                            OutlinedTextField(
                                value = formImageUri,
                                onValueChange = { formImageUri = it },
                                label = { Text("Specimen Photo Link / URL") },
                                placeholder = { Text("https://example.com/photo.jpg") },
                                modifier = Modifier.fillMaxWidth().testTag("add_pet_image_uri")
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Or tap to pick a gorgeous ExoKeep preset photo:", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val presets = listOf(
                                    "Ball Python" to "https://images.unsplash.com/photo-1531380902516-ac7f61b9a27a?w=400",
                                    "Leopard Gecko" to "https://images.unsplash.com/photo-1504450758481-7338eba7524a?w=400",
                                    "Crested Gecko" to "https://images.unsplash.com/photo-1629812456605-4a044aa38fbc?w=400",
                                    "Bearded Dragon" to "https://images.unsplash.com/photo-1589656966895-2f33e7653819?w=400",
                                    "Spider" to "https://images.unsplash.com/photo-1574158622643-69d34d72650a?w=400",
                                    "Blood Python" to "https://images.unsplash.com/photo-1619623862211-1279a073e52e?w=400",
                                    "Burmese Python" to "https://images.unsplash.com/photo-1545671913-b89ac1b4ac10?w=400"
                                )
                                presets.forEach { (name, url) ->
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                width = if (formImageUri == url) 2.dp else 1.dp,
                                                color = if (formImageUri == url) MaterialTheme.colorScheme.primary else Color.LightGray,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { formImageUri = url }
                                    ) {
                                        coil.compose.AsyncImage(
                                            model = url,
                                            contentDescription = name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .background(Color.Black.copy(alpha = 0.6f))
                                                .padding(vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = name,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = formFeedDays,
                            onValueChange = { formFeedDays = it },
                            label = { Text("Feeding Interval (Days)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("e.g. 7") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = formNotes,
                            onValueChange = { formNotes = it },
                            label = { Text("Husbandry observations / source") },
                            placeholder = { Text("Came from breeder, very active.") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Assign Quarantine Protocol?", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Switch(checked = formIsQuarantine, onCheckedChange = { formIsQuarantine = it })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formName.isNotEmpty()) {
                            val w = formWeight.toFloatOrNull() ?: 10f
                            val l = formLength.toFloatOrNull() ?: 5f
                            val f = formFeedDays.toIntOrNull() ?: 7
                            val spec = if (customSpeciesMode) formCustomSpecies.ifEmpty { "Other Specimen" } else formSpecies

                            viewModel.addPet(
                                ExoticPet(
                                    name = formName,
                                    species = spec,
                                    gender = formGender,
                                    birthDate = System.currentTimeMillis() - (100 * 24 * 60 * 60 * 1000L), // mock age 100 days
                                    weightGrams = w,
                                    lengthInches = l,
                                    notes = formNotes,
                                    morph = formMorph,
                                    imageUri = formImageUri.ifEmpty { null },
                                    isQuarantined = formIsQuarantine,
                                    scheduledFeedingIntervalDays = f
                                )
                            )
                            // Reset form
                            formName = ""
                            formCustomSpecies = ""
                            formMorph = ""
                            formWeight = ""
                            formLength = ""
                            formImageUri = ""
                            formNotes = ""
                            formIsQuarantine = false
                            formFeedDays = "7"
                            showAddForm = false
                        }
                    }
                ) {
                    Text("Save Specimen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddForm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun InfoPill(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = Color.Gray)
            Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun QuickLogActionBtn(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("quick_log_btn_${text.lowercase().replace(" ", "_")}")
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun CollectionRowCard(
    pet: ExoticPet,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("collection_item_${pet.name}")
            .clickable { onClick() }
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cutest customizable visual avatar slot with dynamic remote loading or icon fallback
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                if (!pet.imageUri.isNullOrEmpty()) {
                    coil.compose.AsyncImage(
                        model = pet.imageUri,
                        contentDescription = "Specimen Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = when {
                            pet.species.contains("python", ignoreCase = true) || pet.species.contains("boa", ignoreCase = true) -> Icons.Default.Cyclone
                            pet.species.contains("gecko", ignoreCase = true) || pet.species.contains("dragon", ignoreCase = true) -> Icons.Default.Pets
                            else -> Icons.Default.BugReport
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (pet.isQuarantined) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.background(Color.Red.copy(alpha = 0.15f), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                            Text(text = "Q", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.Bold))
                        }
                    }
                }
                Text(
                    text = if (pet.morph.isNotEmpty()) "${pet.species} (${pet.morph})" else pet.species,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Weight: ${pet.weightGrams}g  •  Length: ${pet.lengthInches}\"",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (pet.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite Toggle",
                    tint = if (pet.isFavorite) MaterialTheme.colorScheme.error else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ActivityLogFeedRow(
    log: ActivityLog,
    onDelete: () -> Unit
) {
    val dateStr = remember(log.timestamp) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(log.timestamp))
    }

    val icon = when (log.type) {
        "Feeding" -> Icons.Default.Restaurant
        "Weight" -> Icons.Default.Scale
        "Shed" -> Icons.Default.Layers
        "Medical" -> Icons.Default.LocalHospital
        "Handling" -> Icons.Default.WavingHand
        else -> Icons.Default.Check
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                    .size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = log.notes, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = log.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete log entry", tint = Color.LightGray, modifier = Modifier.size(16.dp))
            }
        }
    }
}
