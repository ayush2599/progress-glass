package com.progressglass.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.TextAlign
import androidx.glance.unit.ColorProvider
import com.progressglass.app.MainActivity
import com.progressglass.domain.model.WidgetState

class ProgressGlanceWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(DpSize(180.dp, 100.dp), DpSize(300.dp, 100.dp), DpSize(300.dp, 180.dp)))
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = WidgetStateReader(context).read()
        provideContent { ProgressWidgetContent(state) }
    }
}

@Composable
private fun ProgressWidgetContent(state: WidgetState?) {
    val size = LocalSize.current
    val configured = state?.level != null
    val colors = state?.level?.let(::widgetColors) ?: widgetColors(Color(0xFF243447), Color.White, Color(0xFFB9D7EA))
    Box(
        modifier = GlanceModifier.fillMaxSize().background(colors.background).cornerRadius(24.dp)
            .clickable(actionStartActivity<MainActivity>()).padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!configured) {
            Column(verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Connect your progress sheet", style = TextStyle(color = colors.foreground, fontWeight = FontWeight.Medium))
                Spacer(GlanceModifier.height(6.dp)); Text("Open Progress Glass to get started.", style = TextStyle(color = colors.muted))
            }
        } else {
            val quote = state.text
            val large = size.height >= 150.dp
            val fontSize = when {
                large && quote.length <= 56 -> 24.sp
                size.width >= 280.dp && quote.length <= 78 -> 20.sp
                quote.length <= 110 -> 17.sp
                else -> 14.sp
            }
            Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Vertical.CenterVertically, horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                if (large && state.progressLabel != null) Text(state.progressLabel, style = TextStyle(color = colors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium))
                Text("“$quote”", maxLines = if (large) 6 else 4, style = TextStyle(color = colors.foreground, fontSize = fontSize, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center))
                if (state.progressValue != null) {
                    Spacer(GlanceModifier.height(if (large) 12.dp else 7.dp))
                    Text(formatProgress(state.progressValue), style = TextStyle(color = colors.muted, fontSize = if (large) 16.sp else 12.sp, fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}

private data class WidgetColors(val background: ColorProvider, val foreground: ColorProvider, val muted: ColorProvider)
private fun widgetColors(background: Color, foreground: Color, muted: Color) = WidgetColors(ColorProvider(background), ColorProvider(foreground), ColorProvider(muted))
private fun widgetColors(level: com.progressglass.domain.model.ProgressLevel) = when (level.value) {
    1 -> widgetColors(Color(0xFF3B1F2D), Color(0xFFFFF7FA), Color(0xFFFFA4B8)); 2 -> widgetColors(Color(0xFF45271E), Color(0xFFFFF8F5), Color(0xFFFFB08A))
    3 -> widgetColors(Color(0xFF443722), Color(0xFFFFF9ED), Color(0xFFFFC96E)); 4 -> widgetColors(Color(0xFF283848), Color(0xFFF4F8FC), Color(0xFFB2C7DF))
    5 -> widgetColors(Color(0xFF1D4539), Color(0xFFF1FFF9), Color(0xFF80D9B5)); 6 -> widgetColors(Color(0xFF1E4962), Color(0xFFF3FBFF), Color(0xFF86D6FF))
    else -> widgetColors(Color(0xFF4C2870), Color(0xFFFFF7FF), Color(0xFFDAB6FF))
}
private fun formatProgress(value: Double) = if (value % 1.0 == 0.0) "${value.toInt()}%" else "$value"
