package com.example.laundryslot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.laundryslot.auth.AuthConfig
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository(application)

    private val _isLoggedIn = MutableStateFlow(authRepository.isLoggedIn())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userRole = MutableStateFlow(authRepository.getUserRole())
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _studentName = MutableStateFlow(authRepository.getStudentName())
    val studentName: StateFlow<String> = _studentName.asStateFlow()

    private val _studentId = MutableStateFlow(authRepository.getStudentId())
    val studentId: StateFlow<String> = _studentId.asStateFlow()

    fun loginStudent(name: String, id: String): Result<Unit> {
        if (name.isBlank() || id.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both Student Name and Student ID"))
        }
        authRepository.loginStudent(name.trim(), id.trim())
        _isLoggedIn.value = true
        _userRole.value = UserRole.STUDENT
        _studentName.value = name.trim()
        _studentId.value = id.trim()
        return Result.success(Unit)
    }

    fun loginAdmin(username: String, pass: String): Result<Unit> {
        if (username != AuthConfig.ADMIN_USERNAME || pass != AuthConfig.ADMIN_PASSWORD) {
            return Result.failure(IllegalArgumentException("Invalid Admin Username or Password"))
        }
        authRepository.loginAdmin()
        _isLoggedIn.value = true
        _userRole.value = UserRole.ADMIN
        _studentName.value = "Administrator"
        _studentId.value = "ADMIN-01"
        return Result.success(Unit)
    }

    fun logout() {
        authRepository.logout()
        _isLoggedIn.value = false
        _userRole.value = UserRole.STUDENT
        _studentName.value = ""
        _studentId.value = ""
    }
}
