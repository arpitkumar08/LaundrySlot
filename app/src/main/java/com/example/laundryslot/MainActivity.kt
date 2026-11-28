package com.example.laundryslot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.laundryslot.navigation.LaundryNavGraph
import com.example.laundryslot.ui.theme.LaundrySlotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaundrySlotTheme {
                LaundryNavGraph()
            }
        }
    }
}
