package com.eost92.recetario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.eost92.recetario.ui.navigation.RecetarioNavHost
import com.eost92.recetario.ui.theme.RecetarioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecetarioTheme {
                val navController = rememberNavController()
                val viewModel: RecetaViewModel = viewModel()
                RecetarioNavHost(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}