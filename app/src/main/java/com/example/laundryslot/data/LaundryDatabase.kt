package com.example.laundryslot.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LaundryDatabase(context: Context) {
    private val _machines = MutableStateFlow(
        listOf(
            Machine(id = 1, name = "Washer 1", type = "Washer", location = "Block A - Floor 1", status = "Available"),
            Machine(id = 2, name = "Washer 2", type = "Washer", location = "Block A - Floor 1", status = "Occupied"),
            Machine(id = 3, name = "Dryer 1", type = "Dryer", location = "Block A - Floor 2", status = "Available"),
            Machine(id = 4, name = "Washer 3", type = "Washer", location = "Block B - Floor 1", status = "Maintenance"),
            Machine(id = 5, name = "Dryer 2", type = "Dryer", location = "Block B - Floor 2", status = "Available")
        )
    )

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    private val _weatherStatus = MutableStateFlow("Accepting Clothes - Sunny & Good Weather")
    private val _lunchBreakStatus = MutableStateFlow("Open / Operating (No Lunch Break)")

    val weatherStatus = _weatherStatus.asStateFlow()
    val lunchBreakStatus = _lunchBreakStatus.asStateFlow()

    fun updateWeatherStatus(status: String) {
        _weatherStatus.value = status
    }

    fun updateLunchBreakStatus(status: String) {
        _lunchBreakStatus.value = status
    }

    val machineDao: MachineDao = object : MachineDao {
        override fun getAllMachines(): Flow<List<Machine>> = _machines.asStateFlow()

        override suspend fun insertMachine(machine: Machine) {
            _machines.update { list ->
                val newId = if (list.isEmpty()) 1 else list.maxOf { it.id } + 1
                list + machine.copy(id = newId)
            }
        }

        override suspend fun updateMachine(machine: Machine) {
            _machines.update { list ->
                list.map { if (it.id == machine.id) machine else it }
            }
        }

        override suspend fun deleteMachine(machine: Machine) {
            _machines.update { list -> list.filter { it.id != machine.id } }
        }

        override suspend fun getMachineById(id: Int): Machine? {
            return _machines.value.find { it.id == id }
        }
    }

    val bookingDao: BookingDao = object : BookingDao {
        override fun getAllBookings(): Flow<List<Booking>> = _bookings.asStateFlow()

        override suspend fun insertBooking(booking: Booking) {
            _bookings.update { list ->
                val newId = if (list.isEmpty()) 1 else list.maxOf { it.id } +_bookings.value.size + 1
                list + booking.copy(id = newId)
            }
        }

        override suspend fun updateBooking(booking: Booking) {
            _bookings.update { list ->
                list.map { if (it.id == booking.id) booking else it }
            }
        }

        override suspend fun deleteBooking(booking: Booking) {
            _bookings.update { list -> list.filter { it.id != booking.id } }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: LaundryDatabase? = null

        fun getDatabase(context: Context): LaundryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LaundryDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
