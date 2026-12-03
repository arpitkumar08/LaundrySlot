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

    private val _customerName = MutableStateFlow(authRepository.getCustomerName())
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _customerId = MutableStateFlow(authRepository.getCustomerId())
    val customerId: StateFlow<String> = _customerId.asStateFlow()

    fun loginCustomer(name: String, id: String): Result<Unit> {
        if (name.isBlank() || id.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both Customer Name and Customer ID"))
        }
        authRepository.loginCustomer(name.trim(), id.trim())
        _isLoggedIn.value = true
        _userRole.value = UserRole.CUSTOMER
        _customerName.value = name.trim()
        _customerId.value = id.trim()
        return Result.success(Unit)
    }

    fun loginAdmin(username: String, pass: String): Result<Unit> {
        if (username != AuthConfig.ADMIN_USERNAME || pass != AuthConfig.ADMIN_PASSWORD) {
            return Result.failure(IllegalArgumentException("Invalid Admin Username or Password"))
        }
        authRepository.loginAdmin()
        _isLoggedIn.value = true
        _userRole.value = UserRole.ADMIN
        _customerName.value = "Administrator"
        _customerId.value = "ADMIN-01"
        return Result.success(Unit)
    }

    fun logout() {
        authRepository.logout()
        _isLoggedIn.value = false
        _userRole.value = UserRole.CUSTOMER
        _customerName.value = ""
        _customerId.value = ""
    }
}
