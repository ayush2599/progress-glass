package com.progressglass.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressglass.feature.home.ProgressUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: ProgressUiState,
    onBack: () -> Unit,
    onConnect: (String) -> Unit,
    onSaveSchedule: (Long, Long) -> Unit,
    onSyncNow: () -> Unit,
) {
    var url by rememberSaveable(state.sheetUrl) { mutableStateOf(state.sheetUrl.orEmpty()) }
    var sync by rememberSaveable(state.syncIntervalMinutes) { mutableFloatStateOf(state.syncIntervalMinutes.toFloat()) }
    var rotation by rememberSaveable(state.rotationIntervalMinutes) { mutableFloatStateOf(state.rotationIntervalMinutes.toFloat()) }
    Scaffold(containerColor = Color(0xFF100B1A), topBar = { TopAppBar(title = { Text("Control room", fontWeight = FontWeight.Bold) }, navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("Make the glass yours.", style = MaterialTheme.typography.titleMedium, color = Color(0xFFD6C5FF))
            SettingCard("SOURCE", "Your public Google Sheet") {
                OutlinedTextField(url, { url = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Google Sheet URL") })
                Button(onClick = { onConnect(url) }, enabled = url.isNotBlank() && !state.isConnecting, modifier = Modifier.fillMaxWidth()) { Text(if (state.isConnecting) "Connecting…" else "Save & reconnect") }
            }
            SettingCard("AUTOMATION", "You are always in control") {
                IntervalControl("Check progress", sync.toLong(), "minutes", 15f..120f, 15f) { sync = it }
                IntervalControl("Rotate message", rotation.toLong(), "minutes", 30f..360f, 30f) { rotation = it }
                Button(onClick = { onSaveSchedule(sync.toLong(), rotation.toLong()) }, modifier = Modifier.fillMaxWidth()) { Text("Save schedule") }
                OutlinedButton(onClick = onSyncNow, modifier = Modifier.fillMaxWidth()) { Text("Sync now") }
            }
            SettingCard("ABOUT", "Progress deserves personality") {
                Text("Built with intention by Ayush", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("Progress Glass 0.1.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable private fun SettingCard(eyebrow: String, title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Color(0xFF20162F), shape = MaterialTheme.shapes.extraLarge, tonalElevation = 4.dp) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(eyebrow, color = Color(0xFFCF9FFF), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.titleMedium); content()
        }
    }
}

@Composable private fun IntervalControl(label: String, minutes: Long, suffix: String, range: ClosedFloatingPointRange<Float>, step: Float, onChange: (Float) -> Unit) {
    Column { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label); Text("$minutes $suffix", color = Color(0xFFD6C5FF), fontWeight = FontWeight.Bold) }; Slider(value = minutes.toFloat(), onValueChange = { onChange((it / step).toInt() * step) }, valueRange = range, steps = ((range.endInclusive - range.start) / step).toInt() - 1) }
}
