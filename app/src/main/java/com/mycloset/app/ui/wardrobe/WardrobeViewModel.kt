package com.mycloset.app.ui.wardrobe

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.mycloset.app.data.ClothingCategory
import com.mycloset.app.data.ClothingDatabase
import com.mycloset.app.data.ClothingItem
import com.mycloset.app.data.ClothingRepository
import com.mycloset.app.utils.FileUtils
import kotlinx.coroutines.launch

class WardrobeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ClothingRepository
    val allItems: LiveData<List<ClothingItem>>

    val wardrobeList: LiveData<List<WardrobeListItem>>

    init {
        val dao = ClothingDatabase.getDatabase(application).clothingDao()
        repository = ClothingRepository(dao)
        allItems = repository.allItems

        wardrobeList = allItems.map { items ->
            buildWardrobeList(items)
        }
    }

    private fun buildWardrobeList(items: List<ClothingItem>): List<WardrobeListItem> {
        val result = mutableListOf<WardrobeListItem>()
        val grouped = items.groupBy { it.category }

        for (category in ClothingCategory.values()) {
            val categoryItems = grouped[category.name] ?: continue
            if (categoryItems.isEmpty()) continue
            result.add(WardrobeListItem.Header(category.displayName, categoryItems.size))
            categoryItems.forEach { result.add(WardrobeListItem.ClothingEntry(it)) }
        }
        return result
    }

    fun delete(item: ClothingItem) = viewModelScope.launch {
        FileUtils.deleteImage(item.imagePath)
        repository.delete(item)
    }
}
