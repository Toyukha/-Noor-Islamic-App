package com.example.notification

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.calculation.PrayerCalculationEngine
import com.example.data.model.PrayerName
import com.example.data.model.arabicNameForDay
import com.example.data.model.displayNameForDay
import com.example.data.model.isFridayDateString
import com.example.ui.components.AlertType
import com.example.ui.components.FloatingAlertPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar

@Suppress("DEPRECATION")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrayerVirtueAndAccountabilityTest {

  private lateinit var context: Application
  private lateinit var alarmManager: AlarmManager

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    AlarmPreferences.prefs(context).edit().clear().commit()
    AlarmPreferences.setCityName(context, "Mecca")
    AlarmPreferences.setCalculationMethod(context, "MUSLIM_WORLD_LEAGUE")
    AlarmPreferences.setAdhanAudioEnabled(context, false)
    shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    NotificationHelper.createNotificationChannels(context)
  }

  @Test
  fun `all five mandatory prayers include non-blank importance and consequence in alerts`() {
    val mandatoryPrayers = listOf(
      PrayerName.FAJR,
      PrayerName.DHUHR,
      PrayerName.ASR,
      PrayerName.MAGHRIB,
      PrayerName.ISHA
    )
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val shadowNm = shadowOf(nm)

    val isFridayToday = com.example.data.model.isFridayCalendar(Calendar.getInstance())
    mandatoryPrayers.forEach { prayer ->
      val guidance = PrayerVirtueCatalog.getGuidance(prayer, isFriday = isFridayToday)
      assertTrue("${prayer.name} importance must not be blank", guidance.importance.isNotBlank())
      assertTrue("${prayer.name} consequence must not be blank", guidance.consequence.isNotBlank())

      NotificationHelper.showPrayerAlert(context, prayer)
      val notification = shadowNm.getNotification(prayer.ordinal + 100)
      assertNotNull(notification)

      val bigText = notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
      assertTrue("${prayer.name} notification should include virtue", bigText.contains(guidance.importance))
      assertTrue("${prayer.name} notification should include consequence", bigText.contains(guidance.consequence))

      val intent = shadowOf(notification.contentIntent).savedIntent
      val payload = FloatingAlertPayload.fromIntent(intent)
      assertNotNull(payload)
      assertTrue(payload!!.message.contains(guidance.importance))
      assertTrue(payload.message.contains(guidance.consequence))
    }
  }

  @Test
  fun `daily accountability alarm schedules 30 minutes after isha and cancels when disabled`() {
    val morningCal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 10, 10, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val city = PrayerCalculationEngine.getCityByName("Mecca")
    val method = PrayerCalculationEngine.getMethodByName("MUSLIM_WORLD_LEAGUE")
    val schedule = PrayerCalculationEngine.calculatePrayerTimes(morningCal, city, method)
    val isha = schedule.prayers.first { it.prayer == PrayerName.ISHA }

    val expectedTriggerCal = Calendar.getInstance().apply {
      timeInMillis = morningCal.timeInMillis
      set(Calendar.HOUR_OF_DAY, isha.hour)
      set(Calendar.MINUTE, isha.minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.MINUTE, 30)
    }

    NotificationScheduler.rescheduleAllFromPreferences(context, nowMillis = morningCal.timeInMillis)

    val accountabilityAlarm = ShadowsCompat.findAlarmByAction(
      alarmManager,
      PrayerAlarmReceiver.ACTION_DAILY_ACCOUNTABILITY
    )
    assertNotNull("Expected daily accountability alarm to be scheduled", accountabilityAlarm)
    assertEquals(expectedTriggerCal.timeInMillis, accountabilityAlarm!!.triggerAtTime)

    AlarmPreferences.setDailyAccountabilityEnabled(context, false)
    NotificationScheduler.rescheduleAllFromPreferences(context, nowMillis = morningCal.timeInMillis)
    val cancelledAlarm = ShadowsCompat.findAlarmByAction(
      alarmManager,
      PrayerAlarmReceiver.ACTION_DAILY_ACCOUNTABILITY
    )
    assertFalse(cancelledAlarm != null)
  }

  @Test
  fun `daily accountability notification targets tracker tab`() {
    NotificationHelper.showDailyAccountabilityAlert(context)
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val notification = shadowOf(nm).getNotification(960)
    assertNotNull(notification)

    val intent = shadowOf(notification.contentIntent).savedIntent
    val payload = FloatingAlertPayload.fromIntent(intent)
    assertNotNull(payload)
    assertEquals(AlertType.DAILY_ACCOUNTABILITY, payload!!.type)
    assertEquals("TRACKER", payload.targetTab)
  }

  @Test
  fun `friday automatically swaps dhuhr to jumuah in schedule guidance and notifications`() {
    assertTrue(isFridayDateString("2026-11-27"))
    assertFalse(isFridayDateString("2026-11-26"))

    assertEquals("Jumu'ah", PrayerName.DHUHR.displayNameForDay(isFriday = true))
    assertEquals("الجمعة", PrayerName.DHUHR.arabicNameForDay(isFriday = true))
    assertEquals("Dhuhr", PrayerName.DHUHR.displayNameForDay(isFriday = false))
    assertEquals("الظهر", PrayerName.DHUHR.arabicNameForDay(isFriday = false))

    val fridayCal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 27, 9, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val thursdayCal = Calendar.getInstance().apply {
      set(2026, Calendar.NOVEMBER, 26, 9, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val city = PrayerCalculationEngine.getCityByName("Mecca")
    val method = PrayerCalculationEngine.getMethodByName("MUSLIM_WORLD_LEAGUE")
    val fridaySchedule = PrayerCalculationEngine.calculatePrayerTimes(fridayCal, city, method)
    val thursdaySchedule = PrayerCalculationEngine.calculatePrayerTimes(thursdayCal, city, method)
    assertTrue(fridaySchedule.isFriday)
    assertFalse(thursdaySchedule.isFriday)

    val jumuahGuidance = PrayerVirtueCatalog.getGuidance(PrayerName.DHUHR, isFriday = true)
    assertTrue(jumuahGuidance.importance.contains("Jumu'ah"))
    assertTrue(jumuahGuidance.consequence.contains("Jumu'ah"))

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val shadowNm = shadowOf(nm)

    NotificationHelper.showPrayerPreWarningAlert(context, PrayerName.DHUHR, 10, isFriday = true)
    val preNotif = shadowNm.getNotification(PrayerName.DHUHR.ordinal + 200)
    assertNotNull(preNotif)
    val prePayload = FloatingAlertPayload.fromIntent(shadowOf(preNotif.contentIntent).savedIntent)
    assertNotNull(prePayload)
    assertEquals("SOLAH_DHUHR", prePayload!!.id)
    assertTrue(prePayload.title.contains("Jumu'ah"))
    assertEquals("الجمعة", prePayload.arabicSubtitle)

    NotificationHelper.showPrayerAlert(context, PrayerName.DHUHR, isFriday = true)
    val exactNotif = shadowNm.getNotification(PrayerName.DHUHR.ordinal + 100)
    assertNotNull(exactNotif)
    val exactBigText = exactNotif.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
    assertTrue(exactBigText.contains("Jumu'ah"))
    assertTrue(exactBigText.contains(jumuahGuidance.importance))
    val exactPayload = FloatingAlertPayload.fromIntent(shadowOf(exactNotif.contentIntent).savedIntent)
    assertEquals("EXACT_DHUHR", exactPayload!!.id)
    assertEquals(PrayerName.DHUHR.ordinal, exactPayload.prayerOrdinal)
    assertEquals("Mark Jumu'ah Prayed", exactPayload.actionLabel)
  }

  private object ShadowsCompat {
    fun findAlarmByAction(
      alarmManager: AlarmManager,
      action: String
    ) = shadowOf(alarmManager).scheduledAlarms.firstOrNull { alarm ->
      shadowOf(alarm.operation).savedIntent?.action == action
    }
  }
}
