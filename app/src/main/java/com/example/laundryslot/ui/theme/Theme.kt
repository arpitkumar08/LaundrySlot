package com.example.laundryslot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LaundryDarkColorScheme = darkColorScheme(
    primary = OrangePrimary,
    onPrimary = Color.White,
    secondary = AccentBlue,
    background = NavyBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    error = ErrorRed
)

@Composable
fun LaundrySlotTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LaundryDarkColorScheme,
        typography = Typography,
        content = content
    )
}
