package com.example.audio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.QuranPageCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuranJuzAudioCatalogueTest {

  @Test
  fun `loads all 30 Juz summaries mapped to full 6236 ayahs and tracks offline cache state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    QuranPageCatalogue.initialize(context)

    val allJuz = QuranJuzAudioCatalogue.getAllJuz(context)
    assertEquals(30, allJuz.size)
    assertEquals(6236, allJuz.sumOf { it.totalVerses })

    val juz1 = allJuz.first()
    assertEquals(1, juz1.juzNumber)
    assertEquals("الم", juz1.arabicName)
    assertTrue(juz1.startPage == 1)
    assertTrue(juz1.ayahs.first().surahNumber == 1 && juz1.ayahs.first().ayahNumber == 1)

    val juz30 = allJuz.last()
    assertEquals(30, juz30.juzNumber)
    assertEquals("عَمَّ يَتَسَاءَلُونَ", juz30.arabicName)
    assertEquals(604, juz30.endPage)
    assertTrue(juz30.ayahs.last().surahNumber == 114 && juz30.ayahs.last().ayahNumber == 6)

    // Verify per-Juz offline cache accounting
    assertFalse(juz1.isFullyCached(emptySet()))
    val allJuz1Codes = juz1.ayahs.map {
      VerseAudioRepository.formatVerseCode(it.surahNumber, it.ayahNumber)
    }.toSet()
    assertEquals(juz1.totalVerses, juz1.cachedCount(allJuz1Codes))
    assertTrue(juz1.isFullyCached(allJuz1Codes))
  }
}
