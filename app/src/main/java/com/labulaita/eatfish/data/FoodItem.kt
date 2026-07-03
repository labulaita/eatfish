package com.labulaita.eatfish.data

import java.time.LocalDate

data class FoodItem(
    val id: Long = 0,
    val name: String,
    val category: String = "其他",
    val purchaseDate: LocalDate,
    val expiryDate: LocalDate,
    val totalAmount: Double = 1.0,
    val remaining: Double = 1.0,
    val unit: String = "个",
    val consumed: Boolean = false,
    val notes: String = ""
)
