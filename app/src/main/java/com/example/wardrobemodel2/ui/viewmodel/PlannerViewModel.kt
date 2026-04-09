package com.example.wardrobemodel2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wardrobemodel2.data.ClothingItem
import com.example.wardrobemodel2.data.ClothingType
import com.example.wardrobemodel2.data.LaundryStatus
import com.example.wardrobemodel2.data.Outfit
import com.example.wardrobemodel2.data.WardrobeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class PlannerViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _suggestedOutfit = MutableStateFlow<List<ClothingItem>?>(null)
    val suggestedOutfit: StateFlow<List<ClothingItem>?> = _suggestedOutfit

    val availableItems = repository.allClothingItems
        .map { items -> items.filter { it.laundryStatus == LaundryStatus.READY } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun generateSuggestion() {
        viewModelScope.launch {
            val items = availableItems.value
            if (items.isEmpty()) return@launch

            val tops = items.filter { it.type == ClothingType.SHIRT || it.type == ClothingType.DRESS }
            val bottoms = items.filter { it.type == ClothingType.PANTS || it.type == ClothingType.SKIRT }
            val shoes = items.filter { it.type == ClothingType.SHOES }

            if (tops.isNotEmpty() && bottoms.isNotEmpty() && shoes.isNotEmpty()) {
                val top = tops.random()
                val matchingBottoms = bottoms.filter { it.season == top.season && it.occasion == top.occasion }
                val matchingShoes = shoes.filter { it.season == top.season && it.occasion == top.occasion }

                val finalBottom = if (matchingBottoms.isNotEmpty()) matchingBottoms.random() else bottoms.random()
                val finalShoes = if (matchingShoes.isNotEmpty()) matchingShoes.random() else shoes.random()

                _suggestedOutfit.value = listOf(top, finalBottom, finalShoes)
            } else {
                _suggestedOutfit.value = null
            }
        }
    }

    fun saveOutfit(name: String, items: List<ClothingItem>) {
        viewModelScope.launch {
            repository.insertOutfit(
                Outfit(
                    name = name,
                    clothingItemIds = items.map { it.id }
                )
            )
            // Update wear count and last worn for items
            items.forEach { item ->
                repository.updateItem(
                    item.copy(
                        wearCount = item.wearCount + 1,
                        lastWorn = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}

class PlannerViewModelFactory(private val repository: WardrobeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlannerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlannerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
