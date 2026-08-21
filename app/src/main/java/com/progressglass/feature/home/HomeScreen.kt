package com.progressglass.feature.home

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressglass.R
import com.progressglass.core.designsystem.*
import com.progressglass.widget.ProgressWidgetReceiver

@Composable
fun HomeScreen(state: ProgressUiState, onSettings: () -> Unit) {
    val level = state.status?.level ?: return
    Crossfade(level, label = "level-theme") { activeLevel ->
        val tokens = activeLevel.visualTokens()
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(tokens.background, Color(0xFF09060F))))) {
            Image(
                painterResource(R.drawable.progress_glass_beacon),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(.52f),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopEnd,
            )
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("PROGRESS GLASS", color = tokens.accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black); Text("Your momentum, reflected.", color = tokens.onSurface.copy(.75f), style = MaterialTheme.typography.bodyMedium) }
                    Surface(color = tokens.surface.copy(.72f), shape = MaterialTheme.shapes.extraLarge) { Text("LV ${activeLevel.value}", Modifier.padding(horizontal = 15.dp, vertical = 10.dp), color = tokens.accent, fontWeight = FontWeight.Black) }
                }
                ProgressStateBadge(activeLevel, Modifier.semantics { contentDescription = "Current progress level: ${activeLevel.displayName}" })
                Spacer(Modifier.height(8.dp))
                GlassCard(tokens, Modifier.fillMaxWidth()) {
                    Text("TODAY'S VERDICT", color = tokens.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                    Spacer(Modifier.height(14.dp))
                    QuoteText(state.message?.text ?: activeLevel.fallbackMessage)
                    Spacer(Modifier.height(26.dp))
                    HorizontalDivider(color = tokens.onSurface.copy(.13f))
                    Spacer(Modifier.height(16.dp)); ProgressValue(state.status.progressValue, state.status.progressLabel)
                }
                state.status.note?.let { Surface(color = Color.Black.copy(.2f), shape = MaterialTheme.shapes.large) { Text(it, Modifier.padding(16.dp), color = tokens.onSurface.copy(.85f), style = MaterialTheme.typography.bodyMedium) } }
                Spacer(Modifier.weight(1f))
                val context = LocalContext.current
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { AppWidgetManager.getInstance(context).requestPinAppWidget(ComponentName(context, ProgressWidgetReceiver::class.java), null, null) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = tokens.accent, contentColor = tokens.background)) { Text("Add widget") }
                    OutlinedButton(onClick = onSettings, modifier = Modifier.weight(.72f), colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.onSurface)) { Text("Control room") }
                }
                Text("Quietly watching. Loudly reacting.", Modifier.align(Alignment.CenterHorizontally).padding(bottom = 10.dp), color = tokens.onSurface.copy(.6f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
