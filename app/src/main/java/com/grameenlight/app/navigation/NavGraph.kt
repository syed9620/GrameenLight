package com.grameenlight.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import com.grameenlight.app.domain.model.PoleStatus
import com.grameenlight.app.ui.screens.login.LoginScreen
import com.grameenlight.app.ui.screens.onboarding.OnboardingScreen
import com.grameenlight.app.ui.screens.report.ReportBottomSheet
import com.grameenlight.app.ui.screens.tracker.ComplaintStatusScreen
import com.grameenlight.app.ui.screens.map.PoleMapScreen
import com.grameenlight.app.ui.screens.tracker.RepairTrackerScreen
import com.grameenlight.app.ui.screens.dashboard.EnergyDashboardScreen

@Composable
fun NavGraph(
    startDestination: String = "onboarding"
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("onboarding") {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("login") {
            LoginScreen(
                onNavigateToCitizen = {
                    navController.navigate("map") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToPanchayat = {
                    navController.navigate("panchayat_tracker") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("map") {
            PoleMapScreen(
                onPoleTapped = { pole ->
                    val encodedId = URLEncoder.encode(pole.id, StandardCharsets.UTF_8.toString())
                    val encodedName = URLEncoder.encode(pole.name, StandardCharsets.UTF_8.toString())
                    navController.navigate("report/$encodedId/$encodedName/${pole.status.name}")
                },
                onThemeToggle = {
                    // Navigate to citizen tracker as an example action for now
                    navController.navigate("citizen_tracker")
                }
            )
        }

        composable("citizen_tracker") {
            ComplaintStatusScreen()
        }

        composable("panchayat_tracker") {
            RepairTrackerScreen()
            // In a real app, you'd have a BottomNav to switch to dashboard
            // For now, we can add a simple button in the UI or just navigate directly.
        }
        
        composable("dashboard") {
            EnergyDashboardScreen()
        }

        // Route requires poleId, poleName, and currentStatus
        composable("report/{poleId}/{poleName}/{currentStatus}") { backStackEntry ->
            val poleId = backStackEntry.arguments?.getString("poleId") ?: ""
            val poleName = backStackEntry.arguments?.getString("poleName") ?: ""
            val currentStatusStr = backStackEntry.arguments?.getString("currentStatus") ?: "WORKING"
            
            val currentStatus = try {
                PoleStatus.valueOf(currentStatusStr)
            } catch (e: Exception) {
                PoleStatus.WORKING
            }

            ReportBottomSheet(
                poleId = poleId,
                poleName = poleName,
                currentStatus = currentStatus,
                onDismiss = { navController.popBackStack() }
            )
        }
    }
}
