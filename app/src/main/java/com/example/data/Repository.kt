package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.lang.System.currentTimeMillis

class ExoticPetRepository(
    private val petDao: PetDao,
    private val logDao: LogDao,
    private val feederDao: FeederDao,
    context: Context
) {
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences("snekup_prefs", Context.MODE_PRIVATE)

    // Subscriptions setup
    var subscriptionTier: String
        get() = sharedPrefs.getString("sub_tier", "Hatchling") ?: "Hatchling"
        set(value) = sharedPrefs.edit().putString("sub_tier", value).apply()

    var measurementUnit: String // Metric (g, cm) or Imperial (oz, inches)
        get() = sharedPrefs.getString("meas_unit", "Imperial") ?: "Imperial"
        set(value) = sharedPrefs.edit().putString("meas_unit", value).apply()

    var currencySymbol: String
        get() = sharedPrefs.getString("currency_symbol", "£") ?: "£"
        set(value) = sharedPrefs.edit().putString("currency_symbol", value).apply()

    var globalLowFeederThreshold: Int
        get() = sharedPrefs.getInt("global_low_thresh", 10)
        set(value) = sharedPrefs.edit().putInt("global_low_thresh", value).apply()

    var maxSafeHandlingMinutes: Int
        get() = sharedPrefs.getInt("max_handling", 30)
        set(value) = sharedPrefs.edit().putInt("max_handling", value).apply()

    // Exotic pet logic
    val allPets: Flow<List<ExoticPet>> = petDao.getAllPets()

    fun getPetById(id: Int): Flow<ExoticPet?> = petDao.getPetById(id)

    suspend fun insertPet(pet: ExoticPet): Long = petDao.insertPet(pet)

    suspend fun updatePet(pet: ExoticPet) = petDao.updatePet(pet)

    suspend fun deletePet(pet: ExoticPet) {
        logDao.deleteLogsForPet(pet.id)
        petDao.deletePet(pet)
    }

    suspend fun deletePetById(id: Int) {
        logDao.deleteLogsForPet(id)
        petDao.deletePetById(id)
    }

    // Activity log logic
    val allLogs: Flow<List<ActivityLog>> = logDao.getAllLogs()

    fun getLogsForPet(petId: Int): Flow<List<ActivityLog>> = logDao.getLogsForPet(petId)

    suspend fun insertLog(log: ActivityLog): Long = logDao.insertLog(log)

    suspend fun deleteLog(log: ActivityLog) = logDao.deleteLog(log)

    suspend fun deleteLogsForPet(petId: Int) = logDao.deleteLogsForPet(petId)

    // Feeder stock logic
    val allFeeders: Flow<List<FeederStock>> = feederDao.getAllFeeders()

    suspend fun insertFeeder(feeder: FeederStock): Long = feederDao.insertFeeder(feeder)

    suspend fun updateFeeder(feeder: FeederStock) = feederDao.updateFeeder(feeder)

    suspend fun deleteFeeder(feeder: FeederStock) = feederDao.deleteFeeder(feeder)

    /**
     * Seeds initial mock data on first launch to make the app interactive and beautiful immediately.
     */
    suspend fun checkAndSeedInitialData() {
        val initialPets = petDao.getAllPets().firstOrNull()
        if (initialPets.isNullOrEmpty()) {
            val now = currentTimeMillis()
            val dayMillis = 24 * 60 * 60 * 1000L

            // 1. Prepopulate Feeders
            val feeder1Id = feederDao.insertFeeder(FeederStock(name = "Mice", size = "Pinkie", quantity = 45, lowThreshold = 10, unitPrice = 1.20))
            val feeder2Id = feederDao.insertFeeder(FeederStock(name = "Rats", size = "Weaned", quantity = 4, lowThreshold = 10, unitPrice = 3.50))
            val feeder3Id = feederDao.insertFeeder(FeederStock(name = "Dubia Roaches", size = "Medium", quantity = 150, lowThreshold = 50, unitPrice = 0.15))
            feederDao.insertFeeder(FeederStock(name = "Crickets", size = "Large", quantity = 80, lowThreshold = 20, unitPrice = 0.10))

            // 2. Prepopulate Pets
            val pet1Id = petDao.insertPet(ExoticPet(
                name = "Monty",
                species = "Ball Python",
                gender = "Male",
                birthDate = now - (365 * dayMillis), // 1 year old
                weightGrams = 620.0f,
                lengthInches = 36.0f,
                notes = "Docile temperament, great eater. Loves climbing on tree logs.",
                morph = "Banana Pastel",
                imageUri = "https://images.unsplash.com/photo-1531380902516-ac7f61b9a27a?w=400",
                isFavorite = true,
                isQuarantined = false,
                lastFedTime = now - (5 * dayMillis),
                lastShedTime = now - (20 * dayMillis),
                lastWeighedTime = now - (5 * dayMillis),
                handlingMinutesCount = 120,
                scheduledFeedingIntervalDays = 10,
                scheduledWaterIntervalDays = 3,
                scheduledCleanIntervalDays = 30
            )).toInt()

            val pet2Id = petDao.insertPet(ExoticPet(
                name = "Spike",
                species = "Bearded Dragon",
                gender = "Male",
                birthDate = now - (180 * dayMillis), // 6 months old
                weightGrams = 310.0f,
                lengthInches = 15.0f,
                notes = "Alert and hyper. Eats collard greens with great appetite.",
                morph = "Citrus Hypo Trans",
                imageUri = "https://images.unsplash.com/photo-1589656966895-2f33e7653819?w=400",
                isFavorite = false,
                isQuarantined = true,
                lastFedTime = now - (1 * dayMillis),
                lastShedTime = now - (30 * dayMillis),
                lastWeighedTime = now - (5 * dayMillis),
                handlingMinutesCount = 45,
                scheduledFeedingIntervalDays = 1,
                scheduledWaterIntervalDays = 1,
                scheduledCleanIntervalDays = 14
            )).toInt()

            val pet3Id = petDao.insertPet(ExoticPet(
                name = "Lilo",
                species = "Crested Gecko",
                gender = "Female",
                birthDate = now - (270 * dayMillis), // 9 months old
                weightGrams = 32.0f,
                lengthInches = 7.5f,
                notes = "Loves strawberry repashy diet. Jumpy during evening handling.",
                morph = "Flame Harlequin",
                imageUri = "https://images.unsplash.com/photo-1629812456605-4a044aa38fbc?w=400",
                isFavorite = true,
                isQuarantined = false,
                lastFedTime = now - (2 * dayMillis),
                lastShedTime = now - (15 * dayMillis),
                lastWeighedTime = now - (12 * dayMillis),
                handlingMinutesCount = 90,
                scheduledFeedingIntervalDays = 2,
                scheduledWaterIntervalDays = 1,
                scheduledCleanIntervalDays = 21
            )).toInt()

            // 3. Prepopulate Activity Logs
            logDao.insertLog(ActivityLog(petId = pet1Id, type = "Feeding", timestamp = now - (5 * dayMillis), notes = "Weaned Rat - 45g"))
            logDao.insertLog(ActivityLog(petId = pet1Id, type = "Weight", timestamp = now - (5 * dayMillis), notes = "Weighed 620g", auxiliaryValue = 620.0))
            logDao.insertLog(ActivityLog(petId = pet1Id, type = "Shed", timestamp = now - (20 * dayMillis), notes = "Perfect complete shed"))
            logDao.insertLog(ActivityLog(petId = pet1Id, type = "Weight", timestamp = now - (35 * dayMillis), notes = "Weighed 585g", auxiliaryValue = 585.0))
            logDao.insertLog(ActivityLog(petId = pet1Id, type = "Weight", timestamp = now - (60 * dayMillis), notes = "Weighed 540g", auxiliaryValue = 540.0))

            logDao.insertLog(ActivityLog(petId = pet2Id, type = "Feeding", timestamp = now - (1 * dayMillis), notes = "Dubia Roaches (10ct) & Greens"))
            logDao.insertLog(ActivityLog(petId = pet2Id, type = "Medical", timestamp = now - (5 * dayMillis), notes = "Incoming quarantine health clearance. Parasite screening negative."))
            logDao.insertLog(ActivityLog(petId = pet2Id, type = "Weight", timestamp = now - (5 * dayMillis), notes = "Weighed 310g", auxiliaryValue = 310.0))

            logDao.insertLog(ActivityLog(petId = pet3Id, type = "Feeding", timestamp = now - (2 * dayMillis), notes = "Repashy Powder Diet - Mango blend"))
            logDao.insertLog(ActivityLog(petId = pet3Id, type = "Water Change", timestamp = now - (1 * dayMillis), notes = "Bio-misted & filled reservoir"))
            logDao.insertLog(ActivityLog(petId = pet3Id, type = "Weight", timestamp = now - (12 * dayMillis), notes = "Weighed 32g", auxiliaryValue = 32.0))
        }
    }
}
