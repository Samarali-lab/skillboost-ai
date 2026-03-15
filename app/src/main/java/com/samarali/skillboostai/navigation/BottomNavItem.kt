package com.samarali.skillboostai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Resume : Screen("resume")
    object Proposals : Screen("proposals")
    object Planner : Screen("planner")
    object Solver : Screen("solver")
    object Voice : Screen("voice")
    object Settings : Screen("settings")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Resume, "Resume", Icons.Filled.Description),
    BottomNavItem(Screen.Proposals, "Proposals", Icons.Filled.Assignment),
    BottomNavItem(Screen.Planner, "Planner", Icons.Filled.CalendarMonth),
    BottomNavItem(Screen.Solver, "Solver", Icons.Filled.Lightbulb),
    BottomNavItem(Screen.Voice, "Voice", Icons.Filled.Mic),
)
