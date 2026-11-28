package com.example.laundryslot.navigation

sealed class Screen(val route: String, val title: String) {
    object Login : Screen("login", "Login")
    object Home : Screen("home", "Home")
    object Machines : Screen("machines", "Machines")
    object BookSlot : Screen("book_slot", "Book")
    object MyBookings : Screen("my_bookings", "Bookings")
    object AiAssistant : Screen("ai_assistant", "AI")
    object Profile : Screen("profile", "Profile")
    object Admin : Screen("admin", "Admin")
}
