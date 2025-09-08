package me.lich.viet.utils

import android.util.LruCache
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

object LunarDateCache {
    // Limit cache to 200 dates to reduce memory usage
    private val cache = object : LruCache<LocalDate, LunarDate>(200) {
        override fun sizeOf(key: LocalDate, value: LunarDate): Int {
            // Each entry is counted as 1 regardless of content
            return 1
        }
    }

    fun getLunarDate(date: LocalDate): LunarDate {
        return cache.get(date) ?: run {
            val lunarDate = LunarCalendarConverter.convertSolar2Lunar(
                date.day,
                date.month.number,
                date.year
            )
            cache.put(date, lunarDate)
            lunarDate
        }
    }

    fun prewarmMonth(yearMonth: YearMonthDay) {
        val days = CalendarUtils.getMonthDays(yearMonth)
        days.forEach { date ->
            getLunarDate(date)
        }
    }
    
    /**
     * Clear the cache to free up memory when needed
     */
    fun clearCache() {
        cache.evictAll()
    }
}