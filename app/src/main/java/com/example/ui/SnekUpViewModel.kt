package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.lang.System.currentTimeMillis

class SnekUpViewModel(
    application: Application,
    private val repository: ExoticPetRepository
) : AndroidViewModel(application) {

    // Persistent preferences states
    private val _subscriptionTier = MutableStateFlow(repository.subscriptionTier)
    val subscriptionTier: StateFlow<String> = _subscriptionTier.asStateFlow()

    private val _measurementUnit = MutableStateFlow(repository.measurementUnit)
    val measurementUnit: StateFlow<String> = _measurementUnit.asStateFlow()

    private val _currencySymbol = MutableStateFlow(repository.currencySymbol)
    val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

    private val _globalLowFeederThreshold = MutableStateFlow(repository.globalLowFeederThreshold)
    val globalLowFeederThreshold: StateFlow<Int> = _globalLowFeederThreshold.asStateFlow()

    private val _maxSafeHandlingMinutes = MutableStateFlow(repository.maxSafeHandlingMinutes)
    val maxSafeHandlingMinutes: StateFlow<Int> = _maxSafeHandlingMinutes.asStateFlow()

    // Exotic pet, logs, and feeder lists
    val allPets: StateFlow<List<ExoticPet>> = repository.allPets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allLogs: StateFlow<List<ActivityLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allFeeders: StateFlow<List<FeederStock>> = repository.allFeeders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            // Seed initial data if DB is empty
            repository.checkAndSeedInitialData()
        }
    }

    // Pref update methods
    fun setSubscriptionTier(tier: String) {
        repository.subscriptionTier = tier
        _subscriptionTier.value = tier
    }

    fun setMeasurementUnit(unit: String) {
        repository.measurementUnit = unit
        _measurementUnit.value = unit
    }

    fun setCurrencySymbol(currency: String) {
        repository.currencySymbol = currency
        _currencySymbol.value = currency
    }

    fun setGlobalLowFeederThreshold(thresh: Int) {
        repository.globalLowFeederThreshold = thresh
        _globalLowFeederThreshold.value = thresh
    }

    fun setMaxSafeHandlingMinutes(minutes: Int) {
        repository.maxSafeHandlingMinutes = minutes
        _maxSafeHandlingMinutes.value = minutes
    }

    // Database manipulation methods
    fun addPet(pet: ExoticPet, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertPet(pet)
            onComplete(id)
        }
    }

    fun updatePet(pet: ExoticPet) {
        viewModelScope.launch {
            repository.updatePet(pet)
        }
    }

    fun deletePet(pet: ExoticPet) {
        viewModelScope.launch {
            repository.deletePet(pet)
        }
    }

    fun deletePetById(id: Int) {
        viewModelScope.launch {
            repository.deletePetById(id)
        }
    }

    fun deleteLog(log: ActivityLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun logActivity(petId: Int, type: String, notes: String, auxiliaryValue: Double? = null) {
        viewModelScope.launch {
            val timestamp = currentTimeMillis()
            repository.insertLog(ActivityLog(petId = petId, type = type, timestamp = timestamp, notes = notes, auxiliaryValue = auxiliaryValue))

            // Aggressively update corresponding pet timestamp
            allPets.value.find { it.id == petId }?.let { pet ->
                val updatedPet = when (type) {
                    "Feeding" -> pet.copy(lastFedTime = timestamp)
                    "Shed" -> pet.copy(lastShedTime = timestamp)
                    "Weight" -> pet.copy(lastWeighedTime = timestamp, weightGrams = (auxiliaryValue ?: pet.weightGrams.toDouble()).toFloat())
                    "Handling" -> pet.copy(handlingMinutesCount = pet.handlingMinutesCount + (auxiliaryValue?.toInt() ?: 15))
                    else -> pet
                }
                repository.updatePet(updatedPet)
            }
        }
    }

    fun addFeederStock(feeder: FeederStock) {
        viewModelScope.launch {
            repository.insertFeeder(feeder)
        }
    }

    fun updateFeederStock(feeder: FeederStock) {
        viewModelScope.launch {
            repository.updateFeeder(feeder)
        }
    }

    fun restockFeeder(feederId: Int, additionalQty: Int) {
        viewModelScope.launch {
            allFeeders.value.find { it.id == feederId }?.let { feeder ->
                val updated = feeder.copy(quantity = feeder.quantity + additionalQty)
                repository.updateFeeder(updated)
            }
        }
    }

    fun deleteFeeder(feeder: FeederStock) {
        viewModelScope.launch {
            repository.deleteFeeder(feeder)
        }
    }

    fun toggleFavorite(pet: ExoticPet) {
        viewModelScope.launch {
            repository.updatePet(pet.copy(isFavorite = !pet.isFavorite))
        }
    }

    fun resetToFactoryData() {
        viewModelScope.launch {
            // Delete all
            allPets.value.forEach { repository.deletePet(it) }
            allFeeders.value.forEach { repository.deleteFeeder(it) }

            // Reseed
            repository.checkAndSeedInitialData()
        }
    }
}

class SnekUpViewModelFactory(
    private val application: Application,
    private val repository: ExoticPetRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SnekUpViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SnekUpViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
