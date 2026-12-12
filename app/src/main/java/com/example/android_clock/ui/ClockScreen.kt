package com.example.android_clock.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import com.example.android_clock.ui.theme.CustomClockTheme

@Composable
fun ClockScreen(
    state: ClockUiState,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .clearAndSetSemantics {
                contentDescription = state.contentDescription
            },
    ) {
        val landscape = maxWidth > maxHeight
        val side = if (landscape) {
            minOf(maxHeight * 0.92f, maxWidth * 0.46f)
        } else {
            minOf(maxWidth * 0.86f, maxHeight * 0.58f)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(scroll)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (landscape) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnalogClock(
                        hourDegrees = state.hourDegrees,
                        minuteDegrees = state.minuteDegrees,
                        secondDegrees = state.secondDegrees,
                        modifier = Modifier.size(side),
                    )
                    Spacer(Modifier.width(36.dp))
                    ClockReadout(
                        state = state,
                        modifier = Modifier.widthIn(max = 320.dp),
                    )
                }
            } else {
                AnalogClock(
                    hourDegrees = state.hourDegrees,
                    minuteDegrees = state.minuteDegrees,
                    secondDegrees = state.secondDegrees,
                    modifier = Modifier.size(side),
                )
                Spacer(Modifier.height(28.dp))
                ClockReadout(state = state)
            }
        }
    }
}

@Composable
private fun ClockReadout(
    state: ClockUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = state.digitalTime,
            style = MaterialTheme.typography.displaySmall.copy(
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = state.dateLine,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f),
            textAlign = TextAlign.Center,
        )
    }
}

private val PreviewState = ClockUiState(
    hourDegrees = 305.25f,
    minuteDegrees = 63f,
    secondDegrees = 180f,
    digitalTime = "10:10:30",
    dateLine = "Saturday, December 12, 2026",
    contentDescription = "10:10:30, Saturday, December 12, 2026",
)

@Preview(name = "Phone", widthDp = 360, heightDp = 800)
@Preview(name = "Landscape", widthDp = 800, heightDp = 360)
@Preview(name = "Tablet", widthDp = 800, heightDp = 1280)
@Preview(name = "Dark", widthDp = 360, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClockScreenPreview() {
    CustomClockTheme {
        ClockScreen(PreviewState)
    }
}
