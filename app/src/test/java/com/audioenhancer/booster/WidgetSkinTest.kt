package com.audioenhancer.booster

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetSkinTest {

    @Test
    fun `unknown or missing key falls back to the original skin`() {
        assertEquals(WidgetSkin.COSMIC, WidgetSkin.fromKey(null))
        assertEquals(WidgetSkin.COSMIC, WidgetSkin.fromKey("tidak_ada"))
    }

    @Test
    fun `every key is unique and round trips`() {
        WidgetSkin.entries.forEach { assertEquals(it, WidgetSkin.fromKey(it.key)) }
    }

    @Test
    fun `there is one widget skin per app theme`() {
        assertEquals(AppThemeStyle.entries.size, WidgetSkin.entries.size)
    }
}
