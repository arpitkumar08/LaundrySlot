package com.example.laundryslot.repository

import com.example.laundryslot.data.Machine
import com.example.laundryslot.data.MachineDao
import kotlinx.coroutines.flow.Flow

class MachineRepository(private val machineDao: MachineDao) {
    val allMachines: Flow<List<Machine>> = machineDao.getAllMachines()

    suspend fun insert(machine: Machine) {
        machineDao.insertMachine(machine)
    }

    suspend fun update(machine: Machine) {
        machineDao.updateMachine(machine)
    }

    suspend fun delete(machine: Machine) {
        machineDao.deleteMachine(machine)
    }

    suspend fun getById(id: Int): Machine? {
        return machineDao.getMachineById(id)
    }
}
