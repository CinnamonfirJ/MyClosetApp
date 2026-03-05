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
}
