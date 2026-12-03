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
import com.example.laundryslot.auth.UserRole
import com.example.laundryslot.data.Booking
import com.example.laundryslot.ui.components.LaundryBottomBar
import com.example.laundryslot.viewmodel.AuthViewModel
import com.example.laundryslot.viewmodel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
    viewModel: BookingViewModel,
    authViewModel: AuthViewModel,
    navController: NavController
) {
    val allBookings by viewModel.bookings.collectAsState()
    val machines by viewModel.machines.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()
    val currentCustomerName by authViewModel.customerName.collectAsState()

    val machineMap = remember(machines) { machines.associateBy { it.id } }
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    val bookings = remember(allBookings, userRole, currentCustomerName) {
        if (userRole == UserRole.ADMIN) {
            allBookings
        } else {
            if (currentCustomerName.isNotBlank()) {
                allBookings.filter { 
                    it.customerName.equals(currentCustomerName, ignoreCase = true) || 
                    it.customerName.isBlank() || 
                    it.customerName.equals("Customer", ignoreCase = true) 
                }
            } else {
                allBookings
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (userRole == UserRole.ADMIN) "All Bookings (Admin)" else "My Bookings", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0B1120))
            )
        },
        bottomBar = { LaundryBottomBar(navController = navController, userRole = userRole) },
        containerColor = Color(0xFF0B1120)
    ) { innerPadding ->
        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No bookings found yet.\nBook a slot to get started!",
                    color = Color(0xFF94A3B8),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(bookings) { booking ->
                    val machine = machineMap[booking.machineId]
                    BookingCard(
                        booking = booking,
                        machineName = machine?.name ?: "Unknown Machine",
                        machineType = machine?.type ?: "",
                        onCancel = { bookingToCancel = booking }
                    )
                }
            }
        }

        bookingToCancel.let { booking ->
            if (booking != null) {
                AlertDialog(
                    onDismissRequest = { bookingToCancel = null },
                    containerColor = Color(0xFF1E293B),
                    title = { Text("Cancel Booking", color = Color.White, fontWeight = FontWeight.Bold) },
                    text = { Text("Are you sure you want to cancel this booking?", color = Color(0xFF94A3B8)) },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.cancelBooking(booking)
                                bookingToCancel = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                        ) {
                            Text("Yes, Cancel")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { bookingToCancel = null }) {
                            Text("Keep Booking", color = Color(0xFF94A3B8))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BookingCard(
    booking: Booking,
    machineName: String,
    machineType: String,
    onCancel: () -> Unit
) {
    val isCancelled = booking.status.equals("Cancelled", ignoreCase = true)
    val statusColor = if (isCancelled) Color(0xFFEF4444) else Color(0xFF22C55E)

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
                Text(
                    text = machineName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = booking.status,
                        color = statusColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            Text(
                text = "Type: $machineType",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )

            Text(
                text = "Customer: ${booking.customerName}",
                color = Color(0xFFF8FAFC),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "Date: ${booking.date} | ${booking.startTime} - ${booking.endTime}",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )

            if (!isCancelled) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onCancel,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "Cancel Booking")
                }
            }
        }
    }
}
