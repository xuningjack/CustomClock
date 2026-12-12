package com.example.android_clock

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android_clock.ui.ClockScreen
import com.example.android_clock.ui.ClockViewModel
import com.example.android_clock.ui.theme.CustomClockTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            val viewModel: ClockViewModel = viewModel(factory = ClockViewModel.factory(this))
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            CustomClockTheme {
                ClockScreen(state)
            }
        }
    }
}
