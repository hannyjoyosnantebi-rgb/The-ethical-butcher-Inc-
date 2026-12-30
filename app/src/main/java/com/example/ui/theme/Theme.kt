package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = NavyPrimary,
  onPrimary = OnNavyPrimary,
  primaryContainer = NavyPrimaryContainer,
  onPrimaryContainer = OnNavyPrimaryContainer,
  secondary = TealSecondary,
  onSecondary = OnTealSecondary,
  secondaryContainer = TealSecondaryContainer,
  onSecondaryContainer = OnTealSecondaryContainer,
  tertiary = SkyTertiary,
  onTertiary = OnSkyTertiary,
  tertiaryContainer = SkyTertiaryContainer,
  onTertiaryContainer = OnSkyTertiaryContainer,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = ErrorLight,
  onError = OnErrorLight,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = NavyPrimaryDark,
  onPrimary = OnNavyPrimaryDark,
  primaryContainer = NavyPrimaryContainerDark,
  onPrimaryContainer = OnNavyPrimaryContainerDark,
  secondary = TealSecondaryDark,
  onSecondary = OnTealSecondaryDark,
  secondaryContainer = TealSecondaryContainerDark,
  onSecondaryContainer = OnTealSecondaryContainerDark,
  tertiary = SkyTertiaryDark,
  onTertiary = OnSkyTertiaryDark,
  tertiaryContainer = SkyTertiaryContainerDark,
  onTertiaryContainer = OnSkyTertiaryContainerDark,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = ErrorDark,
  onError = OnErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
