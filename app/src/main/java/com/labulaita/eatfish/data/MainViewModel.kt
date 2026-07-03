package com.labulaita.eatfish.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = FoodRepository()

    val foodItems: StateFlow<List<FoodItem>> = repository.items
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addFoodItem(item: FoodItem) {
        viewModelScope.launch {
            repository.add(item)
        }
    }

    fun markAsConsumed(item: FoodItem) {
        viewModelScope.launch {
            repository.update(item.copy(consumed = true))
        }
    }

    fun deleteFoodItem(item: FoodItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }
}
