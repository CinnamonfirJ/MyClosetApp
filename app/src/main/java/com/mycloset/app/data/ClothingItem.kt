package com.mycloset.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clothing_items")
data class ClothingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,       // BASE, OUTER, ACCESSORIES, SHOES
    val type: String,
    val primaryColor: String = "#FFFFFF",
    val imagePath: String,
    val isFavorite: Boolean = false,
    val wearCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ClothingCategory(val displayName: String) {
    BASE("Base"),
    OUTER("Outer"),
    ACCESSORIES("Accessories"),
    SHOES("Shoes")
}
