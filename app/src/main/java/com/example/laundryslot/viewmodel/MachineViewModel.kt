package com.example.laundryslot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.data.LaundryDatabase
import com.example.laundryslot.data.Machine
import com.example.laundryslot.repository.MachineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MachineViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MachineRepository

    val machines: StateFlow<List<Machine>>

    val totalMachines: StateFlow<Int>
    val availableMachinesCount: StateFlow<Int>
    val occupiedMachinesCount: StateFlow<Int>
    val maintenanceMachinesCount: StateFlow<Int>
    val availableMachinesList: StateFlow<List<Machine>>

    init {
        val machineDao = LaundryDatabase.getDatabase(application).machineDao
        repository = MachineRepository(machineDao)

        machines = repository.allMachines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        totalMachines = machines.map { it.size }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

        availableMachinesCount = machines.map { list -> list.count { it.status.equals("Available", ignoreCase = true) } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

        occupiedMachinesCount = machines.map { list -> list.count { it.status.equals("Occupied", ignoreCase = true) } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

        maintenanceMachinesCount = machines.map { list -> list.count { it.status.equals("Maintenance", ignoreCase = true) } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

        availableMachinesList = machines.map { list -> list.filter { it.status.equals("Available", ignoreCase = true) } }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addMachine(name: String, type: String, location: String, status: String, userRole: UserRole, onError: (String) -> Unit) {
        if (userRole != UserRole.ADMIN) {
            onError("Unauthorized: Only administrators can add machines")
            return
        }
        viewModelScope.launch {
            val machine = Machine(name = name, type = type, location = location, status = status)
            repository.insert(machine)
        }
    }

    fun updateMachine(machine: Machine, userRole: UserRole, onError: (String) -> Unit) {
        if (userRole != UserRole.ADMIN) {
            onError("Unauthorized: Only administrators can update machines")
            return
        }
        viewModelScope.launch {
            repository.update(machine)
        }
    }

    fun deleteMachine(machine: Machine, userRole: UserRole, onError: (String) -> Unit) {
        if (userRole != UserRole.ADMIN) {
            onError("Unauthorized: Only administrators can delete machines")
            return
        }
        viewModelScope.launch {
            repository.delete(machine)
        }
    }
}
