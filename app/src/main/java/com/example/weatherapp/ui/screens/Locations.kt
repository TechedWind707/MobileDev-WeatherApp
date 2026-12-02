package com.example.weatherapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.weatherapp.WeatherViewModel

@Composable
private fun SectionLabel(displayText: String) {
    Text(
        text = displayText,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}
@Composable
private fun LocationRow(
    icon : ImageVector,
    title: String,
    selected : Boolean,
    onClick: () -> Unit,
    trailing : (@Composable () -> Unit)? = null
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ){
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ){
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon (Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun Locations(viewModel: WeatherViewModel, navController: NavController) {

    val weather = viewModel.weather
    val error = viewModel.error
    var query by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)){
        // ---- 2. SAVED LOCATIONS
        SectionLabel("SAVED LOCATIONS")

        if (viewModel.savedLocations.isEmpty()) {
            Text(
                text = "No saved locations yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LocationRow(
            icon = Icons.Filled.Place,
            title = viewModel.myLocationLabel ?: "My Location",
            selected = viewModel.isMyLocationSelected,
            onClick = {
                viewModel.loadForDeviceLocation()
                navController.popBackStack()
            },
        trailing = {
                if (viewModel.isMyLocationSelected) {
                    Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                }
            },
        )

        viewModel.savedLocations.forEach { saved ->
            LocationRow(
                icon = Icons.Filled.Place,
                title = "${saved.name}, ${saved.region}",
                selected = false,
                onClick = {
                    viewModel.loadWeather("${saved.lat},${saved.lon}")
                    navController.popBackStack()
                },
                trailing = {
                    IconButton(onClick = { viewModel.removeSavedLocation(saved) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove")
                    }
                },
            )
        }

        // ---- 3. SEARCH
        SectionLabel("SEARCH")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },       // each keystroke lands here
                label = { Text("Search Canadian cities") },
                singleLine = true,
                modifier = Modifier.weight(1f),       // field takes the spare width
            )
            Button(
                onClick = { viewModel.searchCity(query) },
                enabled = query.isNotBlank(),
            ) { Text("ADD") }
        }

// feedback when nothing matched
        viewModel.searchMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

// matches, each one tappable to save
        viewModel.searchResults.forEach { city ->
            LocationRow(
                icon = Icons.Filled.Place,
                title = "${city.name}, ${city.region}",
                selected = false,
                onClick = { viewModel.addSavedCity(city) },     // tap the row = save it
                trailing = { Icon(Icons.Filled.Add, contentDescription = "Add") },
            )
        }

    }
}

