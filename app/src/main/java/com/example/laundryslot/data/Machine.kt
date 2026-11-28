package com.example.laundryslot.data

data class Machine(
    val id: Int = 0,
    val name: String,
    val type: String, // "Washer" or "Dryer"
    val location: String,
    val status: String // "Available", "Occupied", "Maintenance"
)
