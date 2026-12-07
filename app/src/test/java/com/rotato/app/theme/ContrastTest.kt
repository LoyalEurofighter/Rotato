package com.rotato.app.theme

import com.rotato.app.ui.theme.RotatoColorHex
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Pure JVM WCAG 2.x contrast verification for all Fresh Meadow light and dark token pairs.
 *
 * Thresholds:
 * - Normal text: >= 4.5:1
 * - Large text, icons, meaningful borders, and chart graphics: >= 3.0:1
 */
class ContrastTest {

    private data class ContrastPair(
        val name: String,
        val foreground: Long,
        val background: Long,
        val minRatio: Double
    )

    private fun srgbChannel(byte: Int): Double {
        val c = byte / 255.0
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun relativeLuminance(argb: Long): Double {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return 0.2126 * srgbChannel(r) + 0.7152 * srgbChannel(g) + 0.0722 * srgbChannel(b)
    }

    private fun contrastRatio(fg: Long, bg: Long): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertAllPairsPass(pairs: List<ContrastPair>) {
        val failures = pairs.mapNotNull { pair ->
            val ratio = contrastRatio(pair.foreground, pair.background)
            if (ratio < pair.minRatio) {
                "${pair.name}: ${"%.2f".format(ratio)}:1 (required >= ${pair.minRatio}:1)"
            } else {
                null
            }
        }
        assertTrue(
            "WCAG contrast failures:\n${failures.joinToString("\n")}",
            failures.isEmpty()
        )
    }

    @Test
    fun lightThemeMeetsWcagAA() {
        val bg = RotatoColorHex.LIGHT_BACKGROUND
        val surface = RotatoColorHex.LIGHT_SURFACE
        val onSurface = RotatoColorHex.LIGHT_ON_SURFACE
        val onSurfaceVariant = RotatoColorHex.LIGHT_ON_SURFACE_VARIANT
        val containers = mapOf(
            "mint" to RotatoColorHex.LIGHT_MINT_CONTAINER,
            "peach" to RotatoColorHex.LIGHT_PEACH_CONTAINER,
            "lavender" to RotatoColorHex.LIGHT_LAVENDER_CONTAINER,
            "sky" to RotatoColorHex.LIGHT_SKY_CONTAINER
        )

        val pairs = buildList {
            add(ContrastPair("light onSurface on background", onSurface, bg, 4.5))
            add(ContrastPair("light onSurface on surface", onSurface, surface, 4.5))
            add(ContrastPair("light onSurfaceVariant on background", onSurfaceVariant, bg, 4.5))
            add(ContrastPair("light onSurfaceVariant on surface", onSurfaceVariant, surface, 4.5))
            containers.forEach { (name, container) ->
                add(ContrastPair("light onSurface on $name", onSurface, container, 4.5))
                add(ContrastPair("light onSurfaceVariant on $name", onSurfaceVariant, container, 4.5))
            }
            add(ContrastPair("light primary on surface", RotatoColorHex.LIGHT_PRIMARY, surface, 4.5))
            add(ContrastPair("light primary on background", RotatoColorHex.LIGHT_PRIMARY, bg, 4.5))
            add(ContrastPair("light primary on mint", RotatoColorHex.LIGHT_PRIMARY, RotatoColorHex.LIGHT_MINT_CONTAINER, 4.5))
            add(ContrastPair("light onPrimary on primary", RotatoColorHex.LIGHT_ON_PRIMARY, RotatoColorHex.LIGHT_PRIMARY, 4.5))
            add(ContrastPair("light error on surface", RotatoColorHex.LIGHT_ERROR, surface, 4.5))
            add(ContrastPair("light onError on error", RotatoColorHex.LIGHT_ON_ERROR, RotatoColorHex.LIGHT_ERROR, 4.5))
            add(ContrastPair("light onErrorContainer on errorContainer", RotatoColorHex.LIGHT_ON_ERROR_CONTAINER, RotatoColorHex.LIGHT_ERROR_CONTAINER, 4.5))
            add(ContrastPair("light outlineStrong on surface", RotatoColorHex.LIGHT_OUTLINE_STRONG, surface, 3.0))
            add(ContrastPair("light outlineStrong on background", RotatoColorHex.LIGHT_OUTLINE_STRONG, bg, 3.0))

            RotatoColorHex.MEMBER_AVATAR_FILLS.forEachIndexed { idx, fill ->
                add(ContrastPair("light avatarInk on avatar[$idx]", RotatoColorHex.AVATAR_INK_LIGHT, fill, 4.5))
            }
            RotatoColorHex.MEMBER_CHART_LIGHT.forEachIndexed { idx, bar ->
                add(ContrastPair("light chart[$idx] on surface", bar, surface, 3.0))
                add(ContrastPair("light chart[$idx] on background", bar, bg, 3.0))
            }
        }
        assertAllPairsPass(pairs)
    }

    @Test
    fun darkThemeMeetsWcagAA() {
        val bg = RotatoColorHex.DARK_BACKGROUND
        val surface = RotatoColorHex.DARK_SURFACE
        val onSurface = RotatoColorHex.DARK_ON_SURFACE
        val onSurfaceVariant = RotatoColorHex.DARK_ON_SURFACE_VARIANT
        val containers = mapOf(
            "mint" to RotatoColorHex.DARK_MINT_CONTAINER,
            "peach" to RotatoColorHex.DARK_PEACH_CONTAINER,
            "lavender" to RotatoColorHex.DARK_LAVENDER_CONTAINER,
            "sky" to RotatoColorHex.DARK_SKY_CONTAINER
        )

        val pairs = buildList {
            add(ContrastPair("dark onSurface on background", onSurface, bg, 4.5))
            add(ContrastPair("dark onSurface on surface", onSurface, surface, 4.5))
            add(ContrastPair("dark onSurfaceVariant on background", onSurfaceVariant, bg, 4.5))
            add(ContrastPair("dark onSurfaceVariant on surface", onSurfaceVariant, surface, 4.5))
            containers.forEach { (name, container) ->
                add(ContrastPair("dark onSurface on $name", onSurface, container, 4.5))
                add(ContrastPair("dark onSurfaceVariant on $name", onSurfaceVariant, container, 4.5))
            }
            add(ContrastPair("dark primary on surface", RotatoColorHex.DARK_PRIMARY, surface, 4.5))
            add(ContrastPair("dark primary on background", RotatoColorHex.DARK_PRIMARY, bg, 4.5))
            add(ContrastPair("dark primary on mint", RotatoColorHex.DARK_PRIMARY, RotatoColorHex.DARK_MINT_CONTAINER, 4.5))
            add(ContrastPair("dark onPrimary on primary", RotatoColorHex.DARK_ON_PRIMARY, RotatoColorHex.DARK_PRIMARY, 4.5))
            add(ContrastPair("dark error on surface", RotatoColorHex.DARK_ERROR, surface, 4.5))
            add(ContrastPair("dark onError on error", RotatoColorHex.DARK_ON_ERROR, RotatoColorHex.DARK_ERROR, 4.5))
            add(ContrastPair("dark onErrorContainer on errorContainer", RotatoColorHex.DARK_ON_ERROR_CONTAINER, RotatoColorHex.DARK_ERROR_CONTAINER, 4.5))
            add(ContrastPair("dark outlineStrong on surface", RotatoColorHex.DARK_OUTLINE_STRONG, surface, 3.0))
            add(ContrastPair("dark outlineStrong on background", RotatoColorHex.DARK_OUTLINE_STRONG, bg, 3.0))

            RotatoColorHex.MEMBER_AVATAR_FILLS.forEachIndexed { idx, fill ->
                add(ContrastPair("dark avatarInk on avatar[$idx]", RotatoColorHex.AVATAR_INK_DARK, fill, 4.5))
            }
            RotatoColorHex.MEMBER_CHART_DARK.forEachIndexed { idx, bar ->
                add(ContrastPair("dark chart[$idx] on surface", bar, surface, 3.0))
                add(ContrastPair("dark chart[$idx] on background", bar, bg, 3.0))
            }
        }
        assertAllPairsPass(pairs)
    }
}
