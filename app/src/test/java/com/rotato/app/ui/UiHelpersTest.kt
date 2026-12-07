package com.rotato.app.ui

import com.rotato.app.data.model.RecurrenceRule
import com.rotato.app.ui.components.formatRelativeDue
import com.rotato.app.ui.components.initialsForName
import com.rotato.app.ui.screens.previewNextThreeDates
import com.rotato.app.ui.theme.DarkRotatoColors
import com.rotato.app.ui.theme.LightRotatoColors
import com.rotato.app.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UiHelpersTest {

    @Test
    fun initialsForNameHandlesSingleMultiAndBlankNames() {
        assertEquals("AR", initialsForName("Alex Rivera"))
        assertEquals("MC", initialsForName("  Maya   Chen  "))
        assertEquals("ZO", initialsForName("Zoe"))
        assertEquals("?", initialsForName("   "))
    }

    @Test
    fun previewNextThreeDatesUsesFairnessEngineRecurrence() {
        val base = 1_700_000_000_000L
        val once = previewNextThreeDates(base, RecurrenceRule.ONCE, 3)
        assertEquals(listOf(base), once)

        val weekly = previewNextThreeDates(base, RecurrenceRule.WEEKLY, 3)
        assertEquals(3, weekly.size)
        assertEquals(base + 7 * 86_400_000L, weekly[1])
        assertEquals(base + 14 * 86_400_000L, weekly[2])

        val custom = previewNextThreeDates(base, RecurrenceRule.CUSTOM_DAYS, 5)
        assertEquals(3, custom.size)
        assertEquals(base + 5 * 86_400_000L, custom[1])
        assertEquals(base + 10 * 86_400_000L, custom[2])
    }

    @Test
    fun memberPaletteWrapsDeterministicallyForUnlimitedMembers() {
        assertEquals(8, LightRotatoColors.memberAvatars.size)
        assertEquals(LightRotatoColors.memberAvatarColor(0), LightRotatoColors.memberAvatarColor(8))
        assertEquals(LightRotatoColors.memberAvatarColor(3), DarkRotatoColors.memberAvatarColor(3))
        assertFalse(LightRotatoColors.memberNeedsRingVariant(7))
        assertTrue(LightRotatoColors.memberNeedsRingVariant(8))
    }

    @Test
    fun formatRelativeDueLabelsTodayTomorrowAndOverdue() {
        val now = 1_700_000_000_000L
        assertEquals("Due today", formatRelativeDue(now, now))
        assertEquals("Due tomorrow", formatRelativeDue(now + 86_400_000L, now))
        assertEquals("Overdue", formatRelativeDue(now - 86_400_000L, now))
    }

    @Test
    fun themeModeParsesSafely() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromString("dark"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromString("LIGHT"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromString("unknown"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromString(null))
    }
}
