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
    fun `only approved skins are offered`() {
        val approved = listOf("cosmic", "obsidian", "racing", "amber", "cathedral", "pine", "studio")
        assertEquals(approved, WidgetSkin.entries.map { it.key })
    }
}
