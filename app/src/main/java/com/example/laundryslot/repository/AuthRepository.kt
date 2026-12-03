package com.example.laundryslot.repository

import android.content.Context
import com.example.laundryslot.auth.UserRole

class AuthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("laundry_auth_prefs", Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun getUserRole(): UserRole {
        val roleStr = prefs.getString("user_role", UserRole.CUSTOMER.name) ?: UserRole.CUSTOMER.name
        return try {
            UserRole.valueOf(roleStr)
        } catch (e: Exception) {
            UserRole.CUSTOMER
        }
    }

    fun getCustomerName(): String {
        return prefs.getString("customer_name", "") ?: ""
    }

    fun getCustomerId(): String {
        return prefs.getString("customer_id", "") ?: ""
    }

    fun loginCustomer(name: String, customerId: String) {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_role", UserRole.CUSTOMER.name)
            putString("customer_name", name)
            putString("customer_id", customerId)
            apply()
        }
    }

    fun loginAdmin() {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_role", UserRole.ADMIN.name)
            putString("customer_name", "Administrator")
            putString("customer_id", "ADMIN-01")
            apply()
        }
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
