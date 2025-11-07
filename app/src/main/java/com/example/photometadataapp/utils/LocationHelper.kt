package com.example.photometadataapp.utils

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices

class LocationHelper(private val context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(onResult: (Double?, Double?) -> Unit) {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { loc ->
                onResult(loc?.latitude, loc?.longitude)
            }
            .addOnFailureListener { onResult(null, null) }
    }
}