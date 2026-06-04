package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExoticPet
import com.example.ui.SnekUpViewModel

@Composable
fun MainAppContainer(
    viewModel: SnekUpViewModel,
    modifier: Modifier = Modifier
) {
    // Collect stats and items safely to supply down to components
    val pets by viewModel.allPets.collectAsState()
    val feeders by viewModel.allFeeders.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Navigation controller for specific profiles
    val selectedPetState = remember { mutableStateOf<ExoticPet?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "EK",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Column {
                                Text(
                                    text = "EXOKEEP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                text = when (selectedTabIndex) {
                                        0 -> "Smart Home"
                                        1 -> "My Collection"
                                        2 -> "Husbandry & Genetics"
                                        3 -> "Feeder Stock"
                                        else -> "Preferences"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_navigation_bar"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                listOf(
                    NavigationTabItem("Home", Icons.Default.Dashboard, "home_tab_btn"),
                    NavigationTabItem("Collection", Icons.Default.Pets, "collection_tab_btn"),
                    NavigationTabItem("Wiki & Gen", Icons.Default.MenuBook, "wiki_tab_btn"),
                    NavigationTabItem("Feeders", Icons.Default.Inventory, "feeders_tab_btn"),
                    NavigationTabItem("Prefs", Icons.Default.Settings, "settings_tab_btn")
                ).forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                            // Reset profiles focus when switching tabs explicitly
                            if (index != 1 && index != 2) {
                                selectedPetState.value = null
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when (selectedTabIndex) {
                0 -> DashboardTab(
                    viewModel = viewModel,
                    pets = pets,
                    feeders = feeders,
                    onNavigateToTab = { index ->
                        // Map internal relative indices to absolute tab bar indices
                        selectedTabIndex = when (index) {
                            1 -> 1 // Collection
                            3 -> 3 // Feeders tab is now index 3
                            else -> index
                        }
                    },
                    onSelectPet = { pet ->
                        selectedPetState.value = pet
                        selectedTabIndex = 1 // Go to collection tab
                    }
                )
                1 -> CollectionTab(
                    viewModel = viewModel,
                    pets = pets,
                    selectedPetState = selectedPetState
                )
                2 -> WikiTab(
                    viewModel = viewModel,
                    onSelectPet = { pet ->
                        selectedPetState.value = pet
                        selectedTabIndex = 1 // Switch to Collection to see the detailed pet
                    }
                )
                3 -> FeedersTab(
                    viewModel = viewModel,
                    feeders = feeders
                )
                4 -> SettingsTab(
                    viewModel = viewModel
                )
            }
        }
    }
}

data class NavigationTabItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
