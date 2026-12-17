package com.serenade.ariaforge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.serenade.ariaforge.AccentChoice

val AmoledBlack = Color(0xFF000000)
val CardSurface = Color(0xFF0B0D12)
val CardSurfaceHigh = Color(0xFF14171F)
val MutedText = Color(0xFF9AA3B2)

fun accentColor(choice: AccentChoice): Color = when (choice) {
    AccentChoice.Blue -> Color(0xFF3B82F6)
    AccentChoice.Indigo -> Color(0xFF6366F1)
    AccentChoice.Emerald -> Color(0xFF10B981)
    AccentChoice.Mono -> Color(0xFFE5E7EB)
}

@Composable
fun AriaForgeTheme(accent: AccentChoice, content: @Composable () -> Unit) {
    val primary = accentColor(accent)
    val scheme = darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        background = AmoledBlack,
        onBackground = Color(0xFFF3F5F8),
        surface = CardSurface,
        onSurface = Color(0xFFF3F5F8),
        surfaceVariant = CardSurfaceHigh,
        onSurfaceVariant = MutedText,
        outline = Color(0xFF1E2330)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
