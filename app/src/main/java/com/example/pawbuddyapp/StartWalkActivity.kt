package com.example.pawbuddyapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.pawbuddyapp.data.WalkDatabase
import com.example.pawbuddyapp.data.WalkEntity
import com.example.pawbuddyapp.data.WalkRepository
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.*

class StartWalkActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    private var mMap: GoogleMap? = null
    private var pathPoints = mutableListOf<LatLng>()
    private var pathPolyline: Polyline? = null

    // Walk session state
    private var isWalking = false
    private var startTime = 0L
    private val timerHandler = Handler(Looper.getMainLooper())

    private lateinit var timerText: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start_walk)

        // --- UI ---
        timerText = findViewById(R.id.timerText)
        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)

        btnStop.isEnabled = false

        // --- Map ---
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapContainer) as SupportMapFragment
        mapFragment.getMapAsync(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // --- Start Walk ---
        btnStart.setOnClickListener {
            if (!isWalking) {
                isWalking = true
                startTime = System.currentTimeMillis()
                btnStart.isEnabled = false
                btnStop.isEnabled = true
                pathPoints.clear()
                timerHandler.post(timerRunnable)
                startLocationUpdates()
            }
        }

        // --- Stop Walk ---
        btnStop.setOnClickListener {
            if (isWalking) {
                isWalking = false
                btnStart.isEnabled = true
                btnStop.isEnabled = false

                fusedLocationClient.removeLocationUpdates(locationCallback)
                timerHandler.removeCallbacks(timerRunnable)

                val duration = timerText.text.toString()
                val distanceKm = calculateTotalDistance()

                saveWalkToDb(duration, distanceKm)
            }
        }
    }

    // ----------------------------
    // TIMER
    // ----------------------------
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isWalking) {
                val elapsed = System.currentTimeMillis() - startTime
                val seconds = (elapsed / 1000) % 60
                val minutes = (elapsed / 1000 / 60) % 60
                val hours = (elapsed / 1000 / 3600)

                timerText.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                timerHandler.postDelayed(this, 1000)
            }
        }
    }

    // ----------------------------
    // MAP READY
    // ----------------------------
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap?.uiSettings?.isZoomControlsEnabled = true
    }

    // ----------------------------
    // LOCATION UPDATES
    // ----------------------------
    private fun startLocationUpdates() {

        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 2000
        ).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (loc in result.locations) {
                    updateMap(loc)
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1001
            )
            return
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    // ----------------------------
    // MAP POLYLINE UPDATE
    // ----------------------------
    private fun updateMap(location: Location) {
        val point = LatLng(location.latitude, location.longitude)
        pathPoints.add(point)

        if (pathPolyline == null) {
            pathPolyline = mMap?.addPolyline(
                PolylineOptions()
                    .width(12f)
                    .color(0xFFFF6600.toInt()) // orange
            )
        }

        pathPolyline?.points = pathPoints
        mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(point, 17f))
    }

    // ----------------------------
    // DISTANCE CALCULATION
    // ----------------------------
    private fun calculateTotalDistance(): Double {
        var total = 0.0
        for (i in 1 until pathPoints.size) {
            total += distanceBetween(pathPoints[i - 1], pathPoints[i])
        }
        return total
    }

    private fun distanceBetween(a: LatLng, b: LatLng): Double {
        val R = 6371e3 // meters
        val φ1 = a.latitude.toRadians()
        val φ2 = b.latitude.toRadians()
        val Δφ = (b.latitude - a.latitude).toRadians()
        val Δλ = (b.longitude - a.longitude).toRadians()

        val h = sin(Δφ / 2).pow(2.0) +
                cos(φ1) * cos(φ2) * sin(Δλ / 2).pow(2.0)

        val c = 2 * atan2(sqrt(h), sqrt(1 - h))
        return (R * c) / 1000 // return km
    }

    private fun Double.toRadians() = this * Math.PI / 180

    // ----------------------------
    // SAVE WALK TO ROOM DATABASE
    // ----------------------------
    private fun saveWalkToDb(duration: String, distance: Double) {

        val date = android.text.format.DateFormat.format(
            "yyyy-MM-dd",
            java.util.Date()
        ).toString()

        val db = WalkDatabase.getInstance(this)
        val repo = WalkRepository(db.walkDao())

        val walk = WalkEntity(
            date = date,
            duration = duration,
            distanceKm = distance
        )

        CoroutineScope(Dispatchers.IO).launch {
            repo.addWalk(walk)
        }
    }
}
