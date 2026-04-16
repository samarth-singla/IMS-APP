package com.cholebhature.apnaims

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun MainNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(onLoginClick = {
                navController.navigate("dashboard") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("dashboard") {
            DashboardScreen(onModuleClick = { module ->
                if (module == "Admission") {
                    navController.navigate("admission")
                }
            })
        }
        composable("admission") {
            AdmissionScreen(onBackClick = {
                navController.popBackStack()
            })
        }
        // Additional screens can be added here if navigation is needed later
        composable("payroll") {
            PayrollManagementScreen(onBackClick = { navController.popBackStack() })
        }
        composable("leave") {
            LeaveManagementScreen(onBackClick = { navController.popBackStack() })
        }
        composable("search") {
            SearchFilterScreen()
        }
    }
}
