package me.lich.viet.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.datetime.LocalDate
import me.lich.viet.screens.CalendarScreen
import me.lich.viet.screens.SettingsScreen
import me.lich.viet.viewmodel.CalendarView
import me.lich.viet.viewmodel.CalendarViewModel

@Composable
fun CalendarNavigation(
    initialDate: LocalDate? = null,
    initialView: CalendarView? = null
) {
    val navController = rememberNavController()
    val calendarViewModel: CalendarViewModel = viewModel()

    // Initialize the view model with widget parameters if provided
    initialDate?.let { date ->
        calendarViewModel.selectDate(date)
    }
    initialView?.let { view ->
        calendarViewModel.setCalendarView(view)
    }

    NavHost(
        navController = navController,
        startDestination = "calendar"
    ) {
        composable("calendar") {
            CalendarScreen(
                viewModel = calendarViewModel,
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}