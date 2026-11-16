package com.example.weatherapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.weatherapp.WeatherViewModel
import com.example.weatherapp.data.dao.ForecastDayDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun Forecast(viewModel: WeatherViewModel) {

    val days: List<ForecastDayDto> =
        viewModel.weather?.forecast?.forecastDays ?: emptyList()

    // Still waiting on data (location lookup + network) - draw nothing but a spinner
    if (days.isEmpty() && viewModel.error == null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(days) { fd ->
            val d = fd.day

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {

                // ---- ROW 1: date / icon / condition left, temps right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prettyDate(fd.date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = "https:${d.condition.icon}"
                                    .replace("/64x64/", "/128x128/"),
                                contentDescription = d.condition.text,
                                modifier = Modifier.size(46.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = d.condition.text,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${d.maxTempC.roundToInt()}°",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${d.minTempC.roundToInt()}°",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                // ---- ROW 2: three stats side by side
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Stat(
                        label = "WIND",
                        value = "${d.maxWindKph.roundToInt()} kph",
                        modifier = Modifier.weight(1f),
                    )
                    Stat(
                        label = "RAIN",
                        value = if (d.totalPrecipMm > 0.0) {
                            "${d.dailyChanceOfRain}% · ${d.totalPrecipMm} mm"
                        } else {
                            "None"
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Stat(
                        label = "HUMID",
                        value = "${d.avgHumidity.roundToInt()}%",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * Muted uppercase label above a slightly bolder value. No background - it already
 * sits inside the day's Card.
 */
@Composable
private fun Stat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

/** "2026-11-15" -> "Sun, Nov 15" */
private fun prettyDate(iso: String): String =
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE, MMM d"))
