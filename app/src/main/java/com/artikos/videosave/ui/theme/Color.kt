package com.artikos.videosave.ui.theme

import androidx.compose.ui.graphics.Color

// ── Base surfaces ──────────────────────────────────────────────────────────
val DeepNavy       = Color(0xFF08080F)   // canvas background
val DarkSurface    = Color(0xFF0E0E1A)   // scaffold surface
val CardDark       = Color(0xFF141428)   // card base
val CardDarker     = Color(0xFF0C0C1E)   // elevated card / inner sections
val DividerDark    = Color(0xFF252540)   // subtle dividers

// ── Text ───────────────────────────────────────────────────────────────────
val OnDark         = Color(0xFFF0F0FA)   // primary text
val OnDarkVariant  = Color(0xFF8888B0)   // secondary / hint text

// ── Accents ────────────────────────────────────────────────────────────────
val NeonPurple     = Color(0xFF8B5CF6)   // violet — primary action
val NeonMint       = Color(0xFF22D3EE)   // cyan — secondary / AI badge
val NeonPink       = Color(0xFFEC4899)   // hot pink — error / delete
val NeonGreen      = Color(0xFF10B981)   // emerald — success / saved states
val NeonAmber      = Color(0xFFF59E0B)   // amber — warnings / highlights

// ── Gradient helpers (brand tones used in header banner) ──────────────────
val GradientStart  = Color(0xFF1A0A3E)   // deep violet for header top
val GradientMid    = Color(0xFF0A1845)   // deep blue for header mid
val GradientEnd    = Color(0xFF08080F)   // blends into canvas

// ── Light theme (fallback — app runs dark-only) ────────────────────────────
val VideoSavePrimary              = Color(0xFF6C63FF)
val VideoSaveOnPrimary            = Color(0xFFFFFFFF)
val VideoSavePrimaryContainer     = Color(0xFFE8E4FF)
val VideoSaveOnPrimaryContainer   = Color(0xFF1A0060)
val VideoSaveSecondary            = Color(0xFF22D3EE)
val VideoSaveOnSecondary          = Color(0xFF003826)
val VideoSaveSecondaryContainer   = Color(0xFFB7F5DC)
val VideoSaveBackground           = Color(0xFFF5F5FF)
val VideoSaveOnBackground         = Color(0xFF1A1B2E)
val VideoSaveSurface              = Color(0xFFFFFFFF)
val VideoSaveOnSurface            = Color(0xFF1A1B2E)
val VideoSaveSurfaceVariant       = Color(0xFFE8E4FF)
val VideoSaveOnSurfaceVariant     = Color(0xFF4A4560)
val VideoSaveError                = Color(0xFFFF6584)

// ── Dark theme tokens ──────────────────────────────────────────────────────
val VideoSavePrimaryDark             = NeonPurple
val VideoSaveOnPrimaryDark           = Color(0xFFFFFFFF)
val VideoSavePrimaryContainerDark    = Color(0xFF3D1A8A)
val VideoSaveOnPrimaryContainerDark  = Color(0xFFEDE9FF)
val VideoSaveSecondaryDark           = NeonMint
val VideoSaveBackgroundDark          = DeepNavy
val VideoSaveOnBackgroundDark        = OnDark
val VideoSaveSurfaceDark             = DarkSurface
val VideoSaveOnSurfaceDark           = OnDark
val VideoSaveSurfaceVariantDark      = CardDark
val VideoSaveOnSurfaceVariantDark    = OnDarkVariant
val VideoSaveErrorDark               = NeonPink
