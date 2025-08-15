@file:OptIn(kotlin.time.ExperimentalTime::class)

package me.lich.viet.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import me.lich.viet.R
import me.lich.viet.data.Language
import me.lich.viet.data.HolidayInfo
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.DateFormatter
import me.lich.viet.utils.LocaleManager
import me.lich.viet.utils.LunarCalendarConverter
import me.lich.viet.utils.LunarDate
import me.lich.viet.utils.VietnameseHolidays
import me.lich.viet.utils.WidgetFormatHelper
import me.lich.viet.utils.WidgetFormatSettings
import kotlin.time.Clock

class DateWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Get localized context for widget
        val localizedContext = getLocalizedContext(context)
        provideContent {
            DateWidgetContent(localizedContext)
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
fun DateWidgetContent(context: Context) {
    // Force recomposition when theme changes by reading widget state
    val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
    val widgetThemeMode = prefs[THEME_MODE_KEY]
    val themeTimestamp = prefs[THEME_UPDATE_TIMESTAMP_KEY]
    
    // Log current widget state for debugging
    android.util.Log.d("DateWidget", "Widget theme mode from state: $widgetThemeMode, timestamp: $themeTimestamp")
    
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    val lunarDate =
        LunarCalendarConverter.convertSolar2Lunar(today.day, today.month.number, today.year)
    val holiday = VietnameseHolidays.isHoliday(today)
    val size = LocalSize.current
    
    // Get format settings for widget
    val formatSettings = WidgetFormatHelper.getWidgetFormatSettings(context)

    // Enhanced responsive layout with multiple breakpoints
    val widgetSize = when {
        size.width <= 120.dp || size.height <= 120.dp -> WidgetSize.SMALL // 2x1 or 1x2
        size.width <= 180.dp || size.height <= 180.dp -> WidgetSize.MEDIUM // 2x2
        size.width <= 250.dp || size.height <= 250.dp -> WidgetSize.LARGE // 3x3
        else -> WidgetSize.EXTRA_LARGE // 4x4 and above
    }
    
    val paddingValue = when (widgetSize) {
        WidgetSize.SMALL -> 8.dp
        WidgetSize.MEDIUM -> 12.dp
        WidgetSize.LARGE -> 16.dp
        WidgetSize.EXTRA_LARGE -> 20.dp
    }
    
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(getWidgetBackgroundProvider(context))
            .padding(paddingValue)
            .clickable(
                actionRunCallback<OpenAppAction>(
                    parameters = actionParametersOf(
                        ActionParameters.Key<String>(OpenAppAction.DATE_KEY) to today.toString(),
                        ActionParameters.Key<String>(OpenAppAction.ANCHOR_DATE_KEY) to today.toString(),
                        ActionParameters.Key<String>(OpenAppAction.VIEW_TYPE_KEY) to "day"
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when (widgetSize) {
            WidgetSize.SMALL -> DateWidgetSmallLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.MEDIUM -> DateWidgetMediumLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.LARGE -> DateWidgetLargeLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.EXTRA_LARGE -> DateWidgetExtraLargeLayout(context, today, lunarDate, holiday, formatSettings)
        }
    }
}



@Composable
fun DateWidgetSmallLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Minimal layout for very small widgets (2x1, 1x2)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Day number (primary focus)
        Text(
            text = today.day.toString(),
            style = TextStyle(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )
        
        // Month (abbreviated)
        Text(
            text = DateFormatter.formatMonthYear(
                context,
                today.year,
                today.month.number,
                formatSettings.monthYearFormat,
                formatSettings.addLeadingZero,
                useMonthNames = true
            ).split(" ")[0], // Take only month part
            style = TextStyle(
                fontSize = 10.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )
        
        // Lunar day (if space allows)
        if (lunarDate.day != today.day) {
            Text(
                text = "${context.getString(R.string.lunar_calendar_short)}: ${lunarDate.day}",
                style = TextStyle(
                    fontSize = 8.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DateWidgetMediumLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Optimized 2x2 layout
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Day of week (shorter version)
        Text(
            text = CalendarUtils.getDayOfWeekFull(context, today.dayOfWeek).take(3),
            style = TextStyle(
                fontSize = 11.sp,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(2.dp))

        // Solar date - day number
        Text(
            text = today.day.toString(),
            style = TextStyle(
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Month and year (more compact)
        Text(
            text = DateFormatter.formatMonthYear(
                context,
                today.year,
                today.month.number,
                formatSettings.monthYearFormat,
                formatSettings.addLeadingZero,
                useMonthNames = true
            ),
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Lunar date (compact)
        Text(
            text = "${context.getString(R.string.lunar_calendar_short)}: ${lunarDate.day}/${lunarDate.month}",
            style = TextStyle(
                fontSize = 9.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Holiday or Can Chi (priority to holiday)
        if (holiday != null) {
            Text(
                text = holiday.name.take(15) + if (holiday.name.length > 15) "..." else "",
                style = TextStyle(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = getWidgetColorProvider(context, Color.Red, Color.Red),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        } else {
            lunarDate.canChi?.dayCanChi?.let { canChi ->
                Text(
                    text = canChi,
                    style = TextStyle(
                        fontSize = 8.sp,
                        color = getWidgetOnSurfaceVariantProvider(context),
                        textAlign = TextAlign.Center
                    ),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun DateWidgetLargeLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Enhanced 3x3 layout with more information
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Day of week
        Text(
            text = CalendarUtils.getDayOfWeekFull(context, today.dayOfWeek),
            style = TextStyle(
                fontSize = 13.sp,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        // Solar date - day number
        Text(
            text = today.day.toString(),
            style = TextStyle(
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Month and year
        Text(
            text = DateFormatter.formatMonthYear(
                context,
                today.year,
                today.month.number,
                formatSettings.monthYearFormat,
                formatSettings.addLeadingZero,
                useMonthNames = true
            ),
            style = TextStyle(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Lunar date
        Text(
            text = "${context.getString(R.string.lunar_calendar_prefix)}: ${
                DateFormatter.formatLunarDate(
                    context,
                    lunarDate,
                    formatSettings.dayMonthYearFormat,
                    formatSettings.addLeadingZero
                )
            }",
            style = TextStyle(
                fontSize = 11.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Can Chi Day information
        Text(
            text = "${context.getString(R.string.day_can_chi)}: ${lunarDate.canChi?.dayCanChi ?: ""}",
            style = TextStyle(
                fontSize = 10.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Holiday information
        holiday?.let { holidayInfo ->
            Spacer(modifier = GlanceModifier.height(3.dp))
            Text(
                text = holidayInfo.name,
                style = TextStyle(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = getWidgetColorProvider(context, Color.Red, Color.Red),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DateWidgetExtraLargeLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Premium 4x4+ layout with maximum information
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Day of week
        Text(
            text = CalendarUtils.getDayOfWeekFull(context, today.dayOfWeek),
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Solar date - day number (extra large)
        Text(
            text = today.day.toString(),
            style = TextStyle(
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Solar date - month and year
        Text(
            text = DateFormatter.formatMonthYear(
                context,
                today.year,
                today.month.number,
                formatSettings.monthYearFormat,
                formatSettings.addLeadingZero,
                useMonthNames = true
            ),
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        // Lunar date
        Text(
            text = "${context.getString(R.string.lunar_calendar_prefix)}: ${
                DateFormatter.formatLunarDate(
                    context,
                    lunarDate,
                    formatSettings.dayMonthYearFormat,
                    formatSettings.addLeadingZero
                )
            }",
            style = TextStyle(
                fontSize = 14.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        // Can Chi Day information
        Text(
            text = "${context.getString(R.string.day_can_chi)}: ${lunarDate.canChi?.dayCanChi ?: ""}",
            style = TextStyle(
                fontSize = 12.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Zodiac animal
        Text(
            text = "${context.getString(R.string.zodiac_animal)}: ${LunarCalendarConverter.getZodiacAnimal(lunarDate.year)}",
            style = TextStyle(
                fontSize = 12.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Holiday information
        holiday?.let { holidayInfo ->
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = holidayInfo.name,
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = getWidgetColorProvider(context, Color.Red, Color.Red),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }
    }
}


class DateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DateWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        // Handle locale/language changes, time zone changes, widget resizing, and theme changes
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
                    DateWidget().updateAll(context)
                    android.util.Log.d("DateWidget", "Widget updated due to: ${intent.action}")
                } catch (e: Exception) {
                    android.util.Log.e("DateWidget", "Failed to update widget", e)
                }
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: android.appwidget.AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        // With SizeMode.Exact, the super method should handle the recomposition
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
    }
}
