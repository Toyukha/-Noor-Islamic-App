package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.calculation.IslamicCalendarEngine
import com.example.data.model.DailyLog
import com.example.data.model.DailyVerse
import com.example.data.model.DayPrayerSchedule
import com.example.data.model.PrayerName
import com.example.data.model.QuranKhatmPlanCatalogue
import com.example.data.model.SinglePrayerTime
import com.example.data.model.arabicNameForDay
import com.example.data.model.displayNameForDay
import com.example.notification.NotificationHelper
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.IslamicCalendarOverlay
import com.example.ui.components.TodayIslamicCalendarCard
import com.example.ui.components.islamicGeometricWatermark
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MidnightTeal
import com.example.ui.theme.MidnightTealDeep
import com.example.ui.theme.NoorGradients
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.RoyalEmeraldMid
import com.example.ui.theme.StarGold
import com.example.ui.theme.WarmGoldLight
import java.util.Calendar

@Composable
fun TodayScreen(
  schedule: DayPrayerSchedule,
  verse: DailyVerse,
  dailyLog: DailyLog,
  cityName: String,
  onNavigateToTracker: () -> Unit,
  onNavigateToSettings: () -> Unit,
  weeklyLogs: List<DailyLog> = emptyList(),
  currentQuranDay: Int = 1,
  onOpenQuranPages: (Int) -> Unit = {},
  onNavigateToTadabbur: () -> Unit = {},
  onToggleMorningAdhkar: () -> Unit = {},
  onToggleEveningAdhkar: () -> Unit = {},
  onTogglePrayer: (PrayerName) -> Unit = {},
  showDonationCard: Boolean = false,
  onOpenDonationDetails: () -> Unit = {},
  onDismissDonationCard: () -> Unit = {},
  currentDateKey: String = "",
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var isCalendarOpen by remember { mutableStateOf(false) }

  val todayCal = remember(currentDateKey) { Calendar.getInstance() }
  val todayHijri = remember(currentDateKey) {
    IslamicCalendarEngine.gregorianToHijri(
      todayCal.get(Calendar.YEAR),
      todayCal.get(Calendar.MONTH) + 1,
      todayCal.get(Calendar.DAY_OF_MONTH)
    )
  }
  val upcomingMilestone = remember(currentDateKey) {
    IslamicCalendarEngine.getNextUpcomingMilestone(todayCal)
  }
  val isTodayMonOrThu = remember(currentDateKey) {
    val dow = todayCal.get(Calendar.DAY_OF_WEEK)
    dow == Calendar.MONDAY || dow == Calendar.THURSDAY
  }
  val isTodayWhiteDay = remember(todayHijri) {
    todayHijri.day in 13..15 && todayHijri.month != 9 && !(todayHijri.month == 12 && todayHijri.day == 13)
  }

  if (isCalendarOpen) {
    Dialog(
      onDismissRequest = { isCalendarOpen = false },
      properties = DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false
      )
    ) {
      IslamicCalendarOverlay(
        todayCalendar = todayCal,
        onDismiss = { isCalendarOpen = false }
      )
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Spacer(modifier = Modifier.height(4.dp))
      // Atmospheric Greeting & Cloud Sync Status Bar with Royal Emerald / Midnight Teal wash
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                EmeraldDark.copy(alpha = 0.08f),
                MidnightTeal.copy(alpha = 0.12f),
                RadiantGold.copy(alpha = 0.09f)
              )
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.horizontalGradient(
              listOf(EmeraldGreen.copy(alpha = 0.3f), RadiantGold.copy(alpha = 0.35f))
            ),
            shape = RoundedCornerShape(14.dp)
          )
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(listOf(StarGold, EmeraldGreen))
              )
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (schedule.isFriday) "Jumu'ah Mubarak • Synced" else "As-salamu alaykum • Synced",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = RadiantGold.copy(alpha = 0.14f),
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { isCalendarOpen = true }
            .testTag("today_hijri_header_pill")
        ) {
          Text(
            text = schedule.hijriFormatted,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = RadiantGold,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Next Prayer Countdown Hero Card
      HeroCountdownCard(
        schedule = schedule,
        cityName = cityName,
        onCityClick = onNavigateToSettings
      )
    }

    item {
      // Today Obligations Summary Pill
      TodayProgressSummaryCard(
        dailyLog = dailyLog,
        onClick = onNavigateToTracker
      )
    }

    item {
      // Islamic Hijri Calendar & Upcoming Milestone Card
      TodayIslamicCalendarCard(
        todayHijri = todayHijri,
        isMondayOrThursdayFast = isTodayMonOrThu,
        isWhiteDay = isTodayWhiteDay,
        upcomingMilestone = upcomingMilestone,
        onOpenCalendar = { isCalendarOpen = true }
      )
    }

    item {
      // Interactive Weekly Performance Dashboard
      com.example.ui.components.RechartsWeeklyReportDashboard(
        weeklyLogs = weeklyLogs,
        currentDateKey = currentDateKey,
        modifier = Modifier.fillMaxWidth()
      )
    }

    item {
      // Prayer Times Schedule List Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (schedule.isFriday) "Friday Prayer Schedule" else "Prayer Times",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = if (schedule.isFriday) "Jumu'ah replaces Dhuhr today" else "Tap a prayer to log completion",
            style = MaterialTheme.typography.labelSmall,
            color = if (schedule.isFriday) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (schedule.isFriday) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { isCalendarOpen = true }
        ) {
          Text(
            text = schedule.hijriFormatted,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    }

    // List of prayer cards (Fajr, Dhuhr/Jumu'ah, Asr, Maghrib, Isha)
    items(schedule.prayers.size) { index ->
      val prayerTime = schedule.prayers[index]
      val isNext = schedule.nextPrayer?.prayer == prayerTime.prayer
      val isCompleted = when (prayerTime.prayer) {
        PrayerName.FAJR -> dailyLog.fajr
        PrayerName.DHUHR -> dailyLog.dhuhr
        PrayerName.ASR -> dailyLog.asr
        PrayerName.MAGHRIB -> dailyLog.maghrib
        PrayerName.ISHA -> dailyLog.isha
        PrayerName.SUNRISE -> false
      }

      PrayerTimeRowCard(
        prayerTime = prayerTime,
        isNext = isNext,
        isCompleted = isCompleted,
        isFriday = schedule.isFriday,
        onToggleCompletion = {
          if (prayerTime.prayer != PrayerName.SUNRISE) {
            onTogglePrayer(prayerTime.prayer)
          }
        },
        onTriggerAlertTest = {
          NotificationHelper.showPrayerAlert(context, prayerTime.prayer, isFriday = schedule.isFriday)
        }
      )
    }

    item {
      // Daily Adhkar Remembrance Card
      TodayAdhkarTrackerCard(
        dailyLog = dailyLog,
        onToggleMorning = onToggleMorningAdhkar,
        onToggleEvening = onToggleEveningAdhkar
      )
    }

    item {
      // Prominent Tadabbur Reflection & Open Quran Card
      TodayTadabburCard(
        verse = verse,
        currentDay = currentQuranDay,
        onOpenQuran = { onOpenQuranPages(currentQuranDay) },
        onOpenTadabbur = onNavigateToTadabbur
      )
    }

    if (showDonationCard) {
      item {
        com.example.ui.components.TodayDonationSupportCard(
          onViewDetails = onOpenDonationDetails,
          onDismissThreeDays = onDismissDonationCard
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun HeroCountdownCard(
  schedule: DayPrayerSchedule,
  cityName: String,
  onCityClick: () -> Unit
) {
  val nextPrayer = schedule.nextPrayer
  val nextPrayerName = nextPrayer?.prayer?.displayNameForDay(schedule.isFriday) ?: "Fajr"
  val nextPrayerArabic = nextPrayer?.prayer?.arabicNameForDay(schedule.isFriday) ?: "الفجر"

  Card(
    shape = RoundedCornerShape(26.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, NoorGradients.goldBorderBrush(0.75f), RoundedCornerShape(26.dp))
      .testTag("hero_countdown_card")
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colors = listOf(
              EmeraldDark,
              RoyalEmeraldMid,
              MidnightTeal,
              MidnightTealDeep
            )
          )
        )
        .islamicGeometricWatermark(tint = StarGold, alpha = 0.16f)
        .padding(20.dp)
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .weight(1f, fill = false)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.White.copy(alpha = 0.16f))
              .border(0.8.dp, WarmGoldLight.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
              .clickable(onClick = onCityClick)
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = "Selected City",
              tint = StarGold,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = cityName,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Spacer(modifier = Modifier.width(8.dp))

          if (schedule.isFriday) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RadiantGold.copy(alpha = 0.24f),
              modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            ) {
              Text(
                text = "JUMU'AH MUBARAK",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
                color = StarGold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          } else {
            Text(
              text = schedule.dateFormatted,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.88f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        if (schedule.isFriday) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = schedule.dateFormatted,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        GoldHairlineDivider()
        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "NEXT PRAYER",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp,
              color = WarmGoldLight
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = nextPrayerName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = nextPrayerArabic,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StarGold.copy(alpha = 0.92f),
                maxLines = 1,
                softWrap = false
              )
            }
            Text(
              text = "Begins at ${nextPrayer?.timeFormatted ?: "--:--"}",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.86f),
              maxLines = 1,
              softWrap = false
            )
          }

          Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.22f))
              .border(1.dp, StarGold.copy(alpha = 0.38f), RoundedCornerShape(16.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp)
          ) {
            Text(
              text = "COUNTDOWN",
              fontSize = 10.sp,
              letterSpacing = 1.sp,
              fontWeight = FontWeight.Bold,
              color = Color.White.copy(alpha = 0.78f),
              maxLines = 1,
              softWrap = false
            )
            Text(
              text = schedule.timeUntilNextFormatted,
              fontSize = 26.sp,
              fontWeight = FontWeight.Black,
              color = StarGold,
              maxLines = 1,
              softWrap = false
            )
          }
        }
      }
    }
  }
}

@Composable
fun PrayerTimeRowCard(
  prayerTime: SinglePrayerTime,
  isNext: Boolean,
  isCompleted: Boolean,
  isFriday: Boolean = false,
  onToggleCompletion: () -> Unit = {},
  onTriggerAlertTest: () -> Unit
) {
  val prayerLabel = prayerTime.prayer.displayNameForDay(isFriday)
  val arabicLabel = prayerTime.prayer.arabicNameForDay(isFriday)
  val isJumuah = isFriday && prayerTime.prayer == PrayerName.DHUHR

  val rowGradient = when {
    isNext -> Brush.horizontalGradient(
      colors = listOf(
        EmeraldGreen.copy(alpha = 0.22f),
        MidnightTeal.copy(alpha = 0.18f),
        RadiantGold.copy(alpha = 0.14f)
      )
    )
    isCompleted -> Brush.horizontalGradient(
      colors = listOf(
        EmeraldGreen.copy(alpha = 0.10f),
        MidnightTeal.copy(alpha = 0.06f)
      )
    )
    else -> Brush.horizontalGradient(
      colors = listOf(
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.surface
      )
    )
  }

  val borderModifier = when {
    isNext -> Modifier.border(
      width = 1.5.dp,
      brush = Brush.horizontalGradient(listOf(EmeraldGreen, RadiantGold)),
      shape = RoundedCornerShape(18.dp)
    )
    isJumuah -> Modifier.border(
      width = 1.dp,
      color = RadiantGold.copy(alpha = 0.45f),
      shape = RoundedCornerShape(18.dp)
    )
    else -> Modifier.border(
      width = 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
      shape = RoundedCornerShape(18.dp)
    )
  }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = if (isNext) 4.dp else 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .then(borderModifier)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onToggleCompletion)
      .testTag("prayer_card_${prayerTime.prayer.name.lowercase()}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(rowGradient)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(
              when {
                isNext -> Brush.linearGradient(listOf(RoyalEmeraldMid, MidnightTeal))
                isJumuah -> Brush.linearGradient(listOf(RadiantGold.copy(alpha = 0.25f), MidnightTeal.copy(alpha = 0.18f)))
                isCompleted -> Brush.linearGradient(listOf(EmeraldGreen.copy(alpha = 0.22f), EmeraldGreen.copy(alpha = 0.14f)))
                else -> Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
              }
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = prayerLabel.take(1),
            fontWeight = FontWeight.ExtraBold,
            color = when {
              isNext -> StarGold
              isJumuah -> RadiantGold
              isCompleted -> EmeraldGreen
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = prayerLabel,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = if (isNext || isJumuah) FontWeight.Bold else FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            if (isNext) {
              Spacer(modifier = Modifier.width(6.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(Brush.horizontalGradient(listOf(RoyalEmeraldMid, MidnightTeal)))
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "NEXT",
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = StarGold,
                  maxLines = 1,
                  softWrap = false
                )
              }
            }
          }
          Text(
            text = if (isJumuah) "$arabicLabel • Congregational" else arabicLabel,
            style = MaterialTheme.typography.bodySmall,
            color = if (isJumuah) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isJumuah) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = prayerTime.timeFormatted,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false
        )

        Spacer(modifier = Modifier.width(2.dp))

        if (prayerTime.prayer != PrayerName.SUNRISE) {
          IconButton(
            onClick = onToggleCompletion,
            modifier = Modifier
              .size(48.dp)
              .testTag("toggle_prayer_${prayerTime.prayer.name.lowercase()}")
          ) {
            Icon(
              imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = if (isCompleted) "$prayerLabel Completed" else "Mark $prayerLabel Completed",
              tint = if (isCompleted) EmeraldGreen else MaterialTheme.colorScheme.outline,
              modifier = Modifier.size(22.dp)
            )
          }
        }

        IconButton(
          onClick = onTriggerAlertTest,
          modifier = Modifier
            .size(48.dp)
            .testTag("test_alert_${prayerTime.prayer.name.lowercase()}")
        ) {
          Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = "Test $prayerLabel Alert",
            tint = if (isNext) RadiantGold else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
fun DailyVerseCard(
  verse: DailyVerse,
  onSendNotification: () -> Unit
) {
  var isExpanded by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("daily_verse_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(RadiantGold)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "VERSE OF THE DAY",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.primary
          )
        }

        IconButton(
          onClick = onSendNotification,
          modifier = Modifier
            .size(48.dp)
            .testTag("send_verse_notification_btn")
        ) {
          Icon(
            imageVector = Icons.Default.NotificationsActive,
            contentDescription = "Test Verse Notification",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = verse.arabicText,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 36.sp,
        textAlign = TextAlign.End,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = verse.transliteration,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.outline,
        lineHeight = 18.sp
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "\"${verse.englishTranslation}\"",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        lineHeight = 22.sp
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Surah ${verse.surahName} (${verse.surahNumber}:${verse.ayahNumber})",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.secondary
        )

        Text(
          text = if (isExpanded) "Hide Reflection ▲" else "Reflect ▼",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .clickable { isExpanded = !isExpanded }
            .padding(4.dp)
        )
      }

      if (isExpanded) {
        Spacer(modifier = Modifier.height(12.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
        ) {
          Text(
            text = verse.reflectionPrompt,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 19.sp
          )
        }
      }
    }
  }
}

@Composable
fun TodayProgressSummaryCard(
  dailyLog: DailyLog,
  onClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        Brush.horizontalGradient(listOf(EmeraldGreen.copy(alpha = 0.35f), RadiantGold.copy(alpha = 0.4f))),
        RoundedCornerShape(18.dp)
      )
      .clickable(onClick = onClick)
      .testTag("today_progress_card")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(NoorGradients.cardWashEmeraldTeal(0.11f))
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(RoyalEmeraldMid, MidnightTeal))
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "${dailyLog.completedPrayersCount}/5",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = StarGold
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Today's Spiritual Obligations",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          val adhkarSummary = when {
            dailyLog.morningAdhkar && dailyLog.eveningAdhkar -> "Adhkar 2/2"
            dailyLog.morningAdhkar || dailyLog.eveningAdhkar -> "Adhkar 1/2"
            else -> null
          }
          val parts = listOfNotNull(
            if (dailyLog.isFasting) "Fasting" else null,
            if (dailyLog.quranPagesRead > 0) "${dailyLog.quranPagesRead} Quran pgs" else null,
            adhkarSummary
          )
          val detailText = if (parts.isNotEmpty()) parts.joinToString(" • ") else "Track prayers, Quran & daily Adhkar"

          Text(
            text = detailText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RadiantGold.copy(alpha = 0.16f)
      ) {
        Text(
          text = "Track →",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          softWrap = false,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
      }
    }
  }
}

@Composable
fun TodayTadabburCard(
  verse: DailyVerse,
  currentDay: Int,
  onOpenQuran: () -> Unit,
  onOpenTadabbur: () -> Unit
) {
  val split = remember(currentDay) {
    QuranKhatmPlanCatalogue.getSplitForDay(currentDay)
  }

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.2.dp, NoorGradients.goldBorderBrush(0.65f), RoundedCornerShape(24.dp))
      .testTag("today_tadabbur_quran_card")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Royal Emerald -> Midnight Teal Header Strip
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(NoorGradients.heroEmeraldTeal())
          .islamicGeometricWatermark(tint = StarGold, alpha = 0.12f)
          .padding(horizontal = 18.dp, vertical = 14.dp)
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
                .size(36.dp)
                .clip(CircleShape)
                .background(RadiantGold.copy(alpha = 0.24f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(18.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Daily Tadabbur & Quran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "114-Surah Reflections • 30-Day Khatm",
                style = MaterialTheme.typography.labelSmall,
                color = WarmGoldLight,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RadiantGold.copy(alpha = 0.22f),
            modifier = Modifier.border(0.8.dp, StarGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
          ) {
            Text(
              text = "Day $currentDay / 30",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = StarGold,
              maxLines = 1,
              softWrap = false,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      Column(modifier = Modifier.padding(18.dp)) {
        // Today's Spiritual Focus Box
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NoorGradients.cardWashEmeraldTeal(0.10f))
            .padding(12.dp)
        ) {
          Column {
            Text(
              text = "Today's Ayah: ${verse.surahName} (${verse.surahNumber}:${verse.ayahNumber})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = verse.reflectionPrompt,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 18.sp,
              maxLines = 3
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quran Split Info Chip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(RadiantGold.copy(alpha = 0.13f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Pages ${split.startPage} – ${split.endPage} Today",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${split.totalPages} Pages • ${split.juzLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = RadiantGold,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = onOpenQuran,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = RoyalEmeraldMid,
            contentColor = Color.White
          ),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .height(50.dp)
            .testTag("open_quran_from_today_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.MenuBook,
            contentDescription = null,
            tint = StarGold,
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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = onOpenTadabbur,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("view_full_tadabbur_btn")
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = RadiantGold,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "View Tadabbur Reflection",
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
fun TodayAdhkarTrackerCard(
  dailyLog: DailyLog,
  onToggleMorning: () -> Unit,
  onToggleEvening: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        1.dp,
        Brush.horizontalGradient(listOf(EmeraldGreen.copy(alpha = 0.25f), MidnightTeal.copy(alpha = 0.3f))),
        RoundedCornerShape(22.dp)
      )
      .testTag("today_adhkar_tracker_card")
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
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
              .background(
                Brush.linearGradient(
                  listOf(EmeraldGreen.copy(alpha = 0.2f), MidnightTeal.copy(alpha = 0.2f))
                )
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = null,
              tint = EmeraldGreen,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Daily Adhkar Tracker",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "أذكار الصباح والمساء • Remembrance",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldGreen,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        val completedCount = (if (dailyLog.morningAdhkar) 1 else 0) + (if (dailyLog.eveningAdhkar) 1 else 0)
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (completedCount == 2) EmeraldGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
        ) {
          Text(
            text = "$completedCount / 2 Done",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (completedCount == 2) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      AdhkarTodayTile(
        title = "Morning Adhkar • أذكار الصباح",
        subtitle = "Post-Fajr remembrance for divine protection",
        isChecked = dailyLog.morningAdhkar,
        accentColor = RadiantGold,
        testTag = "today_morning_adhkar_tile",
        onToggle = onToggleMorning
      )

      Spacer(modifier = Modifier.height(8.dp))

      AdhkarTodayTile(
        title = "Evening Adhkar • أذكار المساء",
        subtitle = "Post-Asr remembrance for fortress of the night",
        isChecked = dailyLog.eveningAdhkar,
        accentColor = EmeraldGreen,
        testTag = "today_evening_adhkar_tile",
        onToggle = onToggleEvening
      )
    }
  }
}

@Composable
fun AdhkarTodayTile(
  title: String,
  subtitle: String,
  isChecked: Boolean,
  accentColor: Color,
  testTag: String,
  onToggle: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isChecked) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onToggle)
      .testTag(testTag)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Checkbox(
          checked = isChecked,
          onCheckedChange = null,
          colors = CheckboxDefaults.colors(
            checkedColor = accentColor,
            checkmarkColor = Color.White
          )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
          )
        }
      }
    }
  }
}
