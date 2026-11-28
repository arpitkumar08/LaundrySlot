package com.example.laundryslot.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.ui.screens.*
import com.example.laundryslot.viewmodel.AIViewModel
import com.example.laundryslot.viewmodel.AuthViewModel
import com.example.laundryslot.viewmodel.BookingViewModel
import com.example.laundryslot.viewmodel.MachineViewModel

@Composable
fun LaundryNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val machineViewModel: MachineViewModel = viewModel()
    val bookingViewModel: BookingViewModel = viewModel()
    val aiViewModel: AIViewModel = viewModel()

    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    val startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route)
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = machineViewModel,
                authViewModel = authViewModel,
                navController = navController,
                onNavigateToMachines = { navController.navigate(Screen.Machines.route) },
                onNavigateToBookSlot = { navController.navigate(Screen.BookSlot.route) }
            )
        }
        composable(Screen.Machines.route) {
            MachinesScreen(
                viewModel = machineViewModel,
                authViewModel = authViewModel,
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.BookSlot.route) {
            BookSlotScreen(
                viewModel = bookingViewModel,
                authViewModel = authViewModel,
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.MyBookings.route) {
            MyBookingsScreen(
                viewModel = bookingViewModel,
                authViewModel = authViewModel,
                navController = navController
            )
        }
        composable(Screen.AiAssistant.route) {
            LaundryAssistantScreen(
                aiViewModel = aiViewModel,
                userRole = userRole,
                navController = navController
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                navController = navController
            )
        }
        composable(Screen.Admin.route) {
            if (userRole == UserRole.ADMIN) {
                AdminScreen(
                    machineViewModel = machineViewModel,
                    authViewModel = authViewModel,
                    navController = navController
                )
            } else {
                androidx.compose.runtime.LaunchedEffect(key1 = true) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Admin.route)
                    }
                }
            }
        }
    }
}
