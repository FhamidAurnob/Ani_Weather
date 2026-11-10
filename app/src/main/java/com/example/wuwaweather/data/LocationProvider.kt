package com.example.wuwaweather.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.wuwaweather.i18n.I18n
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** Gets the device location (precise when allowed) and the name of the area, e.g. "Khilgaon, Dhaka". */
class LocationProvider(private val context: Context) {

    fun hasPermission(): Boolean = hasFine() ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun hasFine(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Returns lat/lon plus a neighbourhood label, or null if permission is missing or location is off. */
    @SuppressLint("MissingPermission")
    suspend fun current(): Place.Coords? {
        if (!hasPermission()) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        // Precise (GPS/Wi-Fi) when allowed; approximate location can be off by 1–3 km
        val priority = if (hasFine()) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val fix = withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
                val cts = CancellationTokenSource()
                client.getCurrentLocation(priority, cts.token)
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            cont.resume(loc.latitude to loc.longitude)
                        } else {
                            client.lastLocation
                                .addOnSuccessListener { last -> cont.resume(last?.let { it.latitude to it.longitude }) }
                                .addOnFailureListener { cont.resume(null) }
                        }
                    }
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
        } ?: return null
        val label = areaName(fix.first, fix.second)
        return Place.Coords(fix.first, fix.second, label)
    }

    /** Neighbourhood + city from Android's geocoder (e.g. "Khilgaon, Dhaka"); null if unavailable. */
    private suspend fun areaName(lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, I18n.locale)
        val address: Address? = withTimeoutOrNull(5_000) {
            if (Build.VERSION.SDK_INT >= 33) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) { cont.resume(addresses.firstOrNull()) }
                        override fun onError(errorMessage: String?) { cont.resume(null) }
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    runCatching { geocoder.getFromLocation(lat, lon, 1)?.firstOrNull() }.getOrNull()
                }
            }
        }
        address ?: return null
        val area = address.subLocality ?: address.thoroughfare?.takeIf { address.locality == null }
        val city = address.locality ?: address.subAdminArea
        return listOfNotNull(area, city).distinct().joinToString(", ").ifBlank { null }
    }
}
