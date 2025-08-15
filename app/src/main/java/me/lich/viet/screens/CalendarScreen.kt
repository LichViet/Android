package me.lich.viet.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.number
import me.lich.viet.R
import me.lich.viet.data.FirstDayOfWeek
import me.lich.viet.data.HolidayInfo
import me.lich.viet.ui.LocalCalendarSettings
import me.lich.viet.utils.CalendarUtils
import me.lich.viet.utils.DateFormatter
import me.lich.viet.utils.LunarCalendarConverter
import me.lich.viet.utils.LunarDate
import me.lich.viet.utils.YearMonthDay
import me.lich.viet.viewmodel.CalendarView
import me.lich.viet.viewmodel.CalendarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel(),
    onNavigateToSettings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CalendarTopBar(
                onNavigateToday = { viewModel.navigateToToday() },
                onNavigateToSettings = onNavigateToSettings
            )
        },
        bottomBar = {
            CalendarBottomBar(
                currentView = uiState.currentView,
                onViewSelected = viewModel::setCalendarView
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Navigation controls
            CalendarNavigationBar(
                currentView = uiState.currentView,
                currentDate = uiState.selectedDate,
                currentYearMonth = uiState.currentYearMonth,
                currentYear = uiState.currentYear,
                onNavigatePrevious = {
                    when (uiState.currentView) {
                        CalendarView.WEEK -> viewModel.navigateToPreviousWeek()
                        CalendarView.MONTH -> viewModel.navigateToPreviousMonth()
                        CalendarView.YEAR -> viewModel.navigateToPreviousYear()
                    }
                },
                onNavigateNext = {
                    when (uiState.currentView) {
                        CalendarView.WEEK -> viewModel.navigateToNextWeek()
                        CalendarView.MONTH -> viewModel.navigateToNextMonth()
                        CalendarView.YEAR -> viewModel.navigateToNextYear()
                    }
                },
                onNavigateToYearMonth = { year, month ->
                    viewModel.navigateToYearMonth(year, month)
                }
            )

            // Calendar content with weight to take available space
            Box(
                modifier = Modifier.weight(1f)
            ) {
                when (uiState.currentView) {
                    CalendarView.WEEK -> WeekView(
                        selectedDate = uiState.selectedDate,
                        onDateSelected = viewModel::selectDate,
                        onSwipeLeft = viewModel::navigateToNextWeek,
                        onSwipeRight = viewModel::navigateToPreviousWeek
                    )

                    CalendarView.MONTH -> MonthView(
                        yearMonth = uiState.currentYearMonth,
                        selectedDate = uiState.selectedDate,
                        onDateSelected = viewModel::selectDate,
                        onSwipeLeft = viewModel::navigateToNextMonth,
                        onSwipeRight = viewModel::navigateToPreviousMonth
                    )

                    CalendarView.YEAR -> YearView(
                        year = uiState.currentYear,
                        selectedDate = uiState.selectedDate,
                        onDayOrMonthSelected = { yearMonthDay ->
                            viewModel.selectDate(
                                LocalDate(
                                    yearMonthDay.year,
                                    yearMonthDay.month,
                                    yearMonthDay.day
                                )
                            )
                            viewModel.setCalendarView(CalendarView.MONTH)
                        },
                        onSwipeLeft = viewModel::navigateToNextYear,
                        onSwipeRight = viewModel::navigateToPreviousYear
                    )
                }
            }

            // Selected date information (not shown in year view)
            if (uiState.currentView != CalendarView.YEAR) {
                SelectedDateInfo(
                    selectedDate = uiState.selectedDate,
                    lunarDate = viewModel.getLunarDate(uiState.selectedDate),
                    holiday = viewModel.getHoliday(uiState.selectedDate)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarTopBar(
    onNavigateToday: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            IconButton(onClick = onNavigateToSettings) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_action)
                )
            }
            IconButton(onClick = onNavigateToday) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.today_action)
                )
            }
        }
    )
}

@Composable
private fun CalendarNavigationBar(
    currentView: CalendarView,
    currentDate: LocalDate,
    currentYearMonth: YearMonthDay,
    currentYear: Int,
    onNavigatePrevious: () -> Unit,
    onNavigateNext: () -> Unit,
    onNavigateToYearMonth: (Int, Month) -> Unit
) {
    val settings = LocalCalendarSettings.current
    var showYearMonthPicker by remember { mutableStateOf(false) }

    val title = when (currentView) {
        CalendarView.WEEK -> {
            val startWithMonday =
                settings.firstDayOfWeek == FirstDayOfWeek.MONDAY
            val weekStart = CalendarUtils.getWeekDays(currentDate, startWithMonday).first()
            val weekEnd = CalendarUtils.getWeekDays(currentDate, startWithMonday).last()
            DateFormatter.formatWeekRange(
                LocalContext.current,
                weekStart,
                weekEnd,
                settings.dayMonthFormat,
                settings.addLeadingZero,
                useMonthNames = true
            )
        }

        CalendarView.MONTH -> DateFormatter.formatMonthYear(
            LocalContext.current,
            currentYearMonth.year,
            currentYearMonth.month.ordinal + 1,
            settings.monthYearFormat,
            settings.addLeadingZero,
            useMonthNames = true
        )

        CalendarView.YEAR -> stringResource(R.string.year_title, currentYear)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigatePrevious) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.previous_action)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { showYearMonthPicker = true }
        )

        IconButton(onClick = onNavigateNext) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = stringResource(R.string.next_action)
            )
        }
    }

    // Show Year Month Picker Dialog
    if (showYearMonthPicker) {
        SimpleYearMonthPickerDialog(
            currentYear = when (currentView) {
                CalendarView.WEEK, CalendarView.MONTH -> currentYearMonth.year
                CalendarView.YEAR -> currentYear
            },
            currentMonth = when (currentView) {
                CalendarView.WEEK, CalendarView.MONTH -> currentYearMonth.month
                CalendarView.YEAR -> Month.JANUARY // Default to January for year view
            },
            onDismiss = { showYearMonthPicker = false },
            onConfirm = { year, month ->
                onNavigateToYearMonth(year, month)
                showYearMonthPicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleYearMonthPickerDialog(
    currentYear: Int,
    currentMonth: Month,
    onDismiss: () -> Unit,
    onConfirm: (Int, Month) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(currentYear) }
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    val years = (1950..2050).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.select_year_month)) },
        text = {
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Month picker - simple dropdown with numbers 1-12
                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = (selectedMonth.ordinal + 1).toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.month)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = monthExpanded,
                        onDismissRequest = { monthExpanded = false }
                    ) {
                        (1..12).forEach { monthNumber ->
                            DropdownMenuItem(
                                text = { Text(monthNumber.toString()) },
                                onClick = {
                                    selectedMonth = Month.entries.toTypedArray()[monthNumber - 1]
                                    monthExpanded = false
                                }
                            )
                        }
                    }
                }

                // Year picker
                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { yearExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedYear.toString(),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.year)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = yearExpanded,
                        onDismissRequest = { yearExpanded = false }
                    ) {
                        years.forEach { year ->
                            DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    selectedYear = year
                                    yearExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedYear, selectedMonth) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}


@Composable
private fun CalendarBottomBar(
    currentView: CalendarView,
    onViewSelected: (CalendarView) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentView == CalendarView.WEEK,
            onClick = { onViewSelected(CalendarView.WEEK) },
            icon = {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.week_description)
                )
            },
            label = { Text(stringResource(R.string.week_tab)) }
        )
        NavigationBarItem(
            selected = currentView == CalendarView.MONTH,
            onClick = { onViewSelected(CalendarView.MONTH) },
            icon = {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.month_description)
                )
            },
            label = { Text(stringResource(R.string.month_tab)) }
        )
        NavigationBarItem(
            selected = currentView == CalendarView.YEAR,
            onClick = { onViewSelected(CalendarView.YEAR) },
            icon = {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.year_description)
                )
            },
            label = { Text(stringResource(R.string.year_tab)) }
        )
    }
}

@Composable
private fun SelectedDateInfo(
    selectedDate: LocalDate,
    lunarDate: LunarDate?,
    holiday: HolidayInfo?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Solar date
            Text(
                text = "${stringResource(R.string.solar_calendar_prefix)}: ${
                    DateFormatter.formatDayMonthYear(
                        LocalContext.current,
                        selectedDate,
                        LocalCalendarSettings.current.dayMonthYearFormat,
                        LocalCalendarSettings.current.addLeadingZero,
                        useMonthNames = true
                    )
                }",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Lunar date
            lunarDate?.let { lunar ->
                Text(
                    text = "${stringResource(R.string.lunar_calendar_prefix)}: ${
                        DateFormatter.formatLunarDate(
                            LocalContext.current,
                            lunar,
                            LocalCalendarSettings.current.dayMonthYearFormat,
                            LocalCalendarSettings.current.addLeadingZero
                        )
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Holiday information
            holiday?.let { holidayInfo ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = holidayInfo.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(holidayInfo.color.toColorInt())
                )
            }

            // Extended lunar information
            lunarDate?.let { lunar ->
                val lunarExtended = LunarCalendarConverter.convertSolar2Lunar(
                    selectedDate.day,
                    selectedDate.month.number,
                    selectedDate.year
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Can Chi Information Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.can_chi_info_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Year Can Chi and Zodiac
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${stringResource(R.string.year_can_chi)}: ${lunarExtended.canChi?.yearCanChi ?: ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${stringResource(R.string.zodiac_animal)}: ${
                                        LunarCalendarConverter.getZodiacAnimal(lunarExtended.year)
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Month Can Chi
                        Text(
                            text = "${stringResource(R.string.month_can_chi)}: ${lunarExtended.canChi?.monthCanChi ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Day Can Chi
                        Text(
                            text = "${stringResource(R.string.day_can_chi)}: ${lunarExtended.canChi?.dayCanChi ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Month length
                        Text(
                            text = "${stringResource(R.string.month_length)}: ${lunarExtended.monthLength ?: 0} ${
                                stringResource(
                                    R.string.days_text
                                )
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Lucky Hours Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.lucky_hours),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val luckyHours = lunarExtended.jd?.let { jd ->
                            LunarCalendarConverter.getLuckyHours(jd)
                        } ?: emptyList()

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(luckyHours) { luckyHour ->
                                val hourName = luckyHour.first
                                val timeRange = luckyHour.second
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.lucky_hours_format,
                                            hourName,
                                            timeRange.first,
                                            timeRange.last
                                        ),
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
