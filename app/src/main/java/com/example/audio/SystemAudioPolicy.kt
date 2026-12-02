package com.example.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Build

object SystemAudioPolicy {

  /**
   * Evaluates whether automated prayer/Surah reminder audio should play, respecting:
   * 1. Phone ringer mode (Silent and Vibrate modes keep audio muted).
   * 2. Do Not Disturb / Interruption Filter settings.
   * 3. System notification stream volume (> 0).
   */
  fun canPlayAutomatedReminderAudio(context: Context): Boolean {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
    val streamVolume = audioManager?.getStreamVolume(AudioManager.STREAM_NOTIFICATION) ?: 1

    val interruptionFilter = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
      nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
    } else {
      NotificationManager.INTERRUPTION_FILTER_ALL
    }

    return shouldPlayAutomatedAudio(
      ringerMode = ringerMode,
      notificationStreamVolume = streamVolume,
      interruptionFilter = interruptionFilter
    )
  }

  /**
   * Pure decision helper suitable for unit testing without hardware audio services.
   */
  fun shouldPlayAutomatedAudio(
    ringerMode: Int,
    notificationStreamVolume: Int,
    interruptionFilter: Int = NotificationManager.INTERRUPTION_FILTER_ALL
  ): Boolean {
    if (ringerMode != AudioManager.RINGER_MODE_NORMAL) {
      return false
    }
    if (notificationStreamVolume <= 0) {
      return false
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
      interruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    ) {
      return false
    }
    return true
  }

  /**
   * Audio attributes that respect the device's notification sound level and system sound preferences
   * instead of forcing ALARM stream overrides.
   */
  fun buildNotificationAudioAttributes(): AudioAttributes {
    return AudioAttributes.Builder()
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .setUsage(AudioAttributes.USAGE_NOTIFICATION)
      .build()
  }

  /**
   * Standard media attributes controlled directly by the device's hardware media volume buttons.
   */
  fun buildMediaAudioAttributes(): AudioAttributes {
    return AudioAttributes.Builder()
      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
      .setUsage(AudioAttributes.USAGE_MEDIA)
      .build()
  }
}
