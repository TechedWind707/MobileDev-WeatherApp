package com.example.weatherapp.data.dao

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("location") val location: LocationDto,
    @SerializedName("current") val current: CurrentDto,
    @SerializedName("forecast") val forecast: ForecastDto
)

data class LocationDto(
    @SerializedName("name") val name: String,
    @SerializedName("region") val region: String,
    @SerializedName("country") val country: String,
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double,
)

data class ConditionDto(
    @SerializedName("text") val text: String,
    @SerializedName("icon") val icon: String,
    @SerializedName("code") val code: Int
)

data class CurrentDto(
    @SerializedName("temp_c")         val tempC: Double,
    @SerializedName("feelslike_c")    val feelsLikeC: Double,
    @SerializedName("condition")      val condition: ConditionDto,
    @SerializedName("wind_kph")       val windKph: Double,
    @SerializedName("wind_dir")       val windDir: String,
    @SerializedName("precip_mm")      val precipMm: Double,
    @SerializedName("humidity")       val humidity: Int,
    @SerializedName("chance_of_rain") val chanceOfRain: Int,
    @SerializedName("is_day")         val isDay: Int,
    @SerializedName("last_updated")   val lastUpdated: String,
)

data class ForecastDto(
    @SerializedName("forecastday") val forecastDays: List<ForecastDayDto>
)

data class ForecastDayDto(
    @SerializedName("date") val date: String,
    @SerializedName("day") val day: DayDto
)

data class DayDto(
    @SerializedName("maxtemp_c") val maxTempC: Double,
    @SerializedName("mintemp_c") val minTempC: Double,
    @SerializedName("avgtemp_c") val avgTempC: Double,
    @SerializedName("maxwind_kph") val maxWindKph: Double,
    @SerializedName("totalprecip_mm") val totalPrecipMm: Double,
    @SerializedName("avghumidity") val avgHumidity: Double,
    @SerializedName("daily_chance_of_rain") val dailyChanceOfRain: Int,
    @SerializedName("daily_chance_of_snow") val dailyChanceOfSnow: Int,
    @SerializedName("condition") val condition: ConditionDto
)

data class CityResult(
    @SerializedName("name") val name: String,
    @SerializedName("region") val region: String,
    @SerializedName("country") val country: String,
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double
)