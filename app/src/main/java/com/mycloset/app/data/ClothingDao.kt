package com.mycloset.app.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface ClothingDao {

    @Query("SELECT * FROM clothing_items ORDER BY category ASC, createdAt DESC")
    fun getAllItems(): LiveData<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE category = :category ORDER BY createdAt DESC")
    fun getItemsByCategory(category: String): LiveData<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE category = :category ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomItemByCategory(category: String): ClothingItem?

    @Query("SELECT * FROM clothing_items WHERE category = :category")
    suspend fun getItemsByCategorySync(category: String): List<ClothingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ClothingItem): Long

    @Delete
    suspend fun delete(item: ClothingItem)

    @Update
    suspend fun update(item: ClothingItem)

    @Query("SELECT COUNT(*) FROM clothing_items WHERE category = :category")
    fun getCountByCategory(category: String): LiveData<Int>

    @Query("UPDATE clothing_items SET wearCount = wearCount + 1 WHERE id = :id")
    suspend fun incrementWearCount(id: Long)

    // --- Outfit Operations ---

    @Query("SELECT * FROM outfits ORDER BY createdAt DESC")
    fun getAllOutfits(): LiveData<List<Outfit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: Outfit): Long

    @Delete
    suspend fun deleteOutfit(outfit: Outfit)

    @Query("SELECT COUNT(*) FROM outfits")
    fun getOutfitCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM clothing_items")
    fun getTotalItemsCount(): LiveData<Int>

    @Query("SELECT category FROM clothing_items GROUP BY category ORDER BY SUM(wearCount) DESC LIMIT 1")
    fun getMostWornCategory(): LiveData<String?>

    @Query("SELECT * FROM clothing_items WHERE id IN (:ids)")
    suspend fun getItemsByIds(ids: List<Long>): List<ClothingItem>
}
