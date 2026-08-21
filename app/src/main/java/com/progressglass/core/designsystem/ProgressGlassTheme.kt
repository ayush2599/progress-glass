package com.progressglass.core.designsystem

import androidx.compose.ui.graphics.Color
import com.progressglass.domain.model.ProgressLevel

data class LevelVisualTokens(val background: Color, val surface: Color, val accent: Color, val onSurface: Color)

fun ProgressLevel.visualTokens(): LevelVisualTokens = when (this) {
    ProgressLevel.DISASTER -> LevelVisualTokens(Color(0xFF1B1016), Color(0xFF3B1F2D), Color(0xFFFF7C96), Color(0xFFFFF7FA))
    ProgressLevel.VERY_BAD -> LevelVisualTokens(Color(0xFF201411), Color(0xFF45271E), Color(0xFFFF9D71), Color(0xFFFFF8F5))
    ProgressLevel.BEHIND -> LevelVisualTokens(Color(0xFF1F1A12), Color(0xFF443722), Color(0xFFFFC061), Color(0xFFFFF9ED))
    ProgressLevel.NEUTRAL -> LevelVisualTokens(Color(0xFF17202A), Color(0xFF283848), Color(0xFFB2C7DF), Color(0xFFF4F8FC))
    ProgressLevel.GOOD -> LevelVisualTokens(Color(0xFF10241F), Color(0xFF1D4539), Color(0xFF80D9B5), Color(0xFFF1FFF9))
    ProgressLevel.GREAT -> LevelVisualTokens(Color(0xFF102136), Color(0xFF1E4962), Color(0xFF86D6FF), Color(0xFFF3FBFF))
    ProgressLevel.CRUSHING_IT -> LevelVisualTokens(Color(0xFF21143A), Color(0xFF4C2870), Color(0xFFDAB6FF), Color(0xFFFFF7FF))
}
