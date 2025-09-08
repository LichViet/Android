package me.lich.viet.utils

import android.util.LruCache
import kotlinx.datetime.LocalDate
import me.lich.viet.data.HolidayInfo

object HolidayCache {
    // Limit cache to 20 years to reduce memory usage
    private val holidayMap = object : LruCache<Int, Map<LocalDate, HolidayInfo>>(20) {
        override fun sizeOf(key: Int, value: Map<LocalDate, HolidayInfo>): Int {
            // Each entry is counted as 1 regardless of map size
            return 1
        }
    }
    
    private val yearHolidays = object : LruCache<Int, List<HolidayInfo>>(20) {
        override fun sizeOf(key: Int, value: List<HolidayInfo>): Int {
            // Each entry is counted as 1 regardless of list size
            return 1
        }
    }

    fun getHoliday(date: LocalDate): HolidayInfo? {
        val yearMap = holidayMap.get(date.year) ?: run {
            val holidays = VietnameseHolidays.getAllHolidays(date.year)
            yearHolidays.put(date.year, holidays)
            val map = holidays.associateBy { it.date }
            holidayMap.put(date.year, map)
            map
        }
        return yearMap[date]?.takeIf { it.isActive(date) }
    }
    
    /**
     * Clear the cache to free up memory when needed
     */
    fun clearCache() {
        holidayMap.evictAll()
        yearHolidays.evictAll()
    }
}