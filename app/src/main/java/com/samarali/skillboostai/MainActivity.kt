package com.samarali.skillboostai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.samarali.skillboostai.navigation.NavGraph
import com.samarali.skillboostai.navigation.Screen
import com.samarali.skillboostai.navigation.bottomNavItems
import com.samarali.skillboostai.ui.theme.AppTheme
import com.samarali.skillboostai.ui.theme.SkillBoostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as SkillBoostApp

        setContent {
            val theme by app.container.appSettings.theme.collectAsStateWithLifecycle(
                initialValue = AppTheme.SYSTEM
            )
            SkillBoostTheme(appTheme = theme) {
                SkillBoostAppContent(container = app.container)
            }
        }
    }
}

@Composable
private fun SkillBoostAppContent(container: com.samarali.skillboostai.di.AppContainer) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            val showBottomBar = bottomNavItems.any {
                currentDestination?.hierarchy?.any { dest -> dest.route == it.screen.route } == true
            }
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(imageVector = item.icon, contentDescription = item.label)
                            },
                            label = { Text(item.label) },
                        )
                    }
                    NavigationBarItem(
                        selected = currentDestination?.route == Screen.Settings.route,
                        onClick = { navController.navigate(Screen.Settings.route) },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                    )
                }
            }
        }
    ) { _ ->
        NavGraph(
            navController = navController,
            container = container,
        )
    }
}
