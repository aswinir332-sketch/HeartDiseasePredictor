package com.example.heartdiseasepredictor

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class ResultActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val resultTextView = findViewById<TextView>(R.id.resultTextView)
        val result = intent.getStringExtra("risk")

        if (result.equals("HIGH", ignoreCase = true)) {
            resultTextView.text = "High Risk. Please consult a doctor nearby."
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            checkLocationPermissionAndOpenMap()
        } else {
            resultTextView.text = "Low Risk. Keep maintaining your health!"
        }
    }

    private fun checkLocationPermissionAndOpenMap() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST
            )
        } else {
            openMapWithNearbyHospitals()
        }
    }

    private fun openMapWithNearbyHospitals() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                val lat = location?.latitude ?: 13.0827 // Chennai fallback
                val lon = location?.longitude ?: 80.2707

                val uri = Uri.parse("geo:$lat,$lon?q=cardiologist+hospital")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                intent.setPackage("com.google.android.apps.maps")

                try {
                    startActivity(intent)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(this, "Google Maps not installed", Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener {
                val fallbackUri = Uri.parse("geo:13.0827,80.2707?q=cardiologist+hospital")
                val intent = Intent(Intent.ACTION_VIEW, fallbackUri)
                intent.setPackage("com.google.android.apps.maps")
                startActivity(intent)
            }
        } catch (e: SecurityException) {
            Toast.makeText(this, "Permission denied: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openMapWithNearbyHospitals()
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }
}
