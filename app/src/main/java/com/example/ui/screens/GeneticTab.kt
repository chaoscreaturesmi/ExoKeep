package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SnekUpViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneticTab(
    viewModel: SnekUpViewModel,
    modifier: Modifier = Modifier
) {
    val subTier by viewModel.subscriptionTier.collectAsState()

    var selectedSpecies by remember { mutableStateOf("Ball Python") }

    // Selected genes state
    val speciesGenes = remember(selectedSpecies) {
        GeneticCalculator.getGenesForSpecies(selectedSpecies)
    }

    // Maps keeping key -> state (NONE, HET, HOMO)
    val maleGenotype = remember(selectedSpecies) {
        mutableStateMapOf<String, ParentGenotype.GeneState>().apply {
            speciesGenes.forEach { this[it.key] = ParentGenotype.GeneState.NONE }
        }
    }
    val femaleGenotype = remember(selectedSpecies) {
        mutableStateMapOf<String, ParentGenotype.GeneState>().apply {
            speciesGenes.forEach { this[it.key] = ParentGenotype.GeneState.NONE }
        }
    }

    // Compute outcomes live!
    val outcomes = remember(selectedSpecies, maleGenotype.values, femaleGenotype.values) {
        val maleList = maleGenotype.map { ParentGenotype(it.key, it.value) }
        val femaleList = femaleGenotype.map { ParentGenotype(it.key, it.value) }
        GeneticCalculator.calculateBreeding(selectedSpecies, maleList, femaleList)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("genetics_calculator_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Header
        item {
            Column {
                Text(
                    text = "Mendelian Breeding Matrices",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                )
                Text(
                    text = "Predict morph probabilities, genotypes, and congenital health risk factors.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }

        // Species template selector chip row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GeneticCalculator.supportedSpecies.forEach { species ->
                        val isSel = selectedSpecies == species
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { selectedSpecies = species }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = species,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Parent selectors header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.background(Color(0xFFE3F2FD), CircleShape).size(20.dp), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Male, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "SIRE GENOTYPE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.Gray)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.background(Color(0xFFFCE4EC), CircleShape).size(20.dp), contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Female, contentDescription = null, tint = Color(0xFFC2185B), modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "DAM GENOTYPE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.Gray)
                    }
                }
            }
        }

        // List genes selector items
        items(speciesGenes) { gene ->
            GeneticGeneSelectorRow(
                gene = gene,
                maleState = maleGenotype[gene.key] ?: ParentGenotype.GeneState.NONE,
                onMaleStateChanged = { maleGenotype[gene.key] = it },
                femaleState = femaleGenotype[gene.key] ?: ParentGenotype.GeneState.NONE,
                onFemaleStateChanged = { femaleGenotype[gene.key] = it }
            )
        }

        // Subscription limitation locks on advanced pairing lists
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Possible Offspring Outcomes",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Badge(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White) {
                    Text(text = "${outcomes.size} COMBOS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 4.dp))
                }
            }
        }

        if (subTier == "Hatchling" && outcomes.size > 2) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("unlimited_genetics_lock"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hatchling Plan Limit Triggered",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Free tier supports up to 2 possible outcome outcomes. Upgrade for unlimited probabilities and complex multi-gene pairing forecasts!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { /* Just close or prompt upgrade */ },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "Upgrade Genetic Limits", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            items(outcomes.take(2)) { outcome ->
                GeneticOutcomeCard(outcome = outcome)
            }
        } else {
            items(outcomes) { outcome ->
                GeneticOutcomeCard(outcome = outcome)
            }
        }
    }
}

@Composable
fun GeneticGeneSelectorRow(
    gene: GeneticGene,
    maleState: ParentGenotype.GeneState,
    onMaleStateChanged: (ParentGenotype.GeneState) -> Unit,
    femaleState: ParentGenotype.GeneState,
    onFemaleStateChanged: (ParentGenotype.GeneState) -> Unit
) {
    val inheritanceColor = when (gene.inheritance) {
        InheritanceType.DOMINANT -> Color(0xFFE91E63)
        InheritanceType.CO_DOMINANT -> Color(0xFF00E676)
        InheritanceType.RECESSIVE -> Color(0xFF29B6F6)
        InheritanceType.INCOMPLETE_DOMINANT -> Color(0xFFFFA726)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Gene Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = gene.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
                Box(
                    modifier = Modifier
                        .background(inheritanceColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = gene.inheritance.name.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = inheritanceColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Selection buttons side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sire selection
                Column(modifier = Modifier.weight(1f)) {
                    TripletToggleSelector(
                        selectedState = maleState,
                        onStateSelected = onMaleStateChanged,
                        activeColor = Color(0xFF1565C0)
                    )
                }
                // Dam selection
                Column(modifier = Modifier.weight(1f)) {
                    TripletToggleSelector(
                        selectedState = femaleState,
                        onStateSelected = onFemaleStateChanged,
                        activeColor = Color(0xFFC2185B)
                    )
                }
            }
        }
    }
}

@Composable
fun TripletToggleSelector(
    selectedState: ParentGenotype.GeneState,
    onStateSelected: (ParentGenotype.GeneState) -> Unit,
    activeColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(2.dp)
    ) {
        listOf(
            ParentGenotype.GeneState.NONE,
            ParentGenotype.GeneState.HET,
            ParentGenotype.GeneState.HOMO
        ).forEach { state ->
            val isSelected = selectedState == state
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .clickable { onStateSelected(state) }
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GeneticOutcomeCard(outcome: BreedingOutcome) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("genetic_outcome_${outcome.morphName.lowercase().replace(" ", "_").replace("(", "").replace(")", "").replace("%", "")}")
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
                    Text(
                        text = outcome.morphName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Genotypes: " + outcome.genotypes.joinToString(", ") { "${it.geneKey.uppercase()}(${it.state.name})" }.ifEmpty { "WILD TYPE" },
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = Color.Gray
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = String.format("%.2f%%", outcome.probabilityPercent),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = outcome.probabilityFraction,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.Gray
                    )
                }
            }

            // Congenital Warnings
            if (outcome.isNonViableLethal && outcome.lethalWarning != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .border(1.dp, Color.Red.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Cancel, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    Text(
                        text = outcome.lethalWarning,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.Red
                    )
                }
            }

            if (outcome.hasNeurologicalRisk && outcome.neurologicalRiskWarning != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    Text(
                        text = outcome.neurologicalRiskWarning,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}
