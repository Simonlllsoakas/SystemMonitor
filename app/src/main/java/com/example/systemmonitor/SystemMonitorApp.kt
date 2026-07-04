package com.example.systemmonitor

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*

@Composable
fun SystemMonitorApp() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") { HomeScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("cpu") { CpuScreen() }
        composable("battery") { RealBatteryScreen() }

        // 🔴 关键修复：改成了带 s 的 SettingsScreen，并把 navController 传了进去
        composable("settings") { SettingsScreen(navController) }
    }
}