package com.example.weatherapp.data

import android.content.Context
import android.graphics.Region
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class SavedLocations(
    val name: String,
    val region: String,
    var lat : Double,
    var lon: Double,
)

class SavedLocationsStore (context: Context){
    private val prefs = context.getSharedPreferences("weather_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<SavedLocations>{
        val raw = prefs.getString("saved_locations", null) ?: return emptyList()
        val type = object : TypeToken<List<SavedLocations>>() {}.type
        return runCatching { gson.fromJson<List<SavedLocations>>(raw, type) }.getOrDefault(emptyList())
        }

fun save(list: List<SavedLocations>){
    prefs.edit().putString("saved_locations", gson.toJson(list)).apply()
}
    }