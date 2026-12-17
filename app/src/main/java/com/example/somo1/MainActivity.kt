package com.example.somo1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.somo1.navigation.AppNavHost
import com.example.somo1.ui.theme.SOMO1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // 1. The theme: gives every screen the coffee colours
            SOMO1Theme {
                // 2. The Surface: paints the whole screen with the theme's background (Cream)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 3. Your whole app lives inside
                    AppNavHost()
                }
            }
        }
    }
}