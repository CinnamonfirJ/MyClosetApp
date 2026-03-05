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
}
