package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NutsKingDarkColorScheme = darkColorScheme(
  primary = GoldPrimary,
  onPrimary = ObsidianBlack,
  primaryContainer = GoldContainer,
  onPrimaryContainer = GoldBright,
  secondary = EmeraldAction,
  onSecondary = ObsidianBlack,
  secondaryContainer = ColorTokens.SecondaryContainer,
  onSecondaryContainer = TextPrimary,
  tertiary = ClubChipViolet,
  onTertiary = ObsidianBlack,
  background = MidnightNavy,
  onBackground = TextPrimary,
  surface = DeepNavyCard,
  onSurface = TextPrimary,
  surfaceVariant = ElevatedNavy,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianBlack,
  surfaceContainerLow = MidnightNavy,
  surfaceContainer = DeepNavyCard,
  surfaceContainerHigh = SurfaceNavy,
  surfaceContainerHighest = ElevatedNavy,
  outline = BorderNavy,
  outlineVariant = ColorTokens.OutlineVariant,
  error = CrimsonAction,
  onError = TextPrimary,
)

private object ColorTokens {
  val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF103429)
  val OutlineVariant = androidx.compose.ui.graphics.Color(0xFF1B2840)
}

val NutsKingShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun NutsKingTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = NutsKingDarkColorScheme,
    typography = NutsKingTypography,
    shapes = NutsKingShapes,
    content = content,
  )
}
