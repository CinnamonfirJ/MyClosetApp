package com.mycloset.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "outfits")
data class Outfit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val baseItemId: Long?,
    val outerItemId: Long?,
    val shoesItemId: Long?,
    val accessoriesItemId: Long?,
    val createdAt: Long = System.currentTimeMillis()
)

data class OutfitWithItems(
    val outfit: Outfit,
    val baseItem: ClothingItem?,
    val outerItem: ClothingItem?,
    val shoesItem: ClothingItem?
)
