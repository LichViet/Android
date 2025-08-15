package me.lich.viet.utils

import android.content.Context
import me.lich.viet.data.DayMonthFormat
import me.lich.viet.data.DayMonthYearFormat
import me.lich.viet.data.MonthYearFormat

object WidgetFormatHelper {
    
    /**
     * Lấy cấu hình định dạng từ SharedPreferences cho widget
     */
    fun getWidgetFormatSettings(context: Context): WidgetFormatSettings {
        return try {
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            
            val monthYearFormatValue = prefs.getString("month_year_format", MonthYearFormat.MONTH_YEAR.value)
                ?: MonthYearFormat.MONTH_YEAR.value
            val monthYearFormat = MonthYearFormat.entries.find { it.value == monthYearFormatValue } 
                ?: MonthYearFormat.MONTH_YEAR
            
            val dayMonthYearFormatValue = prefs.getString("day_month_year_format", DayMonthYearFormat.DMY_SLASH.value)
                ?: DayMonthYearFormat.DMY_SLASH.value
            val dayMonthYearFormat = DayMonthYearFormat.entries.find { it.value == dayMonthYearFormatValue }
                ?: DayMonthYearFormat.DMY_SLASH
            
            val dayMonthFormatValue = prefs.getString("day_month_format", DayMonthFormat.DM_SLASH.value)
                ?: DayMonthFormat.DM_SLASH.value
            val dayMonthFormat = DayMonthFormat.entries.find { it.value == dayMonthFormatValue }
                ?: DayMonthFormat.DM_SLASH
            
            val addLeadingZero = prefs.getBoolean("add_leading_zero", true)
            
            WidgetFormatSettings(
                monthYearFormat = monthYearFormat,
                dayMonthYearFormat = dayMonthYearFormat,
                dayMonthFormat = dayMonthFormat,
                addLeadingZero = addLeadingZero
            )
        } catch (e: Exception) {
            // Fallback to default values
            WidgetFormatSettings(
                monthYearFormat = MonthYearFormat.MONTH_YEAR,
                dayMonthYearFormat = DayMonthYearFormat.DMY_SLASH,
                dayMonthFormat = DayMonthFormat.DM_SLASH,
                addLeadingZero = true
            )
        }
    }
}

data class WidgetFormatSettings(
    val monthYearFormat: MonthYearFormat,
    val dayMonthYearFormat: DayMonthYearFormat,
    val dayMonthFormat: DayMonthFormat,
    val addLeadingZero: Boolean
)
