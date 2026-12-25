package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Obsidian dark palette for SR Social
val ObsidianBlack = Color(0xFF09090D)
val ObsidianSurface = Color(0xFF111117)
val ObsidianSurfaceElevated = Color(0xFF191922)
val ObsidianSurfaceHigh = Color(0xFF22222E)
val ObsidianSurfaceHighest = Color(0xFF2B2B3A)
val ObsidianOutline = Color(0xFF272736)
val ObsidianOutlineVariant = Color(0xFF1D1D28)

val TextPrimary = Color(0xFFF7F7FA)
val TextSecondary = Color(0xFFA0A0B2)
val TextMuted = Color(0xFF707084)

// Brand Accents
val SrRose = Color(0xFFFF3B6B)
val SrCoral = Color(0xFFFF8A3D)
val SrViolet = Color(0xFFB35CFF)
val SrAmber = Color(0xFFFFB547)
val SrVerifiedBlue = Color(0xFF3EA6FF)
val SrSuccess = Color(0xFF2ED573)
val AuthErrorText = Color(0xFFFFB4C6)

val StoryRingGradient = Brush.sweepGradient(
    colors = listOf(
        SrViolet,
        SrRose,
        SrCoral,
        SrAmber,
        SrRose,
        SrViolet,
    )
)

val BrandAccentGradient = Brush.linearGradient(
    colors = listOf(
        SrViolet,
        SrRose,
        SrCoral,
    )
)

val HeartBurstGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFF2E63),
        Color(0xFFFF7A45),
    )
)
