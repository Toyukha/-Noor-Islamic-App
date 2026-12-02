package com.example.data.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QiblaCalculatorTest {

  @Test
  fun `calculates accurate great-circle qibla bearings for major world cities`() {
    // New York (40.7128, -74.0060) -> ENE ~58.5°
    val nycBearing = QiblaCalculator.calculateQiblaBearingDegrees(40.7128, -74.0060)
    assertEquals(58.5, nycBearing, 1.5)
    assertEquals("NE", QiblaCalculator.cardinalDirection(nycBearing))

    // London (51.5074, -0.1278) -> ESE ~119°
    val londonBearing = QiblaCalculator.calculateQiblaBearingDegrees(51.5074, -0.1278)
    assertEquals(119.0, londonBearing, 1.5)
    assertEquals("SE", QiblaCalculator.cardinalDirection(londonBearing))

    // Tokyo (35.6762, 139.6503) -> WNW ~293°
    val tokyoBearing = QiblaCalculator.calculateQiblaBearingDegrees(35.6762, 139.6503)
    assertEquals(293.0, tokyoBearing, 1.5)
    assertEquals("NW", QiblaCalculator.cardinalDirection(tokyoBearing))

    // Lagos (6.5244, 3.3792) -> ENE ~62.8°
    val lagosBearing = QiblaCalculator.calculateQiblaBearingDegrees(6.5244, 3.3792)
    assertEquals(62.8, lagosBearing, 1.5)
  }

  @Test
  fun `calculates accurate distance to kaaba in kilometers`() {
    // Makkah at Kaaba -> ~0 km
    assertEquals(0.0, QiblaCalculator.calculateDistanceToKaabaKm(QiblaCalculator.KAABA_LATITUDE, QiblaCalculator.KAABA_LONGITUDE), 0.1)

    // London to Makkah -> ~4,790 km
    val londonDistance = QiblaCalculator.calculateDistanceToKaabaKm(51.5074, -0.1278)
    assertTrue("Expected ~4790 km, got $londonDistance", londonDistance in 4700.0..4900.0)
  }

  @Test
  fun `shortestAngleDelta and smoothAzimuth wrap cleanly across 360 boundary`() {
    assertEquals(2.0, QiblaCalculator.shortestAngleDelta(359.0, 1.0), 0.001)
    assertEquals(-2.0, QiblaCalculator.shortestAngleDelta(1.0, 359.0), 0.001)

    val smoothed = QiblaCalculator.smoothAzimuth(currentDegrees = 359f, targetDegrees = 1f, alpha = 0.5f)
    assertEquals(0.0f, smoothed, 0.01f)
  }

  @Test
  fun `alignment threshold detects facing qibla within five degrees`() {
    assertTrue(QiblaCalculator.isAlignedWithQibla(headingDegrees = 58.0, qiblaBearingDegrees = 60.0))
    assertTrue(QiblaCalculator.isAlignedWithQibla(headingDegrees = 358.0, qiblaBearingDegrees = 2.0))
    assertFalse(QiblaCalculator.isAlignedWithQibla(headingDegrees = 45.0, qiblaBearingDegrees = 60.0))
    assertEquals("Facing the Qibla", QiblaCalculator.alignmentGuidance(58.0, 60.0))
    assertEquals("Turn right 20°", QiblaCalculator.alignmentGuidance(40.0, 60.0))
    assertEquals("Turn left 20°", QiblaCalculator.alignmentGuidance(80.0, 60.0))
  }
}
