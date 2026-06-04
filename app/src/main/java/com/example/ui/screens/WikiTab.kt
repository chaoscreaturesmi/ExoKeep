package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ExoticPet
import com.example.ui.SnekUpViewModel

data class WikiSpecies(
    val name: String,
    val scientificName: String,
    val category: String, // "Snakes", "Geckos", "Dragons", "Invertebrates"
    val imageUrl: String,
    val tempDay: String,
    val tempNight: String,
    val humidity: String,
    val enclosure: String,
    val diet: String,
    val lifespan: String,
    val morphsList: List<String>,
    val description: String,
    val husbandryTips: List<String>
)

enum class WikiSubTab { GUIDE, GENETICS }

@Composable
fun WikiTab(
    viewModel: SnekUpViewModel,
    modifier: Modifier = Modifier,
    onSelectPet: (ExoticPet) -> Unit = {}
) {
    var activeSubTab by remember { mutableStateOf(WikiSubTab.GUIDE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("wiki_tab_container")
    ) {
        TabRow(
            selectedTabIndex = if (activeSubTab == WikiSubTab.GUIDE) 0 else 1,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) }
        ) {
            Tab(
                selected = activeSubTab == WikiSubTab.GUIDE,
                onClick = { activeSubTab = WikiSubTab.GUIDE },
                icon = { Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Species Guide", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
            Tab(
                selected = activeSubTab == WikiSubTab.GENETICS,
                onClick = { activeSubTab = WikiSubTab.GENETICS },
                icon = { Icon(imageVector = Icons.Default.Science, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Genetic Calculator", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                WikiSubTab.GUIDE -> {
                    WikiSpeciesGuideLayout(
                        viewModel = viewModel,
                        onSelectPet = onSelectPet
                    )
                }
                WikiSubTab.GENETICS -> {
                    GeneticTab(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WikiSpeciesGuideLayout(
    viewModel: SnekUpViewModel,
    modifier: Modifier = Modifier,
    onSelectPet: (ExoticPet) -> Unit = {}
) {
    val pets by viewModel.allPets.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedSpeciesName by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "Snakes", "Geckos", "Dragons / Others", "Spiders / Inverts")

    val speciesDatabase = remember {
        listOf(
            WikiSpecies(
                name = "Ball Python",
                scientificName = "Python regius",
                category = "Snakes",
                imageUrl = "https://images.unsplash.com/photo-1531380902516-ac7f61b9a27a?w=600",
                tempDay = "88°F - 92°F (Hot Spot) / 78°F - 80°F (Cool side)",
                tempNight = "75°F - 78°F (Ambient)",
                humidity = "55% - 65% (Boost to 75% during a shed loop)",
                enclosure = "40 Gallon breeder front-opening terrarium (Adults)",
                diet = "Frozen-thawed rodents (fuzzies, weaned rats depending on body weight)",
                lifespan = "20 - 30 Years in captivity",
                morphsList = listOf("Normal", "Banana", "Piebald", "Pastel", "Albino", "Spider", "Mojave", "Yellowbelly", "Clown"),
                description = "Extremely popular African python known for rolls of colored circles, docile demeanor, and its unique defense mechanism of curling tightly into a ball shape.",
                husbandryTips = listOf(
                    "Provide a warm hide and a cool hide to assist thermoregulation.",
                    "Always feed thawed rodents using dedicated feeding tongs.",
                    "Avoid overhead lights that lack thermostats as pythons have sensitive thermal pits."
                )
            ),
            WikiSpecies(
                name = "Blood Python",
                scientificName = "Python brongersmai",
                category = "Snakes",
                imageUrl = "https://images.unsplash.com/photo-1619623862211-1279a073e52e?w=600",
                tempDay = "82°F - 86°F (No extreme basking heat required)",
                tempNight = "78°F - 80°F",
                humidity = "60% - 75% (Highly sensitive to dry respiratory conditions)",
                enclosure = "4ft x 2ft stout heavy footprint enclosure",
                diet = "Medium to large size rats (Blood pythons have a slow metabolism, do not overfeed)",
                lifespan = "20 - 25 Years",
                morphsList = listOf("Chrome", "T-Positive Albino", "Batik", "Goldeneye", "Matrix", "Ivory"),
                description = "Strikingly heavy-bodied python native to Southeast Asian swamps, prized for rich deep red, cherry, and chrome patterns.",
                husbandryTips = listOf(
                    "Damp sphagnum moss inside the hide works wonders for shedding.",
                    "Use stout structures as blood pythons are strictly ground dwellers.",
                    "High ventilation with warm humidity avoids scales rotting."
                )
            ),
            WikiSpecies(
                name = "Reticulated Python",
                scientificName = "Malayopython reticulatus",
                category = "Snakes",
                imageUrl = "https://images.unsplash.com/photo-1504450874802-0ba2bcd9b2ae?w=600",
                tempDay = "86°F - 90°F (Basking) / 78°F - 82°F (Cool Side)",
                tempNight = "75°F - 78°F",
                humidity = "60% - 70% (Regular misting recommended)",
                enclosure = "6ft to 8ft+ heavy locked custom enclosure (For safety)",
                diet = "Large rats, rabbits, or chickens (Proportional to size)",
                lifespan = "18 - 25 Years",
                morphsList = listOf("Golden Child", "Sunfire", "Tiger", "Platinum", "Albino Purple", "Super Dwarf"),
                description = "The longest reptile species in the world. Striking geometric netting patterns. Strictly recommended for intermediate to advanced handlers unless buying pure Super Dwarf genetics lines.",
                husbandryTips = listOf(
                    "Maintain secure mechanical glass locks - they are highly clever escape artists.",
                    "Always employ 'two-person rule' during feeding or handling of fully-grown mainland specimens.",
                    "Provide a giant soaking tub for full body immersion."
                )
            ),
            WikiSpecies(
                name = "Burmese Python",
                scientificName = "Python bivittatus",
                category = "Snakes",
                imageUrl = "https://images.unsplash.com/photo-1545671913-b89ac1b4ac10?w=600",
                tempDay = "85°F - 88°F (Ambient) / 90°F - 92°F (Basking)",
                tempNight = "75°F - 78°F",
                humidity = "50% - 60% (Moderate relative moisture)",
                enclosure = "6ft - 8ft custom thick PVC enclosure",
                diet = "Large rats, guinea pigs, or small rabbits",
                lifespan = "20 - 25 Years",
                morphsList = listOf("Albino Labyrinth", "Green Hypo", "Granite", "Blonde", "Ivory"),
                description = "One of the largest giant constrictors on Earth. Famous for bold giraffe-like blotches and an extremely laid-back, steady temperament.",
                husbandryTips = listOf(
                    "Avoid overfeeding as captive giants are prone to fatal obesity.",
                    "PVC enclosures retain humidity far better than open mesh screens.",
                    "Support heavy coils across your shoulders, never wrap them around your throat."
                )
            ),
            WikiSpecies(
                name = "Boa Constrictor",
                scientificName = "Boa constrictor",
                category = "Snakes",
                imageUrl = "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=600",
                tempDay = "88°F - 92°F (Basking) / 80°F - 83°F (Ambient)",
                tempNight = "75°F - 78°F",
                humidity = "60% - 70%",
                enclosure = "4ft to 6ft long wooden or PVC vivarium",
                diet = "Mice (juveniles), growing rats (adults)",
                lifespan = "20 - 35 Years",
                morphsList = listOf("Normal BC", "Hypo", "Anerythristic", "Kahl Albino", "Sharp Albino", "Motley"),
                description = "Stunning snake of Central & South America, sporting red and saddle patterns. Highly responsive feeders with extremely long lifespan metrics.",
                husbandryTips = listOf(
                    "Provide a sturdy tree branch since young boas love partial climbing activities.",
                    "Shedding issues are easily solved by providing humid microclimates.",
                    "Clean raw urates quickly to reduce bacteria build-up."
                )
            ),
            WikiSpecies(
                name = "Leopard Gecko",
                scientificName = "Eublepharis macularius",
                category = "Geckos",
                imageUrl = "https://images.unsplash.com/photo-1504450758481-7338eba7524a?w=600",
                tempDay = "88°F - 92°F (Warm hide floor) / 75°F - 80°F (Cool side)",
                tempNight = "70°F - 75°F",
                humidity = "30% - 40% (Arid air, but keep a humid hide box always ready)",
                enclosure = "20 Gallon long / 40 Gallon breeder (Arid setup)",
                diet = "Gut-loaded crickets, dubia roaches, mealworms dusted in Calcium/D3",
                lifespan = "15 - 20 Years",
                morphsList = listOf("Normal Wild", "Tremper Albino", "Bell", "Rainwater", "Tangerine", "Blizzard", "Black Night", "Eclipse"),
                description = "Friendly ground-dwelling lizards hailing from Pakistan desert soils. Notable for having movable eyelids, gorgeous leopard spots, and a chunky defensive fat storage tail.",
                husbandryTips = listOf(
                    "Keep a plastic hide box stuffed with wet paper towels/moss as a dedicated shedding zone.",
                    "Use overhead deep heat projectors or belly heating pad with reliable probe regulators.",
                    "Never lift them by their tail, as they drop it as a last-resort lizard defense mechanism!"
                )
            ),
            WikiSpecies(
                name = "Crested Gecko",
                scientificName = "Correlophus ciliatus",
                category = "Geckos",
                imageUrl = "https://images.unsplash.com/photo-1629812456605-4a044aa38fbc?w=600",
                tempDay = "72°F - 78°F (Extremely sensitive to heat! Avoid over 82°F)",
                tempNight = "65°F - 70°F",
                humidity = "60% - 80% (Mist twice daily, let enclosure dry down to 50% relative humidity)",
                enclosure = "18\" x 18\" x 24\" Tall vertical climbing arboreal terrarium",
                diet = "Complete Repashy or Pangea fruit mixes, occasional small insects",
                lifespan = "10 - 15 Years",
                morphsList = listOf("Flame", "Harlequin", "Pinstripe", "Dalmatian", "Lily White", "Cappuccino", "Axanthic"),
                description = "Once thought extinct. Famous for fine velvety skin, tiny eyelashes/crests flanking their crown, and adhesive sticky toe pads that crawl upwards seamlessly.",
                husbandryTips = listOf(
                    "Do not overheat crested geckos! Anything over 82°F can easily lead to fatal heat stroke.",
                    "Do not spray live insects into the enclosure unless they are fully dusted in reptile calcium.",
                    "If they drop their tail, it will not regenerate, but they live perfectly happy tailless lifestyles (frogbutts)!"
                )
            ),
            WikiSpecies(
                name = "Bearded Dragon",
                scientificName = "Pogona vitticeps",
                category = "Dragons / Others",
                imageUrl = "https://images.unsplash.com/photo-1589656966895-2f33e7653819?w=600",
                tempDay = "100°F - 105°F (Basking deck) / 80°F - 85°F (Cool zone)",
                tempNight = "65°F - 75°F",
                humidity = "30% - 40% (Arid and ventilated)",
                enclosure = "120 Gallon (4ft x 2ft x 2ft layout) for active adults",
                diet = "Collard greens, butternut squash, dandelion leaves, gut-loaded Dubia roaches",
                lifespan = "10 - 15 Years",
                morphsList = listOf("Classic", "Citrus Orange", "Hypo trans", "Leatherback", "Silkback", "Zero", "Witblits"),
                description = "Friendly, highly communicative arid dragon native to Australian sand basins. Showcases a spikey throat beard and signature hand-wave social cues.",
                husbandryTips = listOf(
                    "Requires high output T5 linear tube UVB lamps to prevent Metabolic Bone Disease.",
                    "Provide a solid slate stone under basking light to act as a heat-retaining deck.",
                    "Adult diets shift to 80% fresh leafy greens and 20% live feeder insects."
                )
            ),
            WikiSpecies(
                name = "Jumping Spider",
                scientificName = "Phidippus regius",
                category = "Spiders / Inverts",
                imageUrl = "https://images.unsplash.com/photo-1574158622643-69d34d72650a?w=600",
                tempDay = "75°F - 82°F",
                tempNight = "68°F - 72°F",
                humidity = "50% - 65% (Gentle fine droplets on side of container)",
                enclosure = "1 to 2 Gallon tall acrylic arboreal compartment",
                diet = "Fruit flies (D. hydei), blue/green bottle flies, tiny crickets",
                lifespan = "1 - 2 Years",
                morphsList = listOf("Bahamas Type", "Florida Orange", "White Form", "Regius Classic"),
                description = "Acclaimed micro-companion with massive forward-facing secondary eyes, interactive intelligent gaze, and adorable playful hunting instincts.",
                husbandryTips = listOf(
                    "Mist a fine spray of water on the container wall daily. Avoid spraying the spider directly.",
                    "Cross-ventilation is essential to prevent stale air from introducing harmful molds.",
                    "Never place an enclosure in direct sunlight, as tiny plastic cages heat up like green-houses."
                )
            ),
            WikiSpecies(
                name = "Chilean Rose Tarantula",
                scientificName = "Grammostola rosea",
                category = "Spiders / Inverts",
                imageUrl = "https://images.unsplash.com/photo-1520182205149-1e5e4e7329b4?w=600",
                tempDay = "75°F - 82°F",
                tempNight = "70°F - 74°F",
                humidity = "50% - 60% (Dry substrate with a clean water bottle cap)",
                enclosure = "5 to 10 Gallon horizontal land container",
                diet = "Feeder crickets, roaches, or mealworms (once every 1-2 weeks)",
                lifespan = "Up to 20 Years (Females) / 4-5 Years (Males)",
                morphsList = listOf("Classic Red Rose", "Standard Gray Phase"),
                description = "Superb beginner spider representing Chile's arid fields. Very hardy, slow moving, and requires minimal moisture management.",
                husbandryTips = listOf(
                    "Always provide deep substrate as they are heavy and fall from short heights could burst their abdomen.",
                    "If they sit upside down, do not disturb - they are likely in the middle of molting!",
                    "Clean uneaten prey items within 24 hours to keep the tarantula safe during soft skin periods."
                )
            ),
            WikiSpecies(
                name = "Dairy Cow Isopod",
                scientificName = "Porcellio laevis",
                category = "Spiders / Inverts",
                imageUrl = "https://images.unsplash.com/photo-1628114264219-57d01ae1a302?w=600",
                tempDay = "70°F - 78°F",
                tempNight = "65°F - 70°F",
                humidity = "70% - 85% (Continuous moisture gradient)",
                enclosure = "Plastic shoebox organizer bins or terrarium base layer",
                diet = "Leaf litter, rotting oak wood, zucchini, shrimp pellets, cuttlebone calcium",
                lifespan = "2 - 3 Years",
                morphsList = listOf("Dairy Cow Spotted", "Standard Gray", "Orange laevis"),
                description = "Extremely active scavenger woodlice featuring cow patches. Phenomenal additions to bioactive clean up teams.",
                husbandryTips = listOf(
                    "Keep one side of the tub highly damp with sphagnum moss and the other side dry.",
                    "An abundance of dry biological oak leaves is their primary source of nutrition.",
                    "Provide eggshells or cuttlebone as building block calcium for their exoskeletons."
                )
            )
        )
    }

    // Filtered species list
    val filteredSpecies = remember(searchQuery, selectedCategory) {
        speciesDatabase.filter { s ->
            val matchesSearch = s.name.contains(searchQuery, ignoreCase = true) ||
                    s.scientificName.contains(searchQuery, ignoreCase = true) ||
                    s.description.contains(searchQuery, ignoreCase = true)

            val matchesCat = if (selectedCategory == "All") {
                true
            } else if (selectedCategory == "Snakes") {
                s.category == "Snakes"
            } else if (selectedCategory == "Geckos") {
                s.category == "Geckos"
            } else if (selectedCategory == "Dragons / Others") {
                s.category == "Dragons / Others"
            } else {
                s.category == "Spiders / Inverts"
            }

            matchesSearch && matchesCat
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("wiki_tab")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        // Welcome Banner and search bar
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Species Wiki & Husbandry Librarians",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Expert guidelines, verified day/night temperatures, humidity parameters, diets, and genetically popular color morphs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        // Search Text Field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Wiki (e.g. pythons, geckos, spiders...)") },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wiki_search_field"),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Horizontal Category Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                categories.forEach { cat ->
                    val isSel = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .border(width = 1.dp, color = if (isSel) Color.Transparent else MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(20.dp))
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Empty Search Results State
        if (filteredSpecies.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No Wiki Match Found", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Text(text = "Try adjusting your filters or search phrases", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }
            }
        } else {
            items(filteredSpecies) { sp ->
                val isExp = expandedSpeciesName == sp.name
                WikiSpeciesCard(
                    species = sp,
                    isExpanded = isExp,
                    onClick = {
                        expandedSpeciesName = if (isExp) null else sp.name
                    },
                    myPets = pets.filter { it.species.contains(sp.name, ignoreCase = true) || sp.name.contains(it.species, ignoreCase = true) },
                    onSelectPet = onSelectPet
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WikiSpeciesCard(
    species: WikiSpecies,
    isExpanded: Boolean,
    onClick: () -> Unit,
    myPets: List<ExoticPet>,
    onSelectPet: (ExoticPet) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wiki_species_${species.name.lowercase().replace(" ", "_")}")
            .border(
                width = if (isExpanded) 1.5.dp else 1.dp,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Column {
            // Species Image Header (Accurate physical photos of the specimen via Unsplash API)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                AsyncImage(
                    model = species.imageUrl,
                    contentDescription = "${species.name} natural photo representation",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Linear gradient fade up at bottom
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )

                // Common name heading overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = species.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = species.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }

            // Brief intro preview always visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = species.scientificName,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = species.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = if (isExpanded) 12 else 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape)
                        .size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand details",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Expanded details block
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // STATS TABLE / GRID (Temps, Humidity, Enclosure)
                    Text(
                        text = "VITAL BIOMETRIC HUSBANDRY & CARE PARAMETERS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = Color.Gray
                    )

                    // Care parameter rows
                    CareDetailRow(icon = Icons.Default.WbSunny, label = "Day Temp Focus", value = species.tempDay)
                    CareDetailRow(icon = Icons.Default.ModeNight, label = "Night Cycle Temp", value = species.tempNight)
                    CareDetailRow(icon = Icons.Default.WaterDrop, label = "Relative Humidity (RH)", value = species.humidity)
                    CareDetailRow(icon = Icons.Default.Home, label = "Minimal Enclosure Space", value = species.enclosure)
                    CareDetailRow(icon = Icons.Default.Restaurant, label = "Natural Target Diets", value = species.diet)
                    CareDetailRow(icon = Icons.Default.HourglassEmpty, label = "Average Captive Lifespan", value = species.lifespan)

                    // Standard Morphs list
                    Column {
                        Text(
                            text = "ESTABLISHED MORPHS / GENETICS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            species.morphsList.forEach { m ->
                                Box(
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = m,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    // Expert Tips Bullet Points
                    Column {
                        Text(
                            text = "EXOKEEP EXPERT TIPS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        species.husbandryTips.forEach { tip ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Personal Specimen Connection
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MY SPECIMENS (${myPets.size})",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                            color = Color.Gray
                        )
                        if (myPets.isEmpty()) {
                            Text(text = "None registered yet", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }

                    // Render small thumbnails of the animal/specimen collection if registered
                    if (myPets.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            myPets.forEach { pet ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable { onSelectPet(pet) }
                                        .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = RoundedCornerShape(12.dp))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Specimen photo thumbnail
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (!pet.imageUri.isNullOrEmpty()) {
                                                AsyncImage(
                                                    model = pet.imageUri,
                                                    contentDescription = "Pet Thumbnail",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Pets,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = pet.name,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (pet.morph.isNotEmpty()) pet.morph else "${pet.weightGrams}g",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                color = Color.Gray
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = Color.Gray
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
}

@Composable
fun CareDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = Color.Gray
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
