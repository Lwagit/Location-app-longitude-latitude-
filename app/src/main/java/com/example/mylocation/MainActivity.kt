package com.example.mylocation

import android.Manifest
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val permissions = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    private val permissionsToRequest = mutableListOf<String>()
    private val permissionsRejected = mutableListOf<String>()

    private var locationTrack: LocationTrack? = null

    companion object {
        private const val ALL_PERMISSIONS_RESULT = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        permissionsToRequest.addAll(findUnaskedPermissions(permissions))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && permissionsToRequest.isNotEmpty()) {
            requestPermissions(permissionsToRequest.toTypedArray(), ALL_PERMISSIONS_RESULT)
        }

        val btn = findViewById<Button>(R.id.btn)
        btn.setOnClickListener {
            locationTrack = LocationTrack(this)

            if (locationTrack?.canGetLocation() == true) {
                val latitude = locationTrack?.getLatitude()
                val longitude = locationTrack?.getLongitude()

                Toast.makeText(
                    this,
                    "Latitude: $latitude\nLongitude: $longitude",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                locationTrack?.showSettingsAlert()
            }
        }
    }

    private fun findUnaskedPermissions(wanted: List<String>): List<String> {
        return wanted.filter { !hasPermission(it) }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == ALL_PERMISSIONS_RESULT) {
            permissionsRejected.clear()

            for (i in permissions.indices) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    permissionsRejected.add(permissions[i])
                }
            }

            if (permissionsRejected.isNotEmpty()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                    shouldShowRequestPermissionRationale(permissionsRejected[0])
                ) {
                    showMessageOKCancel("These permissions are mandatory. Please allow access.") { _, _ ->
                        requestPermissions(
                            permissionsRejected.toTypedArray(),
                            ALL_PERMISSIONS_RESULT
                        )
                    }
                }
            }
        }
    }

    private fun showMessageOKCancel(message: String, okListener: DialogInterface.OnClickListener) {
        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton("OK", okListener)
            .setNegativeButton("Cancel", null)
            .create()
            .show()
    }

    override fun onDestroy() {
        locationTrack?.stopListener()
        super.onDestroy()
    }
}
