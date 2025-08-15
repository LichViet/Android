package me.lich.viet.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

data class YearMonthDay(
    val year: Int,
    val month: Month,
    val day: Int
) {
    constructor(year: Int, monthNumber: Int) : this(year, Month(monthNumber), 1)
    constructor(year: Int, month: Month) : this(year, month, 1)
    constructor(year: Int, monthNumber: Int, day: Int) : this(year, Month(monthNumber), day)
    constructor(date: LocalDate) : this(date.year, date.month, date.day)
}