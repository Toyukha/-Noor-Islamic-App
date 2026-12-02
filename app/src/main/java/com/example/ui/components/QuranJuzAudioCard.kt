package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.QuranJuzAudioCatalogue
import com.example.audio.QuranJuzSummary
import com.example.audio.SurahAudioPlayer
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.StarGold

@Composable
fun QuranJuzAudioCard(
  audioPlayer: SurahAudioPlayer,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val allJuz = remember { QuranJuzAudioCatalogue.getAllJuz(context) }

  val activeJuzNumber by audioPlayer.activeJuzNumber.collectAsState()
  val isPlaying by audioPlayer.isPlaying.collectAsState()
  val isLoading by audioPlayer.isLoading.collectAsState()
  val cachedVerseCodes by audioPlayer.cachedVerseCodes.collectAsState()
  val juzDownloadProgress by audioPlayer.juzDownloadProgress.collectAsState()
  val verseErrorMessage by audioPlayer.verseErrorMessage.collectAsState()

  var selectedJuzNumber by remember(activeJuzNumber) {
    mutableIntStateOf(activeJuzNumber ?: 1)
  }
  var showAllJuzSheet by remember { mutableStateOf(false) }

  val selectedJuz = allJuz.getOrElse(selectedJuzNumber - 1) { allJuz.first() }
  val cachedInSelected = remember(selectedJuz, cachedVerseCodes) {
    selectedJuz.cachedCount(cachedVerseCodes)
  }
  val isSelectedOffline = selectedJuz.totalVerses > 0 && cachedInSelected == selectedJuz.totalVerses
  val isSelectedPlaying = activeJuzNumber == selectedJuz.juzNumber && isPlaying
  val isSelectedLoading = activeJuzNumber == selectedJuz.juzNumber && isLoading
  val downloadingThisJuz = juzDownloadProgress?.takeIf { it.first == selectedJuz.juzNumber }?.second
  val anyJuzDownloading = juzDownloadProgress != null
  val offlineJuzCount = remember(allJuz, cachedVerseCodes) {
    allJuz.count { it.isFullyCached(cachedVerseCodes) }
  }

  if (showAllJuzSheet) {
    AllJuzAudioModalDialog(
      allJuz = allJuz,
      audioPlayer = audioPlayer,
      cachedVerseCodes = cachedVerseCodes,
      activeJuzNumber = activeJuzNumber,
      isPlaying = isPlaying,
      isLoading = isLoading,
      juzDownloadProgress = juzDownloadProgress,
      onSelectJuz = { selectedJuzNumber = it },
      onDismiss = { showAllJuzSheet = false }
    )
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B16)),
    border = BorderStroke(1.2.dp, RadiantGold.copy(alpha = 0.5f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("abdul_basit_juz_card")
  ) {
    Column(
      modifier = Modifier
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF10251D), Color(0xFF0B1813))
          )
        )
        .padding(16.dp)
    ) {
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
              .size(40.dp)
              .clip(CircleShape)
              .background(RadiantGold.copy(alpha = 0.18f))
              .border(1.dp, RadiantGold.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (activeJuzNumber != null && isPlaying) Icons.Default.GraphicEq else Icons.Default.Headphones,
              contentDescription = null,
              tint = StarGold,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Abdul Basit Offline MP3 Quran",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFF6F1E3),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Full 30 Juz Murattal • $offlineJuzCount/30 Saved Offline",
              style = MaterialTheme.typography.labelSmall,
              color = StarGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
          text = "عبد الباسط",
          fontFamily = AmiriQuranFontFamily,
          color = RadiantGold,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          softWrap = false
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Horizontal 30-Juz Selector Strip
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 4.dp),
        modifier = Modifier.fillMaxWidth().testTag("juz_selector_strip")
      ) {
        items(allJuz, key = { it.juzNumber }) { juz ->
          val isSelected = juz.juzNumber == selectedJuz.juzNumber
          val isJuzCached = juz.isFullyCached(cachedVerseCodes)
          val isPlayingThis = activeJuzNumber == juz.juzNumber

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = when {
              isPlayingThis -> StarGold
              isSelected -> RoyalEmeraldMid
              else -> Color(0xFF13261F)
            },
            border = BorderStroke(
              width = if (isSelected || isPlayingThis) 1.5.dp else 1.dp,
              color = when {
                isPlayingThis -> StarGold
                isSelected -> RadiantGold
                isJuzCached -> EmeraldGreen.copy(alpha = 0.7f)
                else -> Color(0xFF254739)
              }
            ),
            modifier = Modifier
              .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { selectedJuzNumber = juz.juzNumber }
              .testTag("juz_chip_${juz.juzNumber}")
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = "Juz ${juz.juzNumber}",
                color = if (isPlayingThis) Color(0xFF061610) else Color(0xFFF6F1E3),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
              )
              if (isJuzCached) {
                Text(
                  text = "Offline ✓",
                  color = if (isPlayingThis) Color(0xFF061610) else EmeraldGreen,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false
                )
              } else {
                Text(
                  text = QuranJuzAudioCatalogue.toArabicNumerals(juz.juzNumber),
                  fontFamily = AmiriQuranFontFamily,
                  color = if (isPlayingThis) Color(0xFF061610) else StarGold,
                  fontSize = 11.sp,
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Active Juz Detail + Play / Save Offline Panel
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF13271F),
        border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Juz ${selectedJuz.juzNumber} • ${selectedJuz.englishName}",
                color = Color(0xFFF6F1E3),
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = selectedJuz.surahRangeLabel,
                color = Color(0xFFA2BBB0),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = selectedJuz.arabicName,
              fontFamily = AmiriQuranFontFamily,
              color = StarGold,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Pages ${selectedJuz.startPage}–${selectedJuz.endPage} • $cachedInSelected/${selectedJuz.totalVerses} MP3 tracks cached",
              color = if (isSelectedOffline) EmeraldGreen else Color(0xFFB5C7BE),
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
            if (isSelectedOffline) {
              Icon(
                imageVector = Icons.Default.CloudDone,
                contentDescription = "Saved Offline",
                tint = EmeraldGreen,
                modifier = Modifier.size(16.dp)
              )
            }
          }

          if (downloadingThisJuz != null) {
            Spacer(modifier = Modifier.height(8.dp))
            val dlFrac = if (downloadingThisJuz.second > 0) {
              (downloadingThisJuz.first.toFloat() / downloadingThisJuz.second.toFloat()).coerceIn(0f, 1f)
            } else 0f
            LinearProgressIndicator(
              progress = { dlFrac },
              color = StarGold,
              trackColor = Color.White.copy(alpha = 0.14f),
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Downloading offline MP3 tracks: ${downloadingThisJuz.first} / ${downloadingThisJuz.second}",
              color = StarGold,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.SemiBold
            )
          }

          if (verseErrorMessage != null && activeJuzNumber == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = verseErrorMessage ?: "",
              color = Color(0xFFFFB4AB),
              fontSize = 11.sp
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = { audioPlayer.playJuz(selectedJuz) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = StarGold,
                contentColor = Color(0xFF061610)
              ),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("juz_card_play_btn")
            ) {
              if (isSelectedLoading) {
                CircularProgressIndicator(
                  color = Color(0xFF061610),
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp)
                )
              } else {
                Icon(
                  imageVector = if (isSelectedPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = when {
                  isSelectedPlaying -> "Pause Juz ${selectedJuz.juzNumber}"
                  activeJuzNumber == selectedJuz.juzNumber -> "Resume Juz ${selectedJuz.juzNumber}"
                  else -> "Play Juz ${selectedJuz.juzNumber}"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }

            OutlinedButton(
              onClick = {
                when {
                  downloadingThisJuz != null -> audioPlayer.cancelJuzDownload()
                  !isSelectedOffline && !anyJuzDownloading -> audioPlayer.downloadJuzOffline(selectedJuz)
                }
              },
              enabled = downloadingThisJuz != null || (!isSelectedOffline && !anyJuzDownloading),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(
                1.dp,
                if (isSelectedOffline) EmeraldGreen.copy(alpha = 0.7f) else RadiantGold.copy(alpha = 0.65f)
              ),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (isSelectedOffline) EmeraldGreen else StarGold
              ),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("juz_card_download_btn")
            ) {
              Icon(
                imageVector = when {
                  downloadingThisJuz != null -> Icons.Default.Close
                  isSelectedOffline -> Icons.Default.CloudDone
                  else -> Icons.Default.CloudDownload
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = when {
                  downloadingThisJuz != null -> "Cancel"
                  isSelectedOffline -> "Saved Offline"
                  else -> "Download Juz"
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedButton(
        onClick = { showAllJuzSheet = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEDE6D5)),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("juz_browse_all_btn")
      ) {
        Text(
          text = "Browse All 30 Juz MP3 Recitations",
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun AllJuzAudioModalDialog(
  allJuz: List<QuranJuzSummary>,
  audioPlayer: SurahAudioPlayer,
  cachedVerseCodes: Set<String>,
  activeJuzNumber: Int?,
  isPlaying: Boolean,
  isLoading: Boolean,
  juzDownloadProgress: Pair<Int, Pair<Int, Int>>?,
  onSelectJuz: (Int) -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      color = Color(0xFF070C0A),
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .testTag("all_juz_mp3_modal")
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Abdul Basit MP3 Quran (30 Juz)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = StarGold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Stream or save any Juz offline to your device",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF9DB5AA),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("all_juz_modal_close_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close 30 Juz Player",
              tint = RadiantGold
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          items(allJuz, key = { it.juzNumber }) { juz ->
            val cachedCount = juz.cachedCount(cachedVerseCodes)
            val isFullyOffline = juz.totalVerses > 0 && cachedCount == juz.totalVerses
            val isThisActive = activeJuzNumber == juz.juzNumber
            val dlPair = juzDownloadProgress?.takeIf { it.first == juz.juzNumber }?.second
            val anyDlActive = juzDownloadProgress != null

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isThisActive) Color(0xFF153126) else Color(0xFF0F2019),
              border = BorderStroke(
                width = if (isThisActive) 1.5.dp else 1.dp,
                color = if (isThisActive) StarGold else RadiantGold.copy(alpha = 0.25f)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("juz_modal_row_${juz.juzNumber}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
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
                        .background(if (isThisActive) StarGold else RadiantGold.copy(alpha = 0.16f)),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = "${juz.juzNumber}",
                        color = if (isThisActive) Color(0xFF061610) else StarGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "Juz ${juz.juzNumber} • ${juz.englishName}",
                        color = Color(0xFFF6F1E3),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                      Text(
                        text = "${juz.surahRangeLabel} • $cachedCount/${juz.totalVerses} tracks",
                        color = if (isFullyOffline) EmeraldGreen else Color(0xFF9DB5AA),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }

                  Spacer(modifier = Modifier.width(6.dp))

                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isFullyOffline) {
                      IconButton(
                        onClick = { audioPlayer.removeJuzOfflineCache(juz) },
                        modifier = Modifier.size(48.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Default.DeleteOutline,
                          contentDescription = "Remove Offline Cache for Juz ${juz.juzNumber}",
                          tint = Color(0xFF9DB5AA),
                          modifier = Modifier.size(20.dp)
                        )
                      }
                    } else {
                      IconButton(
                        onClick = {
                          if (dlPair != null) {
                            audioPlayer.cancelJuzDownload()
                          } else if (!anyDlActive) {
                            audioPlayer.downloadJuzOffline(juz)
                          }
                        },
                        enabled = dlPair != null || !anyDlActive,
                        modifier = Modifier.size(48.dp)
                      ) {
                        if (dlPair != null) {
                          CircularProgressIndicator(
                            color = StarGold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                          )
                        } else {
                          Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Download Juz ${juz.juzNumber} Offline",
                            tint = RadiantGold,
                            modifier = Modifier.size(22.dp)
                          )
                        }
                      }
                    }

                    IconButton(
                      onClick = {
                        onSelectJuz(juz.juzNumber)
                        audioPlayer.playJuz(juz)
                      },
                      modifier = Modifier.size(48.dp)
                    ) {
                      if (isThisActive && isLoading) {
                        CircularProgressIndicator(
                          color = StarGold,
                          strokeWidth = 2.dp,
                          modifier = Modifier.size(20.dp)
                        )
                      } else {
                        Icon(
                          imageVector = if (isThisActive && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                          contentDescription = if (isThisActive && isPlaying) "Pause Juz ${juz.juzNumber}" else "Play Juz ${juz.juzNumber}",
                          tint = StarGold,
                          modifier = Modifier.size(24.dp)
                        )
                      }
                    }
                  }
                }

                if (dlPair != null) {
                  Spacer(modifier = Modifier.height(6.dp))
                  val frac = if (dlPair.second > 0) (dlPair.first.toFloat() / dlPair.second.toFloat()).coerceIn(0f, 1f) else 0f
                  LinearProgressIndicator(
                    progress = { frac },
                    color = StarGold,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
