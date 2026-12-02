package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Mode Emerald & Gold
val EmeraldPrimaryLight = Color(0xFF0E5338)
val EmeraldOnPrimaryLight = Color(0xFFFFFFFF)
val EmeraldPrimaryContainerLight = Color(0xFFC7EBD7)
val EmeraldOnPrimaryContainerLight = Color(0xFF002113)

val GoldSecondaryLight = Color(0xFFB8860B)
val GoldOnSecondaryLight = Color(0xFFFFFFFF)
val GoldSecondaryContainerLight = Color(0xFFFBE8A6)
val GoldOnSecondaryContainerLight = Color(0xFF261900)

val SageTertiaryLight = Color(0xFF4A7C59)
val SageOnTertiaryLight = Color(0xFFFFFFFF)

val BackgroundLight = Color(0xFFF7FBF8)
val OnBackgroundLight = Color(0xFF191C1A)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF191C1A)
val SurfaceVariantLight = Color(0xFFDFE9E1)
val OnSurfaceVariantLight = Color(0xFF414942)
val OutlineLight = Color(0xFF717A72)

// Dark Mode Emerald & Gold
val EmeraldPrimaryDark = Color(0xFF4DD596)
val EmeraldOnPrimaryDark = Color(0xFF003822)
val EmeraldPrimaryContainerDark = Color(0xFF005234)
val EmeraldOnPrimaryContainerDark = Color(0xFFC7EBD7)

val GoldSecondaryDark = Color(0xFFF5CE74)
val GoldOnSecondaryDark = Color(0xFF422C00)
val GoldSecondaryContainerDark = Color(0xFF5F4100)
val GoldOnSecondaryContainerDark = Color(0xFFFBE8A6)

val SageTertiaryDark = Color(0xFF96D4A5)
val SageOnTertiaryDark = Color(0xFF00391A)

val BackgroundDark = Color(0xFF101713)
val OnBackgroundDark = Color(0xFFE1E4DF)
val SurfaceDark = Color(0xFF151F19)
val OnSurfaceDark = Color(0xFFE1E4DF)
val SurfaceVariantDark = Color(0xFF243329)
val OnSurfaceVariantDark = Color(0xFFC1CCC2)
val OutlineDark = Color(0xFF8B958D)

// Brand Specific Accents (Royal Emerald, Midnight Teal & Warm Gold)
val RadiantGold = Color(0xFFD4AF37)
val StarGold = Color(0xFFFCD34D)
val WarmGoldLight = Color(0xFFF7DF94)
val WarmGoldDeep = Color(0xFF9A7209)
val DeepEvergreen = Color(0xFF072B1D)
val CardHighlight = Color(0xFF204834)
val EmeraldGreen = Color(0xFF10B981)
val EmeraldDark = Color(0xFF041C14)
val RoyalEmeraldMid = Color(0xFF0B4635)
val MidnightTeal = Color(0xFF0F5257)
val MidnightTealDeep = Color(0xFF072C33)
val MidnightTealSoft = Color(0xFF136A6F)

object NoorGradients {
  fun heroEmeraldTeal(): androidx.compose.ui.graphics.Brush =
    androidx.compose.ui.graphics.Brush.linearGradient(
      colors = listOf(
        EmeraldDark,
        RoyalEmeraldMid,
        MidnightTeal
      )
    )

  fun cardWashEmeraldTeal(alpha: Float = 0.14f): androidx.compose.ui.graphics.Brush =
    androidx.compose.ui.graphics.Brush.linearGradient(
      colors = listOf(
        EmeraldGreen.copy(alpha = alpha),
        MidnightTeal.copy(alpha = alpha * 0.9f),
        RadiantGold.copy(alpha = alpha * 0.45f)
      )
    )

  fun goldBorderBrush(alpha: Float = 0.65f): androidx.compose.ui.graphics.Brush =
    androidx.compose.ui.graphics.Brush.linearGradient(
      colors = listOf(
        StarGold.copy(alpha = alpha),
        RadiantGold.copy(alpha = alpha * 0.85f),
        EmeraldGreen.copy(alpha = alpha * 0.6f)
      )
    )
}


