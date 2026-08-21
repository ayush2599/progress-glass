package com.progressglass.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.hilt.navigation.compose.hiltViewModel
import com.progressglass.feature.home.HomeScreen
import com.progressglass.feature.home.ProgressViewModel
import com.progressglass.feature.onboarding.OnboardingScreen
import com.progressglass.feature.settings.SettingsScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val viewModel: ProgressViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsState()
                var showSettings by rememberSaveable { mutableStateOf(false) }
                BackHandler(enabled = showSettings) { showSettings = false }
                if (state.status == null) OnboardingScreen(state.isConnecting, state.connectionError, viewModel::connect)
                else if (showSettings) SettingsScreen(state, { showSettings = false }, viewModel::connect, viewModel::saveSchedule, viewModel::syncNow)
                else HomeScreen(state) { showSettings = true }
            }
        }
    }
}
