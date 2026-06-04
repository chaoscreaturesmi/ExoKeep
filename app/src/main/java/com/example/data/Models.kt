package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "exotic_pets")
data class ExoticPet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val species: String,
    val gender: String, // Male, Female, Unknown
    val birthDate: Long,
    val weightGrams: Float,
    val lengthInches: Float,
    val notes: String,
    val morph: String = "",
    val imageUri: String? = null,
    val isFavorite: Boolean = false,
    val isQuarantined: Boolean = false,
    val lastFedTime: Long? = null,
    val lastShedTime: Long? = null,
    val lastWeighedTime: Long? = null,
    val handlingMinutesCount: Int = 0, // safe handling tracking
    val scheduledFeedingIntervalDays: Int = 7,
    val scheduledWaterIntervalDays: Int = 2,
    val scheduledCleanIntervalDays: Int = 30
) : Serializable

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val petId: Int,
    val type: String, // "Feeding", "Shed", "Weight", "Medical", "Handling", "Water Change", "Substrate"
    val timestamp: Long,
    val notes: String, // e.g. "Pinkie Mouse", "Perfect shed", "Weighed 150g", "Handled 15 mins"
    val auxiliaryValue: Double? = null // numeric value for charts (e.g. weight in grams)
) : Serializable

@Entity(tableName = "feeder_stocks")
data class FeederStock(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String, // Mouse (Pinkie), Rat (Weaned), Dubia Roach, Cricket, Mealworm
    val size: String, // Extra Small, Small, Medium, Large
    val quantity: Int,
    val lowThreshold: Int,
    val unitPrice: Double
) : Serializable

data class CareRequirement(
    val speciesName: String,
    val scientificName: String,
    val tempDay: String,
    val tempNight: String,
    val humidityMinimum: Int,
    val humidityMaximum: Int,
    val enclosureSize: String,
    val diet: String,
    val lifespan: String,
    val iucnClassification: String, // IUCN (e.g. Near Threatened, Vulnerable)
    val backgroundInfo: String
)

object CareDatabase {
    val items = listOf(
        CareRequirement(
            speciesName = "Ball Python",
            scientificName = "Python regius",
            tempDay = "88°F - 92°F (Basking)",
            tempNight = "75°F - 80°F",
            humidityMinimum = 55,
            humidityMaximum = 65,
            enclosureSize = "40-120 Gallon (Front opening preferred)",
            diet = "Size-appropriate mice or rats (pre-killed or frozen-thawed)",
            lifespan = "20 - 30 Years",
            iucnClassification = "Near Threatened",
            backgroundInfo = "Originating from West and Central Africa, Ball Pythons are docile, slow-moving snakes celebrated for their diverse coloring variations called morphs."
        ),
        CareRequirement(
            speciesName = "Leopard Gecko",
            scientificName = "Eublepharis macularius",
            tempDay = "88°F - 92°F (Warm hide)",
            tempNight = "70°F - 75°F",
            humidityMinimum = 30,
            humidityMaximum = 40,
            enclosureSize = "20-40 Gallon Long",
            diet = "Live insects (crickets, mealworms, Dubia roaches) dusted with calcium",
            lifespan = "15 - 20 Years",
            iucnClassification = "Least Concern",
            backgroundInfo = "Friendly desert geckos from Afghanistan, Pakistan, and India. Unique among geckos for their moveable eyelids and lack of adhesive toe pads."
        ),
        CareRequirement(
            speciesName = "Bearded Dragon",
            scientificName = "Pogona vitticeps",
            tempDay = "95°F - 105°F (Basking spot)",
            tempNight = "70°F - 75°F",
            humidityMinimum = 30,
            humidityMaximum = 40,
            enclosureSize = "75 - 120 Gallon minimum",
            diet = "Omnivorouse: Leafy greens (collard, mustard) and live insects",
            lifespan = "10 - 15 Years",
            iucnClassification = "Least Concern",
            backgroundInfo = "Native to the arid woodlands and deserts of Central Australia. Known for their head-bobbing, waving behavior, and animated expressions."
        ),
        CareRequirement(
            speciesName = "Crested Gecko",
            scientificName = "Correlophus ciliatus",
            tempDay = "72°F - 78°F (Avoid temps above 82°F)",
            tempNight = "65°F - 70°F",
            humidityMinimum = 60,
            humidityMaximum = 80,
            enclosureSize = "20 Gallon High (Vertical arboreal setup)",
            diet = "Powdered fruit meal replacement diets mixed with water; insects occasionally",
            lifespan = "15 - 20 Years",
            iucnClassification = "Vulnerable",
            backgroundInfo = "Discovered in New Caledonia and once thought extinct until rediscovered in 1994. Famous for eyelash-like crests and leaping ability."
        ),
        CareRequirement(
            speciesName = "Boa Constrictor",
            scientificName = "Boa constrictor",
            tempDay = "88°F - 90°F (Hot side)",
            tempNight = "78°F - 80°F",
            humidityMinimum = 60,
            humidityMaximum = 70,
            enclosureSize = "6ft to 8ft custom enclosure for adults",
            diet = "Rats, rabbits depending heavily on snake size",
            lifespan = "25 - 35 Years",
            iucnClassification = "Least Concern",
            backgroundInfo = "A heavy-bodied species native to Central and Southern Americas, renowned for their incredible patterns and strong prehensile tails."
        ),
        CareRequirement(
            speciesName = "Blood Python",
            scientificName = "Python brongersmai",
            tempDay = "84°F - 86°F (No extreme heat)",
            tempNight = "78°F - 80°F",
            humidityMinimum = 65,
            humidityMaximum = 75,
            enclosureSize = "4ft to 6ft long enclosures",
            diet = "Frozen-thawed rats once every 10-14 days for adults",
            lifespan = "20 - 25 Years",
            iucnClassification = "Least Concern",
            backgroundInfo = "Stout, very heavy-bodied snakes from the swamps of Sumatra. They display amazing rich red tones and require strict humidity maintenance."
        ),
        CareRequirement(
            speciesName = "Reticulated Python",
            scientificName = "Malayopython reticulatus",
            tempDay = "88°F - 92°F (Basking)",
            tempNight = "76°F - 80°F",
            humidityMinimum = 55,
            humidityMaximum = 70,
            enclosureSize = "8ft to 12ft custom secure habitat for adults",
            diet = "Rats, guinea pigs, or rabbits",
            lifespan = "20 - 28 Years",
            iucnClassification = "Least Concern",
            backgroundInfo = "The longest snake species in the world, originating in Southeast Asia. Recommended exclusively for advanced level exotics hobbyists."
        ),
        CareRequirement(
            speciesName = "Burmese Python",
            scientificName = "Python bivittatus",
            tempDay = "88°F - 90°F",
            tempNight = "76°F - 80°F",
            humidityMinimum = 60,
            humidityMaximum = 70,
            enclosureSize = "8ft x 4ft minimum custom dry cage for adults",
            diet = "Rats, rabbits, chickens",
            lifespan = "20 - 25 Years",
            iucnClassification = "Vulnerable",
            backgroundInfo = "Giant, powerful, and placid snakes from Southeast Asian rainforests. Highly regulated due to invasive populations in the Florida Everglades."
        ),
        CareRequirement(
            speciesName = "Chilean Rose Tarantula",
            scientificName = "Grammostola rosea",
            tempDay = "75°F - 80°F",
            tempNight = "70°F - 72°F",
            humidityMinimum = 40,
            humidityMaximum = 55,
            enclosureSize = "5-10 Gallon wider terrestrial terrarium",
            diet = "Gut-loaded crickets, roaches, and mealworms",
            lifespan = "F: 15-20 yrs, M: 4-5 yrs",
            iucnClassification = "Not Evaluated",
            backgroundInfo = "Indigenous to northern Chile. Popular for their incredibly slow growth rates, long lifespans, and general ease of husbandry."
        ),
        CareRequirement(
            speciesName = "Dairy Cow Isopod",
            scientificName = "Porcellio laevis 'Dairy Cow'",
            tempDay = "70°F - 78°F",
            tempNight = "65°F - 70°F",
            humidityMinimum = 70,
            humidityMaximum = 85,
            enclosureSize = "6-12 Quart storage tub or terrarium",
            diet = "Leaf litter, decaying hardwood, high-protein supplements, calcium",
            lifespan = "2 - 3 Years",
            iucnClassification = "Not Evaluated",
            backgroundInfo = "Active, fast-breeding isopods with black-and-white spotted patterns resembling dairy cows. Great for cleanup crews in bioactive enclosures."
        ),
        CareRequirement(
            speciesName = "Jumping Spider",
            scientificName = "Phidippus regius",
            tempDay = "75°F - 82°F",
            tempNight = "68°F - 72°F",
            humidityMinimum = 50,
            humidityMaximum = 65,
            enclosureSize = "1-2 Gallon tall, well-ventilated enclosure with climbing structures (arboreal)",
            diet = "Fruit flies (D. hydei), small crickets, house flies, green bottle flies",
            lifespan = "1 - 2 Years",
            iucnClassification = "Not Evaluated",
            backgroundInfo = "Active, highly visual arboreal spiders famous for their large eyes, playful curiosity, and impressive hunting leaps of up to 40 times their body length."
        )
    )

    fun getForSpecies(species: String): CareRequirement {
        return items.firstOrNull { it.speciesName.equals(species, ignoreCase = true) }
            ?: CareRequirement(
                speciesName = species,
                scientificName = "Exotic specimen",
                tempDay = "75°F - 85°F",
                tempNight = "68°F - 75°F",
                humidityMinimum = 45,
                humidityMaximum = 65,
                enclosureSize = "Species-dependent enclosure set up",
                diet = "Standard nutritional insects, plants or small rodents",
                lifespan = "10 - 25 Years",
                iucnClassification = "Not Evaluated",
                backgroundInfo = "A beautiful custom added exotic pet. Create stable ambient temperatures, matching light cycles, and dynamic hideouts."
            )
    }
}
