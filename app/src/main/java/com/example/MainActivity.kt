package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.ExoticPetRepository
import com.example.ui.SnekUpViewModel
import com.example.ui.SnekUpViewModelFactory
import com.example.ui.screens.MainAppContainer
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize databases
        val database = AppDatabase.getDatabase(this)
        val repository = ExoticPetRepository(
            petDao = database.petDao(),
            logDao = database.logDao(),
            feederDao = database.feederDao(),
            context = this
        )

        // 2. ViewModel instantiation
        val viewModel = ViewModelProvider(
            this,
            SnekUpViewModelFactory(application, repository)
        )[SnekUpViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContainer(viewModel = viewModel)
                }
            }
        }
    }
}
