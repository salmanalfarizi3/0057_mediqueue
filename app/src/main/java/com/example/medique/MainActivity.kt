package com.example.medique

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.medique.navigation.MediQueueNavigator
import com.example.medique.ui.theme.MediqueTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MediqueTheme {
                MediQueueNavigator()
            }
        }
    }
}