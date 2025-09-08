@file:OptIn(kotlin.time.ExperimentalTime::class)

package me.lich.viet.utils

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.lich.viet.data.HolidayDataLoader
import me.lich.viet.data.HolidayInfo
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Clock

object VietnameseHolidays {
    private var dataLoader: HolidayDataLoader? = null
    private val preloadedByYear = ConcurrentHashMap<Int, List<HolidayInfo>>()
    private val preloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initialize(context: Context) {
        dataLoader = HolidayDataLoader.getInstance(context)
        // Warm up current and adjacent years in background so UI can use sync paths
        val currentYear =
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.year
        preloadYear(currentYear)
        
        // Preload adjacent years for better navigation performance
        preloadScope.launch {
            dataLoader?.preloadAdjacentYears(currentYear)
        }
    }

    fun preloadYear(year: Int) {
        val loader = dataLoader ?: return
        preloadScope.launch {
            runCatching {
                preloadedByYear[year] = loader.getHolidaysForYear(year)
            }
        }
    }

    fun getAllHolidays(year: Int): List<HolidayInfo> {
        // Use preloaded data when available, otherwise return empty list
        preloadedByYear[year]?.let { return it }
        // Return empty list instead of hardcoded data
        return emptyList()
    }

    fun isHoliday(date: LocalDate): HolidayInfo? {
        // Use preloaded data only - no hardcoded fallback
        val holidays = getAllHolidays(date.year)
        return holidays.find { it.date == date && it.isActive(date) }
    }
    
    /**
     * Get all active holidays for a specific date
     * @param date The date to check for holidays
     * @return List of active holidays for the given date
     */
    fun getActiveHolidays(date: LocalDate): List<HolidayInfo> {
        val holidays = getAllHolidays(date.year)
        return holidays.filter { it.date == date && it.isActive(date) }
    }
}