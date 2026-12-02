package com.example.audio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VerseAudioRepositoryTest {

  @Test
  fun `formats zero-padded surah-ayah code and verified Abdul Basit URL`() {
    assertEquals("001001", VerseAudioRepository.formatVerseCode(1, 1))
    assertEquals("002255", VerseAudioRepository.formatVerseCode(2, 255))
    assertEquals("114006", VerseAudioRepository.formatVerseCode(114, 6))

    assertEquals(
      "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/001001.mp3",
      VerseAudioRepository.buildVerseAudioUrl(1, 1)
    )
    assertEquals(
      "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/002255.mp3",
      VerseAudioRepository.buildVerseAudioUrl(2, 255)
    )
  }

  @Test
  fun `detects valid cached mp3 verses in persistent filesDir and ignores corrupt or temp files`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dir = VerseAudioRepository.getVerseDirectory(context)
    dir.listFiles()?.forEach { it.delete() }

    assertFalse(VerseAudioRepository.isVerseCached(context, 1, 1))
    assertTrue(VerseAudioRepository.loadCachedVerseKeys(context).isEmpty())

    // Write valid 2KB cached verse MP3 for 001001
    val validFile = VerseAudioRepository.getVerseFile(context, 1, 1)
    validFile.writeBytes(ByteArray(2048) { 1 })

    // Write tiny/corrupt 100B MP3 and a .tmp download file that must be ignored
    val tinyFile = VerseAudioRepository.getVerseFile(context, 1, 2)
    tinyFile.writeBytes(ByteArray(100) { 1 })
    File(dir, "001003.mp3.tmp").writeBytes(ByteArray(2048) { 1 })

    assertTrue(VerseAudioRepository.isVerseCached(context, 1, 1))
    assertFalse(VerseAudioRepository.isVerseCached(context, 1, 2))
    assertEquals(setOf("001001"), VerseAudioRepository.loadCachedVerseKeys(context))
  }
}
