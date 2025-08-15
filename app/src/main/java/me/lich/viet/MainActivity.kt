package me.lich.viet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.LocalDate
import me.lich.viet.base.BaseActivity
import me.lich.viet.data.SettingsDataStore
import me.lich.viet.data.ThemeMode
import me.lich.viet.navigation.CalendarNavigation
import me.lich.viet.ui.CalendarSettingsProvider
import me.lich.viet.ui.theme.VietNamCalendarTheme
import me.lich.viet.viewmodel.CalendarView
import me.lich.viet.widget.OpenAppAction

class MainActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Extract widget launch parameters if any
        val initialDate = intent.getStringExtra(OpenAppAction.DATE_KEY)?.let {
            try {
                LocalDate.parse(it)
            } catch (_: Exception) {
                null
            }
        }
        val anchorDate = intent.getStringExtra(OpenAppAction.ANCHOR_DATE_KEY)?.let {
            try {
                LocalDate.parse(it)
            } catch (_: Exception) {
                null
            }
        }
        val viewType = intent.getStringExtra(OpenAppAction.VIEW_TYPE_KEY)
        val initialView = when (viewType) {
            "week" -> CalendarView.WEEK
            "month" -> CalendarView.MONTH
            else -> null
        }

        setContent {
            val settingsDataStore = SettingsDataStore(this)
            val themeMode by settingsDataStore.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
            
            VietNamCalendarTheme(themeMode = themeMode) {
                CalendarSettingsProvider {
                    CalendarNavigation(
                        initialDate = initialDate ?: anchorDate,
                        initialView = initialView
                    )
                }
            }
        }
    }
}