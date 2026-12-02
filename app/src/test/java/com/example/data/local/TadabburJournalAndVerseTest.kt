package com.example.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.TadabburTheme
import com.example.data.model.VerseCatalogue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TadabburJournalAndVerseTest {

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("noor_journal_prefs", Context.MODE_PRIVATE)
      .edit().clear().commit()
  }

  @Test
  fun `verse catalogue covers all 114 surahs with unique insights and theme filters`() {
    val verses = VerseCatalogue.VERSES
    assertEquals("Expected all 114 Surahs in VerseCatalogue", 114, verses.size)
    assertEquals("Verse IDs must be unique", 114, verses.map { it.id }.toSet().size)
    assertEquals(
      "Every Surah from 1 to 114 must be represented",
      (1..114).toSet(),
      verses.map { it.surahNumber }.toSet()
    )
    assertTrue("All verses must have non-blank reflectionPrompt", verses.all { it.reflectionPrompt.isNotBlank() })
    assertTrue("All verses must have non-blank linguisticGem", verses.all { it.linguisticGem.isNotBlank() })
    assertTrue("All verses must have non-blank dailyActionStep", verses.all { it.dailyActionStep.isNotBlank() })
    assertTrue("All verses must have non-blank themeTag", verses.all { it.themeTag.isNotBlank() })

    assertEquals(
      "Reflection prompts must be unique across all 114 Surahs",
      114,
      verses.map { it.reflectionPrompt }.toSet().size
    )
    assertEquals(
      "Linguistic gems must not repeat identically across 114 Surahs",
      114,
      verses.map { it.linguisticGem }.toSet().size
    )
    assertEquals(
      "Daily action steps must not repeat identically across 114 Surahs",
      114,
      verses.map { it.dailyActionStep }.toSet().size
    )

    TadabburTheme.values().forEach { theme ->
      val filtered = VerseCatalogue.filterByTheme(theme)
      assertTrue("Theme ${theme.name} must contain verses", filtered.isNotEmpty())
      if (theme == TadabburTheme.ALL) {
        assertEquals(114, filtered.size)
      } else {
        assertTrue(filtered.all { it.themeCategory == theme })
      }
    }
  }

  @Test
  fun `journal store saves lists edits deletes and migrates legacy notes`() {
    val prefs = context.getSharedPreferences("noor_journal_prefs", Context.MODE_PRIVATE)
    prefs.edit().putString("note_2026-10-01", "Legacy note before update").commit()

    val verse1 = VerseCatalogue.VERSES[0]
    val verse2 = VerseCatalogue.VERSES[1]

    TadabburJournalStore.saveReflection(context, "2026-10-05", verse1, "Focus on heartfelt dua", nowMillis = 100L)
    TadabburJournalStore.saveReflection(context, "2026-10-06", verse2, "Trust ease inside difficulty", nowMillis = 200L)

    val all = TadabburJournalStore.getAllReflections(context)
    assertEquals(3, all.size)
    assertEquals(listOf("2026-10-06", "2026-10-05", "2026-10-01"), all.map { it.date })
    assertEquals("Legacy note before update", all.last().noteText)
    assertEquals(verse2.surahName, all.first().surahName)

    TadabburJournalStore.deleteReflection(context, "2026-10-05")
    assertNull(TadabburJournalStore.getReflectionForDate(context, "2026-10-05"))
    assertEquals(2, TadabburJournalStore.getAllReflections(context).size)
  }
}
