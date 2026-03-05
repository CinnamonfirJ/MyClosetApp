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
    val shoesItem: ClothingItem?
) {
    val isEmpty get() = baseItem == null && outerItem == null && shoesItem == null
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
    private var lockedShoes: ClothingItem? = null

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
        generateOutfit() // auto-generate on first open
    }

    fun generateOutfit() = viewModelScope.launch {
        _isLoading.value = true

        val bases = repository.getItemsByCategorySync("BASE")
        val outers = repository.getItemsByCategorySync("OUTER")
        val shoes = repository.getItemsByCategorySync("SHOES")

        _outfit.value = GeneratedOutfit(
            baseItem = lockedBase ?: bases.randomOrNull(),
            outerItem = lockedOuter ?: outers.randomOrNull(),
            shoesItem = lockedShoes ?: shoes.randomOrNull()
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

    fun toggleLockShoes(): Boolean {
        lockedShoes = if (lockedShoes != null) null else _outfit.value?.shoesItem
        return lockedShoes != null
    }

    fun isBaseLocked() = lockedBase != null
    fun isOuterLocked() = lockedOuter != null
    fun isShoesLocked() = lockedShoes != null

    fun saveOutfit(onComplete: () -> Unit) = viewModelScope.launch {
        val current = _outfit.value ?: return@launch
        
        val outfit = com.mycloset.app.data.Outfit(
            name = "Lucky Look ${java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}",
            baseItemId = current.baseItem?.id,
            outerItemId = current.outerItem?.id,
            shoesItemId = current.shoesItem?.id,
            accessoriesItemId = null
        )

        repository.insertOutfit(outfit)
        
        // Increment wear count for each item
        current.baseItem?.let { repository.incrementWearCount(it.id) }
        current.outerItem?.let { repository.incrementWearCount(it.id) }
        current.shoesItem?.let { repository.incrementWearCount(it.id) }

        onComplete()
    }
}
