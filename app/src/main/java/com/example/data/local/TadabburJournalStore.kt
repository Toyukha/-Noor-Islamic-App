package com.example.data.local

import android.content.Context
import com.example.data.model.DailyVerse
import org.json.JSONArray
import org.json.JSONObject

data class SavedReflectionEntry(
  val date: String,
  val surahName: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val arabicText: String,
  val englishTranslation: String,
  val noteText: String,
  val updatedAtMillis: Long = System.currentTimeMillis()
)

object TadabburJournalStore {
  private const val PREFS_NAME = "noor_journal_prefs"
  private const val KEY_ENTRIES_JSON = "key_saved_reflections_json_v1"
  private const val LEGACY_NOTE_PREFIX = "note_"

  fun saveReflection(
    context: Context,
    date: String,
    verse: DailyVerse,
    noteText: String,
    nowMillis: Long = System.currentTimeMillis()
  ): List<SavedReflectionEntry> {
    val trimmed = noteText.trim()
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = getAllReflections(context).toMutableList()
    current.removeAll { it.date == date }

    if (trimmed.isNotEmpty()) {
      current.add(
        SavedReflectionEntry(
          date = date,
          surahName = verse.surahName,
          surahNumber = verse.surahNumber,
          ayahNumber = verse.ayahNumber,
          arabicText = verse.arabicText,
          englishTranslation = verse.englishTranslation,
          noteText = trimmed,
          updatedAtMillis = nowMillis
        )
      )
      prefs.edit().putString("$LEGACY_NOTE_PREFIX$date", trimmed).apply()
    } else {
      prefs.edit().remove("$LEGACY_NOTE_PREFIX$date").apply()
    }

    val sorted = current.sortedWith(
      compareByDescending<SavedReflectionEntry> { it.date }
        .thenByDescending { it.updatedAtMillis }
    )
    persistList(prefs, sorted)
    return sorted
  }

  fun deleteReflection(context: Context, date: String): List<SavedReflectionEntry> {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val updated = getAllReflections(context).filterNot { it.date == date }
    prefs.edit().remove("$LEGACY_NOTE_PREFIX$date").apply()
    persistList(prefs, updated)
    return updated
  }

  fun getReflectionForDate(context: Context, date: String): SavedReflectionEntry? {
    return getAllReflections(context).firstOrNull { it.date == date }
  }

  fun getAllReflections(context: Context): List<SavedReflectionEntry> {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val rawJson = prefs.getString(KEY_ENTRIES_JSON, null)
    val entriesMap = LinkedHashMap<String, SavedReflectionEntry>()

    if (!rawJson.isNullOrBlank()) {
      try {
        val arr = JSONArray(rawJson)
        for (i in 0 until arr.length()) {
          val obj = arr.getJSONObject(i)
          val date = obj.optString("date", "")
          val note = obj.optString("noteText", "")
          if (date.isNotBlank() && note.isNotBlank()) {
            entriesMap[date] = SavedReflectionEntry(
              date = date,
              surahName = obj.optString("surahName", "Quran Reflection"),
              surahNumber = obj.optInt("surahNumber", 0),
              ayahNumber = obj.optInt("ayahNumber", 0),
              arabicText = obj.optString("arabicText", ""),
              englishTranslation = obj.optString("englishTranslation", ""),
              noteText = note,
              updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
            )
          }
        }
      } catch (_: Exception) {
        // Ignore malformed cache and recover from legacy keys if present
      }
    }

    // Backfill any previously saved legacy "note_YYYY-MM-DD" entries automatically
    var migratedAny = false
    for ((key, value) in prefs.all) {
      if (key.startsWith(LEGACY_NOTE_PREFIX) && value is String && value.isNotBlank()) {
        val date = key.removePrefix(LEGACY_NOTE_PREFIX)
        if (date.isNotBlank() && !entriesMap.containsKey(date)) {
          entriesMap[date] = SavedReflectionEntry(
            date = date,
            surahName = "Daily Reflection",
            surahNumber = 0,
            ayahNumber = 0,
            arabicText = "",
            englishTranslation = "",
            noteText = value.trim(),
            updatedAtMillis = 0L
          )
          migratedAny = true
        }
      }
    }

    val sorted = entriesMap.values.sortedWith(
      compareByDescending<SavedReflectionEntry> { it.date }
        .thenByDescending { it.updatedAtMillis }
    )
    if (migratedAny) {
      persistList(prefs, sorted)
    }
    return sorted
  }

  private fun persistList(
    prefs: android.content.SharedPreferences,
    entries: List<SavedReflectionEntry>
  ) {
    val arr = JSONArray()
    entries.forEach { entry ->
      val obj = JSONObject().apply {
        put("date", entry.date)
        put("surahName", entry.surahName)
        put("surahNumber", entry.surahNumber)
        put("ayahNumber", entry.ayahNumber)
        put("arabicText", entry.arabicText)
        put("englishTranslation", entry.englishTranslation)
        put("noteText", entry.noteText)
        put("updatedAtMillis", entry.updatedAtMillis)
      }
      arr.put(obj)
    }
    prefs.edit().putString(KEY_ENTRIES_JSON, arr.toString()).apply()
  }
}
