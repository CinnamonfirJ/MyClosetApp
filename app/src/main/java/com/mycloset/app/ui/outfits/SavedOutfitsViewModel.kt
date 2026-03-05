package com.mycloset.app.ui.outfits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.mycloset.app.data.ClothingDatabase
import com.mycloset.app.data.ClothingRepository
import com.mycloset.app.data.Outfit
import com.mycloset.app.data.OutfitWithItems
import kotlinx.coroutines.launch

class SavedOutfitsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository
    val outfits: LiveData<List<OutfitWithItems>>

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
        outfits = repository.allOutfitsWithItems
    }

    fun deleteOutfit(outfit: Outfit) = viewModelScope.launch {
        repository.deleteOutfit(outfit)
    }
}
