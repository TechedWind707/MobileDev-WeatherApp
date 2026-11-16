package com.example.weatherapp.data

import com.example.weatherapp.data.dao.CityResult
import com.example.weatherapp.data.dao.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("v1/forecast.json")
    suspend fun getForecast(
        @Query("key") key: String,
        @Query("q") query: String,          // "44.6714,-63.5772" or "Halifax" or "Toronto"
        @Query("days") days: Int,
        @Query("aqi") aqi: String,
        @Query("alerts") alerts: String
    ): WeatherResponse

    @GET("v1/search.json")
    suspend fun searchCity(
        @Query("key") key: String,
        @Query("q") query: String
    ): Response<List<CityResult>>;
}
