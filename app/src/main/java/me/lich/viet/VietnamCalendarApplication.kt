package me.lich.viet

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import androidx.work.Configuration
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.lich.viet.data.Language
import me.lich.viet.data.SettingsDataStore
import me.lich.viet.utils.LocaleManager
import me.lich.viet.utils.VietnameseHolidays

class VietnamCalendarApplication : Application(), Configuration.Provider {
    override fun onCreate() {
        super.onCreate()

        // Initialize default language in SharedPreferences if not set
        initializeDefaultLanguage()

        // Initialize locale from saved preference asynchronously
        initializeLocale()

        // Initialize WorkManager for Glance widgets
        WorkManager.initialize(this, workManagerConfiguration)

        // Initialize holiday data loader
        VietnameseHolidays.initialize(this)

        // Update widgets if language might have changed (on app restart)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settingsDataStore = SettingsDataStore(this@VietnamCalendarApplication)
                // Refresh widgets to ensure they use the correct language
                settingsDataStore.refreshWidgetsOnAppStart()
            } catch (e: Exception) {
                e.printStackTrace()
                // Ignore widget update errors
            }
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun attachBaseContext(base: Context) {
        // Get language from SharedPreferences as fallback during app initialization
        val prefs = base.getSharedPreferences("settings", MODE_PRIVATE)
        val languageCode =
            prefs.getString("language", Language.VIETNAMESE.code) ?: Language.VIETNAMESE.code
        val language = Language.entries.find { it.code == languageCode } ?: Language.VIETNAMESE
        val localeContext = LocaleManager.setLocale(base, language)
        super.attachBaseContext(localeContext)
    }

    private fun initializeDefaultLanguage() {
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        if (!prefs.contains("language")) {
            prefs.edit { putString("language", Language.VIETNAMESE.code) }
        }
    }

    private fun initializeLocale() {
        // Initialize locale asynchronously to avoid blocking main thread
        CoroutineScope(Dispatchers.IO).launch {
            val settingsDataStore = SettingsDataStore(this@VietnamCalendarApplication)
            val language = settingsDataStore.language.first()
            LocaleManager.setLocale(this@VietnamCalendarApplication, language)
        }
    }
}