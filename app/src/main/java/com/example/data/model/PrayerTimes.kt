package com.example.data.model

import java.util.Calendar

enum class PrayerName(val displayName: String, val arabicName: String) {
  FAJR("Fajr", "الفجر"),
  SUNRISE("Sunrise", "الشروق"),
  DHUHR("Dhuhr", "الظهر"),
  ASR("Asr", "العصر"),
  MAGHRIB("Maghrib", "المغرب"),
  ISHA("Isha", "العشاء")
}

fun PrayerName.displayNameForDay(isFriday: Boolean): String =
  if (isFriday && this == PrayerName.DHUHR) "Jumu'ah" else displayName

fun PrayerName.arabicNameForDay(isFriday: Boolean): String =
  if (isFriday && this == PrayerName.DHUHR) "الجمعة" else arabicName

fun isFridayCalendar(calendar: Calendar): Boolean =
  calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

fun isFridayDateString(dateStr: String): Boolean {
  val parts = dateStr.split("-")
  if (parts.size != 3) return false
  val year = parts[0].toIntOrNull() ?: return false
  val month = parts[1].toIntOrNull() ?: return false
  val day = parts[2].toIntOrNull() ?: return false
  if (month !in 1..12 || day !in 1..31) return false
  return try {
    val cal = Calendar.getInstance().apply {
      isLenient = false
      set(year, month - 1, day, 12, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
  } catch (_: Exception) {
    false
  }
}

data class SinglePrayerTime(
  val prayer: PrayerName,
  val timeFormatted: String, // HH:mm
  val hour: Int,
  val minute: Int,
  val isCompleted: Boolean = false
)

data class DayPrayerSchedule(
  val dateFormatted: String, // e.g. "Monday, 26 Oct 2026"
  val hijriFormatted: String, // e.g. "15 Jumada al-Awwal 1448"
  val prayers: List<SinglePrayerTime>, // Strictly 5 obligatory prayers: Fajr, Dhuhr/Jumu'ah, Asr, Maghrib, Isha
  val sunriseTime: SinglePrayerTime? = null,
  val nextPrayer: SinglePrayerTime?,
  val timeUntilNextFormatted: String, // e.g. "2h 15m"
  val isFriday: Boolean = false
)

data class CityLocation(
  val name: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val timezoneOffset: Double,
  val region: String = ""
)

enum class CalculationMethod(val displayName: String, val fajrAngle: Double, val ishaAngle: Double) {
  MUSLIM_WORLD_LEAGUE("Muslim World League", 18.0, 17.0),
  ISNA("Islamic Society of North America (ISNA)", 15.0, 15.0),
  EGYPTIAN("Egyptian General Authority", 19.5, 17.5),
  UMM_AL_QURA("Umm al-Qura (Makkah)", 18.5, 19.0), // 90 min after Maghrib
  KARACHI("University of Islamic Sciences, Karachi", 18.0, 18.0)
}
