package com.example.audio

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.QuranPageCatalogue
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SurahAudioStandalonePlaybackTest {

  private lateinit var app: Application
  private lateinit var context: Context

  @Before
  fun setUp() {
    app = ApplicationProvider.getApplicationContext()
    context = app
    QuranPageCatalogue.initialize(context)
    shadowOf(app).clearStartedServices()
  }

  @After
  fun tearDown() {
    SurahAudioPlayer.getInstance(context).stop()
    shadowOf(app).clearStartedServices()
  }

  @Test
  fun `standalone verse queue and juz playback do not start SurahAudioService or emit notifications`() {
    val page1 = QuranPageCatalogue.getPage(1, context)
    val ayahs = page1.ayahs.take(2)
    assertEquals(2, ayahs.size)

    // Pre-cache valid MP3 placeholders so playback prepares offline immediately
    ayahs.forEach { ayah ->
      val file = VerseAudioRepository.getVerseFile(context, ayah.surahNumber, ayah.ayahNumber)
      file.parentFile?.mkdirs()
      file.writeBytes(ByteArray(2048) { 1 })
      ShadowMediaPlayer.addMediaInfo(
        DataSource.toDataSource(file.absolutePath),
        ShadowMediaPlayer.MediaInfo(1200, 10)
      )
    }

    val player = SurahAudioPlayer.getInstance(context)
    player.playVerseQueue(ayahs, 0)

    // Drain single-threaded verse executor & main looper
    val deadline = System.currentTimeMillis() + 3000L
    while (player.isLoading.value && System.currentTimeMillis() < deadline) {
      shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    shadowOf(Looper.getMainLooper()).idle()

    assertNotNull(player.activeVerse.value)
    assertNull(
      "Standalone verse playback must not start SurahAudioService or trigger per-verse notifications",
      shadowOf(app).nextStartedService
    )

    val notificationManager =
      context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    assertTrue(
      "No notifications should be posted during standalone verse playback",
      shadowOf(notificationManager).allNotifications.isEmpty()
    )

    // Now start Juz 1 playback and confirm zero service starts / notifications as well
    val juz1 = QuranJuzAudioCatalogue.getAllJuz(context).first()
    val firstJuzFile = VerseAudioRepository.getVerseFile(
      context,
      juz1.ayahs.first().surahNumber,
      juz1.ayahs.first().ayahNumber
    )
    firstJuzFile.writeBytes(ByteArray(2048) { 1 })
    ShadowMediaPlayer.addMediaInfo(
      DataSource.toDataSource(firstJuzFile.absolutePath),
      ShadowMediaPlayer.MediaInfo(1200, 10)
    )

    player.stop()
    shadowOf(app).clearStartedServices()

    player.playJuz(juz1)
    val juzDeadline = System.currentTimeMillis() + 3000L
    while (player.isLoading.value && System.currentTimeMillis() < juzDeadline) {
      shadowOf(Looper.getMainLooper()).idle()
      Thread.sleep(20)
    }
    shadowOf(Looper.getMainLooper()).idle()

    assertEquals(1, player.activeJuzNumber.value)
    assertNull(
      "Standalone Juz MP3 playback must not start SurahAudioService",
      shadowOf(app).nextStartedService
    )
    assertTrue(
      "No notifications should be posted during standalone Juz playback",
      shadowOf(notificationManager).allNotifications.isEmpty()
    )
  }

  @Test
  fun `SurahAudioService keeps scheduled Adhan and Surah alert channels while silent channel has no sound`() {
    Robolectric.buildService(SurahAudioService::class.java).create()
    val notificationManager =
      context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val alarmChannel = notificationManager.getNotificationChannel(SurahAudioService.CHANNEL_ID)
    assertNotNull(alarmChannel)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, alarmChannel.importance)

    val silentChannel =
      notificationManager.getNotificationChannel(SurahAudioService.SILENT_PLAYBACK_CHANNEL_ID)
    assertNotNull(silentChannel)
    assertEquals(NotificationManager.IMPORTANCE_LOW, silentChannel.importance)
    assertNull(silentChannel.sound)

    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
    audioManager.setStreamVolume(AudioManager.STREAM_NOTIFICATION, 5, 0)

    assertTrue(SurahAudioService.startAdhan(context, "Fajr"))
    assertEquals(
      SurahAudioService.ACTION_PLAY_ADHAN,
      shadowOf(app).nextStartedService?.action
    )

    assertTrue(SurahAudioService.startNightlySurahs(context))
    assertEquals(
      SurahAudioService.ACTION_PLAY_NIGHTLY_SURAHS,
      shadowOf(app).nextStartedService?.action
    )

    assertTrue(SurahAudioService.startFridayKahf(context))
    assertEquals(
      SurahAudioService.ACTION_PLAY_FRIDAY_KAHF,
      shadowOf(app).nextStartedService?.action
    )
  }
}
