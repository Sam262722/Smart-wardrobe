package com.example.wardrobemodel2.data

import kotlinx.coroutines.flow.Flow

class WardrobeRepository(private val wardrobeDao: WardrobeDao) {
    val allClothingItems: Flow<List<ClothingItem>> = wardrobeDao.getAllClothingItems()
    val allOutfits: Flow<List<Outfit>> = wardrobeDao.getAllOutfits()

    fun getItemsByType(type: ClothingType): Flow<List<ClothingItem>> = 
        wardrobeDao.getClothingItemsByType(type)

    fun getItemsByStatus(status: LaundryStatus): Flow<List<ClothingItem>> = 
        wardrobeDao.getClothingItemsByLaundryStatus(status)

    suspend fun insertItem(item: ClothingItem) = wardrobeDao.insertClothingItem(item)
    suspend fun updateItem(item: ClothingItem) = wardrobeDao.updateClothingItem(item)
    suspend fun deleteItem(item: ClothingItem) = wardrobeDao.deleteClothingItem(item)

    suspend fun insertOutfit(outfit: Outfit) = wardrobeDao.insertOutfit(outfit)
    suspend fun deleteOutfit(outfit: Outfit) = wardrobeDao.deleteOutfit(outfit)
}
