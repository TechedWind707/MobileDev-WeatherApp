package com.example.weatherapp

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.SavedLocations
import com.example.weatherapp.data.WeatherApi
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

//
//    var savedLocations by mutableStateOf<List<SavedLocations>>(store.load())
//    private set

    //Implement Retrofit to fetch weather data from the API
    private val api = Retrofit.Builder()
        .baseUrl("https://api.weatherapi.com/") // API hostname
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(WeatherApi::class.java)

    fun loadWeather(query: String){
        viewModelScope.launch {
            isLoading = true
            try{
                weather = api.getForecast(
                    key = BuildConfig.WEATHER_API_KEY,
                    query = query,
                    days = 7,
                    aqi = "no",
                    alerts = "no"
                )
                error = null
            } catch (e: Exception){
                Log.e("WeatherViewModel", "Error fetching weather data", e)
                error = e.message
            } finally {
                isLoading = false
            }
        }
    }

    fun loadForDeviceLocation(){
       viewModelScope.launch {
           val loc = LocationProvider(getApplication()).getDeviceLocation()
           loadWeather(loc?.let { "${it.first},${it.second}" } ?: "Halifax")
       }
    }

}