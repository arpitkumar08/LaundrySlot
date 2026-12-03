package com.example.laundryslot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundryslot.data.Machine
import com.example.laundryslot.ui.components.LaundryBottomBar
import com.example.laundryslot.viewmodel.AuthViewModel
import com.example.laundryslot.viewmodel.BookingViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSlotScreen(
    viewModel: BookingViewModel,
    authViewModel: AuthViewModel,
    navController: NavController,
    onBack: () -> Unit
) {
    val machines by viewModel.machines.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()
    val currentCustomerName by authViewModel.customerName.collectAsState()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var customerName by remember { mutableStateOf(currentCustomerName) }
    var selectedMachine by remember { mutableStateOf<Machine?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf("2026-12-01") }
    var startTime by remember { mutableStateOf("10:00") }
    var endTime by remember { mutableStateOf("11:00") }

    LaunchedEffect(key1 = true) {
        viewModel.bookingResult.collectLatest { result ->
            result.fold(
                onSuccess = { msg ->
                    snackbarHostState.showSnackbar(msg)
                    onBack()
                },
                onFailure = { err ->
                    snackbarHostState.showSnackbar(err.message ?: "Booking failed")
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Laundry Slot", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text(text = "‹", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1120))
            )
        },
        bottomBar = { LaundryBottomBar(navController = navController, userRole = userRole) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF0B1120)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Select a machine and time slot",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFF97316),
                    unfocusedBorderColor = Color(0xFF94A3B8),
                    focusedLabelColor = Color(0xFFF97316),
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedMachine?.let { "${it.name} (${it.type} - ${it.location})" } ?: "Select Machine",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Machine") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF97316),
                        unfocusedBorderColor = Color(0xFF94A3B8),
                        focusedLabelColor = Color(0xFFF97316),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    machines.forEach { machine ->
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    text = "${machine.name} - ${machine.status}", 
                                    color = if (machine.status.equals("Maintenance", ignoreCase = true)) Color(0xFFEF4444) else Color.White
                                ) 
                            },
                            onClick = {
                                selectedMachine = machine
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFF97316),
                    unfocusedBorderColor = Color(0xFF94A3B8),
                    focusedLabelColor = Color(0xFFF97316),
                    unfocusedLabelColor = Color(0xFF94A3B8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time (HH:MM)") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF97316),
                        unfocusedBorderColor = Color(0xFF94A3B8),
                        focusedLabelColor = Color(0xFFF97316),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time (HH:MM)") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF97316),
                        unfocusedBorderColor = Color(0xFF94A3B8),
                        focusedLabelColor = Color(0xFFF97316),
                        unfocusedLabelColor = Color(0xFF94A3B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    selectedMachine?.let { machine ->
                        viewModel.bookSlot(
                            customerName = customerName,
                            machineId = machine.id,
                            date = date,
                            startTime = startTime,
                            endTime = endTime
                        )
                    } ?: scope.launch { snackbarHostState.showSnackbar("Please select a machine") }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Confirm Booking", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
