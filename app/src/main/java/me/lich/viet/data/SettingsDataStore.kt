package me.lich.viet.data

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import me.lich.viet.R
import me.lich.viet.widget.DateWidget
import me.lich.viet.widget.MonthWidget
import me.lich.viet.widget.WeekWidget

enum class Language(val code: String, val displayName: String, val nativeName: String) {
    VIETNAMESE("vi", "Vietnamese", "Tiếng Việt")
}

enum class FirstDayOfWeek(val value: String, val displayNameResId: Int) {
    MONDAY("monday", R.string.monday),
    SUNDAY("sunday", R.string.sunday)
}

enum class MonthYearFormat(val value: String) {
    MONTH_YEAR("month_year"),
    YEAR_MONTH("year_month"),
    SHORT_MONTH_YEAR("short_month_year"),
    SHORT_YEAR_MONTH("short_year_month");

    fun getDisplayName(addLeadingZero: Boolean): String {
        val month = if (addLeadingZero) "07" else "7"
        return when (this) {
            MONTH_YEAR -> "Tháng $month 2025"
            YEAR_MONTH -> "2025 Tháng $month"
            SHORT_MONTH_YEAR -> "$month/2025"
            SHORT_YEAR_MONTH -> "2025/$month"
        }
    }
}

enum class DayMonthYearFormat(val value: String) {
    DMY_SLASH("dmy_slash"),
    DMY_DASH("dmy_dash"),
    DMY_DOT("dmy_dot"),
    DMY_FULL("dmy_full"),
    YMD_DASH("ymd_dash");

    fun getDisplayName(addLeadingZero: Boolean): String {
        val day = if (addLeadingZero) "05" else "5"
        val month = if (addLeadingZero) "07" else "7"
        return when (this) {
            DMY_SLASH -> "$day/$month/2025"
            DMY_DASH -> "$day-$month-2025"
            DMY_DOT -> "$day.$month.2025"
            DMY_FULL -> "$day tháng $month năm 2025"
            YMD_DASH -> "2025-$month-$day"
        }
    }
}

enum class DayMonthFormat(val value: String) {
    DM_SLASH("dm_slash"),
    DM_DASH("dm_dash"),
    DM_DOT("dm_dot"),
    DM_FULL("dm_full"),
    DM_SHORT("dm_short");

    fun getDisplayName(addLeadingZero: Boolean): String {
        val day = if (addLeadingZero) "05" else "5"
        val month = if (addLeadingZero) "07" else "7"
        return when (this) {
            DM_SLASH -> "$day/$month"
            DM_DASH -> "$day-$month"
            DM_DOT -> "$day.$month"
            DM_FULL -> "$day tháng $month"
            DM_SHORT -> "$day Th$month"
        }
    }
}

enum class ThemeMode(val value: String, val displayNameResId: Int) {
    LIGHT("light", R.string.theme_light),
    DARK("dark", R.string.theme_dark),
    SYSTEM("system", R.string.theme_system)
}

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        const val ACTION_THEME_CHANGED = "me.lich.viet.THEME_CHANGED"
        
        private val LANGUAGE = stringPreferencesKey("language")
        private val FIRST_DAY_OF_WEEK = stringPreferencesKey("first_day_of_week")
        private val MONTH_YEAR_FORMAT = stringPreferencesKey("month_year_format")
        private val DAY_MONTH_YEAR_FORMAT = stringPreferencesKey("day_month_year_format")
        private val DAY_MONTH_FORMAT = stringPreferencesKey("day_month_format")
        private val ADD_LEADING_ZERO = booleanPreferencesKey("add_leading_zero")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val language: Flow<Language> = context.settingsDataStore.data
        .map { preferences ->
            val code = preferences[LANGUAGE] ?: run {
                // Migrate from SharedPreferences if DataStore is empty
                val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                prefs.getString("language", Language.VIETNAMESE.code) ?: Language.VIETNAMESE.code
            }
            Language.entries.find { it.code == code } ?: Language.VIETNAMESE
        }

    val firstDayOfWeek: Flow<FirstDayOfWeek> = context.settingsDataStore.data
        .map { preferences ->
            val value = preferences[FIRST_DAY_OF_WEEK] ?: run {
                // Migrate from SharedPreferences if DataStore is empty
                val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                prefs.getString("first_day_of_week", FirstDayOfWeek.MONDAY.value) ?: FirstDayOfWeek.MONDAY.value
            }
            val firstDayOfWeek = FirstDayOfWeek.entries.find { it.value == value } ?: FirstDayOfWeek.MONDAY
            
            // Ensure SharedPreferences is synced for widget access
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            if (prefs.getString("first_day_of_week", null) != firstDayOfWeek.value) {
                prefs.edit().putString("first_day_of_week", firstDayOfWeek.value).apply()
            }
            
            firstDayOfWeek
        }

    val monthYearFormat: Flow<MonthYearFormat> = context.settingsDataStore.data
        .map { preferences ->
            val value = preferences[MONTH_YEAR_FORMAT] ?: MonthYearFormat.MONTH_YEAR.value
            MonthYearFormat.entries.find { it.value == value } ?: MonthYearFormat.MONTH_YEAR
        }

    val dayMonthYearFormat: Flow<DayMonthYearFormat> = context.settingsDataStore.data
        .map { preferences ->
            val value = preferences[DAY_MONTH_YEAR_FORMAT] ?: DayMonthYearFormat.DMY_SLASH.value
            DayMonthYearFormat.entries.find { it.value == value } ?: DayMonthYearFormat.DMY_SLASH
        }

    val dayMonthFormat: Flow<DayMonthFormat> = context.settingsDataStore.data
        .map { preferences ->
            val value = preferences[DAY_MONTH_FORMAT] ?: DayMonthFormat.DM_SLASH.value
            DayMonthFormat.entries.find { it.value == value } ?: DayMonthFormat.DM_SLASH
        }

    val addLeadingZero: Flow<Boolean> = context.settingsDataStore.data
        .map { preferences ->
            preferences[ADD_LEADING_ZERO] ?: true
        }

    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data
        .map { preferences ->
            val value = preferences[THEME_MODE] ?: run {
                // Migrate from SharedPreferences if DataStore is empty
                val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                prefs.getString("theme_mode", ThemeMode.SYSTEM.value) ?: ThemeMode.SYSTEM.value
            }
            val themeMode = ThemeMode.entries.find { it.value == value } ?: ThemeMode.SYSTEM
            
            // Ensure SharedPreferences is synced for widget access
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            if (prefs.getString("theme_mode", null) != themeMode.value) {
                prefs.edit().putString("theme_mode", themeMode.value).apply()
            }
            
            themeMode
        }

    suspend fun setLanguage(language: Language) {
        // Only update if value has changed
        val currentLanguage = this.language.first()
        if (currentLanguage == language) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[LANGUAGE] = language.code
        }
        // Also save to SharedPreferences for app initialization - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("language", null) != language.code) {
            prefs.edit().putString("language", language.code).apply()
        }

        // Clear holiday cache to reload with new language
        HolidayDataLoader.getInstance(context).clearLanguageCache()

        // Refresh all widgets to update their language
        refreshAllWidgets()
    }

    private suspend fun refreshAllWidgets() {
        // Update widgets synchronously to ensure they complete before continuing
        kotlinx.coroutines.withContext(Dispatchers.IO) {
            try {
                Log.d("SettingsDataStore", "Updating date widgets...")
                DateWidget().updateAll(context)
                Log.d("SettingsDataStore", "Date widgets updated successfully")
            } catch (e: Exception) {
                // Log error but continue
                Log.w("SettingsDataStore", "Failed to update date widgets", e)
            }

            try {
                Log.d("SettingsDataStore", "Updating month widgets...")
                MonthWidget().updateAll(context)
                Log.d("SettingsDataStore", "Month widgets updated successfully")
            } catch (e: Exception) {
                // Log error but continue
                Log.w("SettingsDataStore", "Failed to update month widgets", e)
            }

            try {
                Log.d("SettingsDataStore", "Updating week widgets...")
                WeekWidget().updateAll(context)
                Log.d("SettingsDataStore", "Week widgets updated successfully")
            } catch (e: Exception) {
                // Log error but continue
                Log.w("SettingsDataStore", "Failed to update week widgets", e)
            }
        }
    }

    suspend fun refreshWidgetsOnAppStart() {
        // Refresh widgets on app start to ensure they use the current language
        refreshAllWidgets()
    }

    suspend fun setFirstDayOfWeek(firstDayOfWeek: FirstDayOfWeek) {
        // Only update if value has changed
        val currentFirstDay = this.firstDayOfWeek.first()
        if (currentFirstDay == firstDayOfWeek) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[FIRST_DAY_OF_WEEK] = firstDayOfWeek.value
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("first_day_of_week", null) != firstDayOfWeek.value) {
            prefs.edit().putString("first_day_of_week", firstDayOfWeek.value).apply()
        }

        // Refresh widgets when first day of week changes
        refreshAllWidgets()
    }

    suspend fun setMonthYearFormat(format: MonthYearFormat) {
        // Only update if value has changed
        val currentFormat = this.monthYearFormat.first()
        if (currentFormat == format) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[MONTH_YEAR_FORMAT] = format.value
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("month_year_format", null) != format.value) {
            prefs.edit().putString("month_year_format", format.value).apply()
        }
        
        // Refresh widgets when format changes
        refreshAllWidgets()
    }

    suspend fun setDayMonthYearFormat(format: DayMonthYearFormat) {
        // Only update if value has changed
        val currentFormat = this.dayMonthYearFormat.first()
        if (currentFormat == format) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[DAY_MONTH_YEAR_FORMAT] = format.value
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("day_month_year_format", null) != format.value) {
            prefs.edit().putString("day_month_year_format", format.value).apply()
        }
        
        // Refresh widgets when format changes
        refreshAllWidgets()
    }

    suspend fun setDayMonthFormat(format: DayMonthFormat) {
        // Only update if value has changed
        val currentFormat = this.dayMonthFormat.first()
        if (currentFormat == format) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[DAY_MONTH_FORMAT] = format.value
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("day_month_format", null) != format.value) {
            prefs.edit().putString("day_month_format", format.value).apply()
        }
        
        // Refresh widgets when format changes
        refreshAllWidgets()
    }

    suspend fun setAddLeadingZero(addLeadingZero: Boolean) {
        // Only update if value has changed
        val currentSetting = this.addLeadingZero.first()
        if (currentSetting == addLeadingZero) return
        
        context.settingsDataStore.edit { preferences ->
            preferences[ADD_LEADING_ZERO] = addLeadingZero
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getBoolean("add_leading_zero", true) != addLeadingZero) {
            prefs.edit().putBoolean("add_leading_zero", addLeadingZero).apply()
        }
        
        // Refresh widgets when format changes
        refreshAllWidgets()
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        // Only update if value has changed
        val currentTheme = this.themeMode.first()
        if (currentTheme == themeMode) return
        
        Log.d("SettingsDataStore", "Setting theme mode to: ${themeMode.value}")
        
        context.settingsDataStore.edit { preferences ->
            preferences[THEME_MODE] = themeMode.value
        }

        // Also save to SharedPreferences for widget access - only if needed
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getString("theme_mode", null) != themeMode.value) {
            prefs.edit().putString("theme_mode", themeMode.value).apply()
            Log.d("SettingsDataStore", "SharedPreferences updated with new theme mode")
        }

        // Send broadcast to notify widgets of theme change
        val intent = Intent(ACTION_THEME_CHANGED)
        intent.putExtra("theme_mode", themeMode.value)
        context.sendBroadcast(intent)
        Log.d("SettingsDataStore", "Sent theme change broadcast")

        // Refresh widgets
        refreshAllWidgets()
    }
}