package com.example.weatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.weatherapp.WeatherViewModel
import kotlin.math.roundToInt

@Composable
fun Current(viewModel: WeatherViewModel) {

    val weather = viewModel.weather
    val error = viewModel.error

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
        }

        // Nothing to show yet. Not gated on isLoading, because the location lookup
        // happens before loadWeather() flips that flag.
        if (weather == null && error == null) {
            CircularProgressIndicator(Modifier.padding(top = 48.dp))
            return@Column
        }

        weather?.let { w ->
            val c = w.current

            AsyncImage(
                model = "https:${c.condition.icon}".replace("/64x64/", "/128x128/"),
                contentDescription = c.condition.text,
                modifier = Modifier.size(150.dp),
            )

            // HERO - the number people actually came for
            Text(
                text = "${c.tempC.roundToInt()}°C",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = c.condition.text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Feels like ${c.feelsLikeC.roundToInt()}°C",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(28.dp))

            // SIDE BY SIDE - two stat cards per row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatCard(
                    label = "WIND",
                    value = "${c.windKph.roundToInt()} kph ${c.windDir}",
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = "HUMIDITY",
                    value = "${c.humidity}%",
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatCard(
                    label = "PRECIPITATION",
                    value = if (c.precipMm > 0.0) {
                        "${c.chanceOfRain}% · ${c.precipMm} mm"
                    } else {
                        "None"
                    },
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    label = "UPDATED",
                    value = c.lastUpdated.substringAfter(" "),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

/**
 * One labelled value inside its own box - used on the Current screen.
 */
@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
