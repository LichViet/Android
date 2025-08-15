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

class LunarDateWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Get localized context for widget
        val localizedContext = getLocalizedContext(context)
        provideContent {
            LunarDateWidgetContent(localizedContext)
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
fun LunarDateWidgetContent(context: Context) {
    // Force recomposition when theme changes by reading widget state
    val prefs = currentState<androidx.datastore.preferences.core.Preferences>()
    val widgetThemeMode = prefs[THEME_MODE_KEY]
    val themeTimestamp = prefs[THEME_UPDATE_TIMESTAMP_KEY]
    
    // Log current widget state for debugging
    Log.d("LunarDateWidget", "Widget theme mode from state: $widgetThemeMode, timestamp: $themeTimestamp")
    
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
            WidgetSize.SMALL -> LunarDateWidgetSmallLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.MEDIUM -> LunarDateWidgetMediumLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.LARGE -> LunarDateWidgetLargeLayout(context, today, lunarDate, holiday, formatSettings)
            WidgetSize.EXTRA_LARGE -> LunarDateWidgetExtraLargeLayout(context, today, lunarDate, holiday, formatSettings)
        }
    }
}

@Composable
fun LunarDateWidgetSmallLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Minimal layout for very small widgets (2x1, 1x2) - Focus on lunar date
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // ÂL: [năm số âm lịch]
        Text(
            text = "${context.getString(R.string.lunar_calendar_short)}: ${lunarDate.year}",
            style = TextStyle(
                fontSize = 9.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // [Ngày âm lịch] - Lunar day number (primary focus)
        Text(
            text = lunarDate.day.toString(),
            style = TextStyle(
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )
        
        // Th [tháng âm lịch] [(nhuận nếu là tháng nhuận)]
        Text(
            text = "${context.getString(R.string.short_month_prefix)} ${CalendarUtils.getLunarMonthName(context, lunarDate.month)}${
                if (lunarDate.isLeapMonth) " ${context.getString(R.string.leap_short_prefix)}" else ""
            }",
            style = TextStyle(
                fontSize = 10.sp,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )
        
        // [năm chữ âm lịch] - Can Chi year
        lunarDate.canChi?.yearCanChi?.let { yearCanChi ->
            Text(
                text = yearCanChi,
                style = TextStyle(
                    fontSize = 8.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }
        
        // DL: [Thứ - T2 T3] [tháng-ngày[hiển thị năm nếu năm khác với năm âm lịch]]
        val solarYearDisplay = if (today.year != lunarDate.year) "/${today.year}" else ""
        Text(
            text = "${context.getString(R.string.solar_calendar_short)}: ${CalendarUtils.getVietnameseDayOfWeek(context, today.dayOfWeek)} ${today.day}/${today.month.number}$solarYearDisplay",
            style = TextStyle(
                fontSize = 8.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )
    }
}

@Composable
fun LunarDateWidgetMediumLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Enhanced 2x2 layout for lunar calendar with more Can Chi information
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Lunar calendar year label
        Text(
            text = "${context.getString(R.string.lunar_calendar_short)} ${lunarDate.year}",
            style = TextStyle(
                fontSize = 9.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(1.dp))

        // Lunar date - day number
        Text(
            text = lunarDate.day.toString(),
            style = TextStyle(
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Lunar month (compact)
        Text(
            text = "${context.getString(R.string.short_month_prefix)} ${CalendarUtils.getLunarMonthName(context, lunarDate.month)}${
                if (lunarDate.isLeapMonth) " ${context.getString(R.string.leap_short_prefix)}" else ""
            }",
            style = TextStyle(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnBackgroundProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Can Chi year information
        lunarDate.canChi?.yearCanChi?.let { yearCanChi ->
            Text(
                text = yearCanChi,
                style = TextStyle(
                    fontSize = 8.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        Spacer(modifier = GlanceModifier.height(2.dp))

        // Solar date correspondence (compact)
        val solarYearDisplay = if (today.year != lunarDate.year) "/${today.year}" else ""
        Text(
            text = "${context.getString(R.string.solar_calendar_short)}: ${CalendarUtils.getVietnameseDayOfWeek(context, today.dayOfWeek)} ${today.day}/${today.month.number}$solarYearDisplay",
            style = TextStyle(
                fontSize = 9.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Can Chi day information
        lunarDate.canChi?.dayCanChi?.let { dayCanChi ->
            Text(
                text = "${context.getString(R.string.day_can_chi)}: $dayCanChi",
                style = TextStyle(
                    fontSize = 8.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Holiday information (priority) or Lucky hours
        if (holiday != null) {
            Text(
                text = holiday.name.take(18) + if (holiday.name.length > 18) "..." else "",
                style = TextStyle(
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = getWidgetColorProvider(context, Color.Red, Color.Red),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        } else {
            // Show lucky hours for the day
            lunarDate.jd?.let { jd ->
                val luckyHours = LunarCalendarConverter.getLuckyHours(jd)
                if (luckyHours.isNotEmpty()) {
                    val luckyHoursText = luckyHours.take(2).joinToString(", ") { (hourName, _) -> hourName }
                    Text(
                        text = "${context.getString(R.string.lucky_hours)}: $luckyHoursText",
                        style = TextStyle(
                            fontSize = 7.sp,
                            color = getWidgetOnSurfaceVariantProvider(context),
                            textAlign = TextAlign.Center
                        ),
                        modifier = GlanceModifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun LunarDateWidgetLargeLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Enhanced 3x3 layout for lunar calendar
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Lunar calendar label
        Text(
            text = "${context.getString(R.string.lunar_calendar_prefix)} ${lunarDate.year}",
            style = TextStyle(
                fontSize = 11.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Lunar date - day number
        Text(
            text = lunarDate.day.toString(),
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

        // Lunar month and year
        Text(
            text = "${context.getString(R.string.month_prefix)} ${CalendarUtils.getLunarMonthName(context, lunarDate.month)}${
                if (lunarDate.isLeapMonth) " ${context.getString(R.string.leap_month)}" else ""
            }",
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

        // Solar date (corresponding)
        Text(
            text = "${context.getString(R.string.solar_calendar_short)}: ${
                DateFormatter.formatDayMonthYear(
                    context,
                    today,
                    formatSettings.dayMonthYearFormat,
                    formatSettings.addLeadingZero,
                    useMonthNames = false
                )
            }",
            style = TextStyle(
                fontSize = 11.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Day of week
        Text(
            text = CalendarUtils.getDayOfWeekFull(context, today.dayOfWeek),
            style = TextStyle(
                fontSize = 11.sp,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(3.dp))

        // Can Chi Year information
        lunarDate.canChi?.yearCanChi?.let { yearCanChi ->
            Text(
                text = "${context.getString(R.string.year_can_chi)}: $yearCanChi",
                style = TextStyle(
                    fontSize = 9.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Can Chi Month information
        lunarDate.canChi?.monthCanChi?.let { monthCanChi ->
            Text(
                text = "${context.getString(R.string.month_can_chi)}: $monthCanChi",
                style = TextStyle(
                    fontSize = 9.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Can Chi Day information
        lunarDate.canChi?.dayCanChi?.let { dayCanChi ->
            Text(
                text = "${context.getString(R.string.day_can_chi)}: $dayCanChi",
                style = TextStyle(
                    fontSize = 10.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Lucky hours information
        lunarDate.jd?.let { jd ->
            val luckyHours = LunarCalendarConverter.getLuckyHours(jd)
            if (luckyHours.isNotEmpty()) {
                val luckyHoursText = luckyHours.take(3).joinToString(", ") { (hourName, timeRange) ->
                    context.getString(R.string.lucky_hours_format, hourName, timeRange.first, timeRange.last)
                }
                Text(
                    text = "${context.getString(R.string.lucky_hours)}: $luckyHoursText",
                    style = TextStyle(
                        fontSize = 8.sp,
                        color = getWidgetOnSurfaceVariantProvider(context),
                        textAlign = TextAlign.Center
                    ),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
        }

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
fun LunarDateWidgetExtraLargeLayout(
    context: Context,
    today: kotlinx.datetime.LocalDate,
    lunarDate: LunarDate,
    holiday: HolidayInfo?,
    formatSettings: WidgetFormatSettings
) {
    // Premium 4x4+ layout for lunar calendar with maximum information
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = GlanceModifier.fillMaxSize()
    ) {
        // Lunar calendar label
        Text(
            text = "${context.getString(R.string.lunar_calendar_prefix)} ${lunarDate.year}",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(6.dp))

        // Lunar date - day number (extra large)
        Text(
            text = lunarDate.day.toString(),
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

        // Lunar month and year (full)
        Text(
            text = "${context.getString(R.string.month_prefix)} ${CalendarUtils.getLunarMonthName(context, lunarDate.month)}${
                if (lunarDate.isLeapMonth) " ${context.getString(R.string.leap_month)}" else ""
            }",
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

        // Solar date (corresponding)
        Text(
            text = "${context.getString(R.string.solar_calendar_prefix)}: ${
                DateFormatter.formatDayMonthYear(
                    context,
                    today,
                    formatSettings.dayMonthYearFormat,
                    formatSettings.addLeadingZero,
                    useMonthNames = false
                )
            }",
            style = TextStyle(
                fontSize = 14.sp,
                color = getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        // Day of week
        Text(
            text = CalendarUtils.getDayOfWeekFull(context, today.dayOfWeek),
            style = TextStyle(
                fontSize = 14.sp,
                color = if (holiday != null) ColorProvider(
                    day = Color.Red,
                    night = Color.Red
                ) else getWidgetOnSurfaceVariantProvider(context),
                textAlign = TextAlign.Center
            ),
            modifier = GlanceModifier.fillMaxWidth()
        )

        Spacer(modifier = GlanceModifier.height(4.dp))

        // Can Chi Year information
        lunarDate.canChi?.yearCanChi?.let { yearCanChi ->
            Text(
                text = "${context.getString(R.string.year_can_chi)}: $yearCanChi",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Can Chi Month information
        lunarDate.canChi?.monthCanChi?.let { monthCanChi ->
            Text(
                text = "${context.getString(R.string.month_can_chi)}: $monthCanChi",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Can Chi Day information
        lunarDate.canChi?.dayCanChi?.let { dayCanChi ->
            Text(
                text = "${context.getString(R.string.day_can_chi)}: $dayCanChi",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

        // Can Chi Hour information
        lunarDate.canChi?.hourCanChi?.let { hourCanChi ->
            Text(
                text = "${context.getString(R.string.hour_can_chi)}: $hourCanChi",
                style = TextStyle(
                    fontSize = 11.sp,
                    color = getWidgetOnSurfaceVariantProvider(context),
                    textAlign = TextAlign.Center
                ),
                modifier = GlanceModifier.fillMaxWidth()
            )
        }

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

        // Lucky hours information (comprehensive)
        lunarDate.jd?.let { jd ->
            val luckyHours = LunarCalendarConverter.getLuckyHours(jd)
            if (luckyHours.isNotEmpty()) {
                val luckyHoursText = luckyHours.joinToString(", ") { (hourName, timeRange) ->
                    context.getString(R.string.lucky_hours_format, hourName, timeRange.first, timeRange.last)
                }
                Text(
                    text = "${context.getString(R.string.lucky_hours)}: $luckyHoursText",
                    style = TextStyle(
                        fontSize = 10.sp,
                        color = getWidgetOnSurfaceVariantProvider(context),
                        textAlign = TextAlign.Center
                    ),
                    modifier = GlanceModifier.fillMaxWidth()
                )
            }
        }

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


class LunarDateWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LunarDateWidget()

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
                    LunarDateWidget().updateAll(context)
                    Log.d("LunarDateWidget", "Widget updated due to: ${intent.action}")
                } catch (e: Exception) {
                    Log.e("LunarDateWidget", "Failed to update widget", e)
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
