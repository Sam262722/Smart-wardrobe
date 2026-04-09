package com.example.wardrobemodel2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wardrobemodel2.data.ClothingItem
import com.example.wardrobemodel2.data.LaundryStatus
import com.example.wardrobemodel2.data.WardrobeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LaundryViewModel(private val repository: WardrobeRepository) : ViewModel() {

    val allItems: StateFlow<List<ClothingItem>> = repository.allClothingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun advanceStatus(item: ClothingItem) {
        val nextStatus = when (item.laundryStatus) {
            LaundryStatus.TO_WASH -> LaundryStatus.DRYING
            LaundryStatus.DRYING -> LaundryStatus.FOLDED
            LaundryStatus.FOLDED -> LaundryStatus.READY
            LaundryStatus.READY -> LaundryStatus.TO_WASH // Cycle back or do nothing
            LaundryStatus.OUT -> LaundryStatus.TO_WASH
        }
        viewModelScope.launch {
            repository.updateItem(item.copy(laundryStatus = nextStatus))
        }
    }
}

class LaundryViewModelFactory(private val repository: WardrobeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LaundryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LaundryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
