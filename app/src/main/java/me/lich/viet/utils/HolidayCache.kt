package me.lich.viet.utils

import kotlinx.datetime.LocalDate
import me.lich.viet.data.HolidayInfo
import java.util.concurrent.ConcurrentHashMap

object HolidayCache {
    private val holidayMap = ConcurrentHashMap<Int, Map<LocalDate, HolidayInfo>>()
    private val yearHolidays = ConcurrentHashMap<Int, List<HolidayInfo>>()

    fun getHoliday(date: LocalDate): HolidayInfo? {
        val yearMap = holidayMap.getOrPut(date.year) {
            val holidays = VietnameseHolidays.getAllHolidays(date.year)
            yearHolidays[date.year] = holidays
            holidays.associateBy { it.date }
        }
        return yearMap[date]
    }
}