package com.example.locallens.data.location

import android.content.Context
import android.location.Geocoder
import java.util.Locale

class ReverseGeocoder(private val context: Context) {
    fun getCountryCode(lat: Double, lng: Double): String? {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lng, 1)

            if (!addresses.isNullOrEmpty()) {
                addresses[0].countryCode.lowercase(Locale.ROOT)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}