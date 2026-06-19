package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.MainAppContent
import com.example.ui.viewmodel.NotesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NotesViewModel = viewModel()
            
            // Custom robust state backstack
            val backStack = remember { mutableStateListOf<Screen>(Screen.Home) }
            val currentScreen = backStack.last()

            // Custom handle system back press behavior
            BackHandler(enabled = backStack.size > 1) {
                backStack.removeAt(backStack.size - 1)
            }

            MainAppContent(
                viewModel = viewModel,
                currentScreen = currentScreen,
                onNavigate = { route ->
                    backStack.add(route)
                },
                onBack = {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.size - 1)
                    }
                }
            )
        }
    }
}

