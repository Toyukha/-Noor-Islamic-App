package com.example.audio

import android.app.NotificationManager
import android.media.AudioAttributes
import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SystemAudioPolicyTest {

  @Test
  fun `silent and vibrate modes suppress automated audio`() {
    assertFalse(
      SystemAudioPolicy.shouldPlayAutomatedAudio(
        ringerMode = AudioManager.RINGER_MODE_SILENT,
        notificationStreamVolume = 5,
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL
      )
    )
    assertFalse(
      SystemAudioPolicy.shouldPlayAutomatedAudio(
        ringerMode = AudioManager.RINGER_MODE_VIBRATE,
        notificationStreamVolume = 5,
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL
      )
    )
  }

  @Test
  fun `zero notification stream volume or do not disturb suppresses automated audio`() {
    assertFalse(
      SystemAudioPolicy.shouldPlayAutomatedAudio(
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        notificationStreamVolume = 0,
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL
      )
    )
    assertFalse(
      SystemAudioPolicy.shouldPlayAutomatedAudio(
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        notificationStreamVolume = 4,
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_PRIORITY
      )
    )
  }

  @Test
  fun `normal ringer with positive volume and no dnd allows audio`() {
    assertTrue(
      SystemAudioPolicy.shouldPlayAutomatedAudio(
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        notificationStreamVolume = 3,
        interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL
      )
    )
  }

  @Test
  fun `audio attributes follow notification and media usages instead of alarm override`() {
    val notificationAttrs = SystemAudioPolicy.buildNotificationAudioAttributes()
    val mediaAttrs = SystemAudioPolicy.buildMediaAudioAttributes()

    assertEquals(AudioAttributes.USAGE_NOTIFICATION, notificationAttrs.usage)
    assertNotEquals(AudioAttributes.USAGE_ALARM, notificationAttrs.usage)
    assertEquals(AudioAttributes.USAGE_MEDIA, mediaAttrs.usage)
  }
}
