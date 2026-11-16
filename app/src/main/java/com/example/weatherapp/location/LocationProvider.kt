package com.example.weatherapp.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.withTimeoutOrNull

class LocationProvider (private val context: Context){

    private val client = LocationServices.getFusedLocationProviderClient(context)

    suspend fun getDeviceLocation(): Pair<Double, Double>? {
        // Never let the caller wait forever. On a device with no fix (indoors, or an
        // emulator with no mock location) getCurrentLocation() waits indefinitely,
        // which leaves the UI on a blank screen with no spinner.
        return withTimeoutOrNull(8_000L) {
            // 1. cached fix first - instant, costs nothing
            val last = client.lastLocation.await()
            if (last != null) return@withTimeoutOrNull last.latitude to last.longitude

            // 2. no cache, ask for a fresh one
            try {
                val fresh = client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    CancellationTokenSource().token,
                ).await()
                fresh?.let { it.latitude to it.longitude }
            } catch (e: SecurityException) {
                null      // permission revoked between check and call
            }
        }
    }
}

fun hasLocationPermission(context: Context): Boolean {
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return coarse || fine
}