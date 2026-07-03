package com.labulaita.eatfish.data

import java.time.LocalDate

data class FoodItem(
    val id: Long = 0,
    val name: String,                // name
    val purchaseDate: LocalDate,     // purchase date
    val expiryDate: LocalDate,       // expiry date
    val quantity: Int = 1,           // quantity
    val unit: String = "个",          // unit
    val consumed: Boolean = false    // consumed?
)
