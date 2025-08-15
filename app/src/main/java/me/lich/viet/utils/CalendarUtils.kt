@file:OptIn(kotlin.time.ExperimentalTime::class)

package me.lich.viet.utils

import android.content.Context
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import me.lich.viet.R
import me.lich.viet.data.FirstDayOfWeek
import kotlin.time.Clock

object CalendarUtils {

    fun getWeekDays(date: LocalDate, startWithMonday: Boolean = false): List<LocalDate> {
        return if (startWithMonday) {
            // Find the Monday of the current week
            val daysFromMonday = (date.dayOfWeek.ordinal + 7) % 7
            val startOfWeek = date.minus(DatePeriod(days = daysFromMonday))
            (0..6).map { startOfWeek.plus(DatePeriod(days = it)) }
        } else {
            // Find the Sunday of the current week
            val daysFromSunday =
                if (date.dayOfWeek == DayOfWeek.SUNDAY) 0 else (date.dayOfWeek.ordinal + 1) % 7
            val startOfWeek = date.minus(DatePeriod(days = daysFromSunday))
            (0..6).map { startOfWeek.plus(DatePeriod(days = it)) }
        }
    }

    fun getWeekDays(date: LocalDate, firstDayOfWeek: FirstDayOfWeek): List<LocalDate> {
        return getWeekDays(date, firstDayOfWeek == FirstDayOfWeek.MONDAY)
    }

    fun getMonthDays(yearMonth: YearMonthDay, startWithMonday: Boolean = false): List<LocalDate> {
        val firstDay = LocalDate(yearMonth.year, yearMonth.month, 1)
        val daysInMonth = when (yearMonth.month) {
            Month.JANUARY, Month.MARCH, Month.MAY, Month.JULY, Month.AUGUST, Month.OCTOBER, Month.DECEMBER -> 31
            Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
            Month.FEBRUARY -> if (isLeapYear(yearMonth.year)) 29 else 28
        }
        val lastDay = LocalDate(yearMonth.year, yearMonth.month, daysInMonth)

        val firstDayOfWeek = if (startWithMonday) {
            // Monday = 0, Tuesday = 1, etc., Sunday = 6
            (firstDay.dayOfWeek.ordinal + 7) % 7
        } else {
            // Sunday = 0, Monday = 1, etc.
            if (firstDay.dayOfWeek == DayOfWeek.SUNDAY) 0 else (firstDay.dayOfWeek.ordinal + 1) % 7
        }

        val days = mutableListOf<LocalDate>()

        // Add days from previous month for the beginning of the month
        if (firstDayOfWeek > 0) {
            val previousMonthLastDay = firstDay.minus(DatePeriod(days = 1))
            val startDate = previousMonthLastDay.minus(DatePeriod(days = firstDayOfWeek - 1))
            var currentDate = startDate
            repeat(firstDayOfWeek) {
                days.add(currentDate)
                currentDate = currentDate.plus(DatePeriod(days = 1))
            }
        }

        // Add all days of the month
        var currentDay = firstDay
        while (currentDay <= lastDay) {
            days.add(currentDay)
            currentDay = currentDay.plus(DatePeriod(days = 1))
        }

        // Add days from next month to complete the last week
        var nextMonthDay = lastDay.plus(DatePeriod(days = 1))
        while (days.size % 7 != 0) {
            days.add(nextMonthDay)
            nextMonthDay = nextMonthDay.plus(DatePeriod(days = 1))
        }

        return days
    }

    fun getMonthDays(yearMonth: YearMonthDay, firstDayOfWeek: FirstDayOfWeek): List<LocalDate> {
        return getMonthDays(yearMonth, firstDayOfWeek == FirstDayOfWeek.MONDAY)
    }

    fun getYearMonths(year: Int): List<YearMonthDay> {
        return (1..12).map { YearMonthDay(year, it) }
    }

    private fun isLeapYear(year: Int): Boolean {
        return year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }

    fun getVietnameseDayOfWeek(context: Context, dayOfWeek: DayOfWeek): String {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY -> context.getString(R.string.monday_short)
            DayOfWeek.TUESDAY -> context.getString(R.string.tuesday_short)
            DayOfWeek.WEDNESDAY -> context.getString(R.string.wednesday_short)
            DayOfWeek.THURSDAY -> context.getString(R.string.thursday_short)
            DayOfWeek.FRIDAY -> context.getString(R.string.friday_short)
            DayOfWeek.SATURDAY -> context.getString(R.string.saturday_short)
            DayOfWeek.SUNDAY -> context.getString(R.string.sunday_short)
        }
    }

    fun getDayOfWeekFull(context: Context, dayOfWeek: DayOfWeek): String {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY -> context.getString(R.string.monday)
            DayOfWeek.TUESDAY -> context.getString(R.string.tuesday)
            DayOfWeek.WEDNESDAY -> context.getString(R.string.wednesday)
            DayOfWeek.THURSDAY -> context.getString(R.string.thursday)
            DayOfWeek.FRIDAY -> context.getString(R.string.friday)
            DayOfWeek.SATURDAY -> context.getString(R.string.saturday)
            DayOfWeek.SUNDAY -> context.getString(R.string.sunday)
        }
    }

    fun getMonthName(context: Context, month: Month): String {
        return getMonthName(context, month.ordinal + 1)
    }

    fun getMonthName(context: Context, month: Int): String {
        return when (month) {
            1 -> context.getString(R.string.month_1)
            2 -> context.getString(R.string.month_2)
            3 -> context.getString(R.string.month_3)
            4 -> context.getString(R.string.month_4)
            5 -> context.getString(R.string.month_5)
            6 -> context.getString(R.string.month_6)
            7 -> context.getString(R.string.month_7)
            8 -> context.getString(R.string.month_8)
            9 -> context.getString(R.string.month_9)
            10 -> context.getString(R.string.month_10)
            11 -> context.getString(R.string.month_11)
            12 -> context.getString(R.string.month_12)
            else -> "${context.getString(R.string.month_prefix)} $month"
        }
    }

    fun getMonthNameShort(context: Context, month: Month): String {
        return getMonthNameShort(context, month.ordinal + 1)
    }

    fun getMonthNameShort(context: Context, month: Int): String {
        return when (month) {
            1 -> context.getString(R.string.month_1_short)
            2 -> context.getString(R.string.month_2_short)
            3 -> context.getString(R.string.month_3_short)
            4 -> context.getString(R.string.month_4_short)
            5 -> context.getString(R.string.month_5_short)
            6 -> context.getString(R.string.month_6_short)
            7 -> context.getString(R.string.month_7_short)
            8 -> context.getString(R.string.month_8_short)
            9 -> context.getString(R.string.month_9_short)
            10 -> context.getString(R.string.month_10_short)
            11 -> context.getString(R.string.month_11_short)
            12 -> context.getString(R.string.month_12_short)
            else -> "${context.getString(R.string.short_month_prefix)}$month"
        }
    }

    fun getLunarMonthName(context: Context, month: Int): String {
        return when (month) {
            1 -> context.getString(R.string.lunar_month_1)
            2 -> context.getString(R.string.lunar_month_2)
            3 -> context.getString(R.string.lunar_month_3)
            4 -> context.getString(R.string.lunar_month_4)
            5 -> context.getString(R.string.lunar_month_5)
            6 -> context.getString(R.string.lunar_month_6)
            7 -> context.getString(R.string.lunar_month_7)
            8 -> context.getString(R.string.lunar_month_8)
            9 -> context.getString(R.string.lunar_month_9)
            10 -> context.getString(R.string.lunar_month_10)
            11 -> context.getString(R.string.lunar_month_11)
            12 -> context.getString(R.string.lunar_month_12)
            else -> "$month"
        }
    }

    fun getCurrentDate(): LocalDate {
        return Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Ho_Chi_Minh")).date
    }

    fun getCurrentYearMonth(): YearMonthDay {
        val now = getCurrentDate()
        return YearMonthDay(now.year, now.month)
    }

    /**
     * Gets weekday headers in the correct order based on FirstDayOfWeek setting
     */
    fun getWeekdayHeaders(context: Context, firstDayOfWeek: FirstDayOfWeek): List<String> {
        return if (firstDayOfWeek == FirstDayOfWeek.MONDAY) {
            listOf(
                context.getString(R.string.monday_short),
                context.getString(R.string.tuesday_short),
                context.getString(R.string.wednesday_short),
                context.getString(R.string.thursday_short),
                context.getString(R.string.friday_short),
                context.getString(R.string.saturday_short),
                context.getString(R.string.sunday_short)
            )
        } else {
            listOf(
                context.getString(R.string.sunday_short),
                context.getString(R.string.monday_short),
                context.getString(R.string.tuesday_short),
                context.getString(R.string.wednesday_short),
                context.getString(R.string.thursday_short),
                context.getString(R.string.friday_short),
                context.getString(R.string.saturday_short)
            )
        }
    }

    /**
     * Gets weekday DayOfWeek enum in the correct order based on FirstDayOfWeek setting
     */
    fun getWeekdayOrder(firstDayOfWeek: FirstDayOfWeek): List<DayOfWeek> {
        return if (firstDayOfWeek == FirstDayOfWeek.MONDAY) {
            listOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
            )
        } else {
            listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
            )
        }
    }
}