package me.lich.viet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import me.lich.viet.R
import me.lich.viet.ui.LocalCalendarSettings
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.HolidayCache
import me.lich.viet.utils.LunarDateCache
import me.lich.viet.utils.VietnameseHolidays
import me.lich.viet.utils.YearMonthDay

@Composable
fun MonthView(
    yearMonth: YearMonthDay,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
) {
    val settings = LocalCalendarSettings.current
    val monthDays = CalendarUtils.getMonthDays(yearMonth, settings.firstDayOfWeek)
    val today = CalendarUtils.getCurrentDate()
    var dragAmount by remember { mutableFloatStateOf(0f) }

    // Preload holidays and lunar dates for current and adjacent months to avoid jank on navigation
    LaunchedEffect(yearMonth) {
        // Holidays
        VietnameseHolidays.preloadYear(yearMonth.year)
        // Lunar dates
        withContext(Dispatchers.Default) {
            LunarDateCache.prewarmMonth(yearMonth)
            val prevMonth =
                if (yearMonth.month.number == 1) YearMonthDay(yearMonth.year - 1, 12) else YearMonthDay(
                    yearMonth.year,
                    yearMonth.month.number - 1
                )
            val nextMonth =
                if (yearMonth.month.number == 12) YearMonthDay(yearMonth.year + 1, 1) else YearMonthDay(
                    yearMonth.year,
                    yearMonth.month.number + 1
                )
            LunarDateCache.prewarmMonth(prevMonth)
            LunarDateCache.prewarmMonth(nextMonth)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragAmount < -100) {
                            onSwipeLeft()
                        } else if (dragAmount > 100) {
                            onSwipeRight()
                        }
                        dragAmount = 0f
                    }
                ) { _, dragDelta ->
                    dragAmount += dragDelta
                }
            }
    ) {
        // Weekday headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val context = LocalContext.current
            val weekdayHeaders = CalendarUtils.getWeekdayHeaders(context, settings.firstDayOfWeek)
            weekdayHeaders.forEach { day ->
                val isRedDay = day == stringResource(R.string.sunday_short)
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isRedDay) Color.Red else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Month grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(monthDays, key = { it.toString() }) { date ->
                MonthDayCell(
                    date = date,
                    isSelected = date == selectedDate,
                    isToday = date == today,
                    isCurrentMonth = date.month == yearMonth.month,
                    onDateSelected = onDateSelected
                )
            }
        }
    }
}

@Composable
private fun MonthDayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isCurrentMonth: Boolean,
    onDateSelected: (LocalDate) -> Unit
) {
    val lunarDate = remember(date) {
        LunarDateCache.getLunarDate(date)
    }
    val holiday = remember(date) { HolidayCache.getHoliday(date) }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }

    val textColor = when {
        !isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        holiday != null -> Color(holiday.color.toColorInt())
        date.dayOfWeek == DayOfWeek.SUNDAY -> Color.Red
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .clickable { onDateSelected(date) }
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Gregorian date
        Text(
            text = date.day.toString(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )

        // Lunar date
        Text(
            text = if (lunarDate.day == 1) "${lunarDate.day}/${lunarDate.month}" else "${lunarDate.day}",
            fontSize = 12.sp,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else textColor.copy(
                alpha = 0.6f
            )
        )

        // First day of lunar month indicator
        if (lunarDate.day == 1) {
            Text(
                text = CalendarUtils.getLunarMonthName(LocalContext.current, lunarDate.month),
                fontSize = 8.sp,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}