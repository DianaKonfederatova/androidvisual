package com.example.lab1

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.*

class GPSActivity : ComponentActivity() {
    private lateinit var goToMenuButton: Button
    private lateinit var Latitude: TextView
    private lateinit var Longitude: TextView
    private lateinit var Altitude: TextView
    private lateinit var CurrentTime: TextView
    private lateinit var myFusedLocationProviderClient: FusedLocationProviderClient

    val LOG_TAG: String = "LOCATION_ACTIVITY"

    companion object {
        private const val PERMISSION_REQUEST_ACCESS_LOCATION = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gps)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.gps)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        goToMenuButton = findViewById(R.id.back_to_mainmenu)
        myFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        Latitude = findViewById(R.id.lat)
        Longitude = findViewById(R.id.lon)
        Altitude = findViewById(R.id.altitude)
        CurrentTime = findViewById(R.id.time)
    }

    override fun onResume() {
        super.onResume()

        goToMenuButton.setOnClickListener {
            startActivity(Intent(this, MainMenuActivity::class.java))
            finish()
        }
        getCurrentLocation()
    }

    private fun getCurrentLocation() {
        if (!checkPermissions()) {
            handleNoPermissions()
            return
        }

        if (!isLocationEnabled()) {
            handleLocationDisabled()
            return
        }

        requestLocationUpdate()
    }

    private fun handleNoPermissions() {
        Log.w(LOG_TAG,"no permissions")
        Latitude.text = "Permission is not granted"
        Longitude.text = "Permission is not granted"
        requestPermissions()
    }

    private fun handleLocationDisabled() {
        Toast.makeText(applicationContext, "Enable location in settings", Toast.LENGTH_SHORT).show()
        startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }

    private fun requestLocationUpdate() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        myFusedLocationProviderClient.lastLocation.addOnCompleteListener(this) { task ->
            val location: Location? = task.result
            if (location == null) {
                Toast.makeText(applicationContext, "Location not available", Toast.LENGTH_SHORT).show()
            } else {
                Latitude.text = "%.5f".format(location.latitude)
                Longitude.text = "%.5f".format(location.longitude)
                Altitude.text = if (location.hasAltitude()) "%.2f м".format(location.altitude) else "N/A"
                CurrentTime.text = SimpleDateFormat("HH:mm:ss dd.MM.yyyy", Locale.getDefault()).format(Date(location.time))
            }
        }
    }

    private fun requestPermissions() {
        Log.w(LOG_TAG, "requestPermissions()")
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
            PERMISSION_REQUEST_ACCESS_LOCATION
        )
    }

    private fun checkPermissions(): Boolean {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_ACCESS_LOCATION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(applicationContext, "Permission granted", Toast.LENGTH_SHORT).show()
                getCurrentLocation()
            } else {
                Toast.makeText(applicationContext, "Denied by user", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun isLocationEnabled(): Boolean {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
}