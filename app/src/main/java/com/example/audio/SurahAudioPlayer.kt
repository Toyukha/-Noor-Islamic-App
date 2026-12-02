package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.data.model.QuranAyah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

data class SurahAudioInfo(
  val surahNumber: Int,
  val englishName: String,
  val arabicName: String,
  val ayahCount: Int,
  val recitationQari: String = "Mishary Rashid Alafasy",
  val audioUrl: String,
  val description: String,
  val assetFileName: String? = null
)

data class VerseAudioState(
  val surahNumber: Int,
  val ayahNumber: Int,
  val surahNameEnglish: String,
  val surahNameArabic: String
) {
  val code: String
    get() = VerseAudioRepository.formatVerseCode(surahNumber, ayahNumber)
}

object SurahAudioCatalog {
  val SURAH_MULK = SurahAudioInfo(
    surahNumber = 67,
    englishName = "Surah Al-Mulk",
    arabicName = "سورة الملك",
    ayahCount = 30,
    recitationQari = "Mishary Rashid Alafasy",
    audioUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/067.mp3",
    description = "The Sovereignty • Protection from the punishment of the grave (Recited nightly after Isha)",
    assetFileName = "audio/surah_mulk.mp3"
  )

  val SURAH_KAHF = SurahAudioInfo(
    surahNumber = 18,
    englishName = "Surah Al-Kahf",
    arabicName = "سورة الكهف",
    ayahCount = 110,
    recitationQari = "Mishary Rashid Alafasy",
    audioUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/018.mp3",
    description = "The Cave • Light between the two Fridays (Recited every Friday before sunrise/sunset)",
    assetFileName = "audio/surah_kahf.mp3"
  )

  val SURAH_WAQIAH = SurahAudioInfo(
    surahNumber = 56,
    englishName = "Surah Al-Waqi'ah",
    arabicName = "سورة الواقعة",
    ayahCount = 96,
    recitationQari = "Mishary Rashid Alafasy",
    audioUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/056.mp3",
    description = "The Inevitable • Protection against poverty & hardship (Recited nightly after Isha)",
    assetFileName = "audio/surah_waqiah.mp3"
  )

  const val ADHAN_AUDIO_URL = "https://raw.githubusercontent.com/AalianKhan/adhans/master/adhan.mp3"
}

class SurahAudioPlayer private constructor(private val context: Context) {

  companion object {
    private const val TAG = "SurahAudioPlayer"
    const val VERSE_QARI_NAME = "Abdul Basit Abdul Samad"

    @Volatile
    private var INSTANCE: SurahAudioPlayer? = null

    fun getInstance(context: Context): SurahAudioPlayer {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: SurahAudioPlayer(context.applicationContext).also { INSTANCE = it }
      }
    }
  }

  private var mediaPlayer: MediaPlayer? = null
  private val handler = Handler(Looper.getMainLooper())
  private val versePlaybackExecutor = Executors.newSingleThreadExecutor()
  private val pageDownloadExecutor = Executors.newSingleThreadExecutor()
  private val playRequestGeneration = AtomicInteger(0)
  private val isDownloadingPage = AtomicBoolean(false)

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _currentSurah = MutableStateFlow<SurahAudioInfo?>(null)
  val currentSurah: StateFlow<SurahAudioInfo?> = _currentSurah.asStateFlow()

  private val _currentPositionMs = MutableStateFlow(0)
  val currentPositionMs: StateFlow<Int> = _currentPositionMs.asStateFlow()

  private val _durationMs = MutableStateFlow(1)
  val durationMs: StateFlow<Int> = _durationMs.asStateFlow()

  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _activeVerse = MutableStateFlow<VerseAudioState?>(null)
  val activeVerse: StateFlow<VerseAudioState?> = _activeVerse.asStateFlow()

  private val _cachedVerseCodes = MutableStateFlow<Set<String>>(emptySet())
  val cachedVerseCodes: StateFlow<Set<String>> = _cachedVerseCodes.asStateFlow()

  private val _pageDownloadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
  val pageDownloadProgress: StateFlow<Pair<Int, Int>?> = _pageDownloadProgress.asStateFlow()

  private val _verseErrorMessage = MutableStateFlow<String?>(null)
  val verseErrorMessage: StateFlow<String?> = _verseErrorMessage.asStateFlow()

  private val _activeJuzNumber = MutableStateFlow<Int?>(null)
  val activeJuzNumber: StateFlow<Int?> = _activeJuzNumber.asStateFlow()

  // Pair of (juzNumber to Pair(completedCount, totalCount))
  private val _juzDownloadProgress = MutableStateFlow<Pair<Int, Pair<Int, Int>>?>(null)
  val juzDownloadProgress: StateFlow<Pair<Int, Pair<Int, Int>>?> = _juzDownloadProgress.asStateFlow()

  private val isDownloadingJuz = AtomicBoolean(false)
  private val cancelJuzDownloadFlag = AtomicBoolean(false)

  private var verseQueue: List<QuranAyah> = emptyList()
  private var verseQueueIndex: Int = -1
  private var currentPlayingJuzLabel: String? = null

  init {
    pageDownloadExecutor.execute {
      try {
        _cachedVerseCodes.value = VerseAudioRepository.loadCachedVerseKeys(context)
      } catch (e: Exception) {
        Log.w(TAG, "Failed to scan cached verses", e)
      }
    }
  }

  private val updatePositionRunnable = object : Runnable {
    override fun run() {
      try {
        mediaPlayer?.let { player ->
          if (player.isPlaying) {
            _currentPositionMs.value = player.currentPosition
            _durationMs.value = player.duration.coerceAtLeast(1)
            handler.postDelayed(this, 500)
          }
        }
      } catch (e: Exception) {
        Log.w(TAG, "Error updating progress", e)
      }
    }
  }

  private val playlistQueue = mutableListOf<SurahAudioInfo>()
  private var adhanPlayer: MediaPlayer? = null
  private val _isPlayingAdhan = MutableStateFlow(false)
  val isPlayingAdhan: StateFlow<Boolean> = _isPlayingAdhan.asStateFlow()

  fun playSequentialSurahs(surahs: List<SurahAudioInfo>) {
    if (surahs.isEmpty()) return
    playlistQueue.clear()
    if (surahs.size > 1) {
      playlistQueue.addAll(surahs.drop(1))
    }
    playSurah(surahs.first())
  }

  fun playSurah(surah: SurahAudioInfo) {
    val requestGen = playRequestGeneration.incrementAndGet()
    verseQueue = emptyList()
    verseQueueIndex = -1
    currentPlayingJuzLabel = null
    _activeJuzNumber.value = null
    _activeVerse.value = null
    _verseErrorMessage.value = null
    _isLoading.value = true
    _currentSurah.value = surah

    // Run caching and preparation in background thread
    thread {
      try {
        if (playRequestGeneration.get() != requestGen) return@thread
        stopInternal()

        val player = MediaPlayer().apply {
          setAudioAttributes(SystemAudioPolicy.buildMediaAudioAttributes())
        }

        // 1. Try offline pre-bundled asset first (100% offline playback)
        var sourceLoaded = false
        val assetName = surah.assetFileName
        if (!assetName.isNullOrBlank()) {
          try {
            val afd = context.assets.openFd(assetName)
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            sourceLoaded = true
            Log.d(TAG, "Playing ${surah.englishName} directly from offline asset: $assetName")
          } catch (e: Exception) {
            Log.w(TAG, "Could not load asset $assetName: ${e.message}")
          }
        }

        // 2. Check if cached locally in app storage for offline playback
        if (!sourceLoaded) {
          val cacheFile = File(context.cacheDir, "surah_${surah.surahNumber}.mp3")
          if (cacheFile.exists() && cacheFile.length() > 1024) {
            player.setDataSource(cacheFile.absolutePath)
          } else {
            // Stream and cache simultaneously or set direct datasource
            player.setDataSource(surah.audioUrl)
          }
        }

        player.setOnPreparedListener { mp ->
          if (playRequestGeneration.get() != requestGen) {
            try {
              mp.release()
            } catch (_: Exception) {}
            return@setOnPreparedListener
          }
          _isLoading.value = false
          mp.start()
          _isPlaying.value = true
          _durationMs.value = mp.duration.coerceAtLeast(1)
          handler.post(updatePositionRunnable)
        }

        player.setOnCompletionListener {
          if (playRequestGeneration.get() != requestGen) return@setOnCompletionListener
          _isPlaying.value = false
          _currentPositionMs.value = 0
          handler.removeCallbacks(updatePositionRunnable)
          if (playlistQueue.isNotEmpty()) {
            val nextSurah = playlistQueue.removeAt(0)
            playSurah(nextSurah)
          } else {
            _currentSurah.value = null
            SurahAudioService.stopService(context)
          }
        }

        player.setOnErrorListener { _, what, extra ->
          Log.e(TAG, "MediaPlayer error: what=$what extra=$extra")
          if (playRequestGeneration.get() == requestGen) {
            _isLoading.value = false
            _isPlaying.value = false
            handler.removeCallbacks(updatePositionRunnable)
          }
          true
        }

        if (playRequestGeneration.get() != requestGen) {
          player.release()
          return@thread
        }
        mediaPlayer = player
        player.prepareAsync()

      } catch (e: Exception) {
        Log.e(TAG, "Failed to start surah audio playback", e)
        if (playRequestGeneration.get() == requestGen) {
          _isLoading.value = false
          _isPlaying.value = false
        }
      }
    }
  }

  fun playVerseQueue(ayahs: List<QuranAyah>, startIndex: Int) {
    if (ayahs.isEmpty() || startIndex !in ayahs.indices) return
    val target = ayahs[startIndex]
    val targetCode = VerseAudioRepository.formatVerseCode(target.surahNumber, target.ayahNumber)

    if (_activeJuzNumber.value == null &&
      _activeVerse.value?.code == targetCode &&
      mediaPlayer != null &&
      !_isLoading.value
    ) {
      togglePlayPause()
      return
    }

    playlistQueue.clear()
    currentPlayingJuzLabel = null
    _activeJuzNumber.value = null
    verseQueue = ayahs.toList()
    verseQueueIndex = startIndex
    playVerseAtQueueIndex(startIndex)
  }

  /**
   * Plays a full Juz (1..30) continuously track-by-track in Abdul Basit's recitation,
   * auto-caching played tracks and seamlessly advancing through the entire Juz.
   */
  fun playJuz(juz: QuranJuzSummary) {
    if (juz.ayahs.isEmpty()) return
    if (_activeJuzNumber.value == juz.juzNumber && mediaPlayer != null && !_isLoading.value) {
      togglePlayPause()
      return
    }

    playlistQueue.clear()
    _activeJuzNumber.value = juz.juzNumber
    currentPlayingJuzLabel = "Juz ${juz.juzNumber} (${juz.englishName})"
    verseQueue = juz.ayahs
    verseQueueIndex = 0
    playVerseAtQueueIndex(0)
  }

  private fun playVerseAtQueueIndex(index: Int) {
    if (index !in verseQueue.indices) return
    val ayah = verseQueue[index]
    val requestGen = playRequestGeneration.incrementAndGet()
    val verseState = VerseAudioState(
      surahNumber = ayah.surahNumber,
      ayahNumber = ayah.ayahNumber,
      surahNameEnglish = ayah.surahNameEnglish,
      surahNameArabic = ayah.surahNameArabic
    )
    val activeJuzNum = _activeJuzNumber.value
    val activeTitle = if (activeJuzNum != null) {
      "Juz $activeJuzNum • ${ayah.surahNameEnglish} ${ayah.ayahNumber}"
    } else {
      "${ayah.surahNameEnglish} • Ayah ${ayah.ayahNumber}"
    }
    val activeArabic = if (activeJuzNum != null) {
      "الجزء ${QuranJuzAudioCatalogue.toArabicNumerals(activeJuzNum)}"
    } else {
      ayah.surahNameArabic
    }

    _activeVerse.value = verseState
    _isLoading.value = true
    _verseErrorMessage.value = null
    _currentSurah.value = SurahAudioInfo(
      surahNumber = ayah.surahNumber,
      englishName = activeTitle,
      arabicName = activeArabic,
      ayahCount = verseQueue.size,
      recitationQari = VERSE_QARI_NAME,
      audioUrl = VerseAudioRepository.buildVerseAudioUrl(ayah.surahNumber, ayah.ayahNumber),
      description = currentPlayingJuzLabel ?: "Verse-by-Verse Offline Recitation"
    )

    versePlaybackExecutor.execute {
      try {
        if (playRequestGeneration.get() != requestGen) return@execute
        stopInternal()

        val file = VerseAudioRepository.ensureVerseDownloaded(
          context,
          ayah.surahNumber,
          ayah.ayahNumber
        )
        if (playRequestGeneration.get() != requestGen) return@execute

        if (file == null) {
          _isLoading.value = false
          _isPlaying.value = false
          _activeVerse.value = null
          _currentSurah.value = null
          _verseErrorMessage.value =
            "Verse ${ayah.surahNumber}:${ayah.ayahNumber} isn't saved offline yet. Connect once or tap Save Page."
          return@execute
        }

        _cachedVerseCodes.value = _cachedVerseCodes.value + verseState.code

        val player = MediaPlayer().apply {
          setAudioAttributes(SystemAudioPolicy.buildMediaAudioAttributes())
          setDataSource(file.absolutePath)
        }

        player.setOnPreparedListener { mp ->
          if (playRequestGeneration.get() != requestGen) {
            try {
              mp.release()
            } catch (_: Exception) {}
            return@setOnPreparedListener
          }
          _isLoading.value = false
          mp.start()
          _isPlaying.value = true
          _durationMs.value = mp.duration.coerceAtLeast(1)
          handler.post(updatePositionRunnable)

          // Quietly pre-fetch next verse down the page for seamless gapless auto-play
          val nextAyah = verseQueue.getOrNull(index + 1)
          if (nextAyah != null &&
            !VerseAudioRepository.isVerseCached(context, nextAyah.surahNumber, nextAyah.ayahNumber)
          ) {
            pageDownloadExecutor.execute {
              val cachedNext = VerseAudioRepository.ensureVerseDownloaded(
                context,
                nextAyah.surahNumber,
                nextAyah.ayahNumber
              )
              if (cachedNext != null) {
                val nextCode = VerseAudioRepository.formatVerseCode(
                  nextAyah.surahNumber,
                  nextAyah.ayahNumber
                )
                _cachedVerseCodes.value = _cachedVerseCodes.value + nextCode
              }
            }
          }
        }

        player.setOnCompletionListener {
          if (playRequestGeneration.get() != requestGen) return@setOnCompletionListener
          _isPlaying.value = false
          _currentPositionMs.value = 0
          handler.removeCallbacks(updatePositionRunnable)
          val nextIdx = index + 1
          if (nextIdx in verseQueue.indices) {
            verseQueueIndex = nextIdx
            playVerseAtQueueIndex(nextIdx)
          } else {
            _activeVerse.value = null
            _currentSurah.value = null
            _activeJuzNumber.value = null
            currentPlayingJuzLabel = null
            verseQueue = emptyList()
            verseQueueIndex = -1
          }
        }

        player.setOnErrorListener { _, what, extra ->
          Log.e(TAG, "Verse MediaPlayer error: what=$what extra=$extra")
          if (playRequestGeneration.get() == requestGen) {
            _isLoading.value = false
            _isPlaying.value = false
            _activeVerse.value = null
            _currentSurah.value = null
            _verseErrorMessage.value =
              "Unable to play verse ${ayah.surahNumber}:${ayah.ayahNumber}."
            handler.removeCallbacks(updatePositionRunnable)
          }
          true
        }

        if (playRequestGeneration.get() != requestGen) {
          player.release()
          return@execute
        }
        mediaPlayer = player
        player.prepareAsync()
      } catch (e: Exception) {
        Log.e(TAG, "Failed to start verse playback", e)
        if (playRequestGeneration.get() == requestGen) {
          _isLoading.value = false
          _isPlaying.value = false
          _activeVerse.value = null
          _currentSurah.value = null
          _verseErrorMessage.value =
            "Verse ${ayah.surahNumber}:${ayah.ayahNumber} isn't saved offline yet. Connect once or tap Save Page."
        }
      }
    }
  }

  fun downloadPageVerses(ayahs: List<QuranAyah>) {
    if (ayahs.isEmpty()) return
    if (!isDownloadingPage.compareAndSet(false, true)) return

    _verseErrorMessage.value = null
    val total = ayahs.size
    _pageDownloadProgress.value = 0 to total

    pageDownloadExecutor.execute {
      try {
        var completed = 0
        var failures = 0
        for (ayah in ayahs) {
          val file = VerseAudioRepository.ensureVerseDownloaded(
            context,
            ayah.surahNumber,
            ayah.ayahNumber
          )
          if (file != null) {
            val code = VerseAudioRepository.formatVerseCode(ayah.surahNumber, ayah.ayahNumber)
            _cachedVerseCodes.value = _cachedVerseCodes.value + code
          } else {
            failures++
          }
          completed++
          _pageDownloadProgress.value = completed to total
        }
        if (failures > 0) {
          _verseErrorMessage.value = if (failures == total) {
            "Could not save page offline. Check internet connection."
          } else {
            "$failures verse(s) couldn't download. Connect and try again."
          }
        }
      } catch (e: Exception) {
        Log.w(TAG, "Error downloading page verses", e)
        _verseErrorMessage.value = "Could not save page offline. Check internet connection."
      } finally {
        _pageDownloadProgress.value = null
        isDownloadingPage.set(false)
      }
    }
  }

  fun downloadJuzOffline(juz: QuranJuzSummary) {
    if (juz.ayahs.isEmpty()) return
    if (!isDownloadingJuz.compareAndSet(false, true)) return
    cancelJuzDownloadFlag.set(false)

    _verseErrorMessage.value = null
    val total = juz.ayahs.size
    val initialCached = juz.cachedCount(_cachedVerseCodes.value)
    _juzDownloadProgress.value = juz.juzNumber to (initialCached to total)

    pageDownloadExecutor.execute {
      try {
        var completed = 0
        var failures = 0
        for (ayah in juz.ayahs) {
          if (cancelJuzDownloadFlag.get()) break
          val code = VerseAudioRepository.formatVerseCode(ayah.surahNumber, ayah.ayahNumber)
          if (VerseAudioRepository.isVerseCached(context, ayah.surahNumber, ayah.ayahNumber)) {
            _cachedVerseCodes.value = _cachedVerseCodes.value + code
          } else {
            val file = VerseAudioRepository.ensureVerseDownloaded(
              context,
              ayah.surahNumber,
              ayah.ayahNumber
            )
            if (file != null) {
              _cachedVerseCodes.value = _cachedVerseCodes.value + code
            } else {
              failures++
            }
          }
          completed++
          _juzDownloadProgress.value = juz.juzNumber to (completed to total)
        }
        if (!cancelJuzDownloadFlag.get() && failures > 0) {
          _verseErrorMessage.value = if (failures == total) {
            "Could not download Juz ${juz.juzNumber} offline. Check internet connection."
          } else {
            "Juz ${juz.juzNumber}: $failures track(s) skipped. Reconnect and tap Save Offline to finish."
          }
        }
      } catch (e: Exception) {
        Log.w(TAG, "Error downloading Juz ${juz.juzNumber}", e)
        _verseErrorMessage.value = "Could not download Juz ${juz.juzNumber} offline. Check internet connection."
      } finally {
        _juzDownloadProgress.value = null
        cancelJuzDownloadFlag.set(false)
        isDownloadingJuz.set(false)
      }
    }
  }

  fun cancelJuzDownload() {
    cancelJuzDownloadFlag.set(true)
  }

  fun removeJuzOfflineCache(juz: QuranJuzSummary) {
    pageDownloadExecutor.execute {
      val removedCodes = HashSet<String>(juz.ayahs.size)
      for (ayah in juz.ayahs) {
        VerseAudioRepository.deleteVerseFile(context, ayah.surahNumber, ayah.ayahNumber)
        removedCodes.add(VerseAudioRepository.formatVerseCode(ayah.surahNumber, ayah.ayahNumber))
      }
      _cachedVerseCodes.value = _cachedVerseCodes.value - removedCodes
    }
  }

  fun clearVerseError() {
    _verseErrorMessage.value = null
  }

  fun togglePlayPause() {
    try {
      mediaPlayer?.let { player ->
        if (player.isPlaying) {
          player.pause()
          _isPlaying.value = false
          handler.removeCallbacks(updatePositionRunnable)
        } else {
          player.start()
          _isPlaying.value = true
          handler.post(updatePositionRunnable)
        }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error toggling play/pause", e)
    }
  }

  fun seekTo(positionMs: Int) {
    try {
      mediaPlayer?.seekTo(positionMs)
      _currentPositionMs.value = positionMs
    } catch (e: Exception) {
      Log.e(TAG, "Error seeking", e)
    }
  }

  fun stop() {
    playRequestGeneration.incrementAndGet()
    playlistQueue.clear()
    verseQueue = emptyList()
    verseQueueIndex = -1
    currentPlayingJuzLabel = null
    _activeJuzNumber.value = null
    stopInternal()
    _isLoading.value = false
    _activeVerse.value = null
    _verseErrorMessage.value = null
    _currentSurah.value = null
    SurahAudioService.stopService(context)
  }

  fun playAdhan(prayerName: String, onFinished: (() -> Unit)? = null) {
    playRequestGeneration.incrementAndGet()
    playlistQueue.clear()
    verseQueue = emptyList()
    verseQueueIndex = -1
    currentPlayingJuzLabel = null
    _activeJuzNumber.value = null
    _activeVerse.value = null
    _verseErrorMessage.value = null
    _isLoading.value = false
    stopAdhan()
    stopInternal()
    _currentSurah.value = null
    if (!SystemAudioPolicy.canPlayAutomatedReminderAudio(context)) {
      Log.d(TAG, "Skipping Adhan audio playback because device is in Silent/Vibrate/DND or notification volume is 0")
      onFinished?.invoke()
      return
    }
    thread {
      try {
        val isFajr = prayerName.contains("fajr", ignoreCase = true)
        Log.d(TAG, "playAdhan requested for: '$prayerName' (isFajr: $isFajr)")

        val player = MediaPlayer().apply {
          setAudioAttributes(SystemAudioPolicy.buildNotificationAudioAttributes())
          try {
            setWakeMode(context, android.os.PowerManager.PARTIAL_WAKE_LOCK)
          } catch (e: Exception) {
            Log.w(TAG, "Could not set wake mode on MediaPlayer", e)
          }
        }

        val assetCandidates = if (isFajr) {
          listOf("audio/adhan_fajr.mp3", "audio/adhan_makkah.mp3", "audio/adhan.mp3")
        } else {
          listOf("audio/adhan_makkah.mp3", "audio/adhan.mp3", "audio/adhan_fajr.mp3")
        }

        var assetLoaded = false
        for (candidate in assetCandidates) {
          try {
            val afd = context.assets.openFd(candidate)
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            assetLoaded = true
            Log.d(TAG, "Successfully loaded offline Adhan asset '$candidate' for $prayerName")
            break
          } catch (e: Exception) {
            Log.w(TAG, "Candidate asset $candidate not loadable: ${e.message}")
          }
        }

        if (!assetLoaded) {
          Log.w(TAG, "Offline assets failed, falling back to remote url")
          player.setDataSource(SurahAudioCatalog.ADHAN_AUDIO_URL)
        }

        player.setOnPreparedListener { mp ->
          mp.start()
          _isPlayingAdhan.value = true
        }
        player.setOnCompletionListener {
          _isPlayingAdhan.value = false
          stopAdhan()
          onFinished?.invoke()
        }
        player.setOnErrorListener { _, what, extra ->
          Log.e(TAG, "Adhan MediaPlayer error: what=$what extra=$extra")
          _isPlayingAdhan.value = false
          stopAdhan()
          onFinished?.invoke()
          true
        }

        adhanPlayer = player
        player.prepareAsync()
      } catch (e: Exception) {
        Log.e(TAG, "Failed to start Adhan playback", e)
        _isPlayingAdhan.value = false
        onFinished?.invoke()
      }
    }
  }

  fun stopAdhan() {
    try {
      adhanPlayer?.apply {
        if (isPlaying) stop()
        reset()
        release()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error stopping Adhan", e)
    } finally {
      adhanPlayer = null
      _isPlayingAdhan.value = false
    }
  }

  private fun stopInternal() {
    handler.removeCallbacks(updatePositionRunnable)
    try {
      mediaPlayer?.apply {
        if (isPlaying) stop()
        reset()
        release()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error releasing player", e)
    } finally {
      mediaPlayer = null
      _isPlaying.value = false
      _currentPositionMs.value = 0
    }
  }
}
