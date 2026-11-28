package com.proyectoclaudita.entreno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.proyectoclaudita.entreno.ui.home.HomeScreen
import com.proyectoclaudita.entreno.ui.theme.EntrenoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EntrenoTheme {
                HomeScreen()
            }
        }
    }
}
