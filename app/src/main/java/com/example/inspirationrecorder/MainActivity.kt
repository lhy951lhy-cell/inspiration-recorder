package com.example.inspirationrecorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.inspirationrecorder.ui.navigation.NavGraph
import com.example.inspirationrecorder.ui.theme.InspirationRecorderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InspirationRecorderTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
