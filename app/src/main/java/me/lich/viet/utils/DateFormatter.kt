package me.lich.viet.utils

import android.content.Context
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import me.lich.viet.R
import me.lich.viet.data.DayMonthFormat
import me.lich.viet.data.DayMonthYearFormat
import me.lich.viet.data.MonthYearFormat

object DateFormatter {

    fun formatMonthYear(
        context: Context,
        year: Int,
        month: Int,
        format: MonthYearFormat,
        addLeadingZero: Boolean = true,
        useMonthNames: Boolean = true
    ): String {
        val monthStr = if (useMonthNames) {
            when (format) {
                MonthYearFormat.SHORT_MONTH_YEAR, MonthYearFormat.SHORT_YEAR_MONTH ->
                    CalendarUtils.getMonthNameShort(context, month)

                else -> CalendarUtils.getMonthName(context, month)
            }
        } else {
            if (addLeadingZero) month.toString().padStart(2, '0') else month.toString()
        }

        return when (format) {
            MonthYearFormat.MONTH_YEAR -> if (useMonthNames) "$monthStr $year" else "${
                context.getString(
                    R.string.month_prefix
                )
            } $monthStr $year"

            MonthYearFormat.YEAR_MONTH -> if (useMonthNames) "$year $monthStr" else "$year ${
                context.getString(
                    R.string.month_prefix
                )
            } $monthStr"

            MonthYearFormat.SHORT_MONTH_YEAR -> "$monthStr/$year"
            MonthYearFormat.SHORT_YEAR_MONTH -> "$year/$monthStr"
        }
    }

    fun formatDayMonthYear(
        context: Context,
        date: LocalDate,
        format: DayMonthYearFormat,
        addLeadingZero: Boolean = true,
        useMonthNames: Boolean = false
    ): String {
        val day = if (addLeadingZero) date.day.toString()
            .padStart(2, '0') else date.day.toString()
        val month = if (useMonthNames) {
            when (format) {
                DayMonthYearFormat.DMY_FULL -> CalendarUtils.getMonthName(
                    context,
                    date.month.number
                )

                else -> if (addLeadingZero) date.month.number.toString()
                    .padStart(2, '0') else date.month.number.toString()
            }
        } else {
            if (addLeadingZero) date.month.number.toString()
                .padStart(2, '0') else date.month.number.toString()
        }
        val year = date.year

        return when (format) {
            DayMonthYearFormat.DMY_SLASH -> "$day/$month/$year"
            DayMonthYearFormat.DMY_DASH -> "$day-$month-$year"
            DayMonthYearFormat.DMY_DOT -> "$day.$month.$year"
            DayMonthYearFormat.DMY_FULL -> if (useMonthNames) {
                "$day ${context.getString(R.string.day_prefix)} $month ${context.getString(R.string.year_prefix)} $year"
            } else {
                "$day ${context.getString(R.string.day_prefix)} $month ${context.getString(R.string.year_prefix)} $year"
            }

            DayMonthYearFormat.YMD_DASH -> "$year-$month-$day"
        }
    }

    fun formatDayMonth(
        context: Context,
        date: LocalDate,
        format: DayMonthFormat,
        addLeadingZero: Boolean = true,
        useMonthNames: Boolean = false
    ): String {
        val day = if (addLeadingZero) date.day.toString()
            .padStart(2, '0') else date.day.toString()
        val month = if (useMonthNames) {
            when (format) {
                DayMonthFormat.DM_FULL -> CalendarUtils.getMonthName(context, date.month.number)
                DayMonthFormat.DM_SHORT -> CalendarUtils.getMonthNameShort(
                    context,
                    date.month.number
                )

                else -> if (addLeadingZero) date.month.number.toString()
                    .padStart(2, '0') else date.month.number.toString()
            }
        } else {
            if (addLeadingZero) date.month.number.toString()
                .padStart(2, '0') else date.month.number.toString()
        }

        return when (format) {
            DayMonthFormat.DM_SLASH -> "$day/$month"
            DayMonthFormat.DM_DASH -> "$day-$month"
            DayMonthFormat.DM_DOT -> "$day.$month"
            DayMonthFormat.DM_FULL -> if (useMonthNames) {
                "$day $month"
            } else {
                "$day ${context.getString(R.string.day_prefix)} $month"
            }

            DayMonthFormat.DM_SHORT -> if (useMonthNames) {
                "$day $month"
            } else {
                "$day ${context.getString(R.string.short_month_prefix)}$month"
            }
        }
    }

    fun formatWeekRange(
        context: Context,
        weekStart: LocalDate,
        weekEnd: LocalDate,
        format: DayMonthFormat,
        addLeadingZero: Boolean = true,
        useMonthNames: Boolean = false
    ): String {
        val start = formatDayMonth(context, weekStart, format, addLeadingZero, useMonthNames)
        val end = formatDayMonth(context, weekEnd, format, addLeadingZero, useMonthNames)
        return "$start - $end"
    }

    fun formatLunarDate(
        context: Context,
        lunarDate: LunarDate,
        format: DayMonthYearFormat,
        addLeadingZero: Boolean = true
    ): String {
        val day = if (addLeadingZero) lunarDate.day.toString()
            .padStart(2, '0') else lunarDate.day.toString()
        val month = if (addLeadingZero) lunarDate.month.toString()
            .padStart(2, '0') else lunarDate.month.toString()
        val year = lunarDate.year

        return when (format) {
            DayMonthYearFormat.DMY_SLASH -> "$day/$month/$year"
            DayMonthYearFormat.DMY_DASH -> "$day-$month-$year"
            DayMonthYearFormat.DMY_DOT -> "$day.$month.$year"
            DayMonthYearFormat.DMY_FULL -> {
                val monthPrefix =
                    if (lunarDate.isLeapMonth) context.getString(R.string.leap_month_prefix) else context.getString(
                        R.string.day_prefix
                    )
                "$day $monthPrefix $month ${context.getString(R.string.year_prefix)} $year"
            }

            DayMonthYearFormat.YMD_DASH -> "$year-$month-$day"
        }
    }
}