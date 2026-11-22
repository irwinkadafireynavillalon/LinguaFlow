package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = CyberCyan,
  onPrimary = Color(0xFF00363D),
  primaryContainer = Color(0xFF004F58),
  onPrimaryContainer = Color(0xFF8CF4FF),
  secondary = ShieldGreen,
  onSecondary = Color(0xFF003919),
  secondaryContainer = Color(0xFF005327),
  onSecondaryContainer = Color(0xFF70FF9B),
  tertiary = AlphaGold,
  onTertiary = Color(0xFF452B00),
  tertiaryContainer = Color(0xFF634000),
  onTertiaryContainer = Color(0xFFFFDF9E),
  error = DangerRed,
  onError = Color.White,
  background = DeepBackground,
  onBackground = TextPrimary,
  surface = DarkSurface,
  onSurface = TextPrimary,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = TextSecondary,
  outline = DarkSurfaceBorder
)

private val LightColorScheme = DarkColorScheme // Default to dark cybernetic theme for privacy & orchestrator ambiance

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false, // Keep consistent cyber-protection identity
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = DarkColorScheme,
    typography = Typography,
    content = content
  )
}
