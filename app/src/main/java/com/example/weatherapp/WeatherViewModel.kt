package com.example.weatherapp

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.SavedLocations
import com.example.weatherapp.data.SavedLocationsStore
import com.example.weatherapp.data.WeatherApi
import com.example.weatherapp.data.dao.CityResult
import com.example.weatherapp.data.dao.WeatherResponse
import com.example.weatherapp.location.LocationProvider
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherViewModel(app: Application) : AndroidViewModel(app){

    var weather by mutableStateOf<WeatherResponse?>(null)
    private set

    var isLoading by mutableStateOf(false)
    private set

    var error by mutableStateOf<String?>(null)
    private set

    private val store = SavedLocationsStore(app)
    var savedLocations by mutableStateOf<List<SavedLocations>>(store.load())
    private set

    var searchResults by mutableStateOf<List<CityResult>>(emptyList())
        private set

    var searchMessage by mutableStateOf<String?>(null)
        private set

    var myLocationLabel by mutableStateOf<String?>(null)   // null = no permission / no fix
        private set

    var isMyLocationSelected by mutableStateOf(true)
        private set

    //Implement Retrofit to fetch weather data from the API
    private val api = Retrofit.Builder()
        .baseUrl("https://api.weatherapi.com/") // API hostname
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    fun loadWeather(query: String){
        viewModelScope.launch {
            fetchWeather(query)
            isMyLocationSelected = false
//            try{
//                weather = api.getForecast(
//                    key = BuildConfig.WEATHER_API_KEY,
//                    query = query,
//                    days = 7,
//                    aqi = "no",
//                    alerts = "no"
//                )
//                error = null
//            } catch (e: Exception){
//                Log.e("WeatherViewModel", "Error fetching weather data", e)
//                error = e.message
//            } finally {
//                isLoading = false
//            }
        }
    }

    fun loadForDeviceLocation() {
        viewModelScope.launch {
            val loc = LocationProvider(getApplication()).getDeviceLocation()

            // Never bail out: no fix / no permission still has to show *something*.
            val query = loc?.let { "${it.first},${it.second}" } ?: "Halifax"
            fetchWeather(query)

            if (loc != null) {
                isMyLocationSelected = true
                myLocationLabel = weather?.location?.let { "${it.name}, ${it.region}" }
            } else {
                // permission off or no fix - the Locations screen offers "Turn on location"
                isMyLocationSelected = false
                myLocationLabel = null
            }
        }
    }

    // Fetch weather data and handle errors - usable by both loadWeather() and loadForDeviceLocation()
    private suspend fun fetchWeather(query: String) {
        isLoading = true
        try {
            weather = api.getForecast(
                key = BuildConfig.WEATHER_API_KEY,
                query = query, days = 7, aqi = "no", alerts = "no"
            )
            error = null
        } catch (e: Exception) {
            Log.e("WeatherViewModel", "Error fetching weather data", e)
            error = e.message
        } finally {
            isLoading = false
        }
    }

    fun addSavedCity(city: CityResult) {
        val entry = SavedLocations(city.name, city.region, city.lat, city.lon)
        savedLocations = (savedLocations + entry)
            .distinctBy { "${it.name}|${it.region}" }
        store.save(savedLocations)
    }

    fun removeSavedLocation(loc: SavedLocations) {
        savedLocations = savedLocations - loc
        store.save(savedLocations)
    }

    fun searchCity(q: String) {
        if (q.isBlank()) return

        viewModelScope.launch {
            try {
                val matches = api.searchCity(BuildConfig.WEATHER_API_KEY, q)
                    .filter { it.country.equals("Canada", ignoreCase = true) }

                searchResults = matches
                searchMessage = if (matches.isEmpty()) "No Canadian city called \"$q\"" else null
            } catch (e: Exception) {
                Log.e("WeatherViewModel", "Search failed", e)
                searchResults = emptyList()
                searchMessage = "Search failed. Check your connection."
            }
        }
    }
}
