package com.example.data.calculation

import java.util.Calendar
import java.util.Locale

enum class IslamicEventCategory(val label: String) {
  MAJOR_HOLIDAY("Major Islamic Date"),
  BLESSED_SEASON("Blessed Night / Season"),
  SUNNAH_FAST("Sunnah Fasting")
}

data class IslamicEvent(
  val title: String,
  val titleArabic: String,
  val hijriMonth: Int,
  val hijriDay: Int,
  val description: String,
  val virtueNote: String,
  val category: IslamicEventCategory,
  val isFastingProhibited: Boolean = false
)

data class HijriDate(
  val year: Int,
  val month: Int,
  val day: Int,
  val monthName: String,
  val monthArabic: String,
  val isSacredMonth: Boolean
) {
  fun formatted(): String = "$day $monthName $year AH"
}

data class IslamicCalendarDay(
  val hijriDate: HijriDate,
  val gregYear: Int,
  val gregMonth: Int,
  val gregDay: Int,
  val dayOfWeek: Int,
  val isToday: Boolean,
  val isMondayOrThursdayFast: Boolean,
  val isWhiteDay: Boolean,
  val events: List<IslamicEvent>
) {
  val hasFastingProhibition: Boolean
    get() = events.any { it.isFastingProhibited }

  val hasSunnahFast: Boolean
    get() = !hasFastingProhibition && (isMondayOrThursdayFast || isWhiteDay)

  val hasMajorEvent: Boolean
    get() = events.isNotEmpty()
}

data class IslamicCalendarMonth(
  val hijriYear: Int,
  val hijriMonth: Int,
  val monthName: String,
  val monthArabic: String,
  val isSacredMonth: Boolean,
  val daysInMonth: Int,
  val leadingEmptyCells: Int,
  val gregorianSpanLabel: String,
  val days: List<IslamicCalendarDay>,
  val monthEvents: List<IslamicEvent>
)

data class UpcomingIslamicMilestone(
  val event: IslamicEvent,
  val hijriYear: Int,
  val daysRemaining: Int,
  val gregorianDateLabel: String
)

/**
 * Offline bidirectional Kuwaiti Tabular Hijri Calendar engine matching PrayerCalculationEngine,
 * paired with an authentic Islamic milestones and Sunnah fasting highlight catalog.
 */
object IslamicCalendarEngine {

  val MONTH_NAMES = listOf(
    "Muharram",
    "Safar",
    "Rabi' al-Awwal",
    "Rabi' al-Thani",
    "Jumada al-Awwal",
    "Jumada al-Thani",
    "Rajab",
    "Sha'ban",
    "Ramadan",
    "Shawwal",
    "Dhu al-Qi'dah",
    "Dhu al-Hijjah"
  )

  val MONTH_NAMES_ARABIC = listOf(
    "مُحَرَّم",
    "صَفَر",
    "رَبِيع الأَوَّل",
    "رَبِيع الثَّانِي",
    "جُمَادَى الأُولَى",
    "جُمَادَى الآخِرَة",
    "رَجَب",
    "شَعْبَان",
    "رَمَضَان",
    "شَوَّال",
    "ذُو القَعْدَة",
    "ذُو الحِجَّة"
  )

  // Al-Ashhur al-Hurum (The Four Sacred Months: Muharram 1, Rajab 7, Dhu al-Qi'dah 11, Dhu al-Hijjah 12)
  private val SACRED_MONTHS = setOf(1, 7, 11, 12)

  val IMPORTANT_ISLAMIC_EVENTS: List<IslamicEvent> = listOf(
    IslamicEvent(
      title = "Islamic New Year (Al-Hijrah)",
      titleArabic = "رأس السنة الهجرية",
      hijriMonth = 1,
      hijriDay = 1,
      description = "Marks the start of the new Hijri year and commemorates the Prophet's migration to Madinah.",
      virtueNote = "Muharram is the sacred month Allah called His own; voluntary fasting in it is second only to Ramadan.",
      category = IslamicEventCategory.MAJOR_HOLIDAY
    ),
    IslamicEvent(
      title = "Day of Tasu'a",
      titleArabic = "يوم تاسوعاء",
      hijriMonth = 1,
      hijriDay = 9,
      description = "The 9th of Muharram, recommended to fast alongside Ashura.",
      virtueNote = "The Prophet (peace be upon him) resolved to fast the 9th together with the 10th of Muharram.",
      category = IslamicEventCategory.SUNNAH_FAST
    ),
    IslamicEvent(
      title = "Day of Ashura",
      titleArabic = "يوم عاشوراء",
      hijriMonth = 1,
      hijriDay = 10,
      description = "The day Allah saved Musa (AS) and the believers.",
      virtueNote = "Fasting on the Day of Ashura expiates the minor sins of the preceding year (Sahih Muslim).",
      category = IslamicEventCategory.MAJOR_HOLIDAY
    ),
    IslamicEvent(
      title = "Prophetic Seerah Remembrance",
      titleArabic = "ذكرى مولد النبي",
      hijriMonth = 3,
      hijriDay = 12,
      description = "Traditional date reflecting on the birth, mercy, and character of Prophet Muhammad (peace be upon him).",
      virtueNote = "Increase Salawat upon the Prophet and study his Seerah and noble character.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Al-Isra' wal-Mi'raj",
      titleArabic = "الإسراء والمعراج",
      hijriMonth = 7,
      hijriDay = 27,
      description = "Commemoration of the Night Journey to Masjid al-Aqsa and Ascension through the heavens.",
      virtueNote = "The five daily prayers were gifted to the Ummah during this blessed night; guard every Salah.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Mid-Sha'ban (15th Sha'ban)",
      titleArabic = "ليلة النصف من شعبان",
      hijriMonth = 8,
      hijriDay = 15,
      description = "Middle night of Sha'ban preceding Ramadan; coincides with the third White Day.",
      virtueNote = "Seek forgiveness, reconcile severed ties, and prepare the heart for Ramadan.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "First Day of Ramadan",
      titleArabic = "غرة شهر رمضان",
      hijriMonth = 9,
      hijriDay = 1,
      description = "Beginning of the blessed month of obligatory fasting, Quran recitation, and Taraweeh.",
      virtueNote = "Whoever fasts Ramadan with sincere faith and seeking reward has past sins forgiven.",
      category = IslamicEventCategory.MAJOR_HOLIDAY
    ),
    IslamicEvent(
      title = "Battle of Badr Remembrance",
      titleArabic = "غزوة بدر الكبرى",
      hijriMonth = 9,
      hijriDay = 17,
      description = "The decisive Day of Criterion (Yawm al-Furqan) in Ramadan 2 AH.",
      virtueNote = "Reflect on reliance upon Allah (Tawakkul) and sincere Dua in moments of trial.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Start of Last Ten Nights",
      titleArabic = "العشر الأواخر",
      hijriMonth = 9,
      hijriDay = 21,
      description = "First odd night of the final ten nights of Ramadan.",
      virtueNote = "Increase night prayer (Qiyam), I'tikaf, charity, and Dua: Allahumma innaka 'afuwwun...",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "27th Night of Ramadan",
      titleArabic = "ليلة السابع والعشرين",
      hijriMonth = 9,
      hijriDay = 27,
      description = "Widely sought night among the odd nights for Laylat al-Qadr (Night of Decree).",
      virtueNote = "Worship on Laylat al-Qadr is better than a thousand months of worship.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Eid al-Fitr",
      titleArabic = "عيد الفطر المبارك",
      hijriMonth = 10,
      hijriDay = 1,
      description = "Festival of Breaking the Fast celebrating the completion of Ramadan.",
      virtueNote = "Pay Zakat al-Fitr before Eid prayer; fasting on Eid day is strictly prohibited.",
      category = IslamicEventCategory.MAJOR_HOLIDAY,
      isFastingProhibited = true
    ),
    IslamicEvent(
      title = "Six Days of Shawwal Begin",
      titleArabic = "ست من شوال",
      hijriMonth = 10,
      hijriDay = 2,
      description = "Earliest day to begin the six voluntary fasts of Shawwal after Eid al-Fitr.",
      virtueNote = "Fasting Ramadan followed by six days of Shawwal equals the reward of fasting an entire year.",
      category = IslamicEventCategory.SUNNAH_FAST
    ),
    IslamicEvent(
      title = "Blessed Ten Days Begin",
      titleArabic = "عشر ذي الحجة",
      hijriMonth = 12,
      hijriDay = 1,
      description = "First of the ten best days of the year in Dhu al-Hijjah.",
      virtueNote = "No righteous deeds are more beloved to Allah than those done in these ten days (Sahih al-Bukhari).",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Day of Tarwiyah",
      titleArabic = "يوم التروية",
      hijriMonth = 12,
      hijriDay = 8,
      description = "Pilgrims depart for Mina as Hajj rites begin.",
      virtueNote = "Increase Takbir, Tahlil, Tahmid, and voluntary fasting before Arafah.",
      category = IslamicEventCategory.BLESSED_SEASON
    ),
    IslamicEvent(
      title = "Day of Arafah",
      titleArabic = "يوم عرفة",
      hijriMonth = 12,
      hijriDay = 9,
      description = "Peak day of Hajj and one of the greatest days of mercy and forgiveness.",
      virtueNote = "Fasting on the Day of Arafah expiates the minor sins of the past year and coming year (Sahih Muslim).",
      category = IslamicEventCategory.MAJOR_HOLIDAY
    ),
    IslamicEvent(
      title = "Eid al-Adha",
      titleArabic = "عيد الأضحى المبارك",
      hijriMonth = 12,
      hijriDay = 10,
      description = "Festival of Sacrifice commemorating Prophet Ibrahim's devotion.",
      virtueNote = "Offer Udhiyah/Qurbani if able and rejoice with family; fasting is prohibited on Eid.",
      category = IslamicEventCategory.MAJOR_HOLIDAY,
      isFastingProhibited = true
    ),
    IslamicEvent(
      title = "Days of Tashriq (Day 1)",
      titleArabic = "أيام التشريق",
      hijriMonth = 12,
      hijriDay = 11,
      description = "Days of eating, drinking, and remembering Allah after Eid al-Adha.",
      virtueNote = "Recite Takbirat after obligatory prayers; voluntary fasting is prohibited on Days of Tashriq.",
      category = IslamicEventCategory.MAJOR_HOLIDAY,
      isFastingProhibited = true
    ),
    IslamicEvent(
      title = "Days of Tashriq (Day 2)",
      titleArabic = "أيام التشريق",
      hijriMonth = 12,
      hijriDay = 12,
      description = "Second day of Tashriq celebrating gratitude and remembrance of Allah.",
      virtueNote = "Continue Takbirat and sharing Qurbani meat; fasting is prohibited.",
      category = IslamicEventCategory.MAJOR_HOLIDAY,
      isFastingProhibited = true
    ),
    IslamicEvent(
      title = "Days of Tashriq (Day 3)",
      titleArabic = "أيام التشريق",
      hijriMonth = 12,
      hijriDay = 13,
      description = "Final day of Tashriq concluding the Eid al-Adha festival.",
      virtueNote = "Continue Takbirat until Asr; fasting is prohibited.",
      category = IslamicEventCategory.MAJOR_HOLIDAY,
      isFastingProhibited = true
    )
  )

  fun isSacredMonth(hijriMonth: Int): Boolean = hijriMonth in SACRED_MONTHS

  fun isHijriLeapYear(hijriYear: Int): Boolean = ((11 * hijriYear + 14) % 30) < 11

  fun getDaysInHijriMonth(hijriYear: Int, hijriMonth: Int): Int {
    val startJdn = hijriToJulianDayInt(hijriYear, hijriMonth, 1)
    val nextMonthYear = if (hijriMonth == 12) hijriYear + 1 else hijriYear
    val nextMonth = if (hijriMonth == 12) 1 else hijriMonth + 1
    val nextJdn = hijriToJulianDayInt(nextMonthYear, nextMonth, 1)
    return (nextJdn - startJdn).coerceIn(29, 30)
  }

  /**
   * Gregorian (year, month 1..12, day 1..31) -> integer Julian Day Number at noon.
   */
  fun gregorianToJulianDayInt(year: Int, month: Int, day: Int): Int {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = (y / 100.0).toInt()
    val b = 2 - a + (a / 4.0).toInt()
    val jd = (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + day + b - 1524.5
    // Match PrayerCalculationEngine.calculateEstimatedHijri integer truncation:
    return (jd + 0.5).toInt()
  }

  /**
   * Integer Julian Day Number -> Gregorian Triple(year, month 1..12, day 1..31).
   */
  fun julianDayIntToGregorian(jdn: Int): Triple<Int, Int, Int> {
    val z = jdn
    val alpha = ((z - 1867216.25) / 36524.25).toInt()
    val a = z + 1 + alpha - (alpha / 4)
    val b = a + 1524
    val c = ((b - 122.1) / 365.25).toInt()
    val d = (365.25 * c).toInt()
    val e = ((b - d) / 30.6001).toInt()
    val day = b - d - (30.6001 * e).toInt()
    val month = if (e < 14) e - 1 else e - 13
    val year = if (month > 2) c - 4716 else c - 4715
    return Triple(year, month, day)
  }

  /**
   * Kuwaiti Tabular Islamic Calendar conversion matching PrayerCalculationEngine.calculateEstimatedHijri.
   */
  fun gregorianToHijri(year: Int, month: Int, day: Int): HijriDate {
    val jdDouble = run {
      var y = year
      var m = month
      if (m <= 2) {
        y -= 1
        m += 12
      }
      val a = (y / 100.0).toInt()
      val b = 2 - a + (a / 4.0).toInt()
      (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + day + b - 1524.5
    }
    return julianDoubleToHijri(jdDouble)
  }

  private fun julianDoubleToHijri(jd: Double): HijriDate {
    val l = (jd - 1948440.0 + 10632.0).toInt()
    val n = ((l - 1) / 10631.0).toInt()
    val l2 = l - 10631 * n + 354
    val j = (((10985 - l2) / 5316.0).toInt()) * (((50 * l2) / 17719.0).toInt()) +
      ((l2 / 5670.0).toInt()) * (((43 * l2) / 15238.0).toInt())
    val l3 = l2 - (((30 - j) / 15.0).toInt()) * (((17719 * j) / 50.0).toInt()) -
      ((j / 16.0).toInt()) * (((15238 * j) / 43.0).toInt()) + 29
    val hijriMonth = ((24 * l3) / 709.0).toInt().coerceIn(1, 12)
    val hijriDay = (l3 - ((709 * hijriMonth) / 24.0).toInt()).coerceIn(1, 30)
    val hijriYear = 30 * n + j - 30
    return HijriDate(
      year = hijriYear,
      month = hijriMonth,
      day = hijriDay,
      monthName = MONTH_NAMES.getOrElse(hijriMonth - 1) { "Islamic Month" },
      monthArabic = MONTH_NAMES_ARABIC.getOrElse(hijriMonth - 1) { "" },
      isSacredMonth = isSacredMonth(hijriMonth)
    )
  }

  fun hijriToJulianDayInt(hijriYear: Int, hijriMonth: Int, hijriDay: Int): Int {
    return ((11 * hijriYear + 3) / 30) +
      354 * hijriYear +
      30 * hijriMonth -
      ((hijriMonth - 1) / 2) +
      hijriDay +
      1948440 -
      384
  }

  fun hijriToGregorian(hijriYear: Int, hijriMonth: Int, hijriDay: Int): Triple<Int, Int, Int> {
    val jdn = hijriToJulianDayInt(hijriYear, hijriMonth, hijriDay)
    return julianDayIntToGregorian(jdn)
  }

  fun buildMonthCalendar(
    hijriYear: Int,
    hijriMonth: Int,
    todayCalendar: Calendar = Calendar.getInstance()
  ): IslamicCalendarMonth {
    val safeMonth = hijriMonth.coerceIn(1, 12)
    val todayYear = todayCalendar.get(Calendar.YEAR)
    val todayMonth = todayCalendar.get(Calendar.MONTH) + 1
    val todayDay = todayCalendar.get(Calendar.DAY_OF_MONTH)

    val daysInMonth = getDaysInHijriMonth(hijriYear, safeMonth)
    val days = ArrayList<IslamicCalendarDay>(daysInMonth)

    for (hDay in 1..daysInMonth) {
      val (gYear, gMonth, gDay) = hijriToGregorian(hijriYear, safeMonth, hDay)
      val cal = Calendar.getInstance().apply {
        set(gYear, gMonth - 1, gDay, 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
      val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
      val eventsForDay = IMPORTANT_ISLAMIC_EVENTS.filter {
        it.hijriMonth == safeMonth && it.hijriDay == hDay
      }
      val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
      // Exclude Ramadan (already obligatory fast) and Tashriq Day 13 from voluntary White Day fast badge
      val isWhiteDay = hDay in 13..15 && safeMonth != 9 && !(safeMonth == 12 && hDay == 13)
      val isToday = gYear == todayYear && gMonth == todayMonth && gDay == todayDay

      days.add(
        IslamicCalendarDay(
          hijriDate = HijriDate(
            year = hijriYear,
            month = safeMonth,
            day = hDay,
            monthName = MONTH_NAMES[safeMonth - 1],
            monthArabic = MONTH_NAMES_ARABIC[safeMonth - 1],
            isSacredMonth = isSacredMonth(safeMonth)
          ),
          gregYear = gYear,
          gregMonth = gMonth,
          gregDay = gDay,
          dayOfWeek = dayOfWeek,
          isToday = isToday,
          isMondayOrThursdayFast = isMonOrThu && safeMonth != 9,
          isWhiteDay = isWhiteDay,
          events = eventsForDay
        )
      )
    }

    val firstDayOfWeek = days.first().dayOfWeek // Calendar.SUNDAY=1..SATURDAY=7
    val leadingEmptyCells = (firstDayOfWeek - Calendar.SUNDAY).coerceIn(0, 6)

    val first = days.first()
    val last = days.last()
    val gregSpan = formatGregorianSpan(first, last)
    val monthEvents = IMPORTANT_ISLAMIC_EVENTS.filter { it.hijriMonth == safeMonth }

    return IslamicCalendarMonth(
      hijriYear = hijriYear,
      hijriMonth = safeMonth,
      monthName = MONTH_NAMES[safeMonth - 1],
      monthArabic = MONTH_NAMES_ARABIC[safeMonth - 1],
      isSacredMonth = isSacredMonth(safeMonth),
      daysInMonth = daysInMonth,
      leadingEmptyCells = leadingEmptyCells,
      gregorianSpanLabel = gregSpan,
      days = days,
      monthEvents = monthEvents
    )
  }

  private fun formatGregorianSpan(first: IslamicCalendarDay, last: IslamicCalendarDay): String {
    val shortMonths = arrayOf(
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    val m1 = shortMonths.getOrElse(first.gregMonth - 1) { "" }
    val m2 = shortMonths.getOrElse(last.gregMonth - 1) { "" }
    return if (first.gregYear == last.gregYear) {
      if (first.gregMonth == last.gregMonth) {
        "$m1 ${first.gregYear}"
      } else {
        "$m1 – $m2 ${first.gregYear}"
      }
    } else {
      "$m1 ${first.gregYear} – $m2 ${last.gregYear}"
    }
  }

  fun formatShortGregorian(gregMonth: Int, gregDay: Int): String {
    val shortMonths = arrayOf(
      "Jan", "Feb", "Mar", "Apr", "May", "Jun",
      "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    val m = shortMonths.getOrElse(gregMonth - 1) { "" }
    return "$gregDay $m"
  }

  fun formatFullGregorian(year: Int, month: Int, day: Int): String {
    val cal = Calendar.getInstance().apply {
      set(year, month - 1, day, 12, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return String.format(Locale.US, "%tA, %te %tB %tY", cal, cal, cal, cal)
  }

  fun getNextUpcomingMilestone(todayCalendar: Calendar = Calendar.getInstance()): UpcomingIslamicMilestone {
    val gYear = todayCalendar.get(Calendar.YEAR)
    val gMonth = todayCalendar.get(Calendar.MONTH) + 1
    val gDay = todayCalendar.get(Calendar.DAY_OF_MONTH)
    val todayJdn = gregorianToJulianDayInt(gYear, gMonth, gDay)
    val todayHijri = gregorianToHijri(gYear, gMonth, gDay)

    val candidates = mutableListOf<UpcomingIslamicMilestone>()
    for (yearOffset in 0..1) {
      val hYear = todayHijri.year + yearOffset
      for (event in IMPORTANT_ISLAMIC_EVENTS) {
        val eventJdn = hijriToJulianDayInt(hYear, event.hijriMonth, event.hijriDay)
        val delta = eventJdn - todayJdn
        if (delta >= 0) {
          val (egYear, egMonth, egDay) = julianDayIntToGregorian(eventJdn)
          candidates.add(
            UpcomingIslamicMilestone(
              event = event,
              hijriYear = hYear,
              daysRemaining = delta,
              gregorianDateLabel = formatShortGregorian(egMonth, egDay) + " $egYear"
            )
          )
        }
      }
    }
    return candidates.minByOrNull { it.daysRemaining } ?: UpcomingIslamicMilestone(
      event = IMPORTANT_ISLAMIC_EVENTS.first(),
      hijriYear = todayHijri.year + 1,
      daysRemaining = 0,
      gregorianDateLabel = ""
    )
  }
}
