package com.example.weatherapp.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.R
import com.example.weatherapp.ui.screens.Forecast
import com.example.weatherapp.ui.screens.Current
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.WeatherViewModel
import com.example.weatherapp.location.hasLocationPermission
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation() {

    val navController = rememberNavController()
    var selectedIndex by remember { mutableIntStateOf(0) } // default set to 0
    // Initialize view model in one place, and pass into the different screens (shared view model)
    val viewModel: WeatherViewModel = viewModel()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.loadForDeviceLocation()
        } else {
            viewModel.loadWeather("Halifax")
        }
    }
        LaunchedEffect(Unit) {
            if (hasLocationPermission(context)) {
                viewModel.loadForDeviceLocation()
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
        }


    Scaffold(
        topBar = {
            TopAppBar(
                colors = topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
//                    containerColor = Color(0xFFB3E5FC),
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
//                title = {
//                    // Re-render when selectedIndex changes
//                    if(selectedIndex == 0){
//                        Text("Halifax, NS - Current Weather")
//                    }
//                    else if(selectedIndex == 1){
//                        Text("Halifax, NS - Forecast")
//                    }
//                }

                title = {
                    // YOUR TURN: re-renders automatically when weather changes
                    val place = viewModel.weather?.location
                    val where = place?.let { "${it.name}, ${it.region}" } ?: "Weather"

                    Text("$where — " + if (selectedIndex == 0) "Current" else "Forecast")
                },
                actions = {
                    IconButton(onClick = { navController.navigate("locations") }) {
                        Icon(Icons.Filled.Place, contentDescription = "Locations")
                    }
                }

            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ) {
                NavigationBarItem(
//                    icon = { Icon(Icons.Filled.Search, contentDescription = "Current Weather") },
                    icon = { Icon(painterResource(id = R.drawable.clock), contentDescription = "Current Weather", modifier = Modifier.size(24.dp)) },
                    label = { Text("Current") },
                    selected = selectedIndex == 0,
                    onClick = {
                        selectedIndex = 0
                        navController.navigate("current") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
//                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Forecast") },
                    icon = { Icon(painterResource(id = R.drawable.calendar), contentDescription = "Forecast",modifier = Modifier.size(24.dp)) },
                    label = { Text("Forecast") },
                    selected = selectedIndex == 1,
                    onClick = {
                        selectedIndex = 1
                        navController.navigate("forecast") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController,
            startDestination = "current",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("current") { Current(
                viewModel = viewModel
            ) }
            composable("forecast") { Forecast(
                viewModel = viewModel
            ) }
        }
    }
}