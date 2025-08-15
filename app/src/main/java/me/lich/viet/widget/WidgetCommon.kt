package me.lich.viet.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import me.lich.viet.data.ThemeMode
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.LunarCalendarConverter
import me.lich.viet.utils.VietnameseHolidays

val ANCHOR_DATE_KEY = stringPreferencesKey("anchor_date")
val THEME_MODE_KEY = stringPreferencesKey("widget_theme_mode")
val THEME_UPDATE_TIMESTAMP_KEY = stringPreferencesKey("widget_theme_timestamp")

/**
 * Widget size categories for responsive design
 */
enum class WidgetSize {
    SMALL,      // 2x1, 1x2 or very small widgets
    MEDIUM,     // 2x2 standard widgets
    LARGE,      // 3x3 larger widgets
    EXTRA_LARGE // 4x4 and above premium widgets
}

/**
 * Get theme mode from SharedPreferences for widget usage
 */
fun getWidgetThemeMode(context: Context): ThemeMode {
    return try {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val themeModeValue = prefs.getString("theme_mode", ThemeMode.SYSTEM.value) ?: ThemeMode.SYSTEM.value
        val themeMode = ThemeMode.entries.find { it.value == themeModeValue } ?: ThemeMode.SYSTEM
        // Log for debugging widget theme updates
        android.util.Log.d("WidgetTheme", "Widget theme mode: $themeModeValue -> $themeMode")
        themeMode
    } catch (e: Exception) {
        android.util.Log.e("WidgetTheme", "Error getting widget theme mode", e)
        ThemeMode.SYSTEM // fallback
    }
}

/**
 * Get appropriate ColorProvider based on theme mode setting
 */
fun getWidgetColorProvider(context: Context, lightColor: Color, darkColor: Color) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = lightColor, night = lightColor)
    ThemeMode.DARK -> ColorProvider(day = darkColor, night = darkColor)
    ThemeMode.SYSTEM -> ColorProvider(day = lightColor, night = darkColor)
}

/**
 * Get widget background color based on theme mode
 */
fun getWidgetBackgroundProvider(context: Context) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = Color.White, night = Color.White)
    ThemeMode.DARK -> ColorProvider(day = Color(0xFF1C1B1F), night = Color(0xFF1C1B1F))
    ThemeMode.SYSTEM -> ColorProvider(day = Color.White, night = Color(0xFF1C1B1F))
}

/**
 * Get widget primary background color for today/selected items
 */
fun getWidgetPrimaryProvider(context: Context) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = Color(0xFFCC3333), night = Color(0xFFCC3333))
    ThemeMode.DARK -> ColorProvider(day = Color(0xFFFFB3B3), night = Color(0xFFFFB3B3))
    ThemeMode.SYSTEM -> ColorProvider(day = Color(0xFFCC3333), night = Color(0xFFFFB3B3))
}

/**
 * Get widget text color for primary (on colored backgrounds)
 */
fun getWidgetOnPrimaryProvider(context: Context) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = Color.White, night = Color.White)
    ThemeMode.DARK -> ColorProvider(day = Color.Black, night = Color.Black)
    ThemeMode.SYSTEM -> ColorProvider(day = Color.White, night = Color.Black)
}

/**
 * Get widget text color for regular text on background
 */
fun getWidgetOnBackgroundProvider(context: Context) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = Color.Black, night = Color.Black)
    ThemeMode.DARK -> ColorProvider(day = Color.White, night = Color.White)
    ThemeMode.SYSTEM -> ColorProvider(day = Color.Black, night = Color.White)
}

/**
 * Get widget text color for secondary text
 */
fun getWidgetOnSurfaceVariantProvider(context: Context) = when (getWidgetThemeMode(context)) {
    ThemeMode.LIGHT -> ColorProvider(day = Color(0xFF49454F), night = Color(0xFF49454F))
    ThemeMode.DARK -> ColorProvider(day = Color(0xFFCAC4D0), night = Color(0xFFCAC4D0))
    ThemeMode.SYSTEM -> ColorProvider(day = Color(0xFF49454F), night = Color(0xFFCAC4D0))
}

@Composable
fun WidgetDayCell(
    context: Context,
    date: LocalDate,
    isToday: Boolean,
    isWeekView: Boolean = false,
    isInMonth: Boolean = true,
    anchorDate: LocalDate? = null
) {
    val lunarDate =
        LunarCalendarConverter.convertSolar2Lunar(date.day, date.month.number, date.year)
    val holiday = VietnameseHolidays.isHoliday(date)

    val backgroundColor = when {
        isToday -> getWidgetPrimaryProvider(context)
        else -> getWidgetBackgroundProvider(context)
    }
    val textColor = when {
        isToday -> getWidgetOnPrimaryProvider(context)
        holiday != null -> getWidgetColorProvider(context, Color.Red, Color.Red)
        date.dayOfWeek == DayOfWeek.SUNDAY -> getWidgetColorProvider(context, Color.Red, Color.Red)
        !isInMonth && !isWeekView -> getWidgetOnSurfaceVariantProvider(context)
        else -> getWidgetOnBackgroundProvider(context)
    }
    val lunarTextColor = when {
        isToday -> getWidgetOnPrimaryProvider(context)
        else -> getWidgetOnSurfaceVariantProvider(context)
    }

    Box(
        modifier = GlanceModifier
            .padding(1.dp)
            .background(backgroundColor)
            .clickable(
                actionRunCallback<OpenAppAction>(
                    parameters = actionParametersOf(
                        ActionParameters.Key<String>(OpenAppAction.DATE_KEY) to date.toString(),
                        ActionParameters.Key<String>(OpenAppAction.ANCHOR_DATE_KEY) to (anchorDate
                            ?: date).toString(),
                        ActionParameters.Key<String>(OpenAppAction.VIEW_TYPE_KEY) to if (isWeekView) "week" else "month"
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
            modifier = GlanceModifier.padding(vertical = 2.dp)
        ) {
            if (isWeekView) {
                Text(
                    text = CalendarUtils.getVietnameseDayOfWeek(context, date.dayOfWeek).take(2),
                    style = TextStyle(fontSize = 10.sp, color = textColor)
                )
            }
            Text(
                text = date.day.toString(),
                style = TextStyle(
                    fontSize = if (isWeekView) 16.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )
            Text(
                text = "${lunarDate.day}",
                style = TextStyle(
                    fontSize = if (isWeekView) 10.sp else 8.sp,
                    color = lunarTextColor
                )
            )
            
            // Can Chi information for larger widgets
            if (isWeekView) {
                Text(
                    text = lunarDate.canChi?.dayCanChi ?: "",
                    style = TextStyle(
                        fontSize = 8.sp,
                        color = lunarTextColor
                    )
                )
            }
        }
    }
}

class OpenAppAction : ActionCallback {
    companion object {
        const val DATE_KEY = "selected_date"
        const val ANCHOR_DATE_KEY = "anchor_date"
        const val VIEW_TYPE_KEY = "view_type"
    }

    override suspend fun onAction(
        context: Context,
        glanceId: androidx.glance.GlanceId,
        parameters: ActionParameters
    ) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        intent?.apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)

            // Add date and view information to the intent
            parameters[ActionParameters.Key<String>(DATE_KEY)]?.let { date ->
                putExtra(DATE_KEY, date)
            }
            parameters[ActionParameters.Key<String>(ANCHOR_DATE_KEY)]?.let { anchorDate ->
                putExtra(ANCHOR_DATE_KEY, anchorDate)
            }
            parameters[ActionParameters.Key<String>(VIEW_TYPE_KEY)]?.let { viewType ->
                putExtra(VIEW_TYPE_KEY, viewType)
            }
        }
        context.startActivity(intent)
    }
}
