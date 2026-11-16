package com.example.weatherapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.models.Day
import java.time.LocalDate
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.weatherapp.WeatherViewModel
import kotlin.collections.emptyList
import kotlin.math.roundToInt
@Composable
fun Forecast(viewModel: WeatherViewModel) {

    val days = viewModel.weather?.forecast?.forecastDays?: emptyList()

    LazyColumn {
        items(days) { fd ->
            val d = fd.day

            Column(
                modifier = Modifier
                    .fillMaxWidth()           // NOT fillMaxSize - see the warning below
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(fd.date)                 // "2026-11-15"
                AsyncImage(
                    model = "https:${d.condition.icon}".replace("/64x64/", "/128x128/"),
                    contentDescription = d.condition.text,
                    modifier = Modifier.size(80.dp),
                )
                Text(d.condition.text)
                Text("${d.maxTempC.roundToInt()}° / ${d.minTempC.roundToInt()}°")
                Text("Max wind ${d.maxWindKph.roundToInt()} kph")
                Text(
                    if (d.totalPrecipMm > 0.0)
                "${d.dailyChanceOfRain}% · ${d.totalPrecipMm} mm"
                else "No precipitation"
                )
                Text("Humidity ${d.avgHumidity.roundToInt()}%")
            }

            HorizontalDivider(modifier = Modifier)
        }
    }
}