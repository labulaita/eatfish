package com.labulaita.eatfish.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.time.LocalDate

class JsonStorage(private val context: Context) {
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter())
        .create()
    private val filename = "eatfish_data.json"

    fun load(): List<FoodItem> {
        return try {
            val json = context.openFileInput(filename).bufferedReader().readText()
            gson.fromJson(json, object : TypeToken<List<FoodItem>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(items: List<FoodItem>) {
        context.openFileOutput(filename, Context.MODE_PRIVATE)
            .bufferedWriter().use { it.write(gson.toJson(items)) }
    }
}
