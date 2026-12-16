package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralLight,
    onPrimaryContainer = CoralDark,
    secondary = MintPrimary,
    onSecondary = Color.White,
    secondaryContainer = MintLight,
    onSecondaryContainer = MintDark,
    tertiary = TangerinePrimary,
    onTertiary = Color.White,
    tertiaryContainer = TangerineLight,
    onTertiaryContainer = TangerineDark,
    background = CreamBg,
    onBackground = InkDark,
    surface = SoftWhite,
    onSurface = InkDark,
    surfaceVariant = SoftPeachTint,
    onSurfaceVariant = MutedPlum,
    outline = SoftOutline,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5E2233),
    onPrimaryContainer = CoralLight,
    secondary = MintPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF134840),
    onSecondaryContainer = MintLight,
    tertiary = TangerinePrimary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF523510),
    onTertiaryContainer = TangerineLight,
    background = DarkPlumBg,
    onBackground = CreamText,
    surface = DarkPlumSurface,
    onSurface = CreamText,
    surfaceVariant = DarkPlumContainer,
    onSurfaceVariant = Color(0xFFD0C4E0),
    outline = Color(0xFF4C3F69),
  )

val PlayfulShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun NihongoCeriaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = PlayfulShapes,
    content = content,
  )
}
