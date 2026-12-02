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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.QuranSearchEngine
import com.example.data.model.QuranSearchHit
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.StarGold

@Composable
fun QuranSearchHubCard(
  onJumpToVerse: (pageNumber: Int, surahNumber: Int, ayahNumber: Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  val hits = remember(query) {
    if (query.isBlank()) emptyList() else QuranSearchEngine.search(query, context)
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1B16)),
    border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.35f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("quran_search_hub_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Search Quran Index",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFEDE6D5)
          )
          Text(
            text = "Surah name/number, Ayah (e.g. 2:255), or Arabic phrase",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF9DB5AA),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldGreen.copy(alpha = 0.16f)
        ) {
          Text(
            text = "114 Surahs",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = EmeraldGreen,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      QuranSearchInputBar(
        query = query,
        onQueryChange = { query = it },
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(10.dp))

      if (query.isBlank()) {
        Text(
          text = "Quick Jump",
          style = MaterialTheme.typography.labelSmall,
          color = StarGold,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(end = 4.dp)
        ) {
          items(QuranSearchEngine.QUICK_JUMP_VERSES) { quick ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF142720),
              border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.35f)),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onJumpToVerse(quick.pageNumber, quick.surahNumber, quick.ayahNumber)
                }
                .testTag("quick_jump_${quick.surahNumber}_${quick.ayahNumber}")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              ) {
                Text(
                  text = quick.label,
                  color = Color(0xFFEDE6D5),
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          }
        }
      } else if (hits.isEmpty()) {
        QuranSearchEmptyState(query = query)
      } else {
        Text(
          text = "${hits.size} result${if (hits.size == 1) "" else "s"}",
          style = MaterialTheme.typography.labelSmall,
          color = StarGold,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .testTag("quran_search_results_list")
        ) {
          hits.take(8).forEach { hit ->
            QuranSearchHitRow(
              hit = hit,
              onSelect = { page, s, a ->
                onJumpToVerse(page, s, a)
              }
            )
          }
        }
      }
    }
  }
}

@Composable
fun QuranSearchModalDialog(
  onDismiss: () -> Unit,
  onJumpToVerse: (pageNumber: Int, surahNumber: Int, ayahNumber: Int) -> Unit
) {
  val context = LocalContext.current
  var query by remember { mutableStateOf("") }
  val hits = remember(query) {
    if (query.isBlank()) emptyList() else QuranSearchEngine.search(query, context)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      color = Color(0xFF070C0A),
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .testTag("mushaf_search_modal")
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
              text = "Jump to Surah or Ayah",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = StarGold
            )
            Text(
              text = "Search by number, name, 2:255, or Arabic text",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF9DB5AA)
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("mushaf_search_close_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Quran Search",
              tint = RadiantGold
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        QuranSearchInputBar(
          query = query,
          onQueryChange = { query = it },
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (query.isBlank()) {
          Text(
            text = "Virtuous Quick Jumps",
            style = MaterialTheme.typography.labelMedium,
            color = StarGold,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuranSearchEngine.QUICK_JUMP_VERSES) { quick ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF13261F),
                border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.4f)),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onJumpToVerse(quick.pageNumber, quick.surahNumber, quick.ayahNumber)
                    onDismiss()
                  }
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                  Text(
                    text = quick.label,
                    color = Color(0xFFEDE6D5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "Browse All 114 Surahs",
            style = MaterialTheme.typography.labelMedium,
            color = StarGold,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(8.dp))

          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            items(QuranSearchEngine.SURAH_CATALOGUE, key = { it.surahNumber }) { entry ->
              val resolvedPage = remember(entry.surahNumber) {
                com.example.data.model.QuranPageCatalogue.findPageForAyah(entry.surahNumber, 1, context)
              }
              QuranSearchHitRow(
                hit = QuranSearchHit.SurahMatch(entry.copy(startPage = resolvedPage)),
                onSelect = { page, s, a ->
                  onJumpToVerse(page, s, a)
                  onDismiss()
                }
              )
            }
          }
        } else if (hits.isEmpty()) {
          QuranSearchEmptyState(query = query)
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("mushaf_search_results_list")
          ) {
            items(hits) { hit ->
              QuranSearchHitRow(
                hit = hit,
                onSelect = { page, s, a ->
                  onJumpToVerse(page, s, a)
                  onDismiss()
                }
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuranSearchInputBar(
  query: String,
  onQueryChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    singleLine = true,
    placeholder = {
      Text(
        text = "Search e.g. Al-Kahf, 36, 2:255, or الله نور",
        color = Color(0xFF839B90),
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Default.Search,
        contentDescription = "Search Quran",
        tint = StarGold
      )
    },
    trailingIcon = {
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.testTag("quran_search_clear_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Clear search",
            tint = Color(0xFFAAC0B6)
          )
        }
      }
    },
    shape = RoundedCornerShape(14.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedTextColor = Color(0xFFF6F1E3),
      unfocusedTextColor = Color(0xFFF6F1E3),
      focusedContainerColor = Color(0xFF13241D),
      unfocusedContainerColor = Color(0xFF11201A),
      focusedBorderColor = RadiantGold,
      unfocusedBorderColor = RadiantGold.copy(alpha = 0.35f),
      cursorColor = StarGold
    ),
    modifier = modifier.testTag("quran_search_input")
  )
}

@Composable
private fun QuranSearchHitRow(
  hit: QuranSearchHit,
  onSelect: (pageNumber: Int, surahNumber: Int, ayahNumber: Int) -> Unit
) {
  when (hit) {
    is QuranSearchHit.SurahMatch -> {
      val e = hit.entry
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF13261F),
        border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.28f)),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 56.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable { onSelect(e.startPage, e.surahNumber, 1) }
          .testTag("quran_search_surah_${e.surahNumber}")
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                .background(RadiantGold.copy(alpha = 0.18f))
                .border(1.dp, RadiantGold.copy(alpha = 0.55f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "${e.surahNumber}",
                color = StarGold,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = e.englishName,
                color = Color(0xFFF6F1E3),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${e.meaning} • ${e.ayahCount} verses • Pg ${e.startPage}",
                color = Color(0xFF9DB5AA),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = e.arabicName,
            fontFamily = AmiriQuranFontFamily,
            color = StarGold,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
          )
        }
      }
    }

    is QuranSearchHit.AyahReferenceMatch -> {
      VerseHitRowCard(
        badge = "Ayah ${hit.surahNumber}:${hit.ayahNumber}",
        title = "${hit.surahNameEnglish} • Page ${hit.pageNumber}",
        arabicPreview = hit.arabicPreview,
        isExactReference = true,
        onClick = { onSelect(hit.pageNumber, hit.surahNumber, hit.ayahNumber) },
        testTag = "quran_search_ayah_${hit.surahNumber}_${hit.ayahNumber}"
      )
    }

    is QuranSearchHit.ArabicTextMatch -> {
      VerseHitRowCard(
        badge = "${hit.surahNumber}:${hit.ayahNumber}",
        title = "${hit.surahNameEnglish} • Page ${hit.pageNumber}",
        arabicPreview = hit.arabicPreview,
        isExactReference = false,
        onClick = { onSelect(hit.pageNumber, hit.surahNumber, hit.ayahNumber) },
        testTag = "quran_search_text_${hit.surahNumber}_${hit.ayahNumber}"
      )
    }
  }
}

@Composable
private fun VerseHitRowCard(
  badge: String,
  title: String,
  arabicPreview: String,
  isExactReference: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isExactReference) Color(0xFF142E24) else Color(0xFF12231D),
    border = BorderStroke(
      width = if (isExactReference) 1.3.dp else 1.dp,
      color = if (isExactReference) EmeraldGreen.copy(alpha = 0.7f) else RadiantGold.copy(alpha = 0.28f)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 56.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (isExactReference) EmeraldGreen.copy(alpha = 0.22f) else RadiantGold.copy(alpha = 0.16f)
        ) {
          Text(
            text = badge,
            color = if (isExactReference) EmeraldGreen else StarGold,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          color = Color(0xFFAAC0B6),
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Open Verse",
          tint = StarGold,
          modifier = Modifier.size(16.dp)
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      HorizontalDivider(thickness = 0.5.dp, color = Color(0xFF213C31))
      Spacer(modifier = Modifier.height(6.dp))

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
          text = ArabicHarakaatFormatter.formatCleanUthmani(arabicPreview, isNightMode = true),
          fontFamily = AmiriQuranFontFamily,
          fontSize = 18.sp,
          lineHeight = 32.sp,
          color = Color(0xFFF6F1E3),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Start,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@Composable
private fun QuranSearchEmptyState(query: String) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 20.dp, horizontal = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.MenuBook,
      contentDescription = null,
      tint = RadiantGold.copy(alpha = 0.7f),
      modifier = Modifier.size(30.dp)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "No Surahs or verses found for \"$query\"",
      color = Color(0xFFEDE6D5),
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Try a Surah number (36), name (Kahf, Yasin), verse reference (2:255), or Arabic phrase.",
      color = Color(0xFF9DB5AA),
      fontSize = 11.5.sp,
      textAlign = TextAlign.Center
    )
  }
}
