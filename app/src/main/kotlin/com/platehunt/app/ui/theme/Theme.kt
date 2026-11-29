package com.platehunt.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.platehunt.app.data.ThemeMode

// Neon "web3" accents on top of calm, Apple-like neutrals.
val Violet = Color(0xFF7C5CFF)
val Cyan = Color(0xFF22D3EE)
val Pink = Color(0xFFFF4FD8)
val Lime = Color(0xFFB8FF5C)
val Amber = Color(0xFFFFC53D)
val EuBlue = Color(0xFF003399)
val EuYellow = Color(0xFFFFCC00)

@Immutable
data class Glass(
  val background: Brush,
  val glowA: Color,
  val glowB: Color,
  val card: Color,
  val cardBorder: Color,
  val subtle: Color,
  val isDark: Boolean,
)

val LocalGlass = staticCompositionLocalOf {
  Glass(Brush.verticalGradient(listOf(Color.Black, Color.Black)), Violet, Cyan, Color.White, Color.White, Color.Gray, true)
}

val AccentGradient = Brush.linearGradient(listOf(Violet, Pink, Cyan))
val AccentGradientSoft = Brush.linearGradient(listOf(Violet, Cyan))

private val DarkColors = darkColorScheme(
  primary = Violet,
  onPrimary = Color.White,
  secondary = Cyan,
  onSecondary = Color(0xFF00141A),
  tertiary = Pink,
  background = Color(0xFF07070C),
  onBackground = Color(0xFFF4F4F8),
  surface = Color(0xFF111118),
  onSurface = Color(0xFFF4F4F8),
  surfaceVariant = Color(0xFF1C1C26),
  onSurfaceVariant = Color(0xFFA3A3B5),
  surfaceContainerHigh = Color(0xFF191922),
  surfaceContainer = Color(0xFF15151D),
  outline = Color(0xFF3A3A4A),
  error = Color(0xFFFF5A6E),
)

private val LightColors = lightColorScheme(
  primary = Color(0xFF6242F5),
  onPrimary = Color.White,
  secondary = Color(0xFF0891B2),
  tertiary = Color(0xFFD926B4),
  background = Color(0xFFF5F5FA),
  onBackground = Color(0xFF0B0B12),
  surface = Color.White,
  onSurface = Color(0xFF0B0B12),
  surfaceVariant = Color(0xFFEDEDF4),
  onSurfaceVariant = Color(0xFF64647A),
  surfaceContainerHigh = Color(0xFFF0F0F6),
  surfaceContainer = Color(0xFFF7F7FB),
  outline = Color(0xFFD6D6E2),
  error = Color(0xFFE5294A),
)

private val Rounded = FontFamily.SansSerif
private val AppTypography = Typography(
  displayLarge = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.Black, fontSize = 64.sp, letterSpacing = (-2).sp),
  displayMedium = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.Black, fontSize = 44.sp, letterSpacing = (-1.5).sp),
  headlineLarge = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, letterSpacing = (-1).sp),
  headlineMedium = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.5).sp),
  titleLarge = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = (-0.3).sp),
  titleMedium = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
  bodyLarge = TextStyle(fontFamily = Rounded, fontSize = 16.sp),
  bodyMedium = TextStyle(fontFamily = Rounded, fontSize = 14.sp),
  labelLarge = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
  labelMedium = TextStyle(fontFamily = Rounded, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.4.sp),
)

@Composable
fun PlateHuntTheme(mode: ThemeMode, content: @Composable () -> Unit) {
  val dark = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
  }
  val glass = if (dark) Glass(
    background = Brush.verticalGradient(listOf(Color(0xFF0B0A16), Color(0xFF07070C))),
    glowA = Violet.copy(alpha = 0.35f),
    glowB = Cyan.copy(alpha = 0.22f),
    card = Color.White.copy(alpha = 0.06f),
    cardBorder = Color.White.copy(alpha = 0.10f),
    subtle = Color.White.copy(alpha = 0.04f),
    isDark = true,
  ) else Glass(
    background = Brush.verticalGradient(listOf(Color(0xFFF7F5FF), Color(0xFFF2F6FA))),
    glowA = Violet.copy(alpha = 0.18f),
    glowB = Cyan.copy(alpha = 0.16f),
    card = Color.White.copy(alpha = 0.78f),
    cardBorder = Color(0xFF0B0B12).copy(alpha = 0.06f),
    subtle = Color(0xFF0B0B12).copy(alpha = 0.04f),
    isDark = false,
  )
  val colors = if (dark) DarkColors else LightColors
  CompositionLocalProvider(LocalGlass provides glass) {
    MaterialTheme(colorScheme = colors, typography = AppTypography) {
      // Screens draw on our own gradient (not a Surface), so set the default text colour here.
      CompositionLocalProvider(LocalContentColor provides colors.onBackground, content = content)
    }
  }
}
