package com.example.laundryslot.data

import kotlinx.coroutines.flow.Flow

interface MachineDao {
    fun getAllMachines(): Flow<List<Machine>>
    suspend fun insertMachine(machine: Machine)
    suspend fun updateMachine(machine: Machine)
    suspend fun deleteMachine(machine: Machine)
    suspend fun getMachineById(id: Int): Machine?
}
