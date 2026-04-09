package com.example.wardrobemodel2.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WardrobeDao {
    @Query("SELECT * FROM clothing_items")
    fun getAllClothingItems(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE type = :type")
    fun getClothingItemsByType(type: ClothingType): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE laundryStatus = :status")
    fun getClothingItemsByLaundryStatus(status: LaundryStatus): Flow<List<ClothingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClothingItem(item: ClothingItem)

    @Update
    suspend fun updateClothingItem(item: ClothingItem)

    @Delete
    suspend fun deleteClothingItem(item: ClothingItem)

    @Query("SELECT * FROM outfits")
    fun getAllOutfits(): Flow<List<Outfit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: Outfit)

    @Delete
    suspend fun deleteOutfit(outfit: Outfit)
}
