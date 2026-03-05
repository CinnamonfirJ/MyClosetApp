package com.mycloset.app.ui.mixer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mycloset.app.data.ClothingDatabase
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.data.ClothingRepository
import kotlinx.coroutines.launch

data class GeneratedOutfit(
    val baseItem: ClothingItem?,
    val outerItem: ClothingItem?,
    val accessoryItem: ClothingItem?
) {
    val isEmpty get() = baseItem == null && outerItem == null && accessoryItem == null
}

class OutfitMixerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository

    private val _outfit = MutableLiveData<GeneratedOutfit>()
    val outfit: LiveData<GeneratedOutfit> = _outfit

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    // Locked items – if set, the next generation keeps them
    private var lockedBase: ClothingItem? = null
    private var lockedOuter: ClothingItem? = null
    private var lockedAccessory: ClothingItem? = null

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
        generateOutfit() // auto-generate on first open
    }

    fun generateOutfit() = viewModelScope.launch {
        _isLoading.value = true

        val bases = repository.getItemsByCategorySync("BASE")
        val outers = repository.getItemsByCategorySync("OUTER")
        val accessories = repository.getItemsByCategorySync("ACCESSORIES")

        _outfit.value = GeneratedOutfit(
            baseItem = lockedBase ?: bases.randomOrNull(),
            outerItem = lockedOuter ?: outers.randomOrNull(),
            accessoryItem = lockedAccessory ?: accessories.randomOrNull()
        )

        _isLoading.value = false
    }

    // Returns the new locked state (true = now locked)
    fun toggleLockBase(): Boolean {
        lockedBase = if (lockedBase != null) null else _outfit.value?.baseItem
        return lockedBase != null
    }

    fun toggleLockOuter(): Boolean {
        lockedOuter = if (lockedOuter != null) null else _outfit.value?.outerItem
        return lockedOuter != null
    }

    fun toggleLockAccessory(): Boolean {
        lockedAccessory = if (lockedAccessory != null) null else _outfit.value?.accessoryItem
        return lockedAccessory != null
    }

    fun isBaseLocked() = lockedBase != null
    fun isOuterLocked() = lockedOuter != null
    fun isAccessoryLocked() = lockedAccessory != null
}
