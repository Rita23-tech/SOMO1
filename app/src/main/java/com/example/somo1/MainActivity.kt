package com.example.somo1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

                    Box(modifier = Modifier.fillMaxSize()) {

                        // 1. The background picture, cropped to fill the screen
                        Image(
                            painter = painterResource(id = R.drawable.s_background),  // <-- your file name
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Cream veil so text stays readable (0.85f = 85% solid)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                        )


                        // 3. Your whole app lives inside
                        AppNavHost()
                    }
                }
            }
        }
    }
}