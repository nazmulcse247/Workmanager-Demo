package com.iamnazmul.workmanagerdemo

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // Foreground permissions launcher
    private val foregroundPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

            if (fineGranted || coarseGranted) {
                // ✅ Foreground granted
                Toast.makeText(this, "Foreground location granted", Toast.LENGTH_LONG).show()

                // Request background permission if Android 10+
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    showBackgroundPermissionDialog()
                } else {
                    // Start WorkManager immediately for pre-Android 10
                    WorkManagerHelper.startLocationTracking(this)
                }

            } else {
                // ❌ Foreground denied
                if (!shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    Toast.makeText(this, "Go to settings to enable location", Toast.LENGTH_LONG).show()
                }
            }
        }

    // Background permission launcher (Android 10+)
    private val backgroundPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                Toast.makeText(this, "Background location granted", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Background location denied. WorkManager won't run in background.", Toast.LENGTH_LONG).show()
            }

            // Start WorkManager anyway (foreground tracking will work)
            WorkManagerHelper.startLocationTracking(this)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestForegroundPermissions()
    }

    private fun requestForegroundPermissions() {
        foregroundPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun showBackgroundPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle("Allow Background Location")
            .setMessage("To track location every 15 minutes, please allow 'All the time' in the next screen.")
            .setPositiveButton("Continue") { _, _ ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    backgroundPermissionLauncher.launch(
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}