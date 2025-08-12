package com.example.mylocation

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat

class LocationTrack(private val context: Context) : Service(), LocationListener {

    private var locationManager: LocationManager? = null
    private var location: Location? = null
    private var latitude = 0.0
    private var longitude = 0.0

    private var checkGPS = false
    private var checkNetwork = false
    private var canGetLocation = false

    companion object {
        private const val MIN_DISTANCE_CHANGE_FOR_UPDATES = 10f // meters
        private const val MIN_TIME_BW_UPDATES = 1000 * 60L      // 1 minute
    }

    init {
        getLocation()
    }

    private fun getLocation(): Location? {
        try {
            locationManager = context.getSystemService(LOCATION_SERVICE) as LocationManager

            checkGPS = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
            checkNetwork = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true

            if (!checkGPS && !checkNetwork) {
                Toast.makeText(context, "No Service Provider available", Toast.LENGTH_SHORT).show()
            } else {
                canGetLocation = true

                if (checkPermissions()) {
                    if (checkGPS) {
                        try {
                            locationManager?.requestLocationUpdates(
                                LocationManager.GPS_PROVIDER,
                                MIN_TIME_BW_UPDATES,
                                MIN_DISTANCE_CHANGE_FOR_UPDATES,
                                this
                            )
                            location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                            location?.let {
                                latitude = it.latitude
                                longitude = it.longitude
                            }
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    }

                    // Optional: Network fallback
                    /*
                    if (checkNetwork) {
                        try {
                            locationManager?.requestLocationUpdates(
                                LocationManager.NETWORK_PROVIDER,
                                MIN_TIME_BW_UPDATES,
                                MIN_DISTANCE_CHANGE_FOR_UPDATES,
                                this
                            )
                            location = locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                            location?.let {
                                latitude = it.latitude
                                longitude = it.longitude
                            }
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    }
                    */
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return location
    }


    private fun checkPermissions(): Boolean {
        return ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun getLatitude(): Double = location?.latitude ?: latitude

    fun getLongitude(): Double = location?.longitude ?: longitude

    fun canGetLocation(): Boolean = canGetLocation

    fun showSettingsAlert() {
        AlertDialog.Builder(context)
            .setTitle("GPS is not Enabled!")
            .setMessage("Do you want to turn on GPS?")
            .setPositiveButton("Yes") { _, _ ->
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    fun stopListener() {
        if (locationManager != null && checkPermissions()) {
            locationManager?.removeUpdates(this)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onLocationChanged(location: Location) {
        this.location = location
        latitude = location.latitude
        longitude = location.longitude
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
}
