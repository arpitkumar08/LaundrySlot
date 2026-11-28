package com.example.laundryslot.data

import kotlinx.coroutines.flow.Flow

interface BookingDao {
    fun getAllBookings(): Flow<List<Booking>>
    suspend fun insertBooking(booking: Booking)
    suspend fun updateBooking(booking: Booking)
    suspend fun deleteBooking(booking: Booking)
}
