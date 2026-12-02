package com.example.data.calculation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class IslamicCalendarEngineTest {

  @Test
  fun `gregorian and hijri conversion matches PrayerCalculationEngine and round-trips accurately`() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 1, 12, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }

    // Verify 400 consecutive days match PrayerCalculationEngine.calculateEstimatedHijri and round-trip cleanly
    repeat(400) {
      val gYear = cal.get(Calendar.YEAR)
      val gMonth = cal.get(Calendar.MONTH) + 1
      val gDay = cal.get(Calendar.DAY_OF_MONTH)

      val engineHijri = IslamicCalendarEngine.gregorianToHijri(gYear, gMonth, gDay)
      val prayerHijriStr = PrayerCalculationEngine.calculateEstimatedHijri(gYear, gMonth, gDay)
      assertEquals(prayerHijriStr, engineHijri.formatted())

      val (rtYear, rtMonth, rtDay) = IslamicCalendarEngine.hijriToGregorian(
        engineHijri.year,
        engineHijri.month,
        engineHijri.day
      )
      assertEquals("Year round-trip failed for $engineHijri", gYear, rtYear)
      assertEquals("Month round-trip failed for $engineHijri", gMonth, rtMonth)
      assertEquals("Day round-trip failed for $engineHijri", gDay, rtDay)

      cal.add(Calendar.DAY_OF_MONTH, 1)
    }
  }

  @Test
  fun `month builder highlights ayyam al-bid, monday thursday fasts, sacred months, and eid prohibitions`() {
    val ramadan = IslamicCalendarEngine.buildMonthCalendar(1448, 9)
    assertEquals("Ramadan", ramadan.monthName)
    assertFalse(ramadan.isSacredMonth)
    assertTrue(ramadan.daysInMonth in 29..30)
    assertTrue(ramadan.monthEvents.any { it.hijriDay == 1 && it.title.contains("Ramadan") })
    // During Ramadan, voluntary White Day / Mon-Thu tags should not override obligatory fasting
    assertTrue(ramadan.days.none { it.isWhiteDay })

    val dhuAlHijjah = IslamicCalendarEngine.buildMonthCalendar(1448, 12)
    assertTrue(dhuAlHijjah.isSacredMonth)
    val arafah = dhuAlHijjah.days.first { it.hijriDate.day == 9 }
    assertTrue(arafah.events.any { it.title == "Day of Arafah" })
    val eidAdha = dhuAlHijjah.days.first { it.hijriDate.day == 10 }
    assertTrue(eidAdha.hasFastingProhibition)
    assertFalse(eidAdha.hasSunnahFast)

    // Standard non-Ramadan month highlights White Days 13, 14, 15
    val shawwal = IslamicCalendarEngine.buildMonthCalendar(1448, 10)
    assertTrue(shawwal.days.first { it.hijriDate.day == 13 }.isWhiteDay)
    assertTrue(shawwal.days.first { it.hijriDate.day == 14 }.isWhiteDay)
    assertTrue(shawwal.days.first { it.hijriDate.day == 15 }.isWhiteDay)
    val eidFitr = shawwal.days.first { it.hijriDate.day == 1 }
    assertTrue(eidFitr.hasFastingProhibition)
  }

  @Test
  fun `upcoming milestone always resolves a valid future or today event`() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 27, 12, 0, 0)
    }
    val milestone = IslamicCalendarEngine.getNextUpcomingMilestone(cal)
    assertTrue(milestone.daysRemaining >= 0)
    assertTrue(milestone.event.title.isNotBlank())
  }
}
