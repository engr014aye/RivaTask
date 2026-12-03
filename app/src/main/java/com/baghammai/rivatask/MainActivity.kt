package com.baghammai.rivatask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.baghammai.rivatask.core.designsystem.RivaTaskTheme
import com.baghammai.rivatask.presentation.navigation.MainNavigationScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as RivaTaskApp).container

        setContent {
            RivaTaskTheme {
                MainNavigationScreen(repository = appContainer.taskRepository)
            }
        }
    }
}
