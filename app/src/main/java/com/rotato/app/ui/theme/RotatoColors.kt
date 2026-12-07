package com.rotato.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens beyond Material 3's ColorScheme.
 * Accessed via [RotatoTheme.colors].
 */
@Immutable
data class RotatoColors(
    val isDark: Boolean,
    val mintContainer: Color,
    val peachContainer: Color,
    val lavenderContainer: Color,
    val skyContainer: Color,
    val outlineStrong: Color,
    val avatarInk: Color,
    val memberAvatars: List<Color>,
    val memberCharts: List<Color>
) {
    /** Deterministic avatar fill for any member index (supports unlimited members). */
    fun memberAvatarColor(index: Int): Color {
        val safeIdx = Math.floorMod(index, memberAvatars.size)
        return memberAvatars[safeIdx]
    }

    /** Deterministic chart bar color for any member index. */
    fun memberChartColor(index: Int): Color {
        val safeIdx = Math.floorMod(index, memberCharts.size)
        return memberCharts[safeIdx]
    }

    /** Returns true when a member wraps beyond the base 8-color palette and should show a ring accent. */
    fun memberNeedsRingVariant(index: Int): Boolean = index >= memberAvatars.size
}

val LightRotatoColors = RotatoColors(
    isDark = false,
    mintContainer = MeadowLightMintContainer,
    peachContainer = MeadowLightPeachContainer,
    lavenderContainer = MeadowLightLavenderContainer,
    skyContainer = MeadowLightSkyContainer,
    outlineStrong = MeadowLightOutlineStrong,
    avatarInk = AvatarInkLight,
    memberAvatars = MemberAvatarFills,
    memberCharts = MemberChartLightColors
)

val DarkRotatoColors = RotatoColors(
    isDark = true,
    mintContainer = MeadowDarkMintContainer,
    peachContainer = MeadowDarkPeachContainer,
    lavenderContainer = MeadowDarkLavenderContainer,
    skyContainer = MeadowDarkSkyContainer,
    outlineStrong = MeadowDarkOutlineStrong,
    avatarInk = AvatarInkDark,
    memberAvatars = MemberAvatarFills,
    memberCharts = MemberChartDarkColors
)

val LocalRotatoColors = staticCompositionLocalOf { LightRotatoColors }
