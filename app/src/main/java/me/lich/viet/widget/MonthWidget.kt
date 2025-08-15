@file:OptIn(kotlin.time.ExperimentalTime::class)

package me.lich.viet.widget

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import me.lich.viet.R
import me.lich.viet.data.FirstDayOfWeek
import me.lich.viet.data.Language
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.DateFormatter
import me.lich.viet.utils.LocaleManager
import me.lich.viet.utils.YearMonthDay
import me.lich.viet.utils.WidgetFormatHelper
import kotlin.time.Clock

class MonthWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Get localized context for widget
        val localizedContext = getLocalizedContext(context)
        provideContent {
            MonthWidgetContent(localizedContext)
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
fun MonthWidgetContent(context: Context) {
    val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
    val anchorDateIso = prefs[ANCHOR_DATE_KEY]
    val anchorDate = anchorDateIso?.let { LocalDate.parse(it) } ?: Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    
    // Force recomposition when theme changes by reading widget state
    val widgetThemeMode = prefs[THEME_MODE_KEY]
    val themeTimestamp = prefs[THEME_UPDATE_TIMESTAMP_KEY]
    
    // Log current widget state for debugging
    android.util.Log.d("MonthWidget", "Widget theme mode from state: $widgetThemeMode, timestamp: $themeTimestamp")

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

    val currentYearMonth = YearMonthDay(anchorDate.year, anchorDate.month)
    val monthDays = CalendarUtils.getMonthDays(currentYearMonth, firstDayOfWeek)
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
                    .clickable(actionRunCallback<PrevMonthAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    style = TextStyle(fontSize = 14.sp, color = getWidgetOnBackgroundProvider(context))
                )
            }
            Text(
                text = DateFormatter.formatMonthYear(
                    context,
                    currentYearMonth.year,
                    currentYearMonth.month.ordinal + 1,
                    formatSettings.monthYearFormat,
                    formatSettings.addLeadingZero,
                    useMonthNames = true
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
                            ActionParameters.Key<String>(OpenAppAction.VIEW_TYPE_KEY) to "month"
                        )
                    )
                )
            )
            Box(
                modifier = GlanceModifier.size(24.dp)
                    .clickable(actionRunCallback<NextMonthAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "›",
                    style = TextStyle(fontSize = 14.sp, color = getWidgetOnBackgroundProvider(context))
                )
            }
        }

        // Weekday headers
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            val weekdayHeaders = CalendarUtils.getWeekdayHeaders(context, firstDayOfWeek)
            weekdayHeaders.forEach { day ->
                val isRedDay = day == context.getString(R.string.sunday_short)
                Text(
                    text = day,
                    style = TextStyle(
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        color = if (isRedDay) getWidgetColorProvider(
                            context,
                            Color.Red,
                            Color.Red
                        ) else getWidgetOnBackgroundProvider(context)
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(4.dp))

        // Month grid
        val weeks = monthDays.chunked(7)
        Column(modifier = GlanceModifier.fillMaxSize()) {
            weeks.forEach { week ->
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    week.forEach { date ->
                        Box(
                            modifier = GlanceModifier.defaultWeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            WidgetDayCell(
                                context = context,
                                date = date,
                                isToday = (date == today),
                                isInMonth = (date.month == currentYearMonth.month),
                                anchorDate = anchorDate
                            )
                        }
                    }
                }
            }
        }
    }
}

class PrevMonthAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateMonth(context, glanceId, -1)
    }
}

class NextMonthAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateMonth(context, glanceId, 1)
    }
}

private suspend fun updateMonth(context: Context, glanceId: GlanceId, monthDelta: Int) {
    updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
        val currentAnchorIso = prefs[ANCHOR_DATE_KEY]
        val currentAnchor = currentAnchorIso?.let { LocalDate.parse(it) } ?: Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault()).date
        val newAnchor = currentAnchor.plus(monthDelta, DateTimeUnit.MONTH)
        prefs.toMutablePreferences().apply {
            this[ANCHOR_DATE_KEY] = newAnchor.toString()
        }
    }
    MonthWidget().update(context, glanceId)
}

class MonthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        // Handle locale/language/time/timezone changes, widget resizing, and theme changes
        if (intent.action == Intent.ACTION_LOCALE_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_CONFIGURATION_CHANGED ||
            intent.action == android.appwidget.AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED ||
            intent.action == "me.lich.viet.THEME_CHANGED"
        ) {
            // For Glance widgets, we need to use coroutine scope to call suspend functions
            CoroutineScope(Dispatchers.Default).launch {
                try {
                    // Update all instances of this widget type using Glance's updateAll method
                    MonthWidget().updateAll(context)
                    Log.d("MonthWidget", "Widget updated due to: ${intent.action}")
                } catch (e: Exception) {
                    Log.e("MonthWidgetReceiver", "Failed to update MonthWidgets", e)
                }
            }
        }
    }
}
