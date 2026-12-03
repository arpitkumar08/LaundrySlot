package com.example.laundryslot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundryslot.data.Machine
import com.example.laundryslot.ui.components.LaundryBottomBar
import com.example.laundryslot.viewmodel.AuthViewModel
import com.example.laundryslot.viewmodel.MachineViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    machineViewModel: MachineViewModel,
    authViewModel: AuthViewModel,
    navController: NavController
) {
    val machines by machineViewModel.machines.collectAsState()
    val weatherStatus by machineViewModel.weatherStatus.collectAsState()
    val lunchBreakStatus by machineViewModel.lunchBreakStatus.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingMachine by remember { mutableStateOf<Machine?>(null) }
    var machineToDelete by remember { mutableStateOf<Machine?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var typeInput by remember { mutableStateOf("Washer") }
    var locationInput by remember { mutableStateOf("") }
    var statusInput by remember { mutableStateOf("Available") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin - Manage Machines", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1120))
            )
        },
        bottomBar = { LaundryBottomBar(navController = navController, userRole = userRole) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    nameInput = ""
                    typeInput = "Washer"
                    locationInput = ""
                    statusInput = "Available"
                    editingMachine = null
                    showAddDialog = true
                },
                containerColor = Color(0xFFF97316),
                contentColor = Color.White
            ) {
                Text(text = "+", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0B1120)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Weather & Clothes Acceptance Status",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Current: $weatherStatus",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    machineViewModel.updateWeatherStatus("Accepting Clothes - Sunny & Good", userRole) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Accepting", fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    machineViewModel.updateWeatherStatus("Not Accepting - Heavy Rain", userRole) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Rain / Pause", fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    machineViewModel.updateWeatherStatus("Suspended due to Bad Weather", userRole) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Suspended", fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Lunch Break Management Card for Admin
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Lunch Break Status",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Current: $lunchBreakStatus",
                            color = Color(0xFF94A3B8),
                            fontSize = 14.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    machineViewModel.updateLunchBreakStatus("Open / Operating (No Lunch Break)", userRole) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Open", fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    machineViewModel.updateLunchBreakStatus("Closed for Lunch (1:00 PM - 2:00 PM)", userRole) { err ->
                                        scope.launch { snackbarHostState.showSnackbar(err) }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Lunch Break", fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (machines.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No machines found", color = Color(0xFF94A3B8))
                    }
                }
            } else {
                items(machines) { machine ->
                    AdminMachineCard(
                        machine = machine,
                        onEdit = {
                            editingMachine = machine
                            nameInput = machine.name
                            typeInput = machine.type
                            locationInput = machine.location
                            statusInput = machine.status
                            showAddDialog = true
                        },
                        onDelete = { machineToDelete = machine },
                        onStatusChange = { newStatus ->
                            machineViewModel.updateMachine(
                                machine.copy(status = newStatus),
                                userRole = userRole,
                                onError = { errMsg ->
                                    scope.launch { snackbarHostState.showSnackbar(errMsg) }
                                }
                            )
                        }
                    )
                }
            }
        }

        // Add / Edit Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                containerColor = Color(0xFF1E293B),
                title = {
                    Text(
                        text = if (editingMachine == null) "Add New Machine" else "Edit Machine",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Machine Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFF97316),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedLabelColor = Color(0xFFF97316),
                                unfocusedLabelColor = Color(0xFF94A3B8),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = typeInput,
                            onValueChange = { typeInput = it },
                            label = { Text("Type (Washer/Dryer)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFF97316),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedLabelColor = Color(0xFFF97316),
                                unfocusedLabelColor = Color(0xFF94A3B8),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = locationInput,
                            onValueChange = { locationInput = it },
                            label = { Text("Location") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFF97316),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedLabelColor = Color(0xFFF97316),
                                unfocusedLabelColor = Color(0xFF94A3B8),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = statusInput,
                            onValueChange = { statusInput = it },
                            label = { Text("Status (Available/Occupied/Maintenance)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFF97316),
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedLabelColor = Color(0xFFF97316),
                                unfocusedLabelColor = Color(0xFF94A3B8),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (nameInput.isNotBlank()) {
                                if (editingMachine == null) {
                                    machineViewModel.addMachine(
                                        name = nameInput,
                                        type = typeInput,
                                        location = locationInput,
                                        status = statusInput,
                                        userRole = userRole,
                                        onError = { errMsg ->
                                            scope.launch { snackbarHostState.showSnackbar(errMsg) }
                                        }
                                    )
                                } else {
                                    machineViewModel.updateMachine(
                                        editingMachine!!.copy(
                                            name = nameInput,
                                            type = typeInput,
                                            location = locationInput,
                                            status = statusInput
                                        ),
                                        userRole = userRole,
                                        onError = { errMsg ->
                                            scope.launch { snackbarHostState.showSnackbar(errMsg) }
                                        }
                                    )
                                }
                                showAddDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316))
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        machineToDelete.let { machine ->
            if (machine != null) {
                AlertDialog(
                    onDismissRequest = { machineToDelete = null },
                    containerColor = Color(0xFF1E293B),
                    title = { Text("Delete Machine", color = Color.White, fontWeight = FontWeight.Bold) },
                    text = { Text("Are you sure you want to delete ${machine.name}?", color = Color(0xFF94A3B8)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                machineViewModel.deleteMachine(
                                    machine,
                                    userRole = userRole,
                                    onError = { errMsg ->
                                        scope.launch { snackbarHostState.showSnackbar(errMsg) }
                                    }
                                )
                                machineToDelete = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                        ) {
                            Text("Delete")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { machineToDelete = null }) {
                            Text("Cancel", color = Color(0xFF94A3B8))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AdminMachineCard(
    machine: Machine,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStatusChange: (String) -> Unit
) {
    val statusColor = when (machine.status.lowercase()) {
        "available" -> Color(0xFF22C55E)
        "occupied" -> Color(0xFFEF4444)
        else -> Color(0xFFF97316)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = machine.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "${machine.type} • ${machine.location}", color = Color(0xFF94A3B8), fontSize = 14.sp)
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = machine.status, color = statusColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusButton("Available", machine.status, Color(0xFF22C55E), onStatusChange)
                    StatusButton("Occupied", machine.status, Color(0xFFEF4444), onStatusChange)
                    StatusButton("Maintenance", machine.status, Color(0xFFF97316), onStatusChange)
                }

                Row {
                    TextButton(onClick = onEdit) {
                        Text("Edit", color = Color(0xFF38BDF8))
                    }
                    TextButton(onClick = onDelete) {
                        Text("Delete", color = Color(0xFFEF4444))
                    }
                }
            }
        }
    }
}

@Composable
fun StatusButton(statusText: String, currentStatus: String, color: Color, onClick: (String) -> Unit) {
    val isSelected = statusText.equals(currentStatus, ignoreCase = true)
    OutlinedButton(
        onClick = { onClick(statusText) },
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent,
            contentColor = color
        ),
        modifier = Modifier.height(32.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(text = statusText.take(3), fontSize = 11.sp)
    }
}
