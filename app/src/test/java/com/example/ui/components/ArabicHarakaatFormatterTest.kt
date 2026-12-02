package com.example.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicHarakaatFormatterTest {

  @Test
  fun `colorForChar assigns distinct colors across harakaat categories and leaves consonants null`() {
    val palette = ArabicHarakaatFormatter.DayPalette

    val fathah = ArabicHarakaatFormatter.colorForChar('\u064E', palette)
    val kasrah = ArabicHarakaatFormatter.colorForChar('\u0650', palette)
    val dammah = ArabicHarakaatFormatter.colorForChar('\u064F', palette)
    val shaddah = ArabicHarakaatFormatter.colorForChar('\u0651', palette)
    val sukun = ArabicHarakaatFormatter.colorForChar('\u0652', palette)
    val ayahMark = ArabicHarakaatFormatter.colorForChar('\u06DD', palette)

    assertEquals(palette.fathahColor, fathah)
    assertEquals(palette.kasrahColor, kasrah)
    assertEquals(palette.dammahColor, dammah)
    assertEquals(palette.shaddahMaddahColor, shaddah)
    assertEquals(palette.sukunStopColor, sukun)
    assertEquals(palette.ayahMarkerColor, ayahMark)

    val distinctColors = setOf(fathah, kasrah, dammah, shaddah, sukun, ayahMark)
    assertEquals("Each harakaat category should have its own color", 6, distinctColors.size)

    // Base Arabic consonants and spaces inherit the default ink color
    assertNull(ArabicHarakaatFormatter.colorForChar('ب', palette))
    assertNull(ArabicHarakaatFormatter.colorForChar(' ', palette))
  }

  @Test
  fun `format attaches spans to diacritics and uses distinct day vs night palettes`() {
    val sample = "بِسْمِ اللَّهِ الرَّحْمَٰنِ ۝١"
    val dayFormatted = ArabicHarakaatFormatter.format(sample, isNightMode = false)
    val nightFormatted = ArabicHarakaatFormatter.format(sample, isNightMode = true)

    assertEquals(sample, dayFormatted.text)
    assertTrue("Expected color spans for harakaat and digits", dayFormatted.spanStyles.isNotEmpty())
    assertEquals(dayFormatted.spanStyles.size, nightFormatted.spanStyles.size)

    assertNotEquals(
      ArabicHarakaatFormatter.DayPalette.fathahColor,
      ArabicHarakaatFormatter.NightPalette.fathahColor
    )
    assertNotEquals(
      ArabicHarakaatFormatter.DayPalette.kasrahColor,
      ArabicHarakaatFormatter.NightPalette.kasrahColor
    )
  }

  @Test
  fun `simplifyToCleanUthmani preserves vowel harakaat while removing cramped ornaments`() {
    val raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ۚ ٱلرَّحِيمِ"
    val clean = ArabicHarakaatFormatter.simplifyToCleanUthmani(raw)

    assertTrue("Alef Wasla should be normalized to crisp Alif", !clean.contains('\u0671'))
    assertTrue("Floating waqf stop sign should be stripped", !clean.contains('\u06DA'))
    assertTrue("Essential Fathah should be preserved", clean.contains('\u064E'))
    assertTrue("Essential Kasrah should be preserved", clean.contains('\u0650'))
    assertTrue("Essential Shaddah should be preserved", clean.contains('\u0651'))
    assertTrue("Essential Sukun should be preserved", clean.contains('\u0652'))
    assertTrue("Dagger Alif should be preserved", clean.contains('\u0670'))

    val formatted = ArabicHarakaatFormatter.formatCleanUthmani(raw, isNightMode = true)
    assertEquals(clean, formatted.text)
    assertTrue(formatted.spanStyles.isNotEmpty())
  }

  @Test
  fun `buildContinuousMushafParagraph joins verses seamlessly with spacious words and Arabic ayah markers`() {
    val paragraph = ArabicHarakaatFormatter.buildContinuousMushafParagraph(
      verses = listOf(
        Triple(1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", false),
        Triple(2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", true)
      ),
      arabicNumeralFormatter = { num -> if (num == 1) "١" else "٢" },
      isNightMode = true
    )

    assertTrue(paragraph.text.contains("﴿١﴾"))
    assertTrue(paragraph.text.contains("﴿٢﴾"))
    assertTrue("Expected double spacing between Arabic words", paragraph.text.contains("  "))
    assertTrue("Expected color and highlight spans", paragraph.spanStyles.isNotEmpty())
  }

  @Test
  fun `buildClassicMushafParagraph preserves full uthmani waqf marks with monochrome ink and green ayah circles`() {
    val paragraph = ArabicHarakaatFormatter.buildClassicMushafParagraph(
      verses = listOf(
        Triple(17, "وَمَا عَلَيْنَا إِلَّا ٱلْبَلَٰغُ ٱلْمُبِينُ ۖ", false),
        Triple(18, "قَالُوا۟ طَٰٓئِرُكُم مَّعَكُمْ", true)
      ),
      arabicNumeralFormatter = { num -> if (num == 17) "١٧" else "١٨" },
      isNightMode = false
    )

    assertTrue("Alef Wasla should remain intact in classic Uthmani", paragraph.text.contains('\u0671'))
    assertTrue("Waqf mark should remain intact", paragraph.text.contains('\u06D6'))
    assertTrue("End-of-Ayah medallion should be present", paragraph.text.contains("\u06DD١٧"))
    assertTrue("End-of-Ayah medallion should be present", paragraph.text.contains("\u06DD١٨"))
    // 2 Ayah marker color spans + 1 highlight background span = 3 spans (monochrome ink leaves harakaat uncolored)
    assertEquals(3, paragraph.spanStyles.size)
  }
}
