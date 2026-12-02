package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.view.Surface
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.calculation.QiblaCalculator
import com.example.data.model.CityLocation
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.islamicGeometricWatermark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MidnightTeal
import com.example.ui.theme.MidnightTealDeep
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.StarGold
import com.example.ui.theme.WarmGoldLight
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ResolvedOfflineCoordinates(
  val latitude: Double,
  val longitude: Double,
  val altitudeMeters: Double,
  val isFromGps: Boolean,
  val accuracyMeters: Float? = null
)

private fun hasLocationPermission(context: Context): Boolean {
  val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
    PackageManager.PERMISSION_GRANTED
  val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
    PackageManager.PERMISSION_GRANTED
  return fine || coarse
}

@SuppressLint("MissingPermission")
private fun readBestCachedOfflineLocation(context: Context): Location? {
  if (!hasLocationPermission(context)) return null
  val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
  val candidates = listOf(
    LocationManager.GPS_PROVIDER,
    LocationManager.PASSIVE_PROVIDER,
    LocationManager.NETWORK_PROVIDER
  ).mapNotNull { provider ->
    try {
      lm.getLastKnownLocation(provider)
    } catch (_: Exception) {
      null
    }
  }
  return candidates.maxByOrNull { it.time }
}

@Suppress("DEPRECATION")
private fun currentDisplayRotation(context: Context): Int {
  return try {
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
  } catch (_: Exception) {
    Surface.ROTATION_0
  }
}

@Composable
fun QiblaScreen(
  cityLocation: CityLocation,
  onNavigateToCitySettings: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val haptic = LocalHapticFeedback.current

  var locationPermissionGranted by remember { mutableStateOf(hasLocationPermission(context)) }
  var gpsFix by remember { mutableStateOf<Location?>(readBestCachedOfflineLocation(context)) }
  var gpsRefreshNonce by remember { mutableIntStateOf(0) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { result ->
    val granted = (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
      (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
    locationPermissionGranted = granted
    if (granted) {
      gpsFix = readBestCachedOfflineLocation(context)
      gpsRefreshNonce++
    }
  }

  val coordinates = remember(gpsFix, cityLocation) {
    val fix = gpsFix
    if (fix != null) {
      ResolvedOfflineCoordinates(
        latitude = fix.latitude,
        longitude = fix.longitude,
        altitudeMeters = if (fix.hasAltitude()) fix.altitude else 0.0,
        isFromGps = true,
        accuracyMeters = if (fix.hasAccuracy()) fix.accuracy else null
      )
    } else {
      ResolvedOfflineCoordinates(
        latitude = cityLocation.latitude,
        longitude = cityLocation.longitude,
        altitudeMeters = 0.0,
        isFromGps = false,
        accuracyMeters = null
      )
    }
  }

  // Register offline GPS location updates while Qibla tab is resumed & permission granted
  DisposableEffect(lifecycleOwner, locationPermissionGranted, gpsRefreshNonce) {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    var listenerRegistered = false

    val locationListener = object : LocationListener {
      override fun onLocationChanged(location: Location) {
        gpsFix = location
      }

      @Deprecated("Deprecated in Android API 29")
      override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
      override fun onProviderEnabled(provider: String) {}
      override fun onProviderDisabled(provider: String) {}
    }

    @SuppressLint("MissingPermission")
    fun startGpsIfPermitted() {
      if (!locationPermissionGranted || lm == null) return
      readBestCachedOfflineLocation(context)?.let { cached ->
        gpsFix = cached
      }
      try {
        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
          lm.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            3_000L,
            5f,
            locationListener,
            Looper.getMainLooper()
          )
          listenerRegistered = true
        }
      } catch (_: Exception) {
      }
    }

    fun stopGps() {
      if (listenerRegistered && lm != null) {
        try {
          lm.removeUpdates(locationListener)
        } catch (_: Exception) {
        }
        listenerRegistered = false
      }
    }

    val lifecycleObserver = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          locationPermissionGranted = hasLocationPermission(context)
          startGpsIfPermitted()
        }
        Lifecycle.Event.ON_PAUSE -> stopGps()
        else -> Unit
      }
    }

    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
      startGpsIfPermitted()
    }
    lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
      stopGps()
    }
  }

  // Magnetometer / Rotation-Vector Sensor Fusion
  val sensorManager = remember {
    context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  }
  val hasCompassHardware = remember(sensorManager) {
    sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null ||
      (sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null &&
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null)
  }

  var smoothedHeadingDegrees by remember { mutableStateOf<Float?>(null) }
  var manualHeadingDegrees by remember { mutableFloatStateOf(0f) }
  var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }

  val geomagneticDeclination = remember(coordinates.latitude, coordinates.longitude, coordinates.altitudeMeters) {
    try {
      GeomagneticField(
        coordinates.latitude.toFloat(),
        coordinates.longitude.toFloat(),
        coordinates.altitudeMeters.toFloat(),
        System.currentTimeMillis()
      ).declination
    } catch (_: Exception) {
      0f
    }
  }

  DisposableEffect(lifecycleOwner, sensorManager, geomagneticDeclination) {
    val rotationVectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val magneticSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    val gravityValues = FloatArray(3)
    val magneticValues = FloatArray(3)
    var hasGravity = false
    var hasMagnetic = false

    val rotationMatrix = FloatArray(9)
    val remappedMatrix = FloatArray(9)
    val orientationAngles = FloatArray(3)

    fun updateOrientationFromMatrix() {
      val displayRotation = currentDisplayRotation(context)
      val targetMatrix = when (displayRotation) {
        Surface.ROTATION_90 -> {
          SensorManager.remapCoordinateSystem(
            rotationMatrix,
            SensorManager.AXIS_Y,
            SensorManager.AXIS_MINUS_X,
            remappedMatrix
          )
          remappedMatrix
        }
        Surface.ROTATION_180 -> {
          SensorManager.remapCoordinateSystem(
            rotationMatrix,
            SensorManager.AXIS_MINUS_X,
            SensorManager.AXIS_MINUS_Y,
            remappedMatrix
          )
          remappedMatrix
        }
        Surface.ROTATION_270 -> {
          SensorManager.remapCoordinateSystem(
            rotationMatrix,
            SensorManager.AXIS_MINUS_Y,
            SensorManager.AXIS_X,
            remappedMatrix
          )
          remappedMatrix
        }
        else -> rotationMatrix
      }

      SensorManager.getOrientation(targetMatrix, orientationAngles)
      val magneticAzimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
      val trueAzimuthDeg = QiblaCalculator.normalizeDegrees((magneticAzimuthDeg + geomagneticDeclination).toDouble()).toFloat()
      smoothedHeadingDegrees = QiblaCalculator.smoothAzimuth(smoothedHeadingDegrees, trueAzimuthDeg, alpha = 0.16f)
    }

    val sensorListener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
          Sensor.TYPE_ROTATION_VECTOR -> {
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            updateOrientationFromMatrix()
          }
          Sensor.TYPE_ACCELEROMETER -> {
            val alpha = 0.8f
            gravityValues[0] = alpha * gravityValues[0] + (1f - alpha) * event.values[0]
            gravityValues[1] = alpha * gravityValues[1] + (1f - alpha) * event.values[1]
            gravityValues[2] = alpha * gravityValues[2] + (1f - alpha) * event.values[2]
            hasGravity = true
            if (hasMagnetic && SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, magneticValues)) {
              updateOrientationFromMatrix()
            }
          }
          Sensor.TYPE_MAGNETIC_FIELD -> {
            val alpha = 0.8f
            magneticValues[0] = alpha * magneticValues[0] + (1f - alpha) * event.values[0]
            magneticValues[1] = alpha * magneticValues[1] + (1f - alpha) * event.values[1]
            magneticValues[2] = alpha * magneticValues[2] + (1f - alpha) * event.values[2]
            hasMagnetic = true
            if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, magneticValues)) {
              updateOrientationFromMatrix()
            }
          }
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
          sensorAccuracy = accuracy
        }
      }
    }

    var isRegistered = false
    fun registerSensors() {
      if (sensorManager == null || isRegistered) return
      if (rotationVectorSensor != null) {
        sensorManager.registerListener(sensorListener, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        isRegistered = true
      } else if (accelSensor != null && magneticSensor != null) {
        sensorManager.registerListener(sensorListener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(sensorListener, magneticSensor, SensorManager.SENSOR_DELAY_UI)
        isRegistered = true
      }
    }

    fun unregisterSensors() {
      if (sensorManager != null && isRegistered) {
        sensorManager.unregisterListener(sensorListener)
        isRegistered = false
      }
    }

    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> registerSensors()
        Lifecycle.Event.ON_PAUSE -> unregisterSensors()
        else -> Unit
      }
    }

    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
      registerSensors()
    }
    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      unregisterSensors()
    }
  }

  val qiblaBearing = remember(coordinates.latitude, coordinates.longitude) {
    QiblaCalculator.calculateQiblaBearingDegrees(coordinates.latitude, coordinates.longitude)
  }
  val distanceToKaabaKm = remember(coordinates.latitude, coordinates.longitude) {
    QiblaCalculator.calculateDistanceToKaabaKm(coordinates.latitude, coordinates.longitude)
  }
  val formattedDistance = remember(distanceToKaabaKm) {
    NumberFormat.getNumberInstance(Locale.US).format(distanceToKaabaKm.roundToInt())
  }

  val currentHeading = if (hasCompassHardware) {
    smoothedHeadingDegrees?.toDouble()
  } else {
    manualHeadingDegrees.toDouble()
  }
  val isAligned = currentHeading != null && QiblaCalculator.isAlignedWithQibla(currentHeading, qiblaBearing)

  // Gentle haptic confirmation when entering Qibla alignment
  var wasAligned by remember { mutableStateOf(false) }
  LaunchedEffect(isAligned) {
    if (isAligned && !wasAligned) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    wasAligned = isAligned
  }

  val alignmentGlowColor by animateColorAsState(
    targetValue = if (isAligned) EmeraldGreen else RadiantGold,
    animationSpec = tween(250),
    label = "qiblaGlow"
  )

  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(EmeraldDark, RoyalEmeraldMid, MidnightTealDeep)
        )
      )
      .islamicGeometricWatermark(tint = RadiantGold, alpha = 0.08f)
      .testTag("qibla_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(
        modifier = Modifier.widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Header & Offline Location Pill
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0A221B)),
          border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(RadiantGold.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Qibla Compass",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "Offline Magnetometer • True North Corrected",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmGoldLight.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "القبلة",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = StarGold
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            GoldHairlineDivider()
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (coordinates.isFromGps) EmeraldGreen.copy(alpha = 0.2f) else MidnightTeal.copy(alpha = 0.55f),
                border = BorderStroke(
                  1.dp,
                  if (coordinates.isFromGps) EmeraldGreen.copy(alpha = 0.5f) else RadiantGold.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("qibla_location_source_badge")
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  Icon(
                    imageVector = if (coordinates.isFromGps) Icons.Default.GpsFixed else Icons.Default.LocationCity,
                    contentDescription = null,
                    tint = if (coordinates.isFromGps) EmeraldGreen else StarGold,
                    modifier = Modifier.size(15.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  val sourceText = if (coordinates.isFromGps) {
                    val acc = coordinates.accuracyMeters?.roundToInt()
                    if (acc != null) "Offline GPS (±${acc}m)" else "Offline GPS Active"
                  } else {
                    "City Fallback • ${cityLocation.name}"
                  }
                  Text(
                    text = sourceText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              OutlinedButton(
                onClick = {
                  if (!locationPermissionGranted) {
                    permissionLauncher.launch(
                      arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                      )
                    )
                  } else {
                    gpsFix = readBestCachedOfflineLocation(context)
                    gpsRefreshNonce++
                  }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StarGold),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("qibla_refresh_gps_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.MyLocation,
                  contentDescription = "Refresh offline GPS coordinates",
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (locationPermissionGranted) "GPS Fix" else "Enable GPS",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          }
        }

        // Alignment Status Pill
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (isAligned) EmeraldGreen.copy(alpha = 0.22f) else Color(0xFF0A221B),
          border = BorderStroke(1.5.dp, alignmentGlowColor.copy(alpha = 0.8f)),
          modifier = Modifier.testTag("qibla_alignment_pill")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
          ) {
            Icon(
              imageVector = if (isAligned) Icons.Default.CheckCircle else Icons.Default.Explore,
              contentDescription = null,
              tint = if (isAligned) EmeraldGreen else StarGold,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = when {
                !hasCompassHardware -> "${QiblaCalculator.alignmentGuidance(manualHeadingDegrees.toDouble(), qiblaBearing)} (Manual Mode)"
                currentHeading == null -> "Reading Magnetometer..."
                else -> QiblaCalculator.alignmentGuidance(currentHeading, qiblaBearing)
              },
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
          }
        }

        // Interactive Compass Dial
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 330.dp)
            .aspectRatio(1f)
            .padding(4.dp),
          contentAlignment = Alignment.Center
        ) {
          QiblaCompassDial(
            headingDegrees = currentHeading?.toFloat() ?: 0f,
            qiblaBearingDegrees = qiblaBearing.toFloat(),
            isAligned = isAligned,
            hasCompassSensor = currentHeading != null,
            modifier = Modifier
              .fillMaxSize()
              .testTag("qibla_compass_canvas")
          )
        }

        // Metrics Grid (Qibla Bearing, Current Heading, Distance to Makkah)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QiblaMetricCard(
            label = "QIBLA",
            value = "${qiblaBearing.roundToInt()}° ${QiblaCalculator.cardinalDirection(qiblaBearing)}",
            valueTag = "qibla_bearing_text",
            accent = StarGold,
            modifier = Modifier.weight(1f)
          )
          QiblaMetricCard(
            label = "HEADING",
            value = currentHeading?.let { "${it.roundToInt()}° ${QiblaCalculator.cardinalDirection(it)}" } ?: "--°",
            valueTag = "qibla_heading_text",
            accent = if (isAligned) EmeraldGreen else Color(0xFF9DE6C7),
            modifier = Modifier.weight(1f)
          )
          QiblaMetricCard(
            label = "MAKKAH",
            value = "$formattedDistance km",
            valueTag = "qibla_distance_text",
            accent = WarmGoldLight,
            modifier = Modifier.weight(1f)
          )
        }

        // Sensor Calibration / Manual North Mode Slider Card
        if (!hasCompassHardware) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A221B)),
            border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Icon(
                    imageVector = Icons.Default.SensorsOff,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Manual North Alignment Mode",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Text(
                  text = "${manualHeadingDegrees.roundToInt()}° ${QiblaCalculator.cardinalDirection(manualHeadingDegrees.toDouble())}",
                  color = StarGold,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "This device has no magnetometer sensor. Slide to match your facing direction from True North toward ${qiblaBearing.roundToInt()}° ${QiblaCalculator.cardinalDirection(qiblaBearing)}.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD5E6DD)
              )
              Spacer(modifier = Modifier.height(6.dp))
              Slider(
                value = manualHeadingDegrees,
                onValueChange = { manualHeadingDegrees = it },
                valueRange = 0f..359f,
                colors = SliderDefaults.colors(
                  thumbColor = StarGold,
                  activeTrackColor = EmeraldGreen,
                  inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("qibla_manual_heading_slider")
              )
            }
          }
        } else if (sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1E0D)),
            border = BorderStroke(1.dp, StarGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = "Magnetic interference detected. Hold the phone flat and gently wave it in a figure-8 motion to calibrate the compass.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF6E7C8)
              )
            }
          }
        }

        // Fallback City Coordinates Footer
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0A221B)),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = String.format(
                  Locale.US,
                  "Coords: %.3f°, %.3f°",
                  coordinates.latitude,
                  coordinates.longitude
                ),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "Default city: ${cityLocation.name}, ${cityLocation.country}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onNavigateToCitySettings,
              colors = ButtonDefaults.buttonColors(
                containerColor = MidnightTeal,
                contentColor = Color.White
              ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("qibla_change_city_btn")
            ) {
              Text(
                text = "City",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QiblaMetricCard(
  label: String,
  value: String,
  valueTag: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A221B)),
    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.3f)),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.65f),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        maxLines = 1
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        color = accent,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag(valueTag)
      )
    }
  }
}

@Composable
private fun QiblaCompassDial(
  headingDegrees: Float,
  qiblaBearingDegrees: Float,
  isAligned: Boolean,
  hasCompassSensor: Boolean,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()
  val ringColor by animateColorAsState(
    targetValue = if (isAligned) EmeraldGreen else RadiantGold,
    animationSpec = tween(250),
    label = "compassRingColor"
  )

  Canvas(modifier = modifier) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRingRadius = radius * 0.92f
    val tickOuter = radius * 0.86f
    val dialRotation = if (hasCompassSensor) -headingDegrees else 0f

    // Outer ambient glow halo
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          ringColor.copy(alpha = if (isAligned) 0.34f else 0.16f),
          Color.Transparent
        ),
        center = center,
        radius = radius
      ),
      radius = radius,
      center = center
    )

    // Deep nocturnal astrolabe face
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color(0xFF0E3026), Color(0xFF061611)),
        center = center,
        radius = outerRingRadius
      ),
      radius = outerRingRadius,
      center = center
    )

    // Outer Gold / Emerald Bezel Ring
    drawCircle(
      color = ringColor.copy(alpha = 0.85f),
      radius = outerRingRadius,
      center = center,
      style = Stroke(width = if (isAligned) 5.dp.toPx() else 3.dp.toPx())
    )

    // Inner concentric decorative circle
    drawCircle(
      color = RadiantGold.copy(alpha = 0.25f),
      radius = radius * 0.56f,
      center = center,
      style = Stroke(width = 1.2.dp.toPx())
    )

    // Fixed Phone Forward Triangle at 12 o'clock
    val pointerPath = Path().apply {
      moveTo(center.x, center.y - radius * 0.98f)
      lineTo(center.x - 8.dp.toPx(), center.y - radius * 0.89f)
      lineTo(center.x + 8.dp.toPx(), center.y - radius * 0.89f)
      close()
    }
    drawPath(
      path = pointerPath,
      color = if (isAligned) EmeraldGreen else StarGold
    )

    // Rotating Compass Rose + Qibla Vector
    rotate(degrees = dialRotation, pivot = center) {
      for (deg in 0 until 360 step 5) {
        val isMajor = deg % 30 == 0
        val isMid = deg % 15 == 0
        val angleRad = Math.toRadians((deg - 90).toDouble())
        val tickInner = when {
          isMajor -> tickOuter - 14.dp.toPx()
          isMid -> tickOuter - 9.dp.toPx()
          else -> tickOuter - 5.dp.toPx()
        }
        val start = Offset(
          x = center.x + (tickInner * cos(angleRad)).toFloat(),
          y = center.y + (tickInner * sin(angleRad)).toFloat()
        )
        val end = Offset(
          x = center.x + (tickOuter * cos(angleRad)).toFloat(),
          y = center.y + (tickOuter * sin(angleRad)).toFloat()
        )
        drawLine(
          color = when {
            deg == 0 -> Color(0xFFFF7B72)
            isMajor -> RadiantGold.copy(alpha = 0.85f)
            else -> Color.White.copy(alpha = 0.28f)
          },
          start = start,
          end = end,
          strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.dp.toPx(),
          cap = StrokeCap.Round
        )
      }

      // Cardinal Letters (N, E, S, W)
      val cardinals = listOf(
        0 to ("N" to Color(0xFFFF7B72)),
        90 to ("E" to Color.White.copy(alpha = 0.85f)),
        180 to ("S" to Color.White.copy(alpha = 0.85f)),
        270 to ("W" to Color.White.copy(alpha = 0.85f))
      )
      val labelRadius = radius * 0.67f
      cardinals.forEach { (deg, pair) ->
        val (letter, color) = pair
        val rad = Math.toRadians((deg - 90).toDouble())
        val layout = textMeasurer.measure(
          text = letter,
          style = TextStyle(
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
          )
        )
        val lx = center.x + (labelRadius * cos(rad)).toFloat() - layout.size.width / 2f
        val ly = center.y + (labelRadius * sin(rad)).toFloat() - layout.size.height / 2f
        drawText(layout, topLeft = Offset(lx, ly))
      }

      // Qibla Bearing Vector & Kaaba Marker on the Compass Rose
      rotate(degrees = qiblaBearingDegrees, pivot = center) {
        val needleColor = if (isAligned) EmeraldGreen else StarGold
        val needleTipY = center.y - radius * 0.83f
        val kaabaSize = 24.dp.toPx()

        // Glowing shaft from center to Kaaba indicator
        drawLine(
          brush = Brush.verticalGradient(
            colors = listOf(needleColor, RadiantGold.copy(alpha = 0.25f)),
            startY = needleTipY,
            endY = center.y
          ),
          start = Offset(center.x, center.y),
          end = Offset(center.x, needleTipY + kaabaSize * 0.6f),
          strokeWidth = 4.dp.toPx(),
          cap = StrokeCap.Round
        )

        // Kaaba Icon Box at Qibla tip
        val kaabaTopLeft = Offset(center.x - kaabaSize / 2f, needleTipY)
        drawRect(
          color = Color(0xFF101312),
          topLeft = kaabaTopLeft,
          size = Size(kaabaSize, kaabaSize)
        )
        drawRect(
          color = needleColor,
          topLeft = kaabaTopLeft,
          size = Size(kaabaSize, kaabaSize),
          style = Stroke(width = 2.dp.toPx())
        )
        // Golden Kiswah band across Kaaba icon
        drawLine(
          color = StarGold,
          start = Offset(kaabaTopLeft.x + 2.dp.toPx(), kaabaTopLeft.y + kaabaSize * 0.34f),
          end = Offset(kaabaTopLeft.x + kaabaSize - 2.dp.toPx(), kaabaTopLeft.y + kaabaSize * 0.34f),
          strokeWidth = 2.5.dp.toPx()
        )
      }
    }

    // Center Pivot Jewel
    drawCircle(
      color = ringColor,
      radius = 9.dp.toPx(),
      center = center
    )
    drawCircle(
      color = EmeraldDark,
      radius = 4.dp.toPx(),
      center = center
    )
  }
}
