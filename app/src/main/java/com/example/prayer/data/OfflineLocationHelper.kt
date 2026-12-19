package com.example.prayer.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

sealed class GpsLocationResult {
    data class Success(val latitude: Double, val longitude: Double) : GpsLocationResult()
    data class Failure(val messageAr: String) : GpsLocationResult()
}

/**
 * Optional, 100% offline Android LocationManager helper.
 * Never required to use the app; invoked strictly upon explicit user tap and permission grant.
 */
object OfflineLocationHelper {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): GpsLocationResult {
        if (!hasCoarseLocationPermission(context)) {
            return GpsLocationResult.Failure("لم يتم منح إذن الموقع. يمكنك اختيار محافظتك يدويًا بسهولة.")
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return GpsLocationResult.Failure("خدمة الموقع غير متوفرة على هذا الجهاز. يرجى اختيار مدينتك يدويًا.")

        val enabledProviders = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).filter { provider ->
            try {
                locationManager.isProviderEnabled(provider)
            } catch (_: Exception) {
                false
            }
        }

        if (enabledProviders.isEmpty()) {
            return GpsLocationResult.Failure("خدمة تحديد الموقع (GPS) غير مفعلة في الجهاز. يمكنك تفعيلها أو اختيار محافظتك يدويًا.")
        }

        // 1. Try fresh last known location first (instant and offline)
        val bestLastKnown = enabledProviders
            .mapNotNull { provider ->
                try {
                    locationManager.getLastKnownLocation(provider)
                } catch (_: Exception) {
                    null
                }
            }
            .maxByOrNull { it.time }

        if (bestLastKnown != null) {
            return GpsLocationResult.Success(bestLastKnown.latitude, bestLastKnown.longitude)
        }

        // 2. Request a single live fix with a clean 10-second timeout
        val activeProvider = when {
            enabledProviders.contains(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            enabledProviders.contains(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> enabledProviders.first()
        }

        val freshLocation: Location? = withTimeoutOrNull(10_000L) {
            suspendCancellableCoroutine { cont ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val cancellationSignal = CancellationSignal()
                    cont.invokeOnCancellation { cancellationSignal.cancel() }
                    try {
                        locationManager.getCurrentLocation(
                            activeProvider,
                            cancellationSignal,
                            ContextCompat.getMainExecutor(context)
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                } else {
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            locationManager.removeUpdates(this)
                            if (cont.isActive) cont.resume(location)
                        }

                        override fun onProviderDisabled(provider: String) {
                            locationManager.removeUpdates(this)
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    cont.invokeOnCancellation {
                        try {
                            locationManager.removeUpdates(listener)
                        } catch (_: Exception) {
                        }
                    }
                    try {
                        @Suppress("DEPRECATION")
                        locationManager.requestSingleUpdate(
                            activeProvider,
                            listener,
                            Looper.getMainLooper()
                        )
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }

        return if (freshLocation != null) {
            GpsLocationResult.Success(freshLocation.latitude, freshLocation.longitude)
        } else {
            GpsLocationResult.Failure("تعذر التقاط إشارة الموقع حاليًا. يرجى اختيار محافظتك يدويًا من القائمة.")
        }
    }
}
