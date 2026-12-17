package com.serenade.ariaforge.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.serenade.ariaforge.AccentChoice
import com.termux.R

// Design tokens translated 1:1 from the mockup CSS variables (see docs/MOCKUP-TRANSLATION.md).
val AmoledBlack = Color(0xFF000000)
val CardSurface = Color(0xFF0B0D12)       // --surface
val CardSurfaceHigh = Color(0xFF12151D)   // --surface-2
val Surface3 = Color(0xFF1B202C)          // --surface-3
val BorderToken = Color(0xFF1E2330)       // --border
val BorderStrong = Color(0xFF2D3547)      // --border-strong
val TextMain = Color(0xFFF3F5F8)          // --text
val MutedText = Color(0xFF9AA3B2)         // --text-secondary
val FaintToken = Color(0xFF667085)        // --text-muted
val TermBg = Color(0xFF030406)            // --term-bg
val NavBg = Color(0xEB07080C)             // --nav-bg rgba(7,8,12,.92)

// Mockup font stacks: Inter (UI) and JetBrains Mono (terminal), both OFL, embedded as static instances.
val InterFamily = FontFamily(
    Font(R.font.inter_400, FontWeight.Normal),
    Font(R.font.inter_500, FontWeight.Medium),
    Font(R.font.inter_600, FontWeight.SemiBold),
    Font(R.font.inter_700, FontWeight.Bold)
)
val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono_400, FontWeight.Normal),
    Font(R.font.jetbrains_mono_500, FontWeight.Medium),
    Font(R.font.jetbrains_mono_600, FontWeight.SemiBold)
)

// Tailwind type scale from the mockup: xs 12/16, sm 14/20, base 16/24, lg 18/28, xl 20/28, 2xl 24/32.
private fun inter(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = InterFamily, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

val AriaTypography = Typography(
    displayLarge = inter(24, 32, FontWeight.Bold),
    headlineLarge = inter(20, 28, FontWeight.Bold),
    headlineMedium = inter(18, 28, FontWeight.SemiBold),
    headlineSmall = inter(16, 24, FontWeight.SemiBold),
    titleLarge = inter(18, 28, FontWeight.SemiBold),
    titleMedium = inter(14, 20, FontWeight.SemiBold),
    titleSmall = inter(12, 16, FontWeight.SemiBold),
    bodyLarge = inter(14, 20),
    bodyMedium = inter(13, 18),
    bodySmall = inter(12, 16),
    labelLarge = inter(12, 16, FontWeight.SemiBold),
    labelMedium = inter(11, 14, FontWeight.Medium),
    labelSmall = inter(10, 13, FontWeight.Medium)
)

fun accentColor(choice: AccentChoice): Color = when (choice) {
    AccentChoice.Blue -> Color(0xFF3B82F6)
    AccentChoice.Indigo -> Color(0xFF6366F1)
    AccentChoice.Emerald -> Color(0xFF10B981)
    AccentChoice.Mono -> Color(0xFFF3F4F6)
}

/** --accent-ink */
fun accentInk(choice: AccentChoice): Color = when (choice) {
    AccentChoice.Blue -> Color(0xFF60A5FA)
    AccentChoice.Indigo -> Color(0xFF818CF8)
    AccentChoice.Emerald -> Color(0xFF34D399)
    AccentChoice.Mono -> Color(0xFFF3F4F6)
}

/** --accent-soft */
fun accentSoft(choice: AccentChoice): Color = when (choice) {
    AccentChoice.Blue -> Color(0x293B82F6)
    AccentChoice.Indigo -> Color(0x2E6366F1)
    AccentChoice.Emerald -> Color(0x2610B981)
    AccentChoice.Mono -> Color(0x1FF3F4F6)
}

@Composable
fun AriaForgeTheme(accent: AccentChoice, content: @Composable () -> Unit) {
    val primary = accentColor(accent)
    val scheme = darkColorScheme(
        primary = primary,
        onPrimary = if (accent == AccentChoice.Emerald) Color(0xFF04150E)
            else if (accent == AccentChoice.Mono) Color(0xFF09090B) else Color.White,
        background = AmoledBlack,
        onBackground = TextMain,
        surface = CardSurface,
        onSurface = TextMain,
        surfaceVariant = CardSurfaceHigh,
        onSurfaceVariant = MutedText,
        outline = BorderToken,
        outlineVariant = BorderStrong
    )
    MaterialTheme(colorScheme = scheme, typography = AriaTypography, content = content)
}
