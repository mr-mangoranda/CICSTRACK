package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
  primary = WelcomeGradientBottom,
  onPrimary = PureWhite,
  secondary = SoftIceBlue,
  onSecondary = WelcomeGradientTop,
  tertiary = SealGoldBorder,
  background = WelcomeGradientTop,
  onBackground = PureWhite,
  surface = WelcomeGradientTop,
  onSurface = PureWhite,
  surfaceVariant = CampusAtmosphereTop,
  onSurfaceVariant = SoftIceBlue,
)

private val LightColorScheme = lightColorScheme(
  primary = PrimaryRoyalBlue,
  onPrimary = PureWhite,
  secondary = WelcomeGradientBottom,
  onSecondary = PureWhite,
  tertiary = SealGoldBorder,
  background = SurfaceLight,
  onBackground = OnSurfaceDark,
  surface = PureWhite,
  onSurface = OnSurfaceDark,
  surfaceVariant = SoftIceBlue,
  onSurfaceVariant = OnSurfaceVariantBlue,
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
