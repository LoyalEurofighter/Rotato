package com.rotato.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Raw ARGB hex constants for the Fresh Meadow palette (light and dark).
 *
 * Kept as plain [Long] values so pure JVM unit tests (e.g. WCAG contrast verification)
 * can inspect every token without Android or Compose runtime dependencies.
 */
object RotatoColorHex {

    // Light theme tokens
    const val LIGHT_BACKGROUND = 0xFFF4F7F2L
    const val LIGHT_SURFACE = 0xFFFFFFFFL
    const val LIGHT_SURFACE_VARIANT = 0xFFE9F0E8L
    const val LIGHT_ON_SURFACE = 0xFF1F2A24L
    // Darkened slightly from #5E6B63 to #536058 so onSurfaceVariant passes WCAG AA (>= 4.5:1)
    // on all surfaces including lavender (#E8E3F7).
    const val LIGHT_ON_SURFACE_VARIANT = 0xFF536058L
    const val LIGHT_PRIMARY = 0xFF2F6B50L
    const val LIGHT_ON_PRIMARY = 0xFFFFFFFFL
    const val LIGHT_PRIMARY_CONTAINER = 0xFFDDEFE3L
    const val LIGHT_ON_PRIMARY_CONTAINER = 0xFF102A1EL
    const val LIGHT_SECONDARY = 0xFF3E6373L
    const val LIGHT_ON_SECONDARY = 0xFFFFFFFFL
    const val LIGHT_SECONDARY_CONTAINER = 0xFFDCEBF5L
    const val LIGHT_ON_SECONDARY_CONTAINER = 0xFF132631L
    const val LIGHT_TERTIARY = 0xFF5B4E8CL
    const val LIGHT_ON_TERTIARY = 0xFFFFFFFFL
    const val LIGHT_TERTIARY_CONTAINER = 0xFFE8E3F7L
    const val LIGHT_ON_TERTIARY_CONTAINER = 0xFF201A38L

    const val LIGHT_MINT_CONTAINER = 0xFFDDEFE3L
    const val LIGHT_PEACH_CONTAINER = 0xFFFFE6D6L
    const val LIGHT_LAVENDER_CONTAINER = 0xFFE8E3F7L
    const val LIGHT_SKY_CONTAINER = 0xFFDCEBF5L

    const val LIGHT_OUTLINE = 0xFFCFDDD2L
    // >= 3:1 against both light surface (#FFFFFF) and light background (#F4F7F2)
    const val LIGHT_OUTLINE_STRONG = 0xFF74837AL

    const val LIGHT_ERROR = 0xFFB83227L
    const val LIGHT_ON_ERROR = 0xFFFFFFFFL
    const val LIGHT_ERROR_CONTAINER = 0xFFFDE2DFL
    const val LIGHT_ON_ERROR_CONTAINER = 0xFF410E0BL

    // Dark theme tokens
    const val DARK_BACKGROUND = 0xFF0F1713L
    const val DARK_SURFACE = 0xFF1E2A24L
    const val DARK_SURFACE_VARIANT = 0xFF26352EL
    const val DARK_ON_SURFACE = 0xFFE6EEE8L
    const val DARK_ON_SURFACE_VARIANT = 0xFFA7B5ACL
    const val DARK_PRIMARY = 0xFF8FD1ACL
    const val DARK_ON_PRIMARY = 0xFF0A2418L
    const val DARK_PRIMARY_CONTAINER = 0xFF1F3A2EL
    const val DARK_ON_PRIMARY_CONTAINER = 0xFFDDEFE3L
    const val DARK_SECONDARY = 0xFF8DBDE3L
    const val DARK_ON_SECONDARY = 0xFF0D2536L
    const val DARK_SECONDARY_CONTAINER = 0xFF1F3345L
    const val DARK_ON_SECONDARY_CONTAINER = 0xFFDCEBF5L
    const val DARK_TERTIARY = 0xFFC0B3F2L
    const val DARK_ON_TERTIARY = 0xFF211842L
    const val DARK_TERTIARY_CONTAINER = 0xFF2E2A47L
    const val DARK_ON_TERTIARY_CONTAINER = 0xFFE8E3F7L

    const val DARK_MINT_CONTAINER = 0xFF1F3A2EL
    const val DARK_PEACH_CONTAINER = 0xFF3F2A20L
    const val DARK_LAVENDER_CONTAINER = 0xFF2E2A47L
    const val DARK_SKY_CONTAINER = 0xFF1F3345L

    const val DARK_OUTLINE = 0xFF34443BL
    // >= 3:1 against dark surface (#1E2A24) and dark background (#0F1713)
    const val DARK_OUTLINE_STRONG = 0xFF6B7C72L

    const val DARK_ERROR = 0xFFF2B8B5L
    const val DARK_ON_ERROR = 0xFF5C110CL
    const val DARK_ERROR_CONTAINER = 0xFF521B18L
    const val DARK_ON_ERROR_CONTAINER = 0xFFFDE2DFL

    // Member avatar fills (identical across light and dark so identity never shifts)
    const val AVATAR_INK_LIGHT = 0xFF1F2A24L
    const val AVATAR_INK_DARK = 0xFF10201AL

    val MEMBER_AVATAR_FILLS: List<Long> = listOf(
        0xFFF7C6D4L, // 0: Rose (Mia)
        0xFFBFE3CBL, // 1: Mint (Alex)
        0xFFBFDDF2L, // 2: Sky (Sam)
        0xFFFFD9A8L, // 3: Apricot (Noor)
        0xFFDDD4F7L, // 4: Lavender
        0xFFBCEBE6L, // 5: Seafoam
        0xFFF7E8A4L, // 6: Buttercup
        0xFFFCD2C0L  // 7: Coral
    )

    // Light chart colors tuned to >= 3.0:1 on white (#FFFFFF) and light background (#F4F7F2)
    val MEMBER_CHART_LIGHT: List<Long> = listOf(
        0xFFB54F6EL, // 0: Rose
        0xFF2F6B50L, // 1: Forest Mint
        0xFF3571A2L, // 2: Ocean Sky
        0xFFB0621BL, // 3: Warm Ochre
        0xFF6A51ADL, // 4: Iris Lavender
        0xFF1E756EL, // 5: Deep Seafoam
        0xFF8C6B0AL, // 6: Harvest Gold
        0xFFB55131L  // 7: Terracotta Coral
    )

    // Dark chart colors tuned to >= 3.0:1 on dark surface (#1E2A24) and background (#0F1713)
    val MEMBER_CHART_DARK: List<Long> = listOf(
        0xFFE79AB2L, // 0: Rose
        0xFF8FD1ACL, // 1: Mint
        0xFF8DBDE3L, // 2: Sky
        0xFFF0B97FL, // 3: Apricot
        0xFFC0B3F2L, // 4: Lavender
        0xFF7CD4CCL, // 5: Seafoam
        0xFFE3C968L, // 6: Buttercup
        0xFFF0A388L  // 7: Coral
    )
}

// Light Color tokens
val MeadowLightBackground = Color(RotatoColorHex.LIGHT_BACKGROUND)
val MeadowLightSurface = Color(RotatoColorHex.LIGHT_SURFACE)
val MeadowLightSurfaceVariant = Color(RotatoColorHex.LIGHT_SURFACE_VARIANT)
val MeadowLightOnSurface = Color(RotatoColorHex.LIGHT_ON_SURFACE)
val MeadowLightOnSurfaceVariant = Color(RotatoColorHex.LIGHT_ON_SURFACE_VARIANT)
val MeadowLightPrimary = Color(RotatoColorHex.LIGHT_PRIMARY)
val MeadowLightOnPrimary = Color(RotatoColorHex.LIGHT_ON_PRIMARY)
val MeadowLightPrimaryContainer = Color(RotatoColorHex.LIGHT_PRIMARY_CONTAINER)
val MeadowLightOnPrimaryContainer = Color(RotatoColorHex.LIGHT_ON_PRIMARY_CONTAINER)
val MeadowLightSecondary = Color(RotatoColorHex.LIGHT_SECONDARY)
val MeadowLightOnSecondary = Color(RotatoColorHex.LIGHT_ON_SECONDARY)
val MeadowLightSecondaryContainer = Color(RotatoColorHex.LIGHT_SECONDARY_CONTAINER)
val MeadowLightOnSecondaryContainer = Color(RotatoColorHex.LIGHT_ON_SECONDARY_CONTAINER)
val MeadowLightTertiary = Color(RotatoColorHex.LIGHT_TERTIARY)
val MeadowLightOnTertiary = Color(RotatoColorHex.LIGHT_ON_TERTIARY)
val MeadowLightTertiaryContainer = Color(RotatoColorHex.LIGHT_TERTIARY_CONTAINER)
val MeadowLightOnTertiaryContainer = Color(RotatoColorHex.LIGHT_ON_TERTIARY_CONTAINER)
val MeadowLightMintContainer = Color(RotatoColorHex.LIGHT_MINT_CONTAINER)
val MeadowLightPeachContainer = Color(RotatoColorHex.LIGHT_PEACH_CONTAINER)
val MeadowLightLavenderContainer = Color(RotatoColorHex.LIGHT_LAVENDER_CONTAINER)
val MeadowLightSkyContainer = Color(RotatoColorHex.LIGHT_SKY_CONTAINER)
val MeadowLightOutline = Color(RotatoColorHex.LIGHT_OUTLINE)
val MeadowLightOutlineStrong = Color(RotatoColorHex.LIGHT_OUTLINE_STRONG)
val MeadowLightError = Color(RotatoColorHex.LIGHT_ERROR)
val MeadowLightOnError = Color(RotatoColorHex.LIGHT_ON_ERROR)
val MeadowLightErrorContainer = Color(RotatoColorHex.LIGHT_ERROR_CONTAINER)
val MeadowLightOnErrorContainer = Color(RotatoColorHex.LIGHT_ON_ERROR_CONTAINER)

// Dark Color tokens
val MeadowDarkBackground = Color(RotatoColorHex.DARK_BACKGROUND)
val MeadowDarkSurface = Color(RotatoColorHex.DARK_SURFACE)
val MeadowDarkSurfaceVariant = Color(RotatoColorHex.DARK_SURFACE_VARIANT)
val MeadowDarkOnSurface = Color(RotatoColorHex.DARK_ON_SURFACE)
val MeadowDarkOnSurfaceVariant = Color(RotatoColorHex.DARK_ON_SURFACE_VARIANT)
val MeadowDarkPrimary = Color(RotatoColorHex.DARK_PRIMARY)
val MeadowDarkOnPrimary = Color(RotatoColorHex.DARK_ON_PRIMARY)
val MeadowDarkPrimaryContainer = Color(RotatoColorHex.DARK_PRIMARY_CONTAINER)
val MeadowDarkOnPrimaryContainer = Color(RotatoColorHex.DARK_ON_PRIMARY_CONTAINER)
val MeadowDarkSecondary = Color(RotatoColorHex.DARK_SECONDARY)
val MeadowDarkOnSecondary = Color(RotatoColorHex.DARK_ON_SECONDARY)
val MeadowDarkSecondaryContainer = Color(RotatoColorHex.DARK_SECONDARY_CONTAINER)
val MeadowDarkOnSecondaryContainer = Color(RotatoColorHex.DARK_ON_SECONDARY_CONTAINER)
val MeadowDarkTertiary = Color(RotatoColorHex.DARK_TERTIARY)
val MeadowDarkOnTertiary = Color(RotatoColorHex.DARK_ON_TERTIARY)
val MeadowDarkTertiaryContainer = Color(RotatoColorHex.DARK_TERTIARY_CONTAINER)
val MeadowDarkOnTertiaryContainer = Color(RotatoColorHex.DARK_ON_TERTIARY_CONTAINER)
val MeadowDarkMintContainer = Color(RotatoColorHex.DARK_MINT_CONTAINER)
val MeadowDarkPeachContainer = Color(RotatoColorHex.DARK_PEACH_CONTAINER)
val MeadowDarkLavenderContainer = Color(RotatoColorHex.DARK_LAVENDER_CONTAINER)
val MeadowDarkSkyContainer = Color(RotatoColorHex.DARK_SKY_CONTAINER)
val MeadowDarkOutline = Color(RotatoColorHex.DARK_OUTLINE)
val MeadowDarkOutlineStrong = Color(RotatoColorHex.DARK_OUTLINE_STRONG)
val MeadowDarkError = Color(RotatoColorHex.DARK_ERROR)
val MeadowDarkOnError = Color(RotatoColorHex.DARK_ON_ERROR)
val MeadowDarkErrorContainer = Color(RotatoColorHex.DARK_ERROR_CONTAINER)
val MeadowDarkOnErrorContainer = Color(RotatoColorHex.DARK_ON_ERROR_CONTAINER)

val MemberAvatarFills: List<Color> = RotatoColorHex.MEMBER_AVATAR_FILLS.map(::Color)
val MemberChartLightColors: List<Color> = RotatoColorHex.MEMBER_CHART_LIGHT.map(::Color)
val MemberChartDarkColors: List<Color> = RotatoColorHex.MEMBER_CHART_DARK.map(::Color)
val AvatarInkLight = Color(RotatoColorHex.AVATAR_INK_LIGHT)
val AvatarInkDark = Color(RotatoColorHex.AVATAR_INK_DARK)
