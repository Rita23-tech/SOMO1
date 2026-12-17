package com.example.somo1.ui.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Maps our coffee colours onto the roles Material uses (buttons, backgrounds, text...)
private val CoffeeColors = lightColorScheme(
    primary = Espresso,          // buttons and highlights
    onPrimary = Cream,           // text on buttons
    secondary = Caramel,
    onSecondary = Cream,
    tertiary = Latte,
    onTertiary = DarkBrown,
    background = Cream,          // screen background
    onBackground = DarkBrown,    // normal text
    surface = Cream,
    onSurface = DarkBrown,
    surfaceVariant = Latte,      // cards
    onSurfaceVariant = DarkBrown,
    error = Rejected,
    onError = Color.White
)

@Composable
fun SOMO1Theme(content: @Composable () -> Unit) {
    // Always the coffee look (no dark mode, no phone-wallpaper colours)
    MaterialTheme(
        colorScheme = CoffeeColors,
        typography = Typography,   // comes from Type.kt in the same folder
        content = content
    )
}