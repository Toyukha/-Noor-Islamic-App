package com.example.audio

import android.content.Context
import com.example.data.model.QuranAyah
import com.example.data.model.QuranPageCatalogue
import kotlin.jvm.Volatile

data class QuranJuzSummary(
  val juzNumber: Int,
  val arabicName: String,
  val englishName: String,
  val startPage: Int,
  val endPage: Int,
  val surahRangeLabel: String,
  val ayahs: List<QuranAyah>
) {
  val totalVerses: Int get() = ayahs.size

  fun cachedCount(cachedVerseCodes: Set<String>): Int {
    if (ayahs.isEmpty() || cachedVerseCodes.isEmpty()) return 0
    return ayahs.count { ayah ->
      VerseAudioRepository.formatVerseCode(ayah.surahNumber, ayah.ayahNumber) in cachedVerseCodes
    }
  }

  fun isFullyCached(cachedVerseCodes: Set<String>): Boolean {
    return ayahs.isNotEmpty() && cachedCount(cachedVerseCodes) == ayahs.size
  }
}

/**
 * Organizes all 6,236 Quran verses across all 30 Juz directly from the offline 604-page Mushaf index
 * for Juz-by-Juz Sheikh Abdul Basit Abdul Samad MP3 playback and offline downloading.
 */
object QuranJuzAudioCatalogue {

  private val JUZ_NAMES: List<Pair<String, String>> = listOf(
    "الم" to "Alif Lam Mim",
    "سَيَقُولُ" to "Sayaqul",
    "تِلْكَ الرُّسُلُ" to "Tilka ar-Rusul",
    "لَن تَنَالُوا" to "Lan Tanalu",
    "وَالْمُحْصَنَاتُ" to "Wal-Muhsanat",
    "لَا يُحِبُّ اللَّهُ" to "La Yuhibbullahu",
    "وَإِذَا سَمِعُوا" to "Wa Idha Sami'u",
    "وَلَوْ أَنَّنَا" to "Wa Law Annana",
    "قَالَ الْمَلَأُ" to "Qala al-Mala'u",
    "وَاعْلَمُوا" to "Wa'lamu",
    "يَعْتَذِرُونَ" to "Ya'tadhirun",
    "وَمَا مِن دَابَّةٍ" to "Wa Ma Min Dabbah",
    "وَمَا أُبَرِّئُ" to "Wa Ma Ubarri'u",
    "رُبَمَا" to "Rubama",
    "سُبْحَانَ الَّذِي" to "Subhana Alladhi",
    "قَالَ أَلَمْ" to "Qala Alam",
    "اقْتَرَبَ" to "Iqtaraba",
    "قَدْ أَفْلَحَ" to "Qad Aflaha",
    "وَقَالَ الَّذِينَ" to "Wa Qala Alladhina",
    "أَمَّنْ خَلَقَ" to "Amman Khalaqa",
    "اتْلُ مَا أُوحِيَ" to "Utlu Ma Uhiya",
    "وَمَن يَقْنُتْ" to "Wa Man Yaqnut",
    "وَمَا لِيَ" to "Wa Maliya",
    "فَمَنْ أَظْلَمُ" to "Faman Azlamu",
    "إِلَيْهِ يُرَدُّ" to "Ilayhi Yuraddu",
    "حم" to "Ha Mim",
    "قَالَ فَمَا خَطْبُكُمْ" to "Qala Fama Khatbukum",
    "قَدْ سَمِعَ اللَّهُ" to "Qad Sami'a Allahu",
    "تَبَارَكَ الَّذِي" to "Tabaraka Alladhi",
    "عَمَّ يَتَسَاءَلُونَ" to "'Amma Yatasa'alun"
  )

  @Volatile
  private var cachedAllJuz: List<QuranJuzSummary>? = null

  fun getAllJuz(context: Context): List<QuranJuzSummary> {
    cachedAllJuz?.takeIf { it.size == 30 && it.all { j -> j.ayahs.isNotEmpty() } }?.let { return it }

    QuranPageCatalogue.initialize(context)
    val allPages = QuranPageCatalogue.getAllPages(context)
    val grouped = allPages.groupBy { it.juzNumber.coerceIn(1, 30) }

    val result = (1..30).map { juzNum ->
      val pages = grouped[juzNum].orEmpty().sortedBy { it.pageNumber }
      val ayahs = pages.flatMap { it.ayahs }
      val (arTitle, enTitle) = JUZ_NAMES[juzNum - 1]
      val firstAyah = ayahs.firstOrNull()
      val lastAyah = ayahs.lastOrNull()
      val rangeLabel = if (firstAyah != null && lastAyah != null) {
        if (firstAyah.surahNumber == lastAyah.surahNumber) {
          "${firstAyah.surahNameEnglish} ${firstAyah.surahNumber}:${firstAyah.ayahNumber}–${lastAyah.ayahNumber}"
        } else {
          "${firstAyah.surahNameEnglish} ${firstAyah.surahNumber}:${firstAyah.ayahNumber} – ${lastAyah.surahNameEnglish} ${lastAyah.surahNumber}:${lastAyah.ayahNumber}"
        }
      } else {
        "Juz $juzNum"
      }
      QuranJuzSummary(
        juzNumber = juzNum,
        arabicName = arTitle,
        englishName = enTitle,
        startPage = pages.firstOrNull()?.pageNumber ?: (((juzNum - 1) * 20) + 1),
        endPage = pages.lastOrNull()?.pageNumber ?: (juzNum * 20).coerceAtMost(604),
        surahRangeLabel = rangeLabel,
        ayahs = ayahs
      )
    }

    if (QuranPageCatalogue.isFullDatasetLoaded()) {
      cachedAllJuz = result
    }
    return result
  }

  fun toArabicNumerals(number: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { c -> if (c in '0'..'9') digits[c - '0'] else c }.joinToString("")
  }
}
