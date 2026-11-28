package com.example.laundryslot.repository

import android.content.Context
import com.example.laundryslot.auth.UserRole

class AuthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("laundry_auth_prefs", Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun getUserRole(): UserRole {
        val roleStr = prefs.getString("user_role", UserRole.STUDENT.name) ?: UserRole.STUDENT.name
        return try {
            UserRole.valueOf(roleStr)
        } catch (e: Exception) {
            UserRole.STUDENT
        }
    }

    fun getStudentName(): String {
        return prefs.getString("student_name", "") ?: ""
    }

    fun getStudentId(): String {
        return prefs.getString("student_id", "") ?: ""
    }

    fun loginStudent(name: String, studentId: String) {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_role", UserRole.STUDENT.name)
            putString("student_name", name)
            putString("student_id", studentId)
            apply()
        }
    }

    fun loginAdmin() {
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_role", UserRole.ADMIN.name)
            putString("student_name", "Administrator")
            putString("student_id", "ADMIN-01")
            apply()
        }
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
