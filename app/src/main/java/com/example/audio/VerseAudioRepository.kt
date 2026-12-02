package com.example.audio

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Persistent offline storage and Abdul Basit Abdul Samad (192kbps) MP3 resolver
 * for per-verse Quran recitation across all 6,236 verses.
 */
object VerseAudioRepository {

  private const val TAG = "VerseAudioRepository"
  private const val QARI_BASE_URL = "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps"
  private const val STORAGE_SUBDIR = "quran_verses/abdul_basit_192"
  private const val MIN_VALID_AUDIO_BYTES = 1024L

  fun formatVerseCode(surahNumber: Int, ayahNumber: Int): String {
    return String.format(Locale.US, "%03d%03d", surahNumber, ayahNumber)
  }

  fun buildVerseAudioUrl(surahNumber: Int, ayahNumber: Int): String {
    return "$QARI_BASE_URL/${formatVerseCode(surahNumber, ayahNumber)}.mp3"
  }

  fun getVerseDirectory(context: Context): File {
    val dir = File(context.applicationContext.filesDir, STORAGE_SUBDIR)
    if (!dir.exists()) {
      dir.mkdirs()
    }
    return dir
  }

  fun getVerseFile(context: Context, surahNumber: Int, ayahNumber: Int): File {
    val code = formatVerseCode(surahNumber, ayahNumber)
    return File(getVerseDirectory(context), "$code.mp3")
  }

  fun isVerseCached(context: Context, surahNumber: Int, ayahNumber: Int): Boolean {
    val file = getVerseFile(context, surahNumber, ayahNumber)
    return file.exists() && file.length() > MIN_VALID_AUDIO_BYTES
  }

  fun loadCachedVerseKeys(context: Context): Set<String> {
    val dir = getVerseDirectory(context)
    val files = dir.listFiles() ?: return emptySet()
    val keys = HashSet<String>(files.size)
    for (file in files) {
      if (file.isFile && file.name.endsWith(".mp3") && file.length() > MIN_VALID_AUDIO_BYTES) {
        val stem = file.name.removeSuffix(".mp3")
        if (stem.length == 6 && stem.all { it.isDigit() }) {
          keys.add(stem)
        }
      }
    }
    return keys
  }

  fun deleteVerseFile(context: Context, surahNumber: Int, ayahNumber: Int): Boolean {
    val file = getVerseFile(context, surahNumber, ayahNumber)
    return if (file.exists()) file.delete() else false
  }

  /**
   * Returns the local persistent MP3 file if already cached offline, or downloads and saves it
   * atomically from EveryAyah (Abdul Basit Murattal 192kbps) so subsequent plays work 100% offline.
   */
  fun ensureVerseDownloaded(context: Context, surahNumber: Int, ayahNumber: Int): File? {
    val targetFile = getVerseFile(context, surahNumber, ayahNumber)
    if (targetFile.exists() && targetFile.length() > MIN_VALID_AUDIO_BYTES) {
      return targetFile
    }

    val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
    var connection: HttpURLConnection? = null
    return try {
      val url = URL(buildVerseAudioUrl(surahNumber, ayahNumber))
      connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 10_000
        readTimeout = 15_000
        instanceFollowRedirects = true
        requestMethod = "GET"
      }
      val status = connection.responseCode
      if (status !in 200..299) {
        Log.w(TAG, "HTTP $status downloading verse $surahNumber:$ayahNumber")
        null
      } else {
        connection.inputStream.use { input ->
          FileOutputStream(tempFile).use { output ->
            input.copyTo(output)
            output.flush()
          }
        }
        if (tempFile.length() > MIN_VALID_AUDIO_BYTES) {
          if (targetFile.exists()) targetFile.delete()
          if (tempFile.renameTo(targetFile)) {
            targetFile
          } else {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
            targetFile
          }
        } else {
          tempFile.delete()
          null
        }
      }
    } catch (e: Exception) {
      Log.w(TAG, "Failed downloading verse $surahNumber:$ayahNumber: ${e.message}")
      try {
        if (tempFile.exists()) tempFile.delete()
      } catch (_: Exception) {}
      null
    } finally {
      try {
        connection?.disconnect()
      } catch (_: Exception) {}
    }
  }
}
