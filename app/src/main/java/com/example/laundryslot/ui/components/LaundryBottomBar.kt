package com.example.laundryslot.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.navigation.Screen

@Composable
fun LaundryBottomBar(navController: NavController, userRole: UserRole) {
    val items = mutableListOf(
        Screen.Home,
        Screen.Machines,
        Screen.BookSlot,
        Screen.MyBookings,
        Screen.AiAssistant,
        Screen.Profile
    )

    if (userRole == UserRole.ADMIN) {
        items.add(Screen.Admin)
    }

    NavigationBar(
        containerColor = Color(0xFF1E293B),
        contentColor = Color.White
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { screen ->
            NavigationBarItem(
                icon = { 
                    Text(
                        text = screen.title.take(1), 
                        color = if (currentRoute == screen.route) Color(0xFFF97316) else Color(0xFF94A3B8)
                    )
                },
                label = { 
                    Text(
                        text = screen.title, 
                        color = if (currentRoute == screen.route) Color(0xFFF97316) else Color(0xFF94A3B8)
                    ) 
                },
                selected = currentRoute == screen.route,
                onClick = {
                    if (currentRoute != screen.route) {
                        if (screen.route == Screen.Home.route) {
                            val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                            if (!popped) {
                                navController.navigate(Screen.Home.route) {
                                    launchSingleTop = true
                                }
                            }
                        } else {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) {
                                    saveState = true
                                    inclusive = false
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF0B1120)
                )
            )
        }
    }
}
