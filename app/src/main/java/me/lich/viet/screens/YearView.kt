package me.lich.viet.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import me.lich.viet.R
import me.lich.viet.ui.LocalCalendarSettings
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.DateFormatter
import me.lich.viet.utils.HolidayCache
import me.lich.viet.utils.LunarDateCache
import me.lich.viet.utils.VietnameseHolidays
import me.lich.viet.utils.YearMonthDay

@Composable
fun YearView(
    year: Int,
    selectedDate: LocalDate,
    onDayOrMonthSelected: (YearMonthDay) -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
) {
    val months = remember(year) { CalendarUtils.getYearMonths(year) }
    val currentMonth = remember { CalendarUtils.getCurrentYearMonth() }
    var dragAmount by remember { mutableFloatStateOf(0f) }

    // Lightly preload holiday data for the selected year
    LaunchedEffect(year) {
        VietnameseHolidays.preloadYear(year)
    }

    // Months grid without year header
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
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
        items(months.size, key = { months[it].toString() }) { index ->
            val yearMonth = months[index]
            MiniMonthView(
                yearMonth = yearMonth,
                isCurrentMonth = yearMonth == currentMonth,
                selectedDate = selectedDate,
                onDayOrMonthSelected = onDayOrMonthSelected,
            )
        }
    }
}

@Composable
private fun MiniMonthView(
    yearMonth: YearMonthDay,
    isCurrentMonth: Boolean,
    selectedDate: LocalDate,
    onDayOrMonthSelected: (YearMonthDay) -> Unit,
) {
    val settings = LocalCalendarSettings.current
    val monthDays = remember(yearMonth) { CalendarUtils.getMonthDays(yearMonth, settings.firstDayOfWeek) }

    // Prewarm lunar cache for this month in background without blocking UI
    LaunchedEffect(yearMonth) {
        // Prewarm current month only; nearby months will be warmed on demand
        LunarDateCache.prewarmMonth(yearMonth)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDayOrMonthSelected(yearMonth) },
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentMonth) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(4.dp)
        ) {
            // Month name
            val settings = LocalCalendarSettings.current
            Text(
                text = DateFormatter.formatMonthYear(
                    LocalContext.current,
                    yearMonth.year,
                    yearMonth.month.ordinal + 1,
                    settings.monthYearFormat,
                    settings.addLeadingZero,
                    useMonthNames = true
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            // Mini weekday headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val context = LocalContext.current
                val weekdayHeaders = CalendarUtils.getWeekdayOrder(settings.firstDayOfWeek)
                    .map { dayOfWeek ->
                        CalendarUtils.getVietnameseDayOfWeek(context, dayOfWeek)
                    }

                weekdayHeaders.forEach { day ->
                    Text(
                        text = day,
                        fontSize = 7.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        color = if (day == context.getString(R.string.sunday_short)) Color.Red else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Mini month grid
            val rows = monthDays.chunked(7)
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    week.forEach { date ->
                        val holiday = HolidayCache.getHoliday(date)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clickable { onDayOrMonthSelected(YearMonthDay(date)) },
                            contentAlignment = Alignment.Center
                        ) {
                            date.let { currentDate ->
                                val isSelected = currentDate == selectedDate
                                val isToday = currentDate == CalendarUtils.getCurrentDate()

                                Box(
                                    modifier = if (isSelected || isToday) {
                                        Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(
                                                if (isToday) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            )
                                    } else Modifier,
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentDate.day.toString(),
                                        fontSize = 10.sp,
                                        color = when {
                                            isToday -> MaterialTheme.colorScheme.onPrimary
                                            currentDate.month != yearMonth.month -> MaterialTheme.colorScheme.onSurface.copy(
                                                alpha = 0.3f
                                            )

                                            holiday != null -> Color(holiday.color.toColorInt())

                                            isSelected -> MaterialTheme.colorScheme.primary
                                            currentDate.dayOfWeek == DayOfWeek.SUNDAY -> Color.Red
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.offset(y = (-2).dp)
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