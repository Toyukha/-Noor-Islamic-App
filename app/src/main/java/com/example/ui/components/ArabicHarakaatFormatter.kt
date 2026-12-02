package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

data class HarakaatPalette(
  val fathahColor: Color,
  val kasrahColor: Color,
  val dammahColor: Color,
  val shaddahMaddahColor: Color,
  val sukunStopColor: Color,
  val ayahMarkerColor: Color
)

object ArabicHarakaatFormatter {

  val DayPalette = HarakaatPalette(
    fathahColor = Color(0xFFC62828),        // Warm Crimson (Fathah / Fathatan)
    kasrahColor = Color(0xFF1565C0),        // Sapphire Blue (Kasrah / Kasratan)
    dammahColor = Color(0xFF0D6E48),        // Deep Emerald (Dammah / Dammatan)
    shaddahMaddahColor = Color(0xFF7B1FA2), // Rich Amethyst (Shaddah / Maddah / Hamza)
    sukunStopColor = Color(0xFF9A6700),     // Warm Bronze (Sukun / Dagger Alif / Tajweed signs)
    ayahMarkerColor = Color(0xFFA87900)     // Gilded Gold (Ayah end ornament & digits)
  )

  // Boosted high-luminance jewel palette for crisp visibility on dark nocturnal Quran surfaces
  val NightPalette = HarakaatPalette(
    fathahColor = Color(0xFFFF6B6B),        // Luminous Coral (Fathah / Fathatan)
    kasrahColor = Color(0xFF4CC9F0),        // Bright Sky Cyan (Kasrah / Kasratan)
    dammahColor = Color(0xFF38EF7D),        // Vivid Emerald Mint (Dammah / Dammatan)
    shaddahMaddahColor = Color(0xFFE295FF), // Radiant Orchid (Shaddah / Maddah / Hamza)
    sukunStopColor = Color(0xFFFFD166),     // Bright Warm Gold (Sukun / Dagger Alif)
    ayahMarkerColor = Color(0xFFFCD34D)     // Star Gold (Ayah end ornament & digits)
  )

  fun paletteFor(isNightMode: Boolean): HarakaatPalette =
    if (isNightMode) NightPalette else DayPalette

  /**
   * Normalizes dense Mushaf Unicode into a clean, highly readable Simple Uthmani orthography:
   * converts cramped Alef Wasla (ٱ) to clean Alif (ا) and removes cluttered micro-pause/waqf ornaments
   * while preserving 100% of Quranic letters and essential vowel harakaat.
   */
  fun simplifyToCleanUthmani(text: String): String {
    if (text.isEmpty()) return text
    val sb = StringBuilder(text.length)
    var lastWasSpace = false
    for (ch in text) {
      when {
        // Convert cramped Alef Wasla to crisp standard Alif
        ch == '\u0671' -> {
          sb.append('\u0627')
          lastWasSpace = false
        }
        // Strip dense floating waqf/tajweed micro-signs while keeping End-of-Ayah (\u06DD) & Dagger Alif (\u0670)
        ch == '\u0658' ||
          ch in '\u06D6'..'\u06DC' ||
          ch in '\u06DF'..'\u06E4' ||
          ch in '\u06E7'..'\u06E8' ||
          ch in '\u06EA'..'\u06ED' -> Unit
        ch.isWhitespace() -> {
          if (!lastWasSpace && sb.isNotEmpty()) {
            sb.append(' ')
            lastWasSpace = true
          }
        }
        else -> {
          sb.append(ch)
          lastWasSpace = false
        }
      }
    }
    return sb.toString().trim()
  }

  /**
   * Resolves the distinct highlight color for an Arabic diacritic or Quranic annotation mark,
   * or null if the character is a standard consonant/space that should use the default ink color.
   */
  fun colorForChar(ch: Char, palette: HarakaatPalette): Color? = when (ch) {
    // Fathah & Fathatan
    '\u064E', '\u064B' -> palette.fathahColor

    // Kasrah & Kasratan
    '\u0650', '\u064D' -> palette.kasrahColor

    // Dammah & Dammatan
    '\u064F', '\u064C' -> palette.dammahColor

    // Shaddah, Maddah above, Hamza above/below, Inverted Dammah, Subscript Alef
    '\u0651', '\u0653', '\u0654', '\u0655', '\u0656', '\u0657' -> palette.shaddahMaddahColor

    // Sukun, Dagger Alif, and Uthmani small Quranic signs
    '\u0652', '\u0658', '\u0670',
    in '\u06D6'..'\u06DC',
    in '\u06DF'..'\u06ED' -> palette.sukunStopColor

    // Ayah end marker & Arabic-Indic digits
    '\u06DD', in '\u0660'..'\u0669' -> palette.ayahMarkerColor

    else -> null
  }

  /**
   * Formats Arabic Quranic text into an AnnotatedString with multi-colored harakaat/diacritics
   * while keeping base Arabic letters in the surrounding Text's primary ink color.
   */
  fun format(text: String, isNightMode: Boolean): AnnotatedString {
    val palette = paletteFor(isNightMode)
    return buildAnnotatedString {
      text.forEach { ch ->
        val markColor = colorForChar(ch, palette)
        if (markColor != null) {
          val isAyahMarker = ch == '\u06DD' || ch in '\u0660'..'\u0669'
          withStyle(
            SpanStyle(
              color = markColor,
              fontWeight = if (isAyahMarker || isNightMode) FontWeight.Bold else null
            )
          ) {
            append(ch)
          }
        } else {
          append(ch)
        }
      }
    }
  }

  /**
   * Simplifies raw Mushaf text to Clean Uthmani orthography and applies high-contrast colored harakaat.
   */
  fun formatCleanUthmani(text: String, isNightMode: Boolean = true): AnnotatedString {
    return format(simplifyToCleanUthmani(text), isNightMode)
  }

  /**
   * Expands inter-word spacing cleanly without breaking Arabic cursive letter ligatures,
   * creating open breathing room for words and vowel harakaat marks.
   */
  fun buildSpaciousUthmaniText(text: String): String {
    val clean = simplifyToCleanUthmani(text)
    if (clean.isEmpty()) return clean
    val sb = StringBuilder(clean.length + 16)
    for (ch in clean) {
      if (ch == ' ') {
        sb.append("  ")
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  /**
   * Builds a continuous RTL Mushaf AnnotatedString combining spacious Clean Uthmani verses
   * with inline golden Arabic ayah markers (﴿١﴾, ﴿٢﴾) and optional highlighted Ayah span.
   */
  fun buildContinuousMushafParagraph(
    verses: List<Triple<Int, String, Boolean>>,
    arabicNumeralFormatter: (Int) -> String,
    isNightMode: Boolean = true,
    highlightBackground: Color = Color(0x38D4AF37)
  ): AnnotatedString {
    val palette = paletteFor(isNightMode)
    return buildAnnotatedString {
      verses.forEachIndexed { index, (ayahNum, rawArabic, isHighlighted) ->
        val startIdx = length
        val spacious = buildSpaciousUthmaniText(rawArabic)
        spacious.forEach { ch ->
          val markColor = colorForChar(ch, palette)
          if (markColor != null) {
            withStyle(
              SpanStyle(
                color = markColor,
                fontWeight = if (isNightMode) FontWeight.Bold else null
              )
            ) {
              append(ch)
            }
          } else {
            append(ch)
          }
        }
        append("  ")
        withStyle(
          SpanStyle(
            color = palette.ayahMarkerColor,
            fontWeight = FontWeight.Bold
          )
        ) {
          append("\uFD3F${arabicNumeralFormatter(ayahNum)}\uFD3E")
        }
        val endIdx = length
        if (isHighlighted && endIdx > startIdx) {
          addStyle(SpanStyle(background = highlightBackground), startIdx, endIdx)
        }
        if (index < verses.lastIndex) {
          append("   ")
        }
      }
    }
  }

  /**
   * Normalizes whitespace cleanly while preserving full authentic Uthmani orthography,
   * including Alef Wasla (ٱ), Dagger Alif, and traditional waqf pause signs (صلے, ج, ۛ).
   */
  fun preserveClassicUthmaniText(text: String): String {
    if (text.isEmpty()) return text
    return text.trim().replace(Regex("\\s+"), " ")
  }

  /**
   * Builds a classic printed Madani Mushaf paragraph with monochrome calligraphy ink
   * (inheriting the Text color) and emerald-teal End-of-Ayah circular markers (۝١٣).
   */
  fun buildClassicMushafParagraph(
    verses: List<Triple<Int, String, Boolean>>,
    arabicNumeralFormatter: (Int) -> String,
    isNightMode: Boolean = false,
    highlightBackground: Color = Color(0x300E7B5E)
  ): AnnotatedString {
    val ayahMarkerColor = if (isNightMode) Color(0xFF4ADE80) else Color(0xFF0E7B5E)
    return buildAnnotatedString {
      verses.forEachIndexed { index, (ayahNum, rawArabic, isHighlighted) ->
        val startIdx = length
        append(preserveClassicUthmaniText(rawArabic))
        append('\u00A0')
        withStyle(SpanStyle(color = ayahMarkerColor)) {
          append("\u06DD${arabicNumeralFormatter(ayahNum)}")
        }
        val endIdx = length
        if (isHighlighted && endIdx > startIdx) {
          addStyle(SpanStyle(background = highlightBackground), startIdx, endIdx)
        }
        if (index < verses.lastIndex) {
          append(" ")
        }
      }
    }
  }
}
