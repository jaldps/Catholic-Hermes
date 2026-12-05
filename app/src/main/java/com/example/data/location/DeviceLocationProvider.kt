package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.location.LocationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Reads the device's last known position through the platform
 * [LocationManager].
 *
 * Play Services' fused provider is not used so the feature also works on
 * devices without Google Play, and so the app needs no extra dependency for it.
 * Exposes cached and one-shot fixes for user-initiated lookups.
 */
class DeviceLocationProvider(private val context: Context) {

    companion object {
        val PERMISSIONS = arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    fun hasPermission(): Boolean = PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * The most recent fix any enabled provider holds, or null when permission
     * is absent, location is switched off, or nothing has a fix yet.
     */
    @SuppressLint("MissingPermission")
    suspend fun lastKnownLocation(): Location? = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext null

        val providers = runCatching { manager.getProviders(true) }.getOrNull().orEmpty()
        providers
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
            // Prefer the freshest fix; accuracy varies too much between
            // providers to rank on it.
            .maxByOrNull { it.time }
    }

    fun hasApproximatePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Call from the foreground after the user opts in to detecting their city. */
    @SuppressLint("MissingPermission")
    suspend fun currentApproximateLocation(): Location? = withContext(Dispatchers.IO) {
        if (!hasApproximatePermission()) return@withContext null
        val manager = context.getSystemService(LocationManager::class.java) ?: return@withContext null
        val nearbyProviders = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.FUSED_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        val provider = nearbyProviders.firstOrNull() ?: return@withContext null
        val now = SystemClock.elapsedRealtimeNanos()
        val cached = nearbyProviders.mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.elapsedRealtimeNanos }
        if (cached != null && now - cached.elapsedRealtimeNanos in 0L..TimeUnit.MINUTES.toNanos(5)) {
            return@withContext cached
        }
        withTimeoutOrNull(6_000) {
            suspendCancellableCoroutine { continuation ->
                val signal = CancellationSignal()
                continuation.invokeOnCancellation { signal.cancel() }
                try {
                    LocationManagerCompat.getCurrentLocation(manager, provider, signal, ContextCompat.getMainExecutor(context)) {
                        continuation.resume(it)
                    }
                } catch (_: SecurityException) {
                    continuation.resume(null)
                } catch (_: IllegalArgumentException) {
                    continuation.resume(null)
                }
            }
        }
    }

}
