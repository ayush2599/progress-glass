package com.progressglass.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressglass.domain.model.ProgressLevel

@Composable
fun GlassCard(tokens: LevelVisualTokens, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier, color = tokens.surface.copy(alpha = 0.78f), contentColor = tokens.onSurface, shape = RoundedCornerShape(32.dp), tonalElevation = 8.dp) {
        Column(Modifier.padding(25.dp), content = content)
    }
}

@Composable
fun ProgressStateBadge(level: ProgressLevel, modifier: Modifier = Modifier) {
    val tokens = level.visualTokens()
    Text(level.displayName.uppercase(), modifier.clip(RoundedCornerShape(50)).background(tokens.accent.copy(alpha = .22f)).padding(horizontal = 12.dp, vertical = 7.dp), color = tokens.accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
}

@Composable
fun QuoteText(text: String, modifier: Modifier = Modifier) = Text("“$text”", modifier, style = MaterialTheme.typography.headlineMedium, lineHeight = MaterialTheme.typography.headlineMedium.lineHeight, fontWeight = FontWeight.SemiBold)

@Composable
fun ProgressValue(value: Double?, label: String?, modifier: Modifier = Modifier) {
    if (value != null) Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (value % 1.0 == 0.0) "${value.toInt()}%" else "$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        label?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}
