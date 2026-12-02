package com.example.data.model

enum class TadabburTheme(val label: String) {
  ALL("All 114"),
  MERCY_HOPE("Mercy & Hope"),
  PRAYER_DHIKR("Prayer & Dhikr"),
  PATIENCE_TRUST("Patience & Trust"),
  QURAN_GUIDANCE("Quran & Guidance"),
  CHARACTER_TAQWA("Character & Taqwa"),
  AWE_HEREAFTER("Awe & Hereafter")
}

data class DailyVerse(
  val id: Int,
  val surahName: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val arabicText: String,
  val transliteration: String,
  val englishTranslation: String,
  val reflectionPrompt: String,
  val themeTag: String = "Tadabbur",
  val linguisticGem: String = "",
  val dailyActionStep: String = "",
  val themeCategory: TadabburTheme = TadabburTheme.MERCY_HOPE
)

object VerseCatalogue {
  val VERSES: List<DailyVerse> =
    TadabburSurahsPart1.VERSES + TadabburSurahsPart2.VERSES + TadabburSurahsPart3.VERSES

  fun filterByTheme(theme: TadabburTheme): List<DailyVerse> =
    if (theme == TadabburTheme.ALL) VERSES else VERSES.filter { it.themeCategory == theme }

  fun getVerseForDayOfYear(dayOfYear: Int): DailyVerse {
    val index = (dayOfYear - 1).coerceAtLeast(0) % VERSES.size
    return VERSES[index]
  }
}
