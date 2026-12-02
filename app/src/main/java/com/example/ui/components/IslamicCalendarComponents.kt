package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calculation.HijriDate
import com.example.data.calculation.IslamicCalendarDay
import com.example.data.calculation.IslamicCalendarEngine
import com.example.data.calculation.IslamicEvent
import com.example.data.calculation.IslamicEventCategory
import com.example.data.calculation.UpcomingIslamicMilestone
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
fun TodayIslamicCalendarCard(
  todayHijri: HijriDate,
  isMondayOrThursdayFast: Boolean,
  isWhiteDay: Boolean,
  upcomingMilestone: UpcomingIslamicMilestone,
  onOpenCalendar: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .border(
        1.dp,
        NoorGradients.goldBorderBrush(0.45f),
        RoundedCornerShape(22.dp)
      )
      .clickable(onClick = onOpenCalendar)
      .testTag("today_islamic_calendar_card")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(NoorGradients.heroEmeraldTeal())
          .islamicGeometricWatermark(tint = StarGold, alpha = 0.1f)
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(RadiantGold.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(18.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Islamic Hijri Calendar",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = todayHijri.formatted(),
                style = MaterialTheme.typography.labelSmall,
                color = WarmGoldLight,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          Text(
            text = todayHijri.monthArabic,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = StarGold
          )
        }
      }

      Column(modifier = Modifier.padding(16.dp)) {
        // Active Badges for Today (Sacred Month, White Day, Mon/Thu Fast)
        val badges = buildList {
          if (todayHijri.isSacredMonth) add("Sacred Month" to StarGold)
          if (isWhiteDay && todayHijri.month != 9) add("Ayyam al-Bid Fast" to MidnightTeal)
          if (isMondayOrThursdayFast && todayHijri.month != 9) add("Sunnah Fast Day" to EmeraldGreen)
        }
        if (badges.isNotEmpty()) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
          ) {
            badges.forEach { (label, tint) ->
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = tint.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, tint.copy(alpha = 0.45f))
              ) {
                Text(
                  text = label,
                  color = if (tint == StarGold) RadiantGold else tint,
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        // Next Major Milestone Preview
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NoorGradients.cardWashEmeraldTeal(0.11f))
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "UPCOMING MILESTONE",
              fontSize = 9.5.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 0.7.sp,
              color = RadiantGold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = upcomingMilestone.event.title,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${upcomingMilestone.event.hijriDay} ${IslamicCalendarEngine.MONTH_NAMES[upcomingMilestone.event.hijriMonth - 1]} • ${upcomingMilestone.gregorianDateLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RoyalEmeraldMid
          ) {
            Text(
              text = if (upcomingMilestone.daysRemaining == 0) "Today" else "In ${upcomingMilestone.daysRemaining}d",
              color = StarGold,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
          onClick = onOpenCalendar,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = RoyalEmeraldMid,
            contentColor = Color.White
          ),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("today_open_calendar_btn")
        ) {
          Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = null,
            tint = StarGold,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Open Monthly Hijri Calendar",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
fun IslamicCalendarOverlay(
  todayCalendar: Calendar,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(enabled = true) {
    onDismiss()
  }

  val todayHijri = remember(
    todayCalendar.get(Calendar.YEAR),
    todayCalendar.get(Calendar.DAY_OF_YEAR)
  ) {
    IslamicCalendarEngine.gregorianToHijri(
      todayCalendar.get(Calendar.YEAR),
      todayCalendar.get(Calendar.MONTH) + 1,
      todayCalendar.get(Calendar.DAY_OF_MONTH)
    )
  }

  var viewedYear by remember { mutableIntStateOf(todayHijri.year) }
  var viewedMonth by remember { mutableIntStateOf(todayHijri.month) }
  var selectedDayNum by remember { mutableIntStateOf(todayHijri.day) }

  val monthModel = remember(viewedYear, viewedMonth, todayHijri) {
    IslamicCalendarEngine.buildMonthCalendar(viewedYear, viewedMonth, todayCalendar)
  }
  val safeSelectedDay = monthModel.days.firstOrNull { it.hijriDate.day == selectedDayNum }
    ?: monthModel.days.first()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF050E0B), EmeraldDark, MidnightTealDeep)
        )
      )
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("islamic_calendar_overlay")
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Spacer(modifier = Modifier.height(6.dp))
        // Top Header Card with Close & Today Jump
        Card(
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = Color.Transparent),
          border = BorderStroke(1.2.dp, RadiantGold.copy(alpha = 0.65f)),
          modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(NoorGradients.heroEmeraldTeal())
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .islamicGeometricWatermark(tint = StarGold, alpha = 0.14f)
              .padding(14.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(
                onClick = onDismiss,
                modifier = Modifier
                  .size(48.dp)
                  .testTag("calendar_close_btn")
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Close Islamic Calendar",
                  tint = StarGold
                )
              }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
              ) {
                Text(
                  text = "Islamic Calendar",
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Today: ${todayHijri.formatted()}",
                  color = WarmGoldLight,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = RadiantGold.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, StarGold.copy(alpha = 0.5f)),
                modifier = Modifier
                  .defaultMinSize(minHeight = 40.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    viewedYear = todayHijri.year
                    viewedMonth = todayHijri.month
                    selectedDayNum = todayHijri.day
                  }
                  .testTag("calendar_today_jump_btn")
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                  Text(
                    text = "Today",
                    color = StarGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            GoldHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            // Month Switcher Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(
                onClick = {
                  if (viewedMonth == 1) {
                    viewedMonth = 12
                    viewedYear -= 1
                  } else {
                    viewedMonth -= 1
                  }
                  selectedDayNum = 1
                },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("calendar_prev_month_btn")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Previous Hijri Month",
                  tint = StarGold
                )
              }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
              ) {
                Text(
                  text = "${monthModel.monthName} ${monthModel.hijriYear} AH",
                  color = Color.White,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 17.sp,
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("calendar_month_title")
                )
                Text(
                  text = "${monthModel.monthArabic} • ${monthModel.gregorianSpanLabel}",
                  color = WarmGoldLight.copy(alpha = 0.9f),
                  fontSize = 11.5.sp,
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                if (monthModel.isSacredMonth) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = RadiantGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, StarGold.copy(alpha = 0.55f))
                  ) {
                    Text(
                      text = "Sacred Month (Al-Ashhur al-Hurum)",
                      color = StarGold,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                  }
                }
              }

              IconButton(
                onClick = {
                  if (viewedMonth == 12) {
                    viewedMonth = 1
                    viewedYear += 1
                  } else {
                    viewedMonth += 1
                  }
                  selectedDayNum = 1
                },
                modifier = Modifier
                  .size(48.dp)
                  .testTag("calendar_next_month_btn")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                  contentDescription = "Next Hijri Month",
                  tint = StarGold
                )
              }
            }
          }
        }
      }

      // Legend Row
      item {
        Row(
          modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          CalendarLegendChip(label = "Islamic Date", dotColor = StarGold)
          CalendarLegendChip(label = "White Days (13–15)", dotColor = Color(0xFF38BDF8))
          CalendarLegendChip(label = "Mon / Thu Fast", dotColor = EmeraldGreen)
        }
      }

      // 7-Column Interactive Hijri Month Grid
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1D16)),
          border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.35f)),
          modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .testTag("calendar_month_grid")
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            // Weekday Headers (Sun - Sat)
            val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            Row(modifier = Modifier.fillMaxWidth()) {
              weekdays.forEach { dayName ->
                val isSunnahFastCol = dayName == "Mon" || dayName == "Thu"
                val isFridayCol = dayName == "Fri"
                Text(
                  text = dayName,
                  color = when {
                    isFridayCol -> StarGold
                    isSunnahFastCol -> EmeraldGreen
                    else -> Color.White.copy(alpha = 0.65f)
                  },
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                  modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Calendar Cells (padded to full weeks of 7)
            val totalCells = monthModel.leadingEmptyCells + monthModel.days.size
            val rowCount = (totalCells + 6) / 7
            for (row in 0 until rowCount) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                for (col in 0 until 7) {
                  val cellIndex = row * 7 + col
                  val dayIndex = cellIndex - monthModel.leadingEmptyCells
                  if (dayIndex in monthModel.days.indices) {
                    val day = monthModel.days[dayIndex]
                    HijriDayCell(
                      day = day,
                      isSelected = day.hijriDate.day == safeSelectedDay.hijriDate.day,
                      onClick = { selectedDayNum = day.hijriDate.day },
                      modifier = Modifier.weight(1f)
                    )
                  } else {
                    Spacer(modifier = Modifier.weight(1f).height(52.dp))
                  }
                }
              }
            }
          }
        }
      }

      // Selected Day Inspector Card
      item {
        SelectedDayInspectorCard(
          day = safeSelectedDay,
          modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
        )
      }

      // Month's Important Dates (if any)
      if (monthModel.monthEvents.isNotEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1D16)),
            border = BorderStroke(1.dp, RadiantGold.copy(alpha = 0.35f)),
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "Important Dates in ${monthModel.monthName}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = StarGold
              )
              monthModel.monthEvents.forEach { ev ->
                EventMilestoneRow(
                  event = ev,
                  onClick = { selectedDayNum = ev.hijriDay }
                )
              }
            }
          }
        }
      }

      // Annual Islamic Milestones Quick-Jump Catalogue
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1D16)),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
          modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Annual Islamic Landmarks (${viewedYear} AH)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White
            )
            Text(
              text = "Tap any milestone to jump directly to its month and date",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.65f)
            )
            IslamicCalendarEngine.IMPORTANT_ISLAMIC_EVENTS
              .filter { it.category == IslamicEventCategory.MAJOR_HOLIDAY || it.hijriDay in listOf(9, 15, 27) }
              .forEach { ev ->
                EventMilestoneRow(
                  event = ev,
                  onClick = {
                    viewedMonth = ev.hijriMonth
                    selectedDayNum = ev.hijriDay
                  }
                )
              }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun CalendarLegendChip(label: String, dotColor: Color) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(dotColor)
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      color = Color.White.copy(alpha = 0.8f),
      fontSize = 10.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1
    )
  }
}

@Composable
private fun HijriDayCell(
  day: IslamicCalendarDay,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val bgColor = when {
    day.isToday -> RoyalEmeraldMid
    isSelected -> MidnightTeal.copy(alpha = 0.6f)
    day.hasMajorEvent -> RadiantGold.copy(alpha = 0.14f)
    day.isWhiteDay -> Color(0xFF0E2936)
    else -> Color(0xFF0D241C)
  }
  val borderColor = when {
    isSelected -> StarGold
    day.isToday -> EmeraldGreen
    day.isWhiteDay -> Color(0xFF38BDF8).copy(alpha = 0.55f)
    day.hasMajorEvent -> RadiantGold.copy(alpha = 0.5f)
    else -> Color.White.copy(alpha = 0.08f)
  }

  Column(
    modifier = modifier
      .defaultMinSize(minHeight = 52.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(bgColor)
      .border(width = if (isSelected || day.isToday) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp, horizontal = 2.dp)
      .testTag("calendar_day_${day.hijriDate.month}_${day.hijriDate.day}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = "${day.hijriDate.day}",
      color = when {
        day.hasMajorEvent -> StarGold
        day.isToday -> Color.White
        else -> Color(0xFFEDE6D5)
      },
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      maxLines = 1
    )
    Text(
      text = "${day.gregDay}",
      color = Color.White.copy(alpha = 0.55f),
      fontSize = 9.sp,
      maxLines = 1
    )
    Row(
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.height(6.dp)
    ) {
      if (day.hasMajorEvent) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(StarGold))
      }
      if (day.isWhiteDay) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF38BDF8)))
      }
      if (day.isMondayOrThursdayFast && !day.hasFastingProhibition) {
        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(EmeraldGreen))
      }
    }
  }
}

@Composable
private fun SelectedDayInspectorCard(
  day: IslamicCalendarDay,
  modifier: Modifier = Modifier
) {
  val fullGregorian = remember(day.gregYear, day.gregMonth, day.gregDay) {
    IslamicCalendarEngine.formatFullGregorian(day.gregYear, day.gregMonth, day.gregDay)
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E231B)),
    border = BorderStroke(1.2.dp, RadiantGold.copy(alpha = 0.55f)),
    modifier = modifier.testTag("calendar_selected_day_card")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = day.hijriDate.formatted(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = StarGold
          )
          Text(
            text = fullGregorian,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.8f)
          )
        }
        if (day.isToday) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = EmeraldGreen.copy(alpha = 0.22f),
            border = BorderStroke(1.dp, EmeraldGreen)
          ) {
            Text(
              text = "Today",
              color = EmeraldGreen,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }
      }

      // Sunnah Fasting & Status Badges
      val tags = buildList {
        if (day.hasFastingProhibition) {
          add("Fasting Prohibited (Eid / Tashriq)" to Color(0xFFFF7B72))
        } else {
          if (day.isWhiteDay) add("Ayyam al-Bid (White Day Fast)" to Color(0xFF38BDF8))
          if (day.isMondayOrThursdayFast) add("Monday / Thursday Sunnah Fast" to EmeraldGreen)
        }
        if (day.dayOfWeek == Calendar.FRIDAY) add("Jumu'ah • Recite Surah Al-Kahf" to StarGold)
      }
      if (tags.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          tags.forEach { (label, tint) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.NightlightRound,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = label,
                color = tint,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      }

      if (day.events.isEmpty()) {
        Text(
          text = if (day.hijriDate.isSacredMonth) {
            "This day falls within one of the four Sacred Months—guard against sin and multiply good deeds."
          } else {
            "No fixed annual holiday on this date. Focus on your five daily prayers, Quran reading, and Adhkar."
          },
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.72f)
        )
      } else {
        day.events.forEach { ev ->
          GoldHairlineDivider()
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = Icons.Default.Star,
                  contentDescription = null,
                  tint = StarGold,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = ev.title,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp
                )
              }
              Text(
                text = ev.titleArabic,
                color = StarGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
            }
            Text(
              text = ev.description,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFEDE6D5)
            )
            Text(
              text = "Sunnah & Virtue: ${ev.virtueNote}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF9BE7C4),
              fontWeight = FontWeight.Medium
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EventMilestoneRow(
  event: IslamicEvent,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(Color(0xFF122C22))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Icon(
        imageVector = when (event.category) {
          IslamicEventCategory.MAJOR_HOLIDAY -> Icons.Default.Star
          IslamicEventCategory.BLESSED_SEASON -> Icons.Default.AutoAwesome
          IslamicEventCategory.SUNNAH_FAST -> Icons.Default.EventAvailable
        },
        contentDescription = null,
        tint = if (event.category == IslamicEventCategory.SUNNAH_FAST) EmeraldGreen else StarGold,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.title,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "${event.hijriDay} ${IslamicCalendarEngine.MONTH_NAMES[event.hijriMonth - 1]} • ${event.titleArabic}",
          color = WarmGoldLight.copy(alpha = 0.85f),
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
      contentDescription = "Inspect date",
      tint = RadiantGold.copy(alpha = 0.7f),
      modifier = Modifier.size(16.dp)
    )
  }
}
