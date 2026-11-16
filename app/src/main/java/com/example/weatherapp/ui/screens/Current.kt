package com.example.weatherapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.models.Day
import java.time.LocalDate
import coil3.compose.AsyncImage
import com.example.weatherapp.WeatherViewModel
import kotlin.math.roundToInt

@Composable
fun Current(viewModel: WeatherViewModel) {

    val weather = viewModel.weather
    val error = viewModel.error

//    val day = Day(
//        date = LocalDate.now(),
//        temperature = 25,
//        description = "Sunny",
//        feelsLike = 27,
//        maxWindSpeed = 10,
//        currentWindDirection = "SW",
//        humidity = 60,
//        resourceId = R.drawable.clear_day,
//        highTemp = 28,
//        lowTemp = 22,
//        chanceOfRain = 10,
//        amountOfRain = null
//    )

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(16.dp))
//            .background(Color(0xFFE0F7FA))
    ) {
        error?.let{
            Text(it, color= MaterialTheme.colorScheme.error)
        }

        weather?.let { w ->
            val c = w.current

            AsyncImage(
                model = "https:${c.condition.icon}".replace("/64x64/", "/128x128/"),
                contentDescription = c.condition.text,
                modifier = Modifier.size(160.dp)
            )

//        Image(
//            modifier = Modifier.height(200.dp),
//            painter = painterResource(id = day.resourceId),
//            contentDescription = day.date.toString()
//        )

//        Text(
//            text = day.description,
//            style = MaterialTheme.typography.headlineMedium
//        )
//
//        Spacer(modifier = Modifier.height(10.dp))
//
//        Text("Temperature:")
//
//        Text(day.temperature.toString() + "°C")
//        Text("Feels like:")
//        Text(day.feelsLike.toString() + "°C")
//        Text("Wind: ")
//        Text("${day.maxWindSpeed} kph ${day.currentWindDirection}")

            Text(c.condition.text, style = MaterialTheme.typography.headlineMedium)
            Text("${c.tempC.roundToInt()}°C")
            Text("Feels like ${c.feelsLikeC.roundToInt()}°C")
            Text("Wind ${c.windKph.roundToInt()} kph ${c.windDir}")
            Text(if (c.precipMm > 0.0) "${c.chanceOfRain}% · ${c.precipMm} mm" else "No precipitation")
            Text("Humidity ${c.humidity}%")
        }
    }
}