package com.labulaita.eatfish.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FoodRepository {
    private var nextId = 1L
    private val _items = MutableStateFlow<List<FoodItem>>(emptyList())
    val items: Flow<List<FoodItem>> = _items

    fun add(item: FoodItem) {
        val newItem = item.copy(id = nextId++)
        _items.value = _items.value + newItem
    }

    fun update(item: FoodItem) {
        _items.value = _items.value.map { if (it.id == item.id) item else it }
    }

    fun delete(item: FoodItem) {
        _items.value = _items.value.filter { it.id != item.id }
    }
}
