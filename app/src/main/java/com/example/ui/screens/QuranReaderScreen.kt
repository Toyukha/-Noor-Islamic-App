package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.audio.SurahAudioCatalog
import com.example.audio.SurahAudioPlayer
import com.example.data.model.DailyQuranSplit
import com.example.data.model.QuranAyah
import com.example.data.model.QuranKhatmPlanCatalogue
import com.example.data.model.QuranPageCatalogue
import com.example.notification.AlarmPreferences
import com.example.ui.components.ArabicHarakaatFormatter
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.QuranJuzAudioCard
import com.example.ui.components.QuranSearchHubCard
import com.example.ui.components.QuranSearchModalDialog
import com.example.ui.components.islamicGeometricWatermark
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.ClassicMushafFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MidnightTealDeep
import com.example.ui.theme.NoorGradients
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.StarGold

@Composable
fun QuranReaderScreen(
  currentDay: Int,
  completedDays: Set<Int>,
  audioPlayer: SurahAudioPlayer,
  onToggleDayComplete: (Int, Int) -> Unit,
  onScheduleReminder: () -> Unit,
  initialOpenFullPage: Boolean = false,
  initialTargetPage: Int? = null,
  onFullScreenStateChanged: (Boolean) -> Unit = {},
  khatmMonths: Int = 1,
  onKhatmMonthsChange: (Int) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  LaunchedEffect(Unit) {
    QuranPageCatalogue.initialize(context)
  }

  var currentMonths by remember(khatmMonths) { mutableIntStateOf(khatmMonths.coerceIn(1, 3)) }
  val totalDays = remember(currentMonths) { QuranKhatmPlanCatalogue.getTotalDaysForDuration(currentMonths) }
  var selectedDay by remember(currentDay, currentMonths) { mutableIntStateOf(currentDay.coerceIn(1, totalDays)) }
  val split = remember(selectedDay, currentMonths) {
    QuranKhatmPlanCatalogue.getSplitForDayAndDuration(selectedDay, currentMonths)
  }

  var isFullPageReaderOpen by remember { mutableStateOf(initialOpenFullPage || initialTargetPage != null) }
  var activeViewingPageNumber by remember(selectedDay, currentMonths) {
    mutableIntStateOf((initialTargetPage ?: split.startPage).coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES))
  }
  var highlightedAyahTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }

  val totalCompletedPages = remember(completedDays, currentMonths) {
    completedDays.sumOf { day ->
      QuranKhatmPlanCatalogue.getSplitForDayAndDuration(day, currentMonths).totalPages
    }
  }

  val khatmPercent = (totalCompletedPages.toFloat() / QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES.toFloat()).coerceIn(0f, 1f)
  val isCurrentDayCompleted = completedDays.contains(selectedDay)

  LaunchedEffect(initialOpenFullPage, initialTargetPage) {
    if (initialTargetPage != null) {
      activeViewingPageNumber = initialTargetPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
      isFullPageReaderOpen = true
    } else if (initialOpenFullPage) {
      activeViewingPageNumber = split.startPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
      isFullPageReaderOpen = true
    }
  }

  LaunchedEffect(isFullPageReaderOpen) {
    onFullScreenStateChanged(isFullPageReaderOpen)
  }

  DisposableEffect(Unit) {
    onDispose {
      onFullScreenStateChanged(false)
    }
  }

  if (isFullPageReaderOpen) {
    androidx.activity.compose.BackHandler(enabled = true) {
      isFullPageReaderOpen = false
    }
    // ==========================================
    // TRUE FULL-SCREEN NIGHT-MODE ARABIC MUSHAF READER VIEW
    // ==========================================
    FullPageArabicMushafView(
      activeViewingPageNumber = activeViewingPageNumber,
      isDayCompleted = isCurrentDayCompleted,
      highlightedAyahTarget = highlightedAyahTarget,
      onJumpToTarget = { targetPage, targetSurah, targetAyah ->
        activeViewingPageNumber = targetPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
        highlightedAyahTarget = targetSurah to targetAyah
      },
      onPageChange = { newPage ->
        activeViewingPageNumber = newPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
        highlightedAyahTarget = null
      },
      onToggleDayComplete = {
        onToggleDayComplete(selectedDay, split.totalPages)
      },
      onCloseReader = {
        isFullPageReaderOpen = false
      },
      modifier = modifier
    )
  } else {
    // ==========================================
    // PERMANENT NIGHT-MODE KHATM OVERVIEW & HUB
    // ==========================================
    Box(
      modifier = modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF060E0B), EmeraldDark, MidnightTealDeep)
          )
        )
        .testTag("quran_khatm_night_hub")
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        item {
          Spacer(modifier = Modifier.height(6.dp))

          // 30-Day Khatm Hero Banner
          Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(NoorGradients.heroEmeraldTeal())
              .border(1.5.dp, RadiantGold.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
              .testTag("quran_khatm_hero_banner")
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .islamicGeometricWatermark(tint = RadiantGold, alpha = 0.14f)
                .padding(18.dp)
            ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(RadiantGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.MenuBook,
                      contentDescription = null,
                      tint = RadiantGold,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Quran Khatm (${currentMonths} ${if (currentMonths == 1) "Month" else "Months"})",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "Madani Mushaf • 604 Pages in $totalDays Days",
                      style = MaterialTheme.typography.bodySmall,
                      color = RadiantGold,
                      fontSize = 11.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = EmeraldGreen.copy(alpha = 0.25f)
                ) {
                  Text(
                    text = "${(khatmPercent * 100).toInt()}%",
                    color = RadiantGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))
              GoldHairlineDivider()
              Spacer(modifier = Modifier.height(12.dp))

              // Duration Pace Selector (1, 2, or 3 months, locked at 3)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color.Black.copy(alpha = 0.25f))
                  .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                listOf(
                  1 to "1 Mo • 20p",
                  2 to "2 Mos • 10p",
                  3 to "3 Mos • 7p 🔒"
                ).forEach { (m, label) ->
                  val isSelected = currentMonths == m
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) RadiantGold else Color.Transparent,
                    modifier = Modifier
                      .weight(1f)
                      .clickable {
                        currentMonths = m
                        onKhatmMonthsChange(m)
                        selectedDay = selectedDay.coerceIn(1, m * 30)
                      }
                      .testTag("khatm_pace_${m}_month")
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelSmall,
                      fontSize = 10.5.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.88f),
                      textAlign = TextAlign.Center,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Progress Bar
              LinearProgressIndicator(
                progress = { khatmPercent },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = RadiantGold,
                trackColor = Color.White.copy(alpha = 0.15f)
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "$totalCompletedPages of ${QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES} pages read",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.8f),
                  fontSize = 11.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${completedDays.size} of $totalDays days",
                  style = MaterialTheme.typography.bodySmall,
                  color = RadiantGold,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          }
        }
      }

      // Offline Quran Search Index Card (Surah number/name, Surah:Ayah, Arabic text)
      item {
        QuranSearchHubCard(
          onJumpToVerse = { targetPage, targetSurah, targetAyah ->
            activeViewingPageNumber = targetPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
            highlightedAyahTarget = targetSurah to targetAyah
            isFullPageReaderOpen = true
          }
        )
      }

      // Khatm Day Carousel Bar
      item {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Select Daily Portion",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFEDE6D5)
            )
            Text(
              text = "${split.totalPages} Pages Daily",
              style = MaterialTheme.typography.labelSmall,
              color = StarGold,
              fontWeight = FontWeight.SemiBold
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(totalDays) { index ->
              val day = index + 1
              val isSelected = selectedDay == day
              val isCompleted = completedDays.contains(day)

              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      isSelected -> RoyalEmeraldMid
                      isCompleted -> EmeraldGreen.copy(alpha = 0.22f)
                      else -> Color(0xFF10221B)
                    }
                  )
                  .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = when {
                      isSelected -> RadiantGold
                      isCompleted -> EmeraldGreen.copy(alpha = 0.55f)
                      else -> Color(0xFF234536)
                    },
                    shape = CircleShape
                  )
                  .clickable {
                    selectedDay = day
                    activeViewingPageNumber = QuranKhatmPlanCatalogue
                      .getSplitForDayAndDuration(day, currentMonths)
                      .startPage
                  }
                  .testTag("quran_day_button_$day"),
                contentAlignment = Alignment.Center
              ) {
                if (isCompleted && !isSelected) {
                  Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(18.dp)
                  )
                } else {
                  Text(
                    text = "$day",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (isSelected) StarGold else Color(0xFFEDE6D5)
                  )
                }
              }
            }
          }
        }
      }

      // Active Day Details & Primary Link to Full-Page Reader
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B16)),
          border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.3f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("quran_day_details_card")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Day $selectedDay Split (${split.juzLabel})",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFEDE6D5),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = split.surahsSummary,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFA9BEB4),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
              }

              Spacer(modifier = Modifier.width(8.dp))

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isCurrentDayCompleted) EmeraldGreen.copy(alpha = 0.18f) else Color(0xFF153126)
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  Icon(
                    imageVector = if (isCurrentDayCompleted) Icons.Default.CheckCircle else Icons.Default.Bookmark,
                    contentDescription = null,
                    tint = if (isCurrentDayCompleted) EmeraldGreen else StarGold,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (isCurrentDayCompleted) "Completed" else "Pgs ${split.startPage}–${split.endPage}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrentDayCompleted) EmeraldGreen else StarGold,
                    maxLines = 1,
                    softWrap = false
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Spiritual Theme Callout
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF142720))
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = RadiantGold,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Theme: ${split.spiritualTheme}",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFEDE6D5)
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PRIMARY CTA: OPEN FULL-PAGE ARABIC QURAN
            Button(
              onClick = {
                activeViewingPageNumber = split.startPage.coerceIn(1, QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES)
                isFullPageReaderOpen = true
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldGreen,
                contentColor = Color(0xFF031A12)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("open_quran_pages_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Open Today's Quran Pages",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
              onClick = { onToggleDayComplete(selectedDay, split.totalPages) },
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.6f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = StarGold),
              modifier = Modifier.fillMaxWidth().testTag("toggle_khatm_day_btn")
            ) {
              Icon(
                imageVector = if (isCurrentDayCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                contentDescription = null,
                tint = if (isCurrentDayCompleted) EmeraldGreen else StarGold,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (isCurrentDayCompleted) "Mark Day $selectedDay Incomplete" else "Mark Day $selectedDay Complete (${split.totalPages} Pgs)",
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      // Dedicated Juz-by-Juz Full Abdul Basit Offline MP3 Quran Card
      item {
        QuranJuzAudioCard(audioPlayer = audioPlayer)
      }

      // Sunnah Audio Shortcuts (Al-Mulk & Al-Kahf)
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B16)),
          border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.25f)),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Sunnah Recitations",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFEDE6D5)
            )
            Text(
              text = "Offline High-Quality Mishary Alafasy Recitations",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF9DB5AA)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Surah Al-Mulk Item
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF142720))
                .clickable { audioPlayer.playSurah(SurahAudioCatalog.SURAH_MULK) }
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RadiantGold.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = StarGold,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Surah Al-Mulk (8:30 PM)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEDE6D5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "30 verses • Protection from grave",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9DB5AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              Text(
                text = "سورة الملك",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = StarGold,
                maxLines = 1,
                softWrap = false
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Surah Al-Kahf Item
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF142720))
                .clickable { audioPlayer.playSurah(SurahAudioCatalog.SURAH_KAHF) }
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RadiantGold.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = StarGold,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Surah Al-Kahf (Friday)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEDE6D5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "110 verses • Light between Fridays",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9DB5AA),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              Text(
                text = "سورة الكهف",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = StarGold,
                maxLines = 1,
                softWrap = false
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
      }
    }
  }
}

/**
 * Immersive Full-Screen Classic Madani Mushaf Reader.
 * Renders edge-to-edge warm cream Mushaf paper (with Night Mode toggle), crisp monochrome
 * Amiri Quran calligraphy, full Uthmani diacritics & waqf marks, emerald-teal Ayah medallions (۝١٣),
 * and justified RTL text flow across all 604 pages.
 */
@Composable
private fun FullPageArabicMushafView(
  activeViewingPageNumber: Int,
  isDayCompleted: Boolean,
  highlightedAyahTarget: Pair<Int, Int>?,
  onJumpToTarget: (Int, Int, Int) -> Unit,
  onPageChange: (Int) -> Unit,
  onToggleDayComplete: () -> Unit,
  onCloseReader: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val view = LocalView.current

  val pageData = remember(activeViewingPageNumber) {
    QuranPageCatalogue.getPage(activeViewingPageNumber, context)
  }

  var isNightMode by remember { mutableStateOf(AlarmPreferences.isQuranNightMode(context)) }
  var arabicFontSizeSp by remember { mutableIntStateOf(AlarmPreferences.getQuranFontSizeSp(context)) }
  var showControls by remember { mutableStateOf(false) }
  var showSearchModal by remember { mutableStateOf(false) }
  var dragAccumulator by remember { mutableFloatStateOf(0f) }

  // Classic Cream Paper vs Night Mode Palette
  val paperBg = if (isNightMode) Color(0xFF0C1310) else Color(0xFFFAF4E6)
  val arabicInkColor = if (isNightMode) Color(0xFFF2EDE0) else Color(0xFF141414)
  val accentEmerald = if (isNightMode) Color(0xFF4ADE80) else Color(0xFF0E7B5E)
  val chromeBg = if (isNightMode) Color(0xFF121C18) else Color(0xFFF2EAD5)
  val subtleHairline = if (isNightMode) Color(0xFF23382F) else Color(0xFFE0D5BC)
  val subtleHeaderBg = if (isNightMode) Color(0xFF080D0B) else Color(0xFF1B1B1B)
  val surahBannerBg = if (isNightMode) Color(0xFF13261F) else Color(0xFFECE2CA)
  val chromeTextColor = if (isNightMode) Color(0xFFF2EDE0) else Color(0xFF1A2822)
  val highlightTint = if (isNightMode) Color(0x384ADE80) else Color(0x280E7B5E)

  val surahSegments = remember(pageData) {
    buildSurahSegmentsForPage(pageData.ayahs)
  }

  val flatItems = remember(surahSegments, highlightedAyahTarget) {
    buildList<MushafListItem> {
      surahSegments.forEachIndexed { segIdx, segment ->
        if (segIdx > 0) {
          add(MushafListItem.SpacerItem("seg_gap_$segIdx"))
        }
        if (segment.startsSurah) {
          add(
            MushafListItem.SurahBannerItem(
              key = "banner_${segment.surahNumber}_$segIdx",
              surahNameArabic = segment.surahNameArabic,
              showBismillah = segment.showBismillahBanner
            )
          )
        }
        add(
          MushafListItem.SurahParagraphItem(
            key = "para_${segment.surahNumber}_$segIdx",
            ayahs = segment.ayahs
          )
        )
      }
      add(MushafListItem.FooterItem("footer_$activeViewingPageNumber"))
    }
  }

  val listState = rememberLazyListState()
  LaunchedEffect(activeViewingPageNumber, highlightedAyahTarget) {
    val target = highlightedAyahTarget
    if (target != null) {
      val idx = flatItems.indexOfFirst { item ->
        item is MushafListItem.SurahParagraphItem &&
          item.ayahs.any { it.surahNumber == target.first && it.ayahNumber == target.second }
      }
      if (idx >= 0) {
        listState.animateScrollToItem(idx)
      } else {
        listState.scrollToItem(0)
      }
    } else {
      listState.scrollToItem(0)
    }
  }

  // Keep status bar clean and immersive while reading
  DisposableEffect(view) {
    val window = context.findActivity()?.window
    val controller = window?.let { WindowCompat.getInsetsController(it, view) }
    try {
      controller?.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      controller?.hide(WindowInsetsCompat.Type.systemBars())
    } catch (_: Exception) {
    }
    onDispose {
      try {
        controller?.show(WindowInsetsCompat.Type.systemBars())
      } catch (_: Exception) {
      }
    }
  }

  if (showSearchModal) {
    QuranSearchModalDialog(
      onDismiss = { showSearchModal = false },
      onJumpToVerse = { targetPage, targetSurah, targetAyah ->
        onJumpToTarget(targetPage, targetSurah, targetAyah)
      }
    )
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(paperBg)
      .pointerInput(activeViewingPageNumber) {
        detectHorizontalDragGestures(
          onDragStart = { dragAccumulator = 0f },
          onDragEnd = {
            if (dragAccumulator < -90f && activeViewingPageNumber < QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES) {
              onPageChange(activeViewingPageNumber + 1)
            } else if (dragAccumulator > 90f && activeViewingPageNumber > 1) {
              onPageChange(activeViewingPageNumber - 1)
            }
            dragAccumulator = 0f
          },
          onHorizontalDrag = { _, dragAmount ->
            dragAccumulator += dragAmount
          }
        )
      }
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null
      ) {
        showControls = !showControls
      }
      .testTag("full_page_mushaf_view")
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Quiet slim Mushaf header strip matching screenshot top aesthetic
      if (!showControls) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(subtleHeaderBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("mushaf_slim_top_strip")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = pageData.surahNameArabic,
              fontFamily = ClassicMushafFontFamily,
              color = Color(0xFFE7DFCC),
              fontSize = 13.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "صفحة ${toArabicNumerals(activeViewingPageNumber)} ، الجزء ${toArabicNumerals(pageData.juzNumber)}",
              fontFamily = ClassicMushafFontFamily,
              color = Color(0xFFE7DFCC),
              fontSize = 13.sp,
              maxLines = 1,
              softWrap = false
            )
          }
        }
      }

      // Edge-to-Edge Classic Justified Uthmani Mushaf Canvas
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
          start = 14.dp,
          end = 14.dp,
          top = if (showControls) 82.dp else 8.dp,
          bottom = if (showControls) 168.dp else 18.dp
        ),
        modifier = Modifier
          .fillMaxSize()
          .testTag("mushaf_clean_uthmani_verses")
      ) {
        items(flatItems, key = { it.itemKey }) { item ->
          when (item) {
            is MushafListItem.SpacerItem -> {
              Spacer(modifier = Modifier.height(14.dp))
            }

            is MushafListItem.SurahBannerItem -> {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(surahBannerBg)
                    .border(1.dp, accentEmerald.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(vertical = 8.dp, horizontal = 14.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = item.surahNameArabic,
                    fontFamily = ClassicMushafFontFamily,
                    color = if (isNightMode) StarGold else Color(0xFF143C2E),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (item.showBismillah) {
                  Text(
                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                    fontFamily = ClassicMushafFontFamily,
                    fontSize = arabicFontSizeSp.sp,
                    color = arabicInkColor,
                    textAlign = TextAlign.Center,
                    lineHeight = (arabicFontSizeSp * 2.0f).sp,
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 4.dp)
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                }
              }
            }

            is MushafListItem.SurahParagraphItem -> {
              val paragraphAnnotated = remember(
                item.ayahs,
                highlightedAyahTarget,
                isNightMode
              ) {
                val mapped = item.ayahs.map { ayah ->
                  val isHit = highlightedAyahTarget?.first == ayah.surahNumber &&
                    highlightedAyahTarget.second == ayah.ayahNumber
                  Triple(ayah.ayahNumber, ayah.textArabic, isHit)
                }
                ArabicHarakaatFormatter.buildClassicMushafParagraph(
                  verses = mapped,
                  arabicNumeralFormatter = { num -> toArabicNumerals(num) },
                  isNightMode = isNightMode,
                  highlightBackground = highlightTint
                )
              }

              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                  text = paragraphAnnotated,
                  fontFamily = ClassicMushafFontFamily,
                  fontSize = arabicFontSizeSp.sp,
                  fontWeight = FontWeight.Normal,
                  color = arabicInkColor,
                  lineHeight = (arabicFontSizeSp * 2.12f).sp,
                  textAlign = TextAlign.Justify,
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                )
              }
            }

            is MushafListItem.FooterItem -> {
              Spacer(modifier = Modifier.height(14.dp))
              androidx.compose.material3.HorizontalDivider(
                thickness = 0.8.dp,
                color = subtleHairline
              )
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "الجزء ${toArabicNumerals(pageData.juzNumber)}",
                  fontFamily = ClassicMushafFontFamily,
                  fontSize = 13.sp,
                  color = accentEmerald,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "— ${toArabicNumerals(activeViewingPageNumber)} —",
                  fontFamily = ClassicMushafFontFamily,
                  fontSize = 15.sp,
                  color = chromeTextColor,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = pageData.hizbQuarter,
                  fontFamily = ClassicMushafFontFamily,
                  fontSize = 13.sp,
                  color = accentEmerald,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }

    // Collapsible Arabic-Only Top Bar: Close, Surah/Juz, Search, Day/Night Toggle, Font Size
    AnimatedVisibility(
      visible = showControls,
      enter = fadeIn() + slideInVertically { -it },
      exit = fadeOut() + slideOutVertically { -it },
      modifier = Modifier.align(Alignment.TopCenter)
    ) {
      Surface(
        color = chromeBg.copy(alpha = 0.97f),
        shadowElevation = 6.dp,
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onCloseReader,
            modifier = Modifier.size(48.dp).testTag("mushaf_close_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "إغلاق المصحف",
              tint = accentEmerald
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
          ) {
            Text(
              text = pageData.surahNameArabic,
              fontFamily = ClassicMushafFontFamily,
              fontWeight = FontWeight.Bold,
              color = chromeTextColor,
              fontSize = 17.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "الجزء ${toArabicNumerals(pageData.juzNumber)} • صفحة ${toArabicNumerals(activeViewingPageNumber)} / ٦٠٤",
              fontFamily = ClassicMushafFontFamily,
              color = accentEmerald,
              fontSize = 11.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { showSearchModal = true },
              modifier = Modifier
                .size(42.dp)
                .testTag("mushaf_open_search_btn")
            ) {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "بحث في القرآن",
                tint = accentEmerald,
                modifier = Modifier.size(20.dp)
              )
            }

            IconButton(
              onClick = {
                val nextMode = !isNightMode
                isNightMode = nextMode
                AlarmPreferences.setQuranNightMode(context, nextMode)
              },
              modifier = Modifier
                .size(42.dp)
                .testTag("mushaf_theme_toggle_btn")
            ) {
              Icon(
                imageVector = if (isNightMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = if (isNightMode) "الوضع النهاري" else "الوضع الليلي",
                tint = accentEmerald,
                modifier = Modifier.size(20.dp)
              )
            }

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = subtleHairline.copy(alpha = 0.7f),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  val nextSize = (arabicFontSizeSp - 2).coerceAtLeast(18)
                  arabicFontSizeSp = nextSize
                  AlarmPreferences.setQuranFontSizeSp(context, nextSize)
                }
            ) {
              Text(
                text = "أ-",
                fontFamily = ClassicMushafFontFamily,
                color = chromeTextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = subtleHairline.copy(alpha = 0.7f),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  val nextSize = (arabicFontSizeSp + 2).coerceAtMost(34)
                  arabicFontSizeSp = nextSize
                  AlarmPreferences.setQuranFontSizeSp(context, nextSize)
                }
            ) {
              Text(
                text = "أ+",
                fontFamily = ClassicMushafFontFamily,
                color = chromeTextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
              )
            }
          }
        }
      }
    }

    // Collapsible Arabic-Only Bottom Control Bar
    AnimatedVisibility(
      visible = showControls,
      enter = fadeIn() + slideInVertically { it },
      exit = fadeOut() + slideOutVertically { it },
      modifier = Modifier.align(Alignment.BottomCenter)
    ) {
      Surface(
        color = chromeBg.copy(alpha = 0.97f),
        shadowElevation = 8.dp,
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = { onPageChange(activeViewingPageNumber - 1) },
              enabled = activeViewingPageNumber > 1,
              modifier = Modifier.size(44.dp).testTag("mushaf_prev_page_btn")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "الصفحة السابقة",
                tint = if (activeViewingPageNumber > 1) accentEmerald else Color.Gray
              )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "الصفحة ${toArabicNumerals(activeViewingPageNumber)} من ٦٠٤",
                fontFamily = ClassicMushafFontFamily,
                color = chromeTextColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "الجزء ${toArabicNumerals(pageData.juzNumber)} • ${pageData.hizbQuarter}",
                fontFamily = ClassicMushafFontFamily,
                color = accentEmerald,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            IconButton(
              onClick = { onPageChange(activeViewingPageNumber + 1) },
              enabled = activeViewingPageNumber < QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES,
              modifier = Modifier.size(44.dp).testTag("mushaf_next_page_btn")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "الصفحة التالية",
                tint = if (activeViewingPageNumber < QuranKhatmPlanCatalogue.TOTAL_MUSHAF_PAGES) accentEmerald else Color.Gray
              )
            }
          }

          Slider(
            value = activeViewingPageNumber.toFloat().coerceIn(1f, 604f),
            onValueChange = { onPageChange(it.toInt()) },
            valueRange = 1f..604f,
            colors = SliderDefaults.colors(
              thumbColor = accentEmerald,
              activeTrackColor = accentEmerald,
              inactiveTrackColor = subtleHairline
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Button(
            onClick = onToggleDayComplete,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isDayCompleted) EmeraldGreen else accentEmerald,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
          ) {
            Icon(
              imageVector = if (isDayCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isDayCompleted) "تم إتمام ورد اليوم ✓" else "إتمام ورد اليوم",
              fontFamily = ClassicMushafFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

private sealed class MushafListItem(val itemKey: String) {
  class SpacerItem(key: String) : MushafListItem(key)
  class SurahBannerItem(
    key: String,
    val surahNameArabic: String,
    val showBismillah: Boolean
  ) : MushafListItem(key)
  class SurahParagraphItem(
    key: String,
    val ayahs: List<QuranAyah>
  ) : MushafListItem(key)
  class FooterItem(key: String) : MushafListItem(key)
}

private data class SurahPageSegment(
  val surahNumber: Int,
  val surahNameArabic: String,
  val startsSurah: Boolean,
  val showBismillahBanner: Boolean,
  val ayahs: List<QuranAyah>
)

private fun buildSurahSegmentsForPage(ayahs: List<QuranAyah>): List<SurahPageSegment> {
  if (ayahs.isEmpty()) return emptyList()
  val segments = mutableListOf<SurahPageSegment>()
  var currentGroup = mutableListOf<QuranAyah>()
  var currentSurah = ayahs.first().surahNumber
  var currentSurahAr = ayahs.first().surahNameArabic
  var currentStartsSurah = ayahs.first().isSurahStart

  ayahs.forEach { ayah ->
    if (ayah.surahNumber != currentSurah || (ayah.isSurahStart && currentGroup.isNotEmpty())) {
      segments.add(
        SurahPageSegment(
          surahNumber = currentSurah,
          surahNameArabic = currentSurahAr,
          startsSurah = currentStartsSurah,
          showBismillahBanner = currentStartsSurah && currentSurah != 1 && currentSurah != 9,
          ayahs = currentGroup.toList()
        )
      )
      currentGroup = mutableListOf(ayah)
      currentSurah = ayah.surahNumber
      currentSurahAr = ayah.surahNameArabic
      currentStartsSurah = ayah.isSurahStart
    } else {
      currentGroup.add(ayah)
    }
  }
  if (currentGroup.isNotEmpty()) {
    segments.add(
      SurahPageSegment(
        surahNumber = currentSurah,
        surahNameArabic = currentSurahAr,
        startsSurah = currentStartsSurah,
        showBismillahBanner = currentStartsSurah && currentSurah != 1 && currentSurah != 9,
        ayahs = currentGroup.toList()
      )
    )
  }
  return segments
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

private fun toArabicNumerals(number: Int): String {
  val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
  val str = number.toString()
  val sb = StringBuilder()
  for (c in str) {
    if (c in '0'..'9') {
      sb.append(arabicDigits[c - '0'])
    } else {
      sb.append(c)
    }
  }
  return sb.toString()
}
