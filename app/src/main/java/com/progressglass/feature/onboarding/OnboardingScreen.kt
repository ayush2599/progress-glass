package com.progressglass.feature.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.progressglass.BuildConfig

@Composable
fun OnboardingScreen(isConnecting: Boolean, error: String?, onConnect: (String) -> Unit) {
    var showConnection by rememberSaveable { mutableStateOf(false) }
    var url by rememberSaveable { mutableStateOf(BuildConfig.DEFAULT_SHEET_URL) }
    Surface { Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        if (!showConnection) {
            Text("Progress should have a personality.", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(18.dp)); Text("When you're winning, it celebrates.\n\nWhen you're slacking, it tells you.", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(32.dp)); Button(onClick = { showConnection = true }, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
        } else {
            Text("Connect your progress sheet", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp)); Text("Paste the URL of a public Google Sheet with STATUS and MESSAGES tabs.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(20.dp)); OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth(), label = { Text("Google Sheet URL") }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Uri), isError = error != null)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)) }
            Spacer(Modifier.height(20.dp)); Button(onClick = { onConnect(url) }, enabled = url.isNotBlank() && !isConnecting, modifier = Modifier.fillMaxWidth()) { if (isConnecting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Connect") }
        }
    } }
}
