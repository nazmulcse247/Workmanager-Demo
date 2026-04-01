package com.iamnazmul.workmanagerdemo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class LocationProvider(private val context: Context) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getAccurateLocation(): Location? {

        if (!hasPermission()) return null

        // 1️⃣ Try current location
        val current = getCurrentLocation()
        if (current != null) return current

        // 2️⃣ Fallback to last known
        val last = getLastLocation()
        if (last != null) return last

        // 3️⃣ Force request update (best fallback)
        return requestFreshLocation()
    }

    // -----------------------------
    // INTERNAL METHODS
    // -----------------------------

    private fun hasPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): Location? =
        suspendCancellableCoroutine { cont ->

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            )
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }

    @SuppressLint("MissingPermission")
    private suspend fun getLastLocation(): Location? =
        suspendCancellableCoroutine { cont ->

            fusedLocationClient.lastLocation
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(): Location? =
        withTimeoutOrNull(10_000) { // ⏱️ wait max 10 sec

            suspendCancellableCoroutine { cont ->

                val request = LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    1000
                )
                    .setMaxUpdates(1)
                    .build()

                val callback = object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {

                        fusedLocationClient.removeLocationUpdates(this)

                        cont.resume(result.lastLocation)
                    }
                }

                fusedLocationClient.requestLocationUpdates(
                    request,
                    callback,
                    Looper.getMainLooper()
                )

                cont.invokeOnCancellation {
                    fusedLocationClient.removeLocationUpdates(callback)
                }
            }
        }
}