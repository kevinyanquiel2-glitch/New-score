package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MainScreen
import com.example.ui.theme.BeautiScoreTheme
import com.example.viewmodel.BeautiScoreViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BeautiScoreViewModel by viewModels {
        BeautiScoreViewModel.Factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()

            BeautiScoreTheme(themeMode = settingsState.themeMode) {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

