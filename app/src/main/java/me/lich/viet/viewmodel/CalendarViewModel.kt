package me.lich.viet.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.HolidayCache
import me.lich.viet.utils.LunarDateCache
import me.lich.viet.utils.YearMonthDay

enum class CalendarView {
    WEEK, MONTH, YEAR
}

data class CalendarUiState(
    val currentView: CalendarView = CalendarView.MONTH,
    val selectedDate: LocalDate = CalendarUtils.getCurrentDate(),
    val currentYearMonth: YearMonthDay = CalendarUtils.getCurrentYearMonth(),
    val currentYear: Int = CalendarUtils.getCurrentDate().year
)

class CalendarViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    fun setCalendarView(view: CalendarView) {
        _uiState.value = _uiState.value.copy(currentView = view)
    }

    fun selectDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(
            selectedDate = date,
            currentYearMonth = YearMonthDay(date.year, date.month),
            currentYear = date.year
        )
    }

    fun navigateToToday() {
        val today = CalendarUtils.getCurrentDate()
        _uiState.value = _uiState.value.copy(
            selectedDate = today,
            currentYearMonth = YearMonthDay(today.year, today.month),
            currentYear = today.year
        )
    }

    fun navigateToPreviousWeek() {
        val newDate = _uiState.value.selectedDate.minus(DatePeriod(days = 7))
        _uiState.value = _uiState.value.copy(
            selectedDate = newDate,
            currentYearMonth = YearMonthDay(newDate.year, newDate.month)
        )
    }

    fun navigateToNextWeek() {
        val newDate = _uiState.value.selectedDate.plus(DatePeriod(days = 7))
        _uiState.value = _uiState.value.copy(
            selectedDate = newDate,
            currentYearMonth = YearMonthDay(newDate.year, newDate.month)
        )
    }

    fun navigateToPreviousMonth() {
        val current = _uiState.value.currentYearMonth
        val newYearMonth = if (current.month == Month.JANUARY) {
            YearMonthDay(current.year - 1, Month.DECEMBER)
        } else {
            YearMonthDay(current.year, current.month.number - 1)
        }
        _uiState.value = _uiState.value.copy(currentYearMonth = newYearMonth)
    }

    fun navigateToNextMonth() {
        val current = _uiState.value.currentYearMonth
        val newYearMonth = if (current.month == Month.DECEMBER) {
            YearMonthDay(current.year + 1, Month.JANUARY)
        } else {
            YearMonthDay(current.year, current.month.number + 1)
        }
        _uiState.value = _uiState.value.copy(currentYearMonth = newYearMonth)
    }

    fun navigateToPreviousYear() {
        _uiState.value = _uiState.value.copy(currentYear = _uiState.value.currentYear - 1)
    }

    fun navigateToNextYear() {
        _uiState.value = _uiState.value.copy(currentYear = _uiState.value.currentYear + 1)
    }

    fun navigateToYearMonth(year: Int, month: Month) {
        _uiState.value = _uiState.value.copy(
            selectedDate = LocalDate(year, month, 1),
            currentYearMonth = YearMonthDay(year, month),
            currentYear = year
        )
    }

    fun getLunarDate(date: LocalDate) = LunarDateCache.getLunarDate(date)

    fun getHoliday(date: LocalDate) = HolidayCache.getHoliday(date)
}