package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand Indigo Palette
val IndigoPrimary = Color(0xFF4338CA)
val IndigoPrimaryVibrant = Color(0xFF4F46E5)
val IndigoPrimaryLight = Color(0xFFC7D2FE)
val IndigoContainerLight = Color(0xFFEEF2FF)
val OnIndigoContainerLight = Color(0xFF312E81)

val IndigoPrimaryDark = Color(0xFFA5B4FC)
val IndigoContainerDark = Color(0xFF282463)
val OnIndigoContainerDark = Color(0xFFE0E7FF)

// Neutral Slate Surfaces (Light)
val SlateBackgroundLight = Color(0xFFF6F7FB)
val SlateSurfaceLight = Color(0xFFFFFFFF)
val SlateSurfaceVariantLight = Color(0xFFEEF0F6)
val SlateOutlineLight = Color(0xFFE2E6F0)
val SlateOutlineVariantLight = Color(0xFFD5DBE8)
val SlateTextPrimaryLight = Color(0xFF0F172A)
val SlateTextSecondaryLight = Color(0xFF475569)

// Neutral Slate Surfaces (Dark)
val SlateBackgroundDark = Color(0xFF0D111A)
val SlateSurfaceDark = Color(0xFF151B28)
val SlateSurfaceVariantDark = Color(0xFF1E2638)
val SlateOutlineDark = Color(0xFF2B354B)
val SlateOutlineVariantDark = Color(0xFF36425C)
val SlateTextPrimaryDark = Color(0xFFF1F5F9)
val SlateTextSecondaryDark = Color(0xFF94A3B8)

// Secondary / Tertiary Accents
val EmeraldAccentLight = Color(0xFF059669)
val EmeraldContainerLight = Color(0xFFECFDF5)
val EmeraldBorderLight = Color(0xFFA7F3D0)
val OnEmeraldContainerLight = Color(0xFF065F46)

val AmberAccentLight = Color(0xFFD97706)
val AmberContainerLight = Color(0xFFFFFBEB)
val AmberBorderLight = Color(0xFFFDE68A)
val OnAmberContainerLight = Color(0xFF92400E)

val RoseAccentLight = Color(0xFFE11D48)
val RoseContainerLight = Color(0xFFFFF1F2)
val RoseBorderLight = Color(0xFFFECDD3)
val OnRoseContainerLight = Color(0xFF9F1239)

val SkyAccentLight = Color(0xFF0284C7)
val SkyContainerLight = Color(0xFFF0F9FF)
val OnSkyContainerLight = Color(0xFF075985)

val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppGreenDark = Color(0xFF22C55E)

// Dark semantic status tokens
val EmeraldAccentDark = Color(0xFF34D399)
val EmeraldContainerDark = Color(0xFF063A2B)
val EmeraldBorderDark = Color(0xFF065F46)

val AmberAccentDark = Color(0xFFFBBF24)
val AmberContainerDark = Color(0xFF3F2B08)
val AmberBorderDark = Color(0xFF78350F)

val RoseAccentDark = Color(0xFFFB7185)
val RoseContainerDark = Color(0xFF421020)
val RoseBorderDark = Color(0xFF881337)

val SkyAccentDark = Color(0xFF38BDF8)
val SkyContainerDark = Color(0xFF0C2D42)

// Tenant avatar palettes
val AvatarColors = listOf(
    Color(0xFF4F46E5),
    Color(0xFF0891B2),
    Color(0xFF059669),
    Color(0xFFD97706),
    Color(0xFFDB2777),
    Color(0xFF7C3AED),
    Color(0xFF2563EB),
)

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val successBorder: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val warningBorder: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val dangerBorder: Color,
    val onDangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val whatsapp: Color,
    val cardBorder: Color,
    val occupied: Color,
    val occupiedContainer: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
)

val LightSemanticColors = SemanticColors(
    success = EmeraldAccentLight,
    successContainer = EmeraldContainerLight,
    successBorder = EmeraldBorderLight,
    onSuccessContainer = OnEmeraldContainerLight,
    warning = AmberAccentLight,
    warningContainer = AmberContainerLight,
    warningBorder = AmberBorderLight,
    onWarningContainer = OnAmberContainerLight,
    danger = RoseAccentLight,
    dangerContainer = RoseContainerLight,
    dangerBorder = RoseBorderLight,
    onDangerContainer = OnRoseContainerLight,
    info = SkyAccentLight,
    infoContainer = SkyContainerLight,
    onInfoContainer = OnSkyContainerLight,
    whatsapp = WhatsAppGreen,
    cardBorder = SlateOutlineLight,
    occupied = IndigoPrimaryVibrant,
    occupiedContainer = IndigoContainerLight,
    heroScrimStart = Color(0xF5312E81),
    heroScrimEnd = Color(0x993730A3),
)

val DarkSemanticColors = SemanticColors(
    success = EmeraldAccentDark,
    successContainer = EmeraldContainerDark,
    successBorder = EmeraldBorderDark,
    onSuccessContainer = EmeraldAccentDark,
    warning = AmberAccentDark,
    warningContainer = AmberContainerDark,
    warningBorder = AmberBorderDark,
    onWarningContainer = AmberAccentDark,
    danger = RoseAccentDark,
    dangerContainer = RoseContainerDark,
    dangerBorder = RoseBorderDark,
    onDangerContainer = RoseAccentDark,
    info = SkyAccentDark,
    infoContainer = SkyContainerDark,
    onInfoContainer = SkyAccentDark,
    whatsapp = WhatsAppGreenDark,
    cardBorder = SlateOutlineDark,
    occupied = IndigoPrimaryDark,
    occupiedContainer = IndigoContainerDark,
    heroScrimStart = Color(0xF51E1B4B),
    heroScrimEnd = Color(0xB31E1B4B),
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }
