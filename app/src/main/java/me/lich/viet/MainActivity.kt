package me.lich.viet

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

        setContent {
            val settingsDataStore = SettingsDataStore(this)
            val themeMode by settingsDataStore.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
            
            // State variables for widget parameters
            var initialDate by remember { mutableStateOf<LocalDate?>(null) }
            var anchorDate by remember { mutableStateOf<LocalDate?>(null) }
            var initialView by remember { mutableStateOf<CalendarView?>(null) }
            
            // Parse date parameters in background
            remember {
                lifecycleScope.launch(Dispatchers.Default) {
                    val parsedInitialDate = intent.getStringExtra(OpenAppAction.DATE_KEY)?.let {
                        try {
                            LocalDate.parse(it)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    val parsedAnchorDate = intent.getStringExtra(OpenAppAction.ANCHOR_DATE_KEY)?.let {
                        try {
                            LocalDate.parse(it)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    val viewType = intent.getStringExtra(OpenAppAction.VIEW_TYPE_KEY)
                    val parsedInitialView = when (viewType) {
                        "week" -> CalendarView.WEEK
                        "month" -> CalendarView.MONTH
                        else -> null
                    }
                    
                    // Update state on main thread
                    withContext(Dispatchers.Main) {
                        initialDate = parsedInitialDate
                        anchorDate = parsedAnchorDate
                        initialView = parsedInitialView
                    }
                }
            }
            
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