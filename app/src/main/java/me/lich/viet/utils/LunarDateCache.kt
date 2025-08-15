package me.lich.viet.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import java.util.concurrent.ConcurrentHashMap

object LunarDateCache {
    private val cache = ConcurrentHashMap<LocalDate, LunarDate>()

    fun getLunarDate(date: LocalDate): LunarDate {
        return cache.getOrPut(date) {
            LunarCalendarConverter.convertSolar2Lunar(
                date.day,
                date.month.number,
                date.year
            )
        }
    }

    fun prewarmMonth(yearMonth: YearMonthDay) {
        val days = CalendarUtils.getMonthDays(yearMonth)
        days.forEach { date ->
            getLunarDate(date)
        }
    }
}