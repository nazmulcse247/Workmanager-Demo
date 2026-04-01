package com.iamnazmul.workmanagerdemo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters


class LocationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {

        val provider = LocationProvider(applicationContext)

        val location = provider.getAccurateLocation()

        return if (location != null) {

            val lat = location.latitude
            val lng = location.longitude

            Log.d("Worker", "Lat: $lat Lng: $lng")

            // ✅ API Call

            Result.success()

        } else {
            Log.e("Worker", "Location still null")
            Result.retry()
        }
    }
}