package com.example.data.model

import android.content.Context

data class SurahSearchEntry(
  val surahNumber: Int,
  val englishName: String,
  val arabicName: String,
  val meaning: String,
  val ayahCount: Int,
  val startPage: Int,
  val aliases: List<String> = emptyList()
)

data class QuickJumpVerse(
  val label: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val pageNumber: Int
)

sealed class QuranSearchHit {
  data class SurahMatch(
    val entry: SurahSearchEntry
  ) : QuranSearchHit()

  data class AyahReferenceMatch(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val pageNumber: Int,
    val arabicPreview: String
  ) : QuranSearchHit()

  data class ArabicTextMatch(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val pageNumber: Int,
    val arabicPreview: String
  ) : QuranSearchHit()
}

/**
 * Offline search index over all 114 Surahs and 6,236 Madani Mushaf verses.
 * Supports lookup by Surah number, English/transliterated/Arabic Surah name,
 * Surah:Ayah references (e.g., "2:255" or "kahf 10"), and diacritic-insensitive Arabic text.
 */
object QuranSearchEngine {

  val QUICK_JUMP_VERSES: List<QuickJumpVerse> = listOf(
    QuickJumpVerse("Al-Fatihah 1:1", 1, 1, 1),
    QuickJumpVerse("Ayat al-Kursi 2:255", 2, 255, 42),
    QuickJumpVerse("Baqarah End 2:285", 2, 285, 49),
    QuickJumpVerse("Al-Kahf 18:1", 18, 1, 293),
    QuickJumpVerse("Ya-Sin 36:1", 36, 1, 440),
    QuickJumpVerse("Ar-Rahman 55:1", 55, 1, 531),
    QuickJumpVerse("Al-Mulk 67:1", 67, 1, 562),
    QuickJumpVerse("Al-Ikhlas 112:1", 112, 1, 604)
  )

  val SURAH_CATALOGUE: List<SurahSearchEntry> = listOf(
    SurahSearchEntry(1, "Al-Fatihah", "الفاتحة", "The Opening", 7, 1, listOf("fatiha", "faatiha", "opening")),
    SurahSearchEntry(2, "Al-Baqarah", "البقرة", "The Cow", 286, 2, listOf("baqara", "kursi")),
    SurahSearchEntry(3, "Ali 'Imran", "آل عمران", "Family of Imran", 200, 50, listOf("al imran", "aal imran", "imran")),
    SurahSearchEntry(4, "An-Nisa", "النساء", "The Women", 176, 77, listOf("nisa", "nisaa")),
    SurahSearchEntry(5, "Al-Ma'idah", "المائدة", "The Table Spread", 120, 106, listOf("maida", "maidah")),
    SurahSearchEntry(6, "Al-An'am", "الأنعام", "The Cattle", 165, 128, listOf("anam", "anaam")),
    SurahSearchEntry(7, "Al-A'raf", "الأعراف", "The Heights", 206, 151, listOf("araf", "aaraf")),
    SurahSearchEntry(8, "Al-Anfal", "الأنفال", "The Spoils of War", 75, 177, listOf("anfal")),
    SurahSearchEntry(9, "At-Tawbah", "التوبة", "The Repentance", 129, 187, listOf("tawba", "taubah", "baraah")),
    SurahSearchEntry(10, "Yunus", "يونس", "Jonah", 109, 208, listOf("younus", "jonah")),
    SurahSearchEntry(11, "Hud", "هود", "Hud", 123, 221, listOf("hood")),
    SurahSearchEntry(12, "Yusuf", "يوسف", "Joseph", 111, 235, listOf("yousuf", "joseph")),
    SurahSearchEntry(13, "Ar-Ra'd", "الرعد", "The Thunder", 43, 249, listOf("rad", "raad")),
    SurahSearchEntry(14, "Ibrahim", "إبراهيم", "Abraham", 52, 255, listOf("ibraheem", "abraham")),
    SurahSearchEntry(15, "Al-Hijr", "الحجر", "The Rocky Tract", 99, 262, listOf("hijr")),
    SurahSearchEntry(16, "An-Nahl", "النحل", "The Bee", 128, 267, listOf("nahl")),
    SurahSearchEntry(17, "Al-Isra", "الإسراء", "The Night Journey", 111, 282, listOf("isra", "israa", "bani israil")),
    SurahSearchEntry(18, "Al-Kahf", "الكهف", "The Cave", 110, 293, listOf("kahf", "cave", "friday")),
    SurahSearchEntry(19, "Maryam", "مريم", "Mary", 98, 305, listOf("mariam", "mary")),
    SurahSearchEntry(20, "Ta-Ha", "طه", "Ta-Ha", 135, 312, listOf("taha", "ta ha")),
    SurahSearchEntry(21, "Al-Anbiya", "الأنبياء", "The Prophets", 112, 322, listOf("anbiya", "ambiya", "prophets")),
    SurahSearchEntry(22, "Al-Hajj", "الحج", "The Pilgrimage", 78, 332, listOf("hajj")),
    SurahSearchEntry(23, "Al-Mu'minun", "المؤمنون", "The Believers", 118, 342, listOf("muminun", "muminoon")),
    SurahSearchEntry(24, "An-Nur", "النور", "The Light", 64, 350, listOf("nur", "noor", "light")),
    SurahSearchEntry(25, "Al-Furqan", "الفرقان", "The Criterion", 77, 359, listOf("furqan")),
    SurahSearchEntry(26, "Ash-Shu'ara", "الشعراء", "The Poets", 227, 367, listOf("shuara", "shuraa")),
    SurahSearchEntry(27, "An-Naml", "النمل", "The Ant", 93, 377, listOf("naml")),
    SurahSearchEntry(28, "Al-Qasas", "القصص", "The Stories", 88, 385, listOf("qasas")),
    SurahSearchEntry(29, "Al-'Ankabut", "العنكبوت", "The Spider", 69, 396, listOf("ankabut", "ankaboot")),
    SurahSearchEntry(30, "Ar-Rum", "الروم", "The Romans", 60, 404, listOf("rum", "room")),
    SurahSearchEntry(31, "Luqman", "لقمان", "Luqman", 34, 411, listOf("luqman")),
    SurahSearchEntry(32, "As-Sajdah", "السجدة", "The Prostration", 30, 415, listOf("sajda", "sajdah")),
    SurahSearchEntry(33, "Al-Ahzab", "الأحزاب", "The Combined Forces", 73, 418, listOf("ahzab")),
    SurahSearchEntry(34, "Saba", "سبأ", "Sheba", 54, 428, listOf("saba")),
    SurahSearchEntry(35, "Fatir", "فاطر", "Originator", 45, 434, listOf("fatir")),
    SurahSearchEntry(36, "Ya-Sin", "يس", "Ya-Sin", 83, 440, listOf("yasin", "yaseen", "ya sin")),
    SurahSearchEntry(37, "As-Saffat", "الصافات", "Those Drawn Up in Ranks", 182, 446, listOf("saffat")),
    SurahSearchEntry(38, "Sad", "ص", "The Letter Sad", 88, 453, listOf("saad", "sad")),
    SurahSearchEntry(39, "Az-Zumar", "الزمر", "The Troops", 75, 458, listOf("zumar")),
    SurahSearchEntry(40, "Ghafir", "غافر", "The Forgiver", 85, 467, listOf("ghafir", "mumin")),
    SurahSearchEntry(41, "Fussilat", "فصلت", "Explained in Detail", 54, 477, listOf("fussilat")),
    SurahSearchEntry(42, "Ash-Shuraa", "الشورى", "The Consultation", 53, 483, listOf("shura", "shuraa")),
    SurahSearchEntry(43, "Az-Zukhruf", "الزخرف", "The Ornaments of Gold", 89, 489, listOf("zukhruf")),
    SurahSearchEntry(44, "Ad-Dukhan", "الدخان", "The Smoke", 59, 496, listOf("dukhan")),
    SurahSearchEntry(45, "Al-Jathiyah", "الجاثية", "The Crouching", 37, 499, listOf("jathiya", "jathiyah")),
    SurahSearchEntry(46, "Al-Ahqaf", "الأحقاف", "The Wind-Curved Sandhills", 35, 502, listOf("ahqaf")),
    SurahSearchEntry(47, "Muhammad", "محمد", "Muhammad", 38, 507, listOf("muhammad")),
    SurahSearchEntry(48, "Al-Fath", "الفتح", "The Victory", 29, 511, listOf("fath")),
    SurahSearchEntry(49, "Al-Hujurat", "الحجرات", "The Rooms", 18, 515, listOf("hujurat")),
    SurahSearchEntry(50, "Qaf", "ق", "The Letter Qaf", 45, 518, listOf("qaf", "qaaf")),
    SurahSearchEntry(51, "Adh-Dhariyat", "الذاريات", "The Winnowing Winds", 60, 520, listOf("dhariyat")),
    SurahSearchEntry(52, "At-Tur", "الطور", "The Mount", 49, 523, listOf("tur", "toor")),
    SurahSearchEntry(53, "An-Najm", "النجم", "The Star", 62, 526, listOf("najm")),
    SurahSearchEntry(54, "Al-Qamar", "القمر", "The Moon", 55, 528, listOf("qamar")),
    SurahSearchEntry(55, "Ar-Rahman", "الرحمن", "The Beneficent", 78, 531, listOf("rahman", "rahmaan")),
    SurahSearchEntry(56, "Al-Waqi'ah", "الواقعة", "The Inevitable", 96, 534, listOf("waqia", "waqiah")),
    SurahSearchEntry(57, "Al-Hadid", "الحديد", "The Iron", 29, 537, listOf("hadid", "hadeed")),
    SurahSearchEntry(58, "Al-Mujadilah", "المجادلة", "The Pleading Woman", 22, 542, listOf("mujadila", "mujadilah")),
    SurahSearchEntry(59, "Al-Hashr", "الحشر", "The Exile", 24, 545, listOf("hashr")),
    SurahSearchEntry(60, "Al-Mumtahanah", "الممتحنة", "She That Is to Be Examined", 13, 549, listOf("mumtahina", "mumtahanah")),
    SurahSearchEntry(61, "As-Saf", "الصف", "The Ranks", 14, 551, listOf("saff", "saf")),
    SurahSearchEntry(62, "Al-Jumu'ah", "الجمعة", "The Congregation", 11, 553, listOf("jumuah", "jumua", "friday")),
    SurahSearchEntry(63, "Al-Munafiqun", "المنافقون", "The Hypocrites", 11, 554, listOf("munafiqun", "munafiqoon")),
    SurahSearchEntry(64, "At-Taghabun", "التغابن", "The Mutual Disillusion", 18, 556, listOf("taghabun")),
    SurahSearchEntry(65, "At-Talaq", "الطلاق", "The Divorce", 12, 558, listOf("talaq")),
    SurahSearchEntry(66, "At-Tahrim", "التحريم", "The Prohibition", 12, 560, listOf("tahrim", "tahreem")),
    SurahSearchEntry(67, "Al-Mulk", "الملك", "The Sovereignty", 30, 562, listOf("mulk", "tabarak")),
    SurahSearchEntry(68, "Al-Qalam", "القلم", "The Pen", 52, 564, listOf("qalam", "nun")),
    SurahSearchEntry(69, "Al-Haqqah", "الحاقة", "The Reality", 52, 566, listOf("haqqah", "haaqqah")),
    SurahSearchEntry(70, "Al-Ma'arij", "المعارج", "The Ascending Stairways", 44, 568, listOf("maarij")),
    SurahSearchEntry(71, "Nuh", "نوح", "Noah", 28, 570, listOf("nuh", "nooh", "noah")),
    SurahSearchEntry(72, "Al-Jinn", "الجن", "The Jinn", 28, 572, listOf("jinn")),
    SurahSearchEntry(73, "Al-Muzzammil", "المزمل", "The Enshrouded One", 20, 574, listOf("muzzammil", "muzammil")),
    SurahSearchEntry(74, "Al-Muddaththir", "المدثر", "The Cloaked One", 56, 575, listOf("muddaththir", "muddathir")),
    SurahSearchEntry(75, "Al-Qiyamah", "القيامة", "The Resurrection", 40, 577, listOf("qiyama", "qiyamah")),
    SurahSearchEntry(76, "Al-Insan", "الإنسان", "The Man", 31, 578, listOf("insan", "dahr")),
    SurahSearchEntry(77, "Al-Mursalat", "المرسلات", "The Emissaries", 50, 580, listOf("mursalat")),
    SurahSearchEntry(78, "An-Naba", "النبأ", "The Tidings", 40, 582, listOf("naba", "amma")),
    SurahSearchEntry(79, "An-Nazi'at", "النازعات", "Those Who Drag Forth", 46, 583, listOf("naziat")),
    SurahSearchEntry(80, "'Abasa", "عبس", "He Frowned", 42, 585, listOf("abasa")),
    SurahSearchEntry(81, "At-Takwir", "التكوير", "The Overthrowing", 29, 586, listOf("takwir", "takweer")),
    SurahSearchEntry(82, "Al-Infitar", "الإنفطار", "The Cleaving", 19, 587, listOf("infitar")),
    SurahSearchEntry(83, "Al-Mutaffifin", "المطففين", "The Defrauding", 36, 587, listOf("mutaffifin")),
    SurahSearchEntry(84, "Al-Inshiqaq", "الإنشقاق", "The Sundering", 25, 589, listOf("inshiqaq")),
    SurahSearchEntry(85, "Al-Buruj", "البروج", "The Mansions of the Stars", 22, 590, listOf("buruj", "burooj")),
    SurahSearchEntry(86, "At-Tariq", "الطارق", "The Nightcomer", 17, 591, listOf("tariq")),
    SurahSearchEntry(87, "Al-A'la", "الأعلى", "The Most High", 19, 591, listOf("ala", "aala")),
    SurahSearchEntry(88, "Al-Ghashiyah", "الغاشية", "The Overwhelming", 26, 592, listOf("ghashiya", "ghashiyah")),
    SurahSearchEntry(89, "Al-Fajr", "الفجر", "The Dawn", 30, 593, listOf("fajr")),
    SurahSearchEntry(90, "Al-Balad", "البلد", "The City", 20, 594, listOf("balad")),
    SurahSearchEntry(91, "Ash-Shams", "الشمس", "The Sun", 15, 595, listOf("shams")),
    SurahSearchEntry(92, "Al-Layl", "الليل", "The Night", 21, 595, listOf("layl", "lail")),
    SurahSearchEntry(93, "Ad-Duhaa", "الضحى", "The Morning Hours", 11, 596, listOf("duha", "duhaa")),
    SurahSearchEntry(94, "Ash-Sharh", "الشرح", "The Relief", 8, 596, listOf("sharh", "inshirah")),
    SurahSearchEntry(95, "At-Tin", "التين", "The Fig", 8, 597, listOf("tin", "teen")),
    SurahSearchEntry(96, "Al-'Alaq", "العلق", "The Clot", 19, 597, listOf("alaq", "iqra")),
    SurahSearchEntry(97, "Al-Qadr", "القدر", "The Power", 5, 598, listOf("qadr", "laylatul qadr")),
    SurahSearchEntry(98, "Al-Bayyinah", "البينة", "The Clear Proof", 8, 598, listOf("bayyina", "bayyinah")),
    SurahSearchEntry(99, "Az-Zalzalah", "الزلزلة", "The Earthquake", 8, 599, listOf("zalzala", "zalzalah")),
    SurahSearchEntry(100, "Al-'Adiyat", "العاديات", "The Courser", 11, 599, listOf("adiyat", "aadiyat")),
    SurahSearchEntry(101, "Al-Qari'ah", "القارعة", "The Calamity", 11, 600, listOf("qariah", "qaria")),
    SurahSearchEntry(102, "At-Takathur", "التكاثر", "The Rivalry in World Increase", 8, 600, listOf("takathur")),
    SurahSearchEntry(103, "Al-'Asr", "العصر", "The Declining Day", 3, 601, listOf("asr")),
    SurahSearchEntry(104, "Al-Humazah", "الهمزة", "The Traducer", 9, 601, listOf("humaza", "humazah")),
    SurahSearchEntry(105, "Al-Fil", "الفيل", "The Elephant", 5, 601, listOf("fil", "feel")),
    SurahSearchEntry(106, "Quraysh", "قريش", "Quraysh", 4, 602, listOf("quraysh", "quraish")),
    SurahSearchEntry(107, "Al-Ma'un", "الماعون", "The Small Kindnesses", 7, 602, listOf("maun", "maoon")),
    SurahSearchEntry(108, "Al-Kawthar", "الكوثر", "The Abundance", 3, 602, listOf("kawthar", "kauthar")),
    SurahSearchEntry(109, "Al-Kafirun", "الكافرون", "The Disbelievers", 6, 603, listOf("kafirun", "kafiroon")),
    SurahSearchEntry(110, "An-Nasr", "النصر", "The Divine Support", 3, 603, listOf("nasr")),
    SurahSearchEntry(111, "Al-Masad", "المسد", "The Palm Fiber", 5, 603, listOf("masad", "lahab")),
    SurahSearchEntry(112, "Al-Ikhlas", "الإخلاص", "The Sincerity", 4, 604, listOf("ikhlas", "qul huwallahu")),
    SurahSearchEntry(113, "Al-Falaq", "الفلق", "The Daybreak", 5, 604, listOf("falaq")),
    SurahSearchEntry(114, "An-Nas", "الناس", "Mankind", 6, 604, listOf("nas", "naas"))
  )

  private data class NormalizedAyahRecord(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val pageNumber: Int,
    val rawArabic: String,
    val normalizedArabic: String
  )

  @Volatile
  private var indexedAyahs: List<NormalizedAyahRecord>? = null

  private fun ensureAyahIndex(
    context: Context?,
    pagesOverride: List<QuranPageData>?
  ): List<NormalizedAyahRecord> {
    if (pagesOverride != null) {
      return buildRecords(pagesOverride)
    }
    val existing = indexedAyahs
    if (existing != null && existing.size >= 6000) {
      return existing
    }
    val pages = QuranPageCatalogue.getAllPages(context)
    val built = buildRecords(pages)
    if (pages.size >= 604) {
      indexedAyahs = built
    }
    return built
  }

  private fun buildRecords(pages: List<QuranPageData>): List<NormalizedAyahRecord> {
    val records = ArrayList<NormalizedAyahRecord>(6236)
    for (page in pages) {
      for (ayah in page.ayahs) {
        records.add(
          NormalizedAyahRecord(
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            pageNumber = page.pageNumber,
            rawArabic = ayah.textArabic,
            normalizedArabic = normalizeArabicForSearch(ayah.textArabic)
          )
        )
      }
    }
    return records
  }

  /**
   * Strips Arabic diacritics, pause marks, and normalizes hamza/alif/ta-marbuta forms
   * so users can search Uthmani scripture cleanly with a standard keyboard.
   */
  fun normalizeArabicForSearch(text: String): String {
    if (text.isBlank()) return ""
    val sb = StringBuilder(text.length)
    var lastWasSpace = false
    for (ch in text) {
      val code = ch.code
      val isDiacriticOrMark =
        code in 0x0610..0x061A ||
          code in 0x064B..0x065F ||
          code == 0x0670 ||
          code in 0x06D6..0x06ED ||
          code == 0x0640
      if (isDiacriticOrMark) continue

      val mapped = when (ch) {
        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
        'ة' -> 'ه'
        'ى' -> 'ي'
        'ؤ' -> 'و'
        'ئ' -> 'ي'
        else -> ch
      }
      if (mapped.isWhitespace()) {
        if (!lastWasSpace && sb.isNotEmpty()) {
          sb.append(' ')
          lastWasSpace = true
        }
      } else {
        sb.append(mapped)
        lastWasSpace = false
      }
    }
    return sb.toString().trim()
  }

  private fun normalizeLatin(text: String): String {
    return text.lowercase()
      .replace("'", "")
      .replace("’", "")
      .replace("-", " ")
      .replace("_", " ")
      .replace(Regex("\\s+"), " ")
      .trim()
  }

  /**
   * Searches Surahs (number/name/alias/meaning), exact Surah:Ayah references,
   * and normalized Arabic verse text across the full Quran.
   */
  fun search(
    query: String,
    context: Context? = null,
    pagesOverride: List<QuranPageData>? = null,
    maxTextHits: Int = 40
  ): List<QuranSearchHit> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) {
      return emptyList()
    }

    val results = ArrayList<QuranSearchHit>()
    val records = ensureAyahIndex(context, pagesOverride)
    val startPageBySurah = HashMap<Int, Int>(114)
    for (rec in records) {
      if (rec.ayahNumber == 1 && !startPageBySurah.containsKey(rec.surahNumber)) {
        startPageBySurah[rec.surahNumber] = rec.pageNumber
      }
    }

    fun resolvedEntry(entry: SurahSearchEntry): SurahSearchEntry {
      val dynamicStart = startPageBySurah[entry.surahNumber] ?: entry.startPage
      return if (dynamicStart != entry.startPage) entry.copy(startPage = dynamicStart) else entry
    }

    // 1. Check for numeric "Surah:Ayah" / "Surah Ayah" / "Surah/Ayah" or "SurahName Ayah"
    val numericRefMatch = Regex("^(\\d{1,3})\\s*[:/\\s-]\\s*(\\d{1,3})$").matchEntire(trimmed)
    val namedRefMatch = Regex("^([a-zA-Z'’\\-\\s]+?)\\s+(\\d{1,3})$").matchEntire(trimmed)

    var targetSurah: Int? = null
    var targetAyah: Int? = null

    if (numericRefMatch != null) {
      val s = numericRefMatch.groupValues[1].toIntOrNull()
      val a = numericRefMatch.groupValues[2].toIntOrNull()
      if (s != null && s in 1..114 && a != null && a >= 1) {
        targetSurah = s
        targetAyah = a
      }
    } else if (namedRefMatch != null) {
      val namePart = normalizeLatin(namedRefMatch.groupValues[1])
      val ayahNum = namedRefMatch.groupValues[2].toIntOrNull()
      if (namePart.isNotEmpty() && ayahNum != null && ayahNum >= 1) {
        val matchedSurah = findBestSurahByName(namePart)
        if (matchedSurah != null) {
          targetSurah = matchedSurah.surahNumber
          targetAyah = ayahNum
        }
      }
    }

    if (targetSurah != null && targetAyah != null) {
      val entry = SURAH_CATALOGUE.firstOrNull { it.surahNumber == targetSurah }
      val clampedAyah = if (entry != null) targetAyah.coerceIn(1, entry.ayahCount) else targetAyah
      val record = records.firstOrNull { it.surahNumber == targetSurah && it.ayahNumber == clampedAyah }
      if (record != null) {
        results.add(
          QuranSearchHit.AyahReferenceMatch(
            surahNumber = record.surahNumber,
            ayahNumber = record.ayahNumber,
            surahNameEnglish = entry?.englishName ?: record.surahNameEnglish,
            surahNameArabic = entry?.arabicName ?: record.surahNameArabic,
            pageNumber = record.pageNumber,
            arabicPreview = record.rawArabic
          )
        )
      } else if (entry != null) {
        val pageNum = QuranPageCatalogue.findPageForAyah(targetSurah, clampedAyah, context)
        results.add(
          QuranSearchHit.AyahReferenceMatch(
            surahNumber = targetSurah,
            ayahNumber = clampedAyah,
            surahNameEnglish = entry.englishName,
            surahNameArabic = entry.arabicName,
            pageNumber = pageNum,
            arabicPreview = "${entry.arabicName} • الآية $clampedAyah"
          )
        )
      }
    }

    // 2. Match Surahs by number, English name, alias, meaning, or Arabic name
    val pureNumber = trimmed.toIntOrNull()
    val normLatin = normalizeLatin(trimmed)
    val compactLatin = normLatin.replace(" ", "")
    val normArabic = normalizeArabicForSearch(trimmed)

    val surahMatches = SURAH_CATALOGUE.filter { entry ->
      if (pureNumber != null) {
        entry.surahNumber == pureNumber || entry.surahNumber.toString().startsWith(trimmed)
      } else {
        val normName = normalizeLatin(entry.englishName)
        val normMeaning = normalizeLatin(entry.meaning)
        val normAr = normalizeArabicForSearch(entry.arabicName)
        val matchesLatin = normLatin.isNotEmpty() && (
          normName.contains(normLatin) ||
            normName.replace(" ", "").contains(compactLatin) ||
            normMeaning.contains(normLatin) ||
            entry.aliases.any { alias ->
              val normAlias = normalizeLatin(alias)
              normAlias.contains(normLatin) || normAlias.replace(" ", "").contains(compactLatin)
            }
          )
        val matchesArabic = normArabic.isNotEmpty() && normAr.contains(normArabic)
        matchesLatin || matchesArabic
      }
    }.sortedBy { entry ->
      when {
        pureNumber != null && entry.surahNumber == pureNumber -> 0
        normalizeLatin(entry.englishName) == normLatin -> 1
        normalizeArabicForSearch(entry.arabicName) == normArabic && normArabic.isNotEmpty() -> 1
        normalizeLatin(entry.englishName).startsWith(normLatin) -> 2
        else -> 3
      }
    }

    for (entry in surahMatches.take(15)) {
      results.add(QuranSearchHit.SurahMatch(resolvedEntry(entry)))
    }

    // 3. Normalized Arabic verse text search across all 6,236 verses
    val hasArabicChars = trimmed.any { it.code in 0x0600..0x06FF }
    if (hasArabicChars && normArabic.length >= 2) {
      var textHitCount = 0
      for (record in records) {
        if (record.normalizedArabic.contains(normArabic)) {
          results.add(
            QuranSearchHit.ArabicTextMatch(
              surahNumber = record.surahNumber,
              ayahNumber = record.ayahNumber,
              surahNameEnglish = record.surahNameEnglish,
              surahNameArabic = record.surahNameArabic,
              pageNumber = record.pageNumber,
              arabicPreview = record.rawArabic
            )
          )
          textHitCount++
          if (textHitCount >= maxTextHits) break
        }
      }
    }

    return results
  }

  private fun findBestSurahByName(normLatin: String): SurahSearchEntry? {
    val compact = normLatin.replace(" ", "")
    return SURAH_CATALOGUE.firstOrNull { entry ->
      val name = normalizeLatin(entry.englishName)
      name == normLatin ||
        name.replace(" ", "") == compact ||
        name.removePrefix("al ").removePrefix("an ").removePrefix("ar ")
          .removePrefix("as ").removePrefix("ash ").removePrefix("at ")
          .removePrefix("az ").removePrefix("ad ").removePrefix("adh ") == normLatin ||
        entry.aliases.any { normalizeLatin(it) == normLatin || normalizeLatin(it).replace(" ", "") == compact }
    } ?: SURAH_CATALOGUE.firstOrNull { entry ->
      val name = normalizeLatin(entry.englishName)
      name.contains(normLatin) || entry.aliases.any { normalizeLatin(it).contains(normLatin) }
    }
  }
}
