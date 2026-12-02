package com.example.data.model

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuranSearchEngineTest {

  @Test
  fun `catalogue indexes all 114 surahs with valid start pages`() {
    assertEquals(114, QuranSearchEngine.SURAH_CATALOGUE.size)
    assertEquals((1..114).toList(), QuranSearchEngine.SURAH_CATALOGUE.map { it.surahNumber })
    assertTrue(QuranSearchEngine.SURAH_CATALOGUE.all { it.startPage in 1..604 })
  }

  @Test
  fun `searches by surah number english alias and arabic name`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    QuranPageCatalogue.initialize(context)

    val numHits = QuranSearchEngine.search("36", context)
      .filterIsInstance<QuranSearchHit.SurahMatch>()
    assertEquals(36, numHits.first().entry.surahNumber)
    assertEquals(440, numHits.first().entry.startPage)

    val aliasHits = QuranSearchEngine.search("yaseen", context)
      .filterIsInstance<QuranSearchHit.SurahMatch>()
    assertTrue(aliasHits.any { it.entry.surahNumber == 36 })

    val arabicHits = QuranSearchEngine.search("الكهف", context)
      .filterIsInstance<QuranSearchHit.SurahMatch>()
    assertTrue(arabicHits.any { it.entry.surahNumber == 18 && it.entry.startPage == 293 })
  }

  @Test
  fun `searches exact surah colon ayah and named verse references`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    QuranPageCatalogue.initialize(context)

    val kursiHits = QuranSearchEngine.search("2:255", context)
      .filterIsInstance<QuranSearchHit.AyahReferenceMatch>()
    assertTrue(kursiHits.isNotEmpty())
    assertEquals(2, kursiHits.first().surahNumber)
    assertEquals(255, kursiHits.first().ayahNumber)
    assertEquals(42, kursiHits.first().pageNumber)

    val namedHits = QuranSearchEngine.search("kahf 10", context)
      .filterIsInstance<QuranSearchHit.AyahReferenceMatch>()
    assertTrue(namedHits.isNotEmpty())
    assertEquals(18, namedHits.first().surahNumber)
    assertEquals(10, namedHits.first().ayahNumber)
  }

  @Test
  fun `diacritic insensitive arabic text search matches uthmani verses`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    QuranPageCatalogue.initialize(context)

    val hits = QuranSearchEngine.search("الحمد لله رب العلمين", context)
      .filterIsInstance<QuranSearchHit.ArabicTextMatch>()
    assertTrue(
      "Expected normalized Arabic search to match Al-Fatihah 1:2",
      hits.any { it.surahNumber == 1 && it.ayahNumber == 2 && it.pageNumber == 1 }
    )
  }
}
