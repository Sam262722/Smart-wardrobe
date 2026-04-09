package com.example.wardrobemodel2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wardrobemodel2.data.ClothingItem
import com.example.wardrobemodel2.data.ClothingType
import com.example.wardrobemodel2.data.LaundryStatus
import com.example.wardrobemodel2.data.WardrobeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WardrobeViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _selectedType = MutableStateFlow<ClothingType?>(null)
    val selectedType: StateFlow<ClothingType?> = _selectedType

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val clothingItems: StateFlow<List<ClothingItem>> = _selectedType
        .flatMapLatest { type ->
            if (type == null) repository.allClothingItems
            else repository.getItemsByType(type)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectType(type: ClothingType?) {
        _selectedType.value = type
    }

    fun markAsDirty(item: ClothingItem) {
        viewModelScope.launch {
            repository.updateItem(item.copy(laundryStatus = LaundryStatus.TO_WASH))
        }
    }

    fun addItem(item: ClothingItem) {
        viewModelScope.launch {
            repository.insertItem(item)
        }
    }
}

class WardrobeViewModelFactory(private val repository: WardrobeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WardrobeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WardrobeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
