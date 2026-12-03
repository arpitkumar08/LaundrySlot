package com.example.laundryslot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.data.LaundryDatabase
import com.example.laundryslot.data.Machine
import com.example.laundryslot.data.Booking
import com.example.laundryslot.repository.AuthRepository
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
    private val authRepository = AuthRepository(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Hello! I'm your LaundrySlot AI assistant. I can handle all actions: check availability, book or cancel slots, reschedule, and (for admins) add/delete machines or update weather/lunch status!", false)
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

        val trimmed = prompt.trim()
        val userMessage = ChatMessage(text = trimmed, isUser = true)
        _messages.update { it + userMessage }
        _isLoading.value = true

        viewModelScope.launch {
            val lower = trimmed.lowercase()
            val userRole = authRepository.getUserRole()

            val reply = when {
                // Admin CRUD: Create Machine
                userRole == UserRole.ADMIN && (lower.contains("add machine") || lower.contains("add washer") || lower.contains("add dryer")) -> {
                    handleAdminAddMachine(trimmed)
                }
                // Admin CRUD: Delete Machine
                userRole == UserRole.ADMIN && (lower.contains("delete machine") || lower.contains("remove machine") || lower.contains("delete washer")) -> {
                    handleAdminDeleteMachine(trimmed)
                }
                // Admin CRUD: Update Machine Status
                userRole == UserRole.ADMIN && (lower.contains("set") || lower.contains("mark") || lower.contains("status")) && currentMachines.any { lower.contains(it.name.lowercase()) } -> {
                    handleAdminUpdateMachineStatus(trimmed)
                }
                // Admin CRUD: Update Weather or Lunch Break Status
                userRole == UserRole.ADMIN && (lower.contains("weather") || lower.contains("lunch") || lower.contains("break") || lower.contains("accepting")) -> {
                    handleAdminUpdateSystemStatus(trimmed)
                }

                // Customer / Admin CRUD: Delete Booking (Cancel)
                lower.contains("cancel") || lower.contains("drop") || lower.contains("remove") -> {
                    handleCancellationIntent(trimmed)
                }

                // Customer / Admin CRUD: Update Booking (Reschedule)
                lower.contains("reschedule") || lower.contains("change time") -> {
                    handleRescheduleBooking()
                }

                // Customer / Admin CRUD: Create Booking
                lower.contains("book") || lower.contains("reserve") || lower.contains("schedule") -> {
                    handleBookingIntent(trimmed)
                }

                // General Read / Gemini AI fallback
                else -> {
                    val result = geminiRepository.sendMessage(
                        trimmed, 
                        currentMachines, 
                        currentBookings, 
                        database.weatherStatus.value, 
                        database.lunchBreakStatus.value
                    )
                    result.getOrElse { "Error: ${it.localizedMessage}" }
                }
            }

            _isLoading.value = false
            _messages.update { it + ChatMessage(text = reply, isUser = false) }
        }
    }

    private suspend fun handleAdminAddMachine(prompt: String): String {
        val lower = prompt.lowercase()
        val type = if (lower.contains("dryer")) "Dryer" else "Washer"
        val name = if (lower.contains("washer")) "Washer" else if (lower.contains("dryer")) "Dryer" else "Machine"
        val newMachine = Machine(name = "$name (AI Added)", type = type, location = "Block A - Floor 1", status = "Available")
        database.machineDao.insertMachine(newMachine)
        return "Admin Action [CREATE]: Successfully added new $type to inventory!"
    }

    private suspend fun handleAdminDeleteMachine(prompt: String): String {
        val lower = prompt.lowercase()
        val targetMachine = currentMachines.find { lower.contains(it.name.lowercase()) || lower.contains(it.id.toString()) }
            ?: return "Please specify which machine to delete (e.g., 'Delete Washer 3')."

        database.machineDao.deleteMachine(targetMachine)
        return "Admin Action [DELETE]: Successfully removed ${targetMachine.name} from inventory."
    }

    private suspend fun handleAdminUpdateMachineStatus(prompt: String): String {
        val lower = prompt.lowercase()
        val targetMachine = currentMachines.find { lower.contains(it.name.lowercase()) || lower.contains(it.id.toString()) }
            ?: return "Please specify which machine to update (e.g., 'Set Washer 1 to Maintenance')."

        val newStatus = when {
            lower.contains("available") -> "Available"
            lower.contains("occupied") -> "Occupied"
            lower.contains("maintenance") -> "Maintenance"
            else -> "Available"
        }

        database.machineDao.updateMachine(targetMachine.copy(status = newStatus))
        return "Admin Action [UPDATE]: Successfully updated ${targetMachine.name} status to $newStatus."
    }

    private fun handleAdminUpdateSystemStatus(prompt: String): String {
        val lower = prompt.lowercase()
        if (lower.contains("weather") || lower.contains("rain") || lower.contains("accepting")) {
            val weatherText = when {
                lower.contains("rain") -> "Not Accepting - Heavy Rain"
                lower.contains("suspend") -> "Suspended due to Bad Weather"
                else -> "Accepting Clothes - Sunny & Good"
            }
            database.updateWeatherStatus(weatherText)
            return "Admin Action [UPDATE]: Weather & clothes status updated to '$weatherText'."
        } else if (lower.contains("lunch") || lower.contains("break")) {
            val lunchText = if (lower.contains("open") || lower.contains("resume")) "Open / Operating" else "Closed for Lunch (1:00 PM - 2:00 PM)"
            database.updateLunchBreakStatus(lunchText)
            return "Admin Action [UPDATE]: Lunch break status updated to '$lunchText'."
        }
        return "Please specify whether to update weather status or lunch break status."
    }

    private suspend fun handleRescheduleBooking(): String {
        val customerName = authRepository.getCustomerName().ifBlank { "Customer" }
        val userRole = authRepository.getUserRole()
        val activeBookings = currentBookings.filter {
            it.status.equals("Booked", ignoreCase = true) && (userRole == UserRole.ADMIN || it.customerName.equals(customerName, ignoreCase = true))
        }
        if (activeBookings.isEmpty()) {
            return "You have no active bookings to reschedule."
        }
        val targetBooking = activeBookings.first()
        val updated = targetBooking.copy(startTime = "14:00", endTime = "15:00")
        database.bookingDao.updateBooking(updated)
        return "Customer Action [UPDATE]: Successfully rescheduled your booking for Machine #${targetBooking.machineId} to 14:00 - 15:00."
    }

    private suspend fun handleCancellationIntent(prompt: String): String {
        val lower = prompt.lowercase()
        val customerName = authRepository.getCustomerName().ifBlank { "Customer" }

        val activeBookings = currentBookings.filter {
            it.status.equals("Booked", ignoreCase = true) &&
            (authRepository.getUserRole() == UserRole.ADMIN || it.customerName.equals(customerName, ignoreCase = true))
        }

        if (activeBookings.isEmpty()) {
            return "You have no active bookings to cancel right now."
        }

        val mentionedMachine = currentMachines.find { machine ->
            lower.contains(machine.name.lowercase()) ||
            lower.contains("machine #${machine.id}") ||
            lower.contains("machine ${machine.id}") ||
            lower.contains("${machine.type.lowercase()} ${machine.id}") ||
            (lower.contains(machine.type.lowercase()) && lower.contains(machine.id.toString()))
        }

        val targetBooking = if (mentionedMachine != null) {
            activeBookings.find { it.machineId == mentionedMachine.id } ?: run {
                return "You do not have an active booking for ${mentionedMachine.name}."
            }
        } else {
            val matchingTypeBookings = activeBookings.filter { booking ->
                val machine = currentMachines.find { it.id == booking.machineId }
                machine != null && lower.contains(machine.type.lowercase())
            }
            if (matchingTypeBookings.size == 1) {
                matchingTypeBookings.first()
            } else if (matchingTypeBookings.size > 1) {
                return "You have multiple active bookings for that machine type. Please specify the exact machine (e.g. 'Cancel Dryer 1')."
            } else {
                if (activeBookings.size == 1) {
                    activeBookings.first()
                } else {
                    return "Please specify which machine you would like to cancel (e.g. 'Cancel Dryer 1')."
                }
            }
        }

        val updatedBooking = targetBooking.copy(status = "Cancelled")
        database.bookingDao.updateBooking(updatedBooking)

        val machineId = targetBooking.machineId
        val remainingActiveForMachine = currentBookings.filter {
            it.id != targetBooking.id && it.machineId == machineId && it.status.equals("Booked", ignoreCase = true)
        }
        if (remainingActiveForMachine.isEmpty()) {
            val machine = currentMachines.find { it.id == machineId }
            if (machine != null && machine.status.equals("Occupied", true)) {
                database.machineDao.updateMachine(machine.copy(status = "Available"))
            }
        }

        val machine = currentMachines.find { it.id == machineId }
        return "Customer Action [DELETE]: Successfully cancelled your booking for ${machine?.name ?: "Machine #${machineId}"} (${machine?.type ?: ""}). Machine status is now Available."
    }

    private suspend fun handleBookingIntent(prompt: String): String {
        val lower = prompt.lowercase()
        val customerName = authRepository.getCustomerName().ifBlank { "Customer" }
        val date = "2026-12-01"
        val startTime = "10:00"
        val endTime = "11:00"

        val hasSpecificNumber = ".*\\d+.*".toRegex().matches(lower)

        val mentionedMachine = currentMachines.find { machine ->
            lower.contains(machine.name.lowercase()) ||
            lower.contains("machine #${machine.id}") ||
            lower.contains("machine ${machine.id}") ||
            lower.contains("${machine.type.lowercase()} ${machine.id}") ||
            (lower.contains(machine.type.lowercase()) && lower.contains(machine.id.toString()))
        }

        val targetMachines = if (mentionedMachine != null) {
            listOf(mentionedMachine)
        } else if (hasSpecificNumber) {
            return "No machine available for this (Specified machine does not exist)."
        } else {
            if (lower.contains("washer") && lower.contains("dryer")) {
                currentMachines.filter { it.status.equals("Available", true) }
            } else if (lower.contains("washer")) {
                currentMachines.filter { it.type.equals("Washer", true) && it.status.equals("Available", true) }
            } else if (lower.contains("dryer")) {
                currentMachines.filter { it.type.equals("Dryer", true) && it.status.equals("Available", true) }
            } else if (lower.contains("available") || lower.contains("all")) {
                currentMachines.filter { it.status.equals("Available", true) }
            } else {
                val available = currentMachines.filter { it.status.equals("Available", true) }
                if (available.isNotEmpty()) listOf(available.first()) else emptyList()
            }
        }

        if (targetMachines.isEmpty()) {
            return if (mentionedMachine != null) {
                "Machine '${mentionedMachine.name}' does not exist or could not be found."
            } else {
                "No matching available machines found to book right now."
            }
        }

        val results = mutableListOf<String>()
        for (machine in targetMachines) {
            if (!machine.status.equals("Available", true)) {
                return "Cannot book ${machine.name} because it is currently ${machine.status}."
            }

            val newBooking = Booking(
                customerName = customerName,
                machineId = machine.id,
                date = date,
                startTime = startTime,
                endTime = endTime,
                status = "Booked"
            )

            database.bookingDao.insertBooking(newBooking)
            database.machineDao.updateMachine(machine.copy(status = "Occupied"))
            results.add("• Successfully booked ${machine.name} (${machine.type}) for $customerName ($startTime - $endTime)! Status updated to Occupied.")
        }

        return "Booking Results:\n" + results.joinToString("\n")
    }
}
