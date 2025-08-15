package me.lich.viet.screens


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text

import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import me.lich.viet.R
import me.lich.viet.data.DayMonthFormat
import me.lich.viet.data.DayMonthYearFormat
import me.lich.viet.data.FirstDayOfWeek

import me.lich.viet.data.MonthYearFormat
import me.lich.viet.data.SettingsDataStore
import me.lich.viet.data.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val settingsDataStore = remember { SettingsDataStore(context) }
    val coroutineScope = rememberCoroutineScope()

    val themeMode by settingsDataStore.themeMode.collectAsStateWithLifecycle(
        ThemeMode.SYSTEM
    )
    val firstDayOfWeek by settingsDataStore.firstDayOfWeek.collectAsStateWithLifecycle(
        FirstDayOfWeek.MONDAY
    )
    val monthYearFormat by settingsDataStore.monthYearFormat.collectAsStateWithLifecycle(
        MonthYearFormat.MONTH_YEAR
    )
    val dayMonthYearFormat by settingsDataStore.dayMonthYearFormat.collectAsStateWithLifecycle(
        DayMonthYearFormat.DMY_SLASH
    )
    val dayMonthFormat by settingsDataStore.dayMonthFormat.collectAsStateWithLifecycle(
        DayMonthFormat.DM_SLASH
    )
    val addLeadingZero by settingsDataStore.addLeadingZero.collectAsStateWithLifecycle(true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Theme section
            SettingsSection(title = stringResource(R.string.theme_title)) {
                ThemeModeRadioGroup(
                    options = ThemeMode.entries.toList(),
                    selectedOption = themeMode,
                    onOptionSelected = { option ->
                        coroutineScope.launch {
                            settingsDataStore.setThemeMode(option)
                        }
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Leading zero section
            SettingsSection(title = stringResource(R.string.leading_zero_title)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Switch(
                        checked = addLeadingZero,
                        onCheckedChange = { checked ->
                            coroutineScope.launch {
                                settingsDataStore.setAddLeadingZero(checked)
                            }
                        }
                    )
                    Text(
                        text = if (addLeadingZero) stringResource(R.string.leading_zero_on) else stringResource(
                            R.string.leading_zero_off
                        ),
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // First day of week section
            SettingsSection(title = stringResource(R.string.first_day_of_week_title)) {
                FirstDayOfWeekRadioGroup(
                    options = FirstDayOfWeek.entries.toList(),
                    selectedOption = firstDayOfWeek,
                    onOptionSelected = { option ->
                        coroutineScope.launch {
                            settingsDataStore.setFirstDayOfWeek(option)
                        }
                    }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Month-Year format section
            SettingsSection(title = stringResource(R.string.month_year_format_title)) {
                RadioButtonGroup(
                    options = MonthYearFormat.entries.toList(),
                    selectedOption = monthYearFormat,
                    onOptionSelected = { option ->
                        coroutineScope.launch {
                            settingsDataStore.setMonthYearFormat(option)
                        }
                    },
                    optionLabel = { it.getDisplayName(addLeadingZero) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Day-Month-Year format section
            SettingsSection(title = stringResource(R.string.day_month_year_format_title)) {
                RadioButtonGroup(
                    options = DayMonthYearFormat.entries,
                    selectedOption = dayMonthYearFormat,
                    onOptionSelected = { option ->
                        coroutineScope.launch {
                            settingsDataStore.setDayMonthYearFormat(option)
                        }
                    },
                    optionLabel = { it.getDisplayName(addLeadingZero) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Day-Month format section
            SettingsSection(title = stringResource(R.string.day_month_format_title)) {
                RadioButtonGroup(
                    options = DayMonthFormat.entries.toList(),
                    selectedOption = dayMonthFormat,
                    onOptionSelected = { option ->
                        coroutineScope.launch {
                            settingsDataStore.setDayMonthFormat(option)
                        }
                    },
                    optionLabel = { it.getDisplayName(addLeadingZero) }
                )
            }
        }
    }

    // Language change dialog removed - app is now Vietnamese only
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}

@Composable
private fun <T> RadioButtonGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    optionLabel: (T) -> String
) {
    Column {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = option == selectedOption,
                    onClick = { onOptionSelected(option) }
                )
                Text(
                    text = optionLabel(option),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun FirstDayOfWeekRadioGroup(
    options: List<FirstDayOfWeek>,
    selectedOption: FirstDayOfWeek,
    onOptionSelected: (FirstDayOfWeek) -> Unit
) {
    Column {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = option == selectedOption,
                    onClick = { onOptionSelected(option) }
                )
                Text(
                    text = stringResource(option.displayNameResId),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun ThemeModeRadioGroup(
    options: List<ThemeMode>,
    selectedOption: ThemeMode,
    onOptionSelected: (ThemeMode) -> Unit
) {
    Column {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = option == selectedOption,
                    onClick = { onOptionSelected(option) }
                )
                Text(
                    text = stringResource(option.displayNameResId),
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}