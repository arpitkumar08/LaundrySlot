package com.example.laundryslot.data

data class Booking(
    val id: Int = 0,
    val customerName: String,
    val machineId: Int,
    val date: String,
    val startTime: String,
    val endTime: String,
    val status: String // "Booked" or "Cancelled"
)
