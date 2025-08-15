@file:OptIn(kotlin.time.ExperimentalTime::class)

package me.lich.viet.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import me.lich.viet.R
import me.lich.viet.data.FirstDayOfWeek
import me.lich.viet.data.Language
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.DateFormatter
import me.lich.viet.utils.LocaleManager
import me.lich.viet.utils.WidgetFormatHelper
import kotlin.time.Clock

class WeekWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Get localized context for widget
        val localizedContext = getLocalizedContext(context)
        provideContent {
            WeekWidgetContent(localizedContext)
        }
    }

    private fun getLocalizedContext(context: Context): Context {
        return try {
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            val languageCode =
                prefs.getString("language", Language.VIETNAMESE.code) ?: Language.VIETNAMESE.code
            val language = Language.entries.find { it.code == languageCode } ?: Language.VIETNAMESE
            LocaleManager.setLocale(context, language)
        } catch (e: Exception) {
            e.printStackTrace()
            context // Fallback to original context if locale setting fails
        }
    }
}

@Composable
fun WeekWidgetContent(context: Context) {
    val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
    val anchorDateIso = prefs[ANCHOR_DATE_KEY]
    val anchorDate = anchorDateIso?.let { LocalDate.parse(it) } ?: Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    
    // Force recomposition when theme changes by reading widget state
    val widgetThemeMode = prefs[THEME_MODE_KEY]
    val themeTimestamp = prefs[THEME_UPDATE_TIMESTAMP_KEY]
    
    // Log current widget state for debugging
    android.util.Log.d("WeekWidget", "Widget theme mode from state: $widgetThemeMode, timestamp: $themeTimestamp")

    // Get first day of week setting from SharedPreferences (for widget performance)
    val firstDayOfWeek = try {
        val sharedPrefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val firstDayValue = sharedPrefs.getString("first_day_of_week", FirstDayOfWeek.MONDAY.value)
            ?: FirstDayOfWeek.MONDAY.value
        FirstDayOfWeek.entries.find { it.value == firstDayValue } ?: FirstDayOfWeek.MONDAY
    } catch (e: Exception) {
        e.printStackTrace()
        FirstDayOfWeek.MONDAY // fallback
    }

    val weekDays = CalendarUtils.getWeekDays(anchorDate, firstDayOfWeek)
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    
    // Get format settings for widget
    val formatSettings = WidgetFormatHelper.getWidgetFormatSettings(context)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(getWidgetBackgroundProvider(context))
            .padding(8.dp)
    ) {
        // Header
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = GlanceModifier.size(24.dp)
                    .clickable(actionRunCallback<PrevWeekAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    style = TextStyle(fontSize = 14.sp, color = getWidgetOnBackgroundProvider(context))
                )
            }
            Text(
                text = DateFormatter.formatWeekRange(
                    context,
                    weekDays.first(),
                    weekDays.last(),
                    formatSettings.dayMonthFormat,
                    formatSettings.addLeadingZero,
                    useMonthNames = false
                ),
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    color = getWidgetOnBackgroundProvider(context)
                ),
                modifier = GlanceModifier.defaultWeight().clickable(
                    actionRunCallback<OpenAppAction>(
                        parameters = actionParametersOf(
                            ActionParameters.Key<String>(OpenAppAction.DATE_KEY) to anchorDate.toString(),
                            ActionParameters.Key<String>(OpenAppAction.ANCHOR_DATE_KEY) to anchorDate.toString(),
                            ActionParameters.Key<String>(OpenAppAction.VIEW_TYPE_KEY) to "week"
                        )
                    )
                )
            )
            Box(
                modifier = GlanceModifier.size(24.dp)
                    .clickable(actionRunCallback<NextWeekAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "›",
                    style = TextStyle(fontSize = 14.sp, color = getWidgetOnBackgroundProvider(context))
                )
            }
        }

        // Week days
        Row(modifier = GlanceModifier.fillMaxSize()) {
            weekDays.forEach { date ->
                Box(
                    modifier = GlanceModifier.defaultWeight(),
                    contentAlignment = Alignment.Center
                ) {
                    WidgetDayCell(
                        context = context,
                        date = date,
                        isToday = date == today,
                        isWeekView = true,
                        anchorDate = anchorDate
                    )
                }
            }
        }
    }
}

class PrevWeekAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateWeek(context, glanceId, -1)
    }
}

class NextWeekAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateWeek(context, glanceId, 1)
    }
}

private suspend fun updateWeek(context: Context, glanceId: GlanceId, weekDelta: Int) {
    updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
        val currentAnchorIso = prefs[ANCHOR_DATE_KEY]
        val currentAnchor = currentAnchorIso?.let { LocalDate.parse(it) } ?: Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        val newAnchor = currentAnchor.plus(weekDelta, DateTimeUnit.WEEK)
        prefs.toMutablePreferences().apply {
            this[ANCHOR_DATE_KEY] = newAnchor.toString()
        }
    }
    WeekWidget().update(context, glanceId)
}

class WeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekWidget()

    override fun onReceive(context: Context, intent: android.content.Intent) {
        super.onReceive(context, intent)

        // Handle locale/language/time/timezone changes, widget resizing, and theme changes
        if (intent.action == android.content.Intent.ACTION_LOCALE_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIMEZONE_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIME_CHANGED ||
            intent.action == android.content.Intent.ACTION_CONFIGURATION_CHANGED ||
            intent.action == android.appwidget.AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED ||
            intent.action == "me.lich.viet.THEME_CHANGED"
        ) {
            // For Glance widgets, we need to use coroutine scope to call suspend functions
            CoroutineScope(Dispatchers.Default).launch {
                try {
                    // Update all instances of this widget type using Glance's updateAll method
                    WeekWidget().updateAll(context)
                    Log.d("WeekWidget", "Widget updated due to: ${intent.action}")
                } catch (e: Exception) {
                    Log.e("WeekWidgetReceiver", "Failed to update WeekWidgets", e)
                }
            }
        }
    }
}
