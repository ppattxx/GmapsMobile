package com.rafika.gmapsmobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private companion object {
        const val DEFAULT_ZOOM_LEVEL = 15f
        const val MIN_LATITUDE = -90.0
        const val MAX_LATITUDE = 90.0
        const val MIN_LONGITUDE = -180.0
        const val MAX_LONGITUDE = 180.0
    }

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var latitudeInput: TextInputEditText
    private lateinit var longitudeInput: TextInputEditText
    private lateinit var searchButton: Button
    private lateinit var myLocationButton: FloatingActionButton

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val hasFineLocationPermission = permissions.getOrDefault(
            Manifest.permission.ACCESS_FINE_LOCATION,
            false
        )
        val hasCoarseLocationPermission = permissions.getOrDefault(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            false
        )

        when {
            hasFineLocationPermission || hasCoarseLocationPermission -> {
                getCurrentLocation()
            }
            else -> {
                showToast("Izin lokasi ditolak")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initializeComponents()
        setupMap()
        setupClickListeners()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        configureMapSettings()
        requestLocationPermission()
    }

    private fun initializeComponents() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        latitudeInput = findViewById(R.id.et_lat)
        longitudeInput = findViewById(R.id.et_lng)
        searchButton = findViewById(R.id.btn_search)
        myLocationButton = findViewById(R.id.fab_my_location)
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    private fun setupClickListeners() {
        searchButton.setOnClickListener { addMarkerFromInput() }
        myLocationButton.setOnClickListener { getCurrentLocation() }
    }

    private fun configureMapSettings() {
        map.uiSettings.apply {
            isZoomControlsEnabled = true
            isIndoorLevelPickerEnabled = true
            isCompassEnabled = true
            isMapToolbarEnabled = true
        }
    }

    private fun requestLocationPermission() {
        if (hasLocationPermission()) {
            getCurrentLocation()
        } else {
            launchPermissionRequest()
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launchPermissionRequest() {
        locationPermissionRequest.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun getCurrentLocation() {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }

        map.isMyLocationEnabled = true
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val currentPosition = LatLng(it.latitude, it.longitude)
                animateCameraToPosition(currentPosition)
            } ?: run {
                showToast("Gagal mendapatkan lokasi. Aktifkan GPS Anda.")
            }
        }
    }

    private fun addMarkerFromInput() {
        val latitudeText = latitudeInput.text.toString()
        val longitudeText = longitudeInput.text.toString()

        if (latitudeText.isEmpty() || longitudeText.isEmpty()) {
            showToast("Latitude dan Longitude tidak boleh kosong")
            return
        }

        try {
            val latitude = latitudeText.toDouble()
            val longitude = longitudeText.toDouble()

            if (!isValidCoordinate(latitude, longitude)) {
                showToast("Koordinat tidak valid")
                return
            }

            val position = LatLng(latitude, longitude)
            addMarkerAtPosition(position, "Marker dari Input")
            animateCameraToPosition(position)
        } catch (e: NumberFormatException) {
            showToast("Input koordinat tidak valid")
        }
    }

    private fun isValidCoordinate(latitude: Double, longitude: Double): Boolean {
        return latitude in MIN_LATITUDE..MAX_LATITUDE &&
                longitude in MIN_LONGITUDE..MAX_LONGITUDE
    }

    private fun addMarkerAtPosition(position: LatLng, title: String) {
        map.addMarker(
            MarkerOptions()
                .position(position)
                .title(title)
        )
    }

    private fun animateCameraToPosition(position: LatLng) {
        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(position, DEFAULT_ZOOM_LEVEL)
        )
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}