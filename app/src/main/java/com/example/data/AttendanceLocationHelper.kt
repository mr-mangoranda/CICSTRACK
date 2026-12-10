package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Play-policy-compliant foreground location verifier backed by Android's LocationManagerCompat.
 * Attempts a fresh GPS/network fix with a short timeout and falls back gracefully if permission
 * is denied or no location provider returns a fix on the device/emulator.
 */
object AttendanceLocationHelper {
  private const val LOCATION_TIMEOUT_MS = 3_500L
  private const val MAX_LAST_KNOWN_AGE_MS = 10 * 60 * 1000L

  fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  @SuppressLint("MissingPermission")
  suspend fun captureCurrentLocation(context: Context): LocationCaptureResult {
    if (!hasLocationPermission(context)) {
      return LocationCaptureResult.PermissionDenied
    }

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      ?: return LocationCaptureResult.Unavailable("Location service is unavailable on this device.")

    val providers = buildList {
      if (isProviderEnabledSafe(locationManager, LocationManager.GPS_PROVIDER)) {
        add(LocationManager.GPS_PROVIDER)
      }
      if (isProviderEnabledSafe(locationManager, LocationManager.NETWORK_PROVIDER)) {
        add(LocationManager.NETWORK_PROVIDER)
      }
      if (isProviderEnabledSafe(locationManager, LocationManager.PASSIVE_PROVIDER)) {
        add(LocationManager.PASSIVE_PROVIDER)
      }
    }

    if (providers.isEmpty()) {
      return LocationCaptureResult.Unavailable("Device location services are turned off.")
    }

    // 1. Try a fresh fix from the best enabled provider within a bounded timeout.
    val preferredProvider = providers.first()
    val freshLocation = withContext(Dispatchers.Main) {
      withTimeoutOrNull(LOCATION_TIMEOUT_MS) {
        requestSingleLocation(context, locationManager, preferredProvider)
      }
    }
    if (freshLocation != null) {
      return LocationCaptureResult.Verified(
        latitude = freshLocation.latitude,
        longitude = freshLocation.longitude,
        accuracyMeters = if (freshLocation.hasAccuracy()) freshLocation.accuracy else null,
        provider = freshLocation.provider ?: preferredProvider,
      )
    }

    // 2. Fallback to the freshest recent last-known location from any enabled provider.
    val now = System.currentTimeMillis()
    val bestLastKnown = providers
      .mapNotNull { provider ->
        runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
      }
      .filter { loc -> (now - loc.time) <= MAX_LAST_KNOWN_AGE_MS || loc.time <= 0L }
      .maxByOrNull { it.time }

    if (bestLastKnown != null) {
      return LocationCaptureResult.Verified(
        latitude = bestLastKnown.latitude,
        longitude = bestLastKnown.longitude,
        accuracyMeters = if (bestLastKnown.hasAccuracy()) bestLastKnown.accuracy else null,
        provider = bestLastKnown.provider ?: preferredProvider,
      )
    }

    return LocationCaptureResult.Unavailable("No active GPS signal detected.")
  }

  private fun isProviderEnabledSafe(manager: LocationManager, provider: String): Boolean {
    return runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
  }

  @SuppressLint("MissingPermission")
  private suspend fun requestSingleLocation(
    context: Context,
    locationManager: LocationManager,
    provider: String,
  ): Location? = suspendCancellableCoroutine { continuation ->
    val cancellationSignal = CancellationSignal()
    continuation.invokeOnCancellation { cancellationSignal.cancel() }

    runCatching {
      LocationManagerCompat.getCurrentLocation(
        locationManager,
        provider,
        cancellationSignal,
        ContextCompat.getMainExecutor(context),
      ) { location ->
        if (continuation.isActive) {
          continuation.resume(location)
        }
      }
    }.onFailure {
      if (continuation.isActive) {
        continuation.resume(null)
      }
    }
  }
}
