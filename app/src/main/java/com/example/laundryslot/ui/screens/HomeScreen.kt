package com.example.laundryslot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundryslot.ui.components.LaundryBottomBar
import com.example.laundryslot.ui.components.MachineCard
import com.example.laundryslot.viewmodel.AuthViewModel
import com.example.laundryslot.viewmodel.MachineViewModel

@Composable
fun HomeScreen(
    viewModel: MachineViewModel,
    authViewModel: AuthViewModel,
    navController: NavController,
    onNavigateToMachines: () -> Unit,
    onNavigateToBookSlot: () -> Unit
) {
    val total by viewModel.totalMachines.collectAsState()
    val available by viewModel.availableMachinesCount.collectAsState()
    val occupied by viewModel.occupiedMachinesCount.collectAsState()
    val maintenance by viewModel.maintenanceMachinesCount.collectAsState()
    val availableList by viewModel.availableMachinesList.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()
    val studentName by authViewModel.studentName.collectAsState()

    Scaffold(
        bottomBar = { LaundryBottomBar(navController = navController, userRole = userRole) },
        containerColor = Color(0xFF0B1120)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // App Header
            Text(
                text = "Welcome, $studentName",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Role: $userRole | LaundrySlot Dashboard",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dashboard Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(title = "Total", count = total, color = Color(0xFF38BDF8), modifier = Modifier.weight(1f))
                StatCard(title = "Available", count = available, color = Color(0xFF22C55E), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(title = "Occupied", count = occupied, color = Color(0xFFEF4444), modifier = Modifier.weight(1f))
                StatCard(title = "Maintenance", count = maintenance, color = Color(0xFFF97316), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNavigateToBookSlot,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "Book Slot", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                OutlinedButton(
                    onClick = onNavigateToMachines,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF38BDF8)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "View Machines", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Available Machines Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Machines",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onNavigateToMachines) {
                    Text(text = "See All", color = Color(0xFFF97316))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Available Machines List
            if (availableList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No machines available right now", color = Color(0xFF94A3B8))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableList) { machine ->
                        MachineCard(machine = machine)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = title, color = Color(0xFF94A3B8), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = count.toString(), color = color, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}
