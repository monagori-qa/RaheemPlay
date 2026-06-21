package com.example.toddlerplay.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ToddlerColorScheme = lightColorScheme(
  primary = PastelBlue,
  secondary = PastelGreen,
  tertiary = PastelPink,
  background = PastelBackground,
  surface = PastelSurface,
  onPrimary = TextDark,
  onSecondary = TextDark,
  onTertiary = TextDark,
  onBackground = TextDark,
  onSurface = TextDark
)

@Composable
fun ToddlerPlayTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = ToddlerColorScheme,
    typography = Typography,
    content = content
  )
}
