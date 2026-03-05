package com.mycloset.app.data

import androidx.lifecycle.LiveData

class ClothingRepository(private val dao: ClothingDao) {

    val allItems: LiveData<List<ClothingItem>> = dao.getAllItems()

    fun getItemsByCategory(category: String): LiveData<List<ClothingItem>> =
        dao.getItemsByCategory(category)

    suspend fun getItemsByCategorySync(category: String): List<ClothingItem> =
        dao.getItemsByCategorySync(category)

    suspend fun getRandomItemByCategory(category: String): ClothingItem? =
        dao.getRandomItemByCategory(category)

    suspend fun insert(item: ClothingItem): Long = dao.insert(item)

    suspend fun delete(item: ClothingItem) = dao.delete(item)

    suspend fun update(item: ClothingItem) = dao.update(item)

    suspend fun incrementWearCount(id: Long) = dao.incrementWearCount(id)

    // --- Outfits ---
    val allOutfits: LiveData<List<Outfit>> = dao.getAllOutfits()
    suspend fun insertOutfit(outfit: Outfit) = dao.insertOutfit(outfit)
    suspend fun deleteOutfit(outfit: Outfit) = dao.deleteOutfit(outfit)
    
    // --- Analytics ---
    val outfitCount: LiveData<Int> = dao.getOutfitCount()
    val totalItemsCount: LiveData<Int> = dao.getTotalItemsCount()
    val mostWornCategory: LiveData<String?> = dao.getMostWornCategory()

    val allOutfitsWithItems: LiveData<List<OutfitWithItems>> = androidx.lifecycle.MediatorLiveData<List<OutfitWithItems>>().apply {
        var items: List<ClothingItem> = emptyList()
        var outfitsList: List<Outfit> = emptyList()

        fun update() {
            val itemsMap = items.associateBy { it.id }
            value = outfitsList.map { outfit ->
                OutfitWithItems(
                    outfit = outfit,
                    baseItem = itemsMap[outfit.baseItemId],
                    outerItem = itemsMap[outfit.outerItemId],
                    shoesItem = itemsMap[outfit.shoesItemId]
                )
            }
        }

        addSource(dao.getAllItems()) { items = it; update() }
        addSource(dao.getAllOutfits()) { outfitsList = it; update() }
    }
}
