package com.samarali.skillboostai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.samarali.skillboostai.di.AppContainer
import com.samarali.skillboostai.ui.planner.PlannerScreen
import com.samarali.skillboostai.ui.proposal.ProposalScreen
import com.samarali.skillboostai.ui.resume.ResumeScreen
import com.samarali.skillboostai.ui.settings.SettingsScreen
import com.samarali.skillboostai.ui.solver.SolverScreen
import com.samarali.skillboostai.ui.voice.VoiceScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    container: AppContainer,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Resume.route,
    ) {
        composable(Screen.Resume.route) {
            ResumeScreen(
                viewModel = container.resumeViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Proposals.route) {
            ProposalScreen(
                viewModel = container.proposalViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Planner.route) {
            PlannerScreen(
                viewModel = container.plannerViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Solver.route) {
            SolverScreen(
                viewModel = container.solverViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Voice.route) {
            VoiceScreen(
                viewModel = container.voiceViewModel,
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(viewModel = container.settingsViewModel)
        }
    }
}
