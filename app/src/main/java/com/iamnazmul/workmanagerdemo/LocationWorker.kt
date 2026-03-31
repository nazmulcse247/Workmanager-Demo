package com.iamnazmul.workmanagerdemo
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(applicationContext)

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {

        return try {
            val location = getLastLocation()
            location?.let {
                val lat = it.latitude
                val lng = it.longitude

                Log.d("WorkManager", "Lat: $lat Lng: $lng")

                // ✅ Call your API here
                // api.sendLocation(lat, lng)

            } ?: run {
                Log.e("WorkManager", "Location null")
                return Result.retry()
            }

            Result.success()

        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun getLastLocation(): Location? =
        suspendCancellableCoroutine { cont ->

            if (ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                cont.resume(null) // ❗ IMPORTANT: resume coroutine
                return@suspendCancellableCoroutine
            }

            fusedLocationClient.lastLocation
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resume(null) }
        }
}