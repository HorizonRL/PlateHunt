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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.platehunt.app.data.ThemeMode

// Calm, Apple-like neutrals with one accent taken from the EU plate: road-sign blue + plate yellow.
val PlateBlue = Color(0xFF1F5BD8)
val PlateBlueBright = Color(0xFF3B7BF6)
val PlateYellow = Color(0xFFFFCC00)
val EuBlue = Color(0xFF003399)
val EuYellow = PlateYellow

@Immutable
data class Glass(
  val background: Color,
  val card: Color,
  val cardBorder: Color,
  val subtle: Color,
  val isDark: Boolean,
)

val LocalGlass = staticCompositionLocalOf {
  Glass(Color.Black, Color.White, Color.White, Color.Gray, true)
}

private val DarkColors = darkColorScheme(
  primary = PlateBlueBright,
  onPrimary = Color.White,
  secondary = PlateBlueBright,
  onSecondary = Color.White,
  tertiary = PlateYellow,
  background = Color(0xFF0C0C0D),
  onBackground = Color(0xFFF2F2F2),
  surface = Color(0xFF18181A),
  onSurface = Color(0xFFF2F2F2),
  surfaceVariant = Color(0xFF232325),
  onSurfaceVariant = Color(0xFF98989E),
  surfaceContainerHighest = Color(0xFF2A2A2C),
  surfaceContainerHigh = Color(0xFF232325),
  surfaceContainer = Color(0xFF1C1C1E),
  surfaceContainerLow = Color(0xFF1C1C1E),
  surfaceContainerLowest = Color(0xFF0C0C0D),
  surfaceTint = Color.Transparent,
  primaryContainer = Color(0xFF1B3A73),
  onPrimaryContainer = Color(0xFFDCE6FF),
  secondaryContainer = Color(0xFF2C2C2E),
  onSecondaryContainer = Color(0xFFF2F2F2),
  tertiaryContainer = Color(0xFF4A3B00),
  onTertiaryContainer = Color(0xFFFFE58A),
  inversePrimary = PlateBlue,
  outline = Color(0xFF38383A),
  outlineVariant = Color(0xFF2C2C2E),
  error = Color(0xFFFF453A),
)

private val LightColors = lightColorScheme(
  primary = PlateBlue,
  onPrimary = Color.White,
  secondary = PlateBlue,
  onSecondary = Color.White,
  tertiary = Color(0xFFB38600),
  background = Color(0xFFF2F2F7),
  onBackground = Color(0xFF111113),
  surface = Color.White,
  onSurface = Color(0xFF111113),
  surfaceVariant = Color(0xFFE9E9EE),
  onSurfaceVariant = Color(0xFF6C6C72),
  surfaceContainerHighest = Color(0xFFE5E5EA),
  surfaceContainerHigh = Color(0xFFF0F0F4),
  surfaceContainer = Color(0xFFF7F7FA),
  surfaceContainerLow = Color.White,
  surfaceContainerLowest = Color.White,
  surfaceTint = Color.Transparent,
  primaryContainer = Color(0xFFDCE6FF),
  onPrimaryContainer = Color(0xFF0B2A66),
  secondaryContainer = Color(0xFFE5E5EA),
  onSecondaryContainer = Color(0xFF111113),
  tertiaryContainer = Color(0xFFFFF0B3),
  onTertiaryContainer = Color(0xFF4A3B00),
  inversePrimary = PlateBlueBright,
  outline = Color(0xFFD1D1D6),
  outlineVariant = Color(0xFFE5E5EA),
  error = Color(0xFFD70015),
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
    background = Color(0xFF0C0C0D),
    card = Color(0xFF18181A),
    cardBorder = Color.White.copy(alpha = 0.06f),
    subtle = Color.White.copy(alpha = 0.06f),
    isDark = true,
  ) else Glass(
    background = Color(0xFFF2F2F7),
    card = Color.White,
    cardBorder = Color.Black.copy(alpha = 0.05f),
    subtle = Color.Black.copy(alpha = 0.04f),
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
