package com.example.laundryslot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundryslot.data.LaundryDatabase
import com.example.laundryslot.data.Machine
import com.example.laundryslot.data.Booking
import com.example.laundryslot.repository.GeminiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class AIViewModel(application: Application) : AndroidViewModel(application) {
    private val geminiRepository = GeminiRepository()
    private val database = LaundryDatabase.getDatabase(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Hello! I'm your LaundrySlot AI assistant. Ask me anything about machine availability, laundry tips, or your bookings!", false)
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val machinesFlow = database.machineDao.getAllMachines()
    private val bookingsFlow = database.bookingDao.getAllBookings()

    private var currentMachines: List<Machine> = emptyList()
    private var currentBookings: List<Booking> = emptyList()

    init {
        viewModelScope.launch {
            machinesFlow.collect { currentMachines = it }
        }
        viewModelScope.launch {
            bookingsFlow.collect { currentBookings = it }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        val userMessage = ChatMessage(text = prompt.trim(), isUser = true)
        _messages.update { it + userMessage }
        _isLoading.value = true

        viewModelScope.launch {
            val result = geminiRepository.sendMessage(prompt.trim(), currentMachines, currentBookings)
            _isLoading.value = false
            result.fold(
                onSuccess = { reply ->
                    val aiMessage = ChatMessage(text = reply, isUser = false)
                    _messages.update { it + aiMessage }
                },
                onFailure = { error ->
                    val errorMessage = ChatMessage(text = "Error: ${error.localizedMessage ?: "Failed to reach Gemini API"}", isUser = false)
                    _messages.update { it + errorMessage }
                }
            )
        }
    }
}
