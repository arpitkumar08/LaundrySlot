package com.example.laundryslot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundryslot.data.Booking
import com.example.laundryslot.data.LaundryDatabase
import com.example.laundryslot.data.Machine
import com.example.laundryslot.repository.BookingRepository
import com.example.laundryslot.repository.MachineRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookingViewModel(application: Application) : AndroidViewModel(application) {
    private val bookingRepository: BookingRepository
    private val machineRepository: MachineRepository

    val machines: StateFlow<List<Machine>>
    val bookings: StateFlow<List<Booking>>

    private val _bookingResult = MutableSharedFlow<Result<String>>()
    val bookingResult = _bookingResult.asSharedFlow()

    init {
        val database = LaundryDatabase.getDatabase(application)
        bookingRepository = BookingRepository(database.bookingDao)
        machineRepository = MachineRepository(database.machineDao)

        machines = machineRepository.allMachines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        bookings = bookingRepository.allBookings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun bookSlot(
        customerName: String,
        machineId: Int,
        date: String,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            if (customerName.isBlank() || date.isBlank() || startTime.isBlank() || endTime.isBlank()) {
                _bookingResult.emit(Result.failure(Exception("Please fill in all fields")))
                return@launch
            }

            if (startTime >= endTime) {
                _bookingResult.emit(Result.failure(Exception("End time must be later than start time")))
                return@launch
            }

            val machine = machineRepository.getById(machineId)
            if (machine == null || machine.status.equals("Maintenance", ignoreCase = true)) {
                _bookingResult.emit(Result.failure(Exception("Cannot book a machine under maintenance")))
                return@launch
            }

            val existingBookings = bookings.value.filter { 
                it.machineId == machineId && it.date == date && it.status.equals("Booked", ignoreCase = true)
            }

            val hasOverlap = existingBookings.any { existing ->
                startTime < existing.endTime && existing.startTime < endTime
            }

            if (hasOverlap) {
                _bookingResult.emit(Result.failure(Exception("Time slot overlaps with an existing booking")))
                return@launch
            }

            val newBooking = Booking(
                customerName = customerName,
                machineId = machineId,
                date = date,
                startTime = startTime,
                endTime = endTime,
                status = "Booked"
            )

            bookingRepository.insertBooking(newBooking)
            _bookingResult.emit(Result.success("Slot booked successfully!"))
        }
    }

    fun cancelBooking(booking: Booking) {
        viewModelScope.launch {
            val updatedBooking = booking.copy(status = "Cancelled")
            bookingRepository.updateBooking(updatedBooking)
        }
    }
}
