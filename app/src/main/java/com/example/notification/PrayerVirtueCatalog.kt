package com.example.notification

import com.example.data.model.PrayerName

data class PrayerGuidance(
  val importance: String,
  val consequence: String
)

object PrayerVirtueCatalog {

  fun getGuidance(prayer: PrayerName, isFriday: Boolean = false): PrayerGuidance {
    if (isFriday && prayer == PrayerName.DHUHR) {
      return PrayerGuidance(
        importance = "Jumu'ah is the weekly festival of believers (62:9): angels stand at the Masjid doors recording arrivals, and sins between two Fridays are forgiven for those who attend attentively.",
        consequence = "The Prophet ﷺ warned in Sahih Muslim that whoever misses three consecutive Jumu'ah prayers out of negligence risks having a seal placed over their heart."
      )
    }
    return when (prayer) {
      PrayerName.FAJR -> PrayerGuidance(
        importance = "Fajr places you under Allah's direct protection all day, witnessed by the angels of night and day (17:78), and brings light on the Day of Judgment.",
        consequence = "Neglecting Fajr drains the day's barakah, weighs down the heart with spiritual heaviness, and carries a stern Prophetic warning against hypocrisy."
      )
      PrayerName.DHUHR -> PrayerGuidance(
        importance = "At Dhuhr, the gates of heaven are opened; stepping away from work restores heart focus and shields the believer from spiritual burnout.",
        consequence = "Leaving Dhuhr out of worldly busyness fractures daily remembrance and allows heedlessness to harden the heart."
      )
    PrayerName.ASR -> PrayerGuidance(
      importance = "Asr is the guarded Middle Prayer (Al-Wusta, 2:238), and the angels of day and night gather at its time bearing witness to your devotion.",
      consequence = "The Prophet ﷺ warned that whoever misses Asr intentionally forfeits that day's deeds—like losing one's family and wealth (Bukhari)."
    )
    PrayerName.MAGHRIB -> PrayerGuidance(
      importance = "Praying Maghrib promptly at sunset seals your day in gratitude and opens a blessed hour when sincere dua is answered.",
      consequence = "Delaying Maghrib until twilight fades risks missing its brief sacred window and drifting into evening distraction."
    )
    PrayerName.ISHA -> PrayerGuidance(
      importance = "Standing for Isha in consistency earns the reward of half the night in worship—and with Fajr, an entire night of devotion (Muslim).",
      consequence = "Isha tests sincerity when fatigue sets in; neglecting it deprives the soul of nocturnal tranquility and divine protection before sleep."
    )
    PrayerName.SUNRISE -> PrayerGuidance(
      importance = "Sunrise marks the end of Fajr's window and opens the blessed Duha hours of gratitude.",
      consequence = "Guard Fajr carefully before sunrise so the day begins with Allah's light."
    )
    }
  }
}
