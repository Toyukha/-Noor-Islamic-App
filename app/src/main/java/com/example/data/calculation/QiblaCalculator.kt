package com.example.data.calculation

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure spherical-trigonometry calculator for offline Qibla direction and distance to the Kaaba.
 */
object QiblaCalculator {

  const val KAABA_LATITUDE = 21.422487
  const val KAABA_LONGITUDE = 39.826206
  private const val EARTH_RADIUS_KM = 6371.0

  /**
   * Normalizes any degree value into the half-open interval [0.0, 360.0).
   */
  fun normalizeDegrees(degrees: Double): Double {
    val mod = degrees % 360.0
    return if (mod < 0.0) mod + 360.0 else mod
  }

  /**
   * Computes the shortest signed angular difference from [fromDegrees] to [toDegrees] in (-180, 180].
   * Positive values indicate turning clockwise (right); negative values indicate turning counter-clockwise (left).
   */
  fun shortestAngleDelta(fromDegrees: Double, toDegrees: Double): Double {
    val delta = ((toDegrees - fromDegrees + 540.0) % 360.0) - 180.0
    return if (delta <= -180.0) delta + 360.0 else delta
  }

  /**
   * Circular exponential low-pass filter that avoids wrap-around jumps across 359° <-> 0°.
   */
  fun smoothAzimuth(currentDegrees: Float?, targetDegrees: Float, alpha: Float = 0.16f): Float {
    val normalizedTarget = normalizeDegrees(targetDegrees.toDouble()).toFloat()
    if (currentDegrees == null) return normalizedTarget
    val delta = shortestAngleDelta(currentDegrees.toDouble(), normalizedTarget.toDouble())
    return normalizeDegrees(currentDegrees.toDouble() + alpha * delta).toFloat()
  }

  /**
   * Calculates initial great-circle bearing from ([latitude], [longitude]) toward the Kaaba in Makkah
   * in clockwise degrees from True North [0.0, 360.0).
   */
  fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Double {
    if (abs(latitude - KAABA_LATITUDE) < 1e-6 && abs(longitude - KAABA_LONGITUDE) < 1e-6) {
      return 0.0
    }
    val phi1 = Math.toRadians(latitude)
    val phi2 = Math.toRadians(KAABA_LATITUDE)
    val deltaLambda = Math.toRadians(KAABA_LONGITUDE - longitude)

    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
    val bearingDeg = Math.toDegrees(atan2(y, x))
    return normalizeDegrees(bearingDeg)
  }

  /**
   * Haversine great-circle distance from ([latitude], [longitude]) to the Kaaba in kilometers.
   */
  fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
    val lat1 = Math.toRadians(latitude)
    val lat2 = Math.toRadians(KAABA_LATITUDE)
    val dLat = lat2 - lat1
    val dLon = Math.toRadians(KAABA_LONGITUDE - longitude)

    val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
      cos(lat1) * cos(lat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
    val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
    return EARTH_RADIUS_KM * c
  }

  /**
   * Maps an azimuth in [0, 360) to an 8-point cardinal/intercardinal label.
   */
  fun cardinalDirection(degrees: Double): String {
    val normalized = normalizeDegrees(degrees)
    val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val index = ((normalized + 22.5) / 45.0).toInt() % directions.size
    return directions[index]
  }

  /**
   * Returns true when [headingDegrees] is within ±[toleranceDegrees] of [qiblaBearingDegrees].
   */
  fun isAlignedWithQibla(
    headingDegrees: Double,
    qiblaBearingDegrees: Double,
    toleranceDegrees: Double = 5.0
  ): Boolean {
    return abs(shortestAngleDelta(headingDegrees, qiblaBearingDegrees)) <= toleranceDegrees
  }

  /**
   * User-facing turn guidance text for the current compass delta.
   */
  fun alignmentGuidance(headingDegrees: Double, qiblaBearingDegrees: Double): String {
    val delta = shortestAngleDelta(headingDegrees, qiblaBearingDegrees)
    val absDelta = abs(delta).roundToInt()
    return when {
      absDelta <= 5 -> "Facing the Qibla"
      delta > 0 -> "Turn right $absDelta°"
      else -> "Turn left $absDelta°"
    }
  }
}
