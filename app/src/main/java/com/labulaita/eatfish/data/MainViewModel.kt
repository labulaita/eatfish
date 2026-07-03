package com.labulaita.eatfish.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = JsonStorage(application)
    private var nextId = 1L
    private val _items = MutableStateFlow<List<FoodItem>>(emptyList())
    val foodItems: StateFlow<List<FoodItem>> = _items.asStateFlow()

    init {
        _items.value = storage.load()
        nextId = (_items.value.maxOfOrNull { it.id } ?: 0) + 1
    }

    private fun save() {
        storage.save(_items.value)
    }

    fun add(item: FoodItem) = viewModelScope.launch {
        _items.value = _items.value + item.copy(id = nextId++)
        save()
    }

    fun consume(item: FoodItem, used: Double) = viewModelScope.launch {
        val remaining = (item.remaining - used).coerceAtLeast(0.0)
        _items.value = _items.value.map {
            if (it.id == item.id) it.copy(remaining = if (remaining <= 0) 0.0 else remaining, consumed = remaining <= 0)
            else it
        }
        save()
    }

    fun markConsumed(item: FoodItem) = viewModelScope.launch {
        _items.value = _items.value.map {
            if (it.id == item.id) it.copy(remaining = 0.0, consumed = true)
            else it
        }
        save()
    }

    fun delete(item: FoodItem) = viewModelScope.launch {
        _items.value = _items.value.filter { it.id != item.id }
        save()
    }
}
