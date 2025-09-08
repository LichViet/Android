package me.lich.viet.data

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import me.lich.viet.data.models.HolidayFile
import me.lich.viet.data.models.getLocalizedDescription
import me.lich.viet.data.models.getLocalizedName
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.LunarCalendarConverter
import java.io.File


data class HolidayInfo(
    val name: String,
    val date: LocalDate,
    val isLunar: Boolean = false,
    val description: String = "",
    val color: String = "#FF0000",
    val startDate: LocalDate? = null
) {
    /**
     * Check if this holiday is currently active based on its startDate
     * @return true if the holiday has no startDate or if the current date is on or after the startDate
     */
    fun isActive(currentDate: LocalDate = CalendarUtils.getCurrentDate()): Boolean {
        return startDate?.let { currentDate >= it } ?: true
    }
}

class HolidayDataLoader(private val context: Context) {

    companion object {
        private const val ASSETS_HOLIDAY_FILE = "holidays/holidays.json"
        private const val LOCAL_HOLIDAY_FILE = "holidays.json"

        @Volatile
        private var instance: HolidayDataLoader? = null

        fun getInstance(context: Context): HolidayDataLoader {
            return instance ?: synchronized(this) {
                instance ?: HolidayDataLoader(context.applicationContext).also { instance = it }
            }
        }
    }

    private val settingsDataStore = SettingsDataStore(context)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // Limit cache to 10 years to reduce memory usage
    private val holidayCache = object : LruCache<Int, List<HolidayInfo>>(10) {
        override fun sizeOf(key: Int, value: List<HolidayInfo>): Int {
            // Each entry is counted as 1 regardless of list size
            return 1
        }
    }
    private var holidayData: HolidayFile? = null
    private val loadMutex = Any()

    suspend fun getHolidaysForYear(year: Int): List<HolidayInfo> {
        return holidayCache.get(year) ?: run {
            val holidays = loadHolidaysForYear(year)
            holidayCache.put(year, holidays)
            holidays
        }
    }
    
    /**
     * Preload holidays for the current year and adjacent years to improve navigation performance
     */
    suspend fun preloadAdjacentYears(currentYear: Int) {
        // Preload current year and 2 years on each side
        for (year in (currentYear - 2)..(currentYear + 2)) {
            if (holidayCache.get(year) == null) {
                withContext(Dispatchers.IO) {
                    try {
                        val holidays = loadHolidaysForYear(year)
                        holidayCache.put(year, holidays)
                    } catch (e: Exception) {
                        // Ignore errors during preloading
                    }
                }
            }
        }
    }

    private suspend fun loadHolidaysForYear(year: Int): List<HolidayInfo> =
        withContext(Dispatchers.IO) {
            ensureDataLoaded()

            // Get current language setting
            val currentLanguage = settingsDataStore.language.first()

            val holidays = mutableListOf<HolidayInfo>()
            holidayData?.let { data ->
                // Add solar holidays
                data.holidays.solar.forEach { solarHoliday ->
                    val startDate = solarHoliday.startDate?.let {
                        try {
                            LocalDate.parse(it)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    
                    holidays.add(
                        HolidayInfo(
                            name = solarHoliday.getLocalizedName(currentLanguage),
                            date = LocalDate(year, solarHoliday.month, solarHoliday.day),
                            isLunar = false,
                            description = solarHoliday.getLocalizedDescription(currentLanguage),
                            color = solarHoliday.color,
                            startDate = startDate
                        )
                    )
                }

                // Add lunar holidays
                data.holidays.lunar.forEach { lunarHoliday ->
                    val lunarDate = LunarCalendarConverter.convertLunar2Solar(
                        lunarHoliday.day,
                        lunarHoliday.month,
                        year,
                        false
                    )

                    val startDate = lunarHoliday.startDate?.let {
                        try {
                            LocalDate.parse(it)
                        } catch (e: Exception) {
                            null
                        }
                    }

                    holidays.add(
                        HolidayInfo(
                            name = lunarHoliday.getLocalizedName(currentLanguage),
                            date = LocalDate(lunarDate.third, lunarDate.second, lunarDate.first),
                            isLunar = true,
                            description = lunarHoliday.getLocalizedDescription(currentLanguage),
                            color = lunarHoliday.color,
                            startDate = startDate
                        )
                    )
                }
            }

            holidays.sortedBy { it.date }
        }

    private fun ensureDataLoaded() {
        if (holidayData == null) {
            // Double-checked locking around load to avoid duplicated work
            synchronized(loadMutex) {
                if (holidayData == null) {
                    runCatching { runBlockingLoad() }
                        .onFailure {
                            // Attempt fallback asset load if local is corrupted
                            runCatching { loadFromAssets() }
                                .getOrElse { error -> throw error }
                        }
                }
            }
        }
    }

    private fun runBlockingLoad() {
        // Try local primary, then backup, then assets
        val localFile = File(context.filesDir, LOCAL_HOLIDAY_FILE)

        // 1) Load from local file if exists and valid
        if (localFile.exists()) {
            runCatching {
                val content = localFile.readText()
                holidayData = json.decodeFromString(HolidayFile.serializer(), content)
                return
            }.onFailure {
                // continue to backup
            }
        }

        // 2) Fallback to assets (always exists in app bundle)
        loadFromAssets()
    }

    private fun loadFromAssets() {
        val content =
            context.assets.open(ASSETS_HOLIDAY_FILE).bufferedReader().use { it.readText() }
        holidayData = json.decodeFromString(HolidayFile.serializer(), content)
    }

    fun clearLanguageCache() {
        // Clear only the holiday cache so data gets reloaded with new language
        // Keep the raw holiday data since it doesn't need to be reloaded
        holidayCache.evictAll()
    }
}