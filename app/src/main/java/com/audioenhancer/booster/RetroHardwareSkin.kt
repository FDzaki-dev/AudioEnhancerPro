package com.audioenhancer.booster

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Skin "Retro Hardware": sasis arang netral + aksen studio (token AgnosticChassisPalette). Semua nilai statis, dibuat sekali.
internal val RetroCanvas = Color(0xFF101111)
internal val RetroChassis = Color(0xFF191B1A)
private val RetroPanel = Color(0xFF202322)
private val RetroSlot = Color(0xFF111312)
private val RetroInk = Color(0xFFD8D5CD)
private val RetroInkSecondary = Color(0xFF90948E)
private val RetroInkEngraved = Color(0xFF626661)
internal val RetroAmber = Color(0xFFE09F5A)
private val RetroTerracotta = Color(0xFFCC6B5A)
private val RetroSage = Color(0xFF85B59B)
private val RetroCyan = Color(0xFF76B5C5)

private val RetroFaceBrush: Brush = Brush.verticalGradient(listOf(RetroPanel, RetroChassis))
private val RetroBevelBrush: Brush = Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0xB8000000)))

internal val RetroColors = darkColorScheme(
    primary = RetroAmber, onPrimary = RetroCanvas, secondary = RetroCyan, onSecondary = RetroCanvas,
    tertiary = RetroSage, onTertiary = RetroCanvas, error = RetroTerracotta, onError = RetroCanvas,
    background = RetroCanvas, onBackground = RetroInk, surface = RetroChassis, onSurface = RetroInk,
    surfaceVariant = RetroPanel, onSurfaceVariant = RetroInkSecondary,
    outline = RetroInkEngraved, outlineVariant = RetroPanel
)

private val RetroCardShape = RoundedCornerShape(6.dp)
internal val RetroShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp), small = RoundedCornerShape(4.dp), medium = RetroCardShape,
    large = RetroCardShape, extraLarge = RoundedCornerShape(10.dp)
)

/** Ornamen pelat muka tape deck: garis balap tiga warna, alur terukir, sekrup, dan lampu pilot. */
private val RetroCardOrnament = DepthOrnament(
    ring = RetroAmber, ringAlpha = 0.95f, limb = RetroTerracotta, limbAlpha = 0.90f,
    star = RetroSage, starAlpha = 0.90f, kind = DepthOrnamentKind.DECK
)

internal val RetroSkeuTokens = BorealSkeuTokens.copy(
    mutedText = RetroInkSecondary, bevelBrush = RetroFaceBrush, bevelBorderBrush = RetroBevelBrush,
    primaryGlow = RetroAmber, baseSurface = RetroChassis, elevatedSurface = RetroPanel,
    cardBrush = RetroFaceBrush, cardBorderBrush = RetroBevelBrush, sliderKnobHighlight = RetroInk,
    cardRadius = 6.dp, iconBoxRadius = 4.dp, cardShape = RetroCardShape,
    depth = BorealDepth.copy(
        faceTop = RetroPanel, faceBottom = RetroChassis, rimLight = RetroInk, rimShade = Color.Black,
        castShadow = Color.Black, wellFloor = RetroSlot, knobShade = RetroSlot, knobShape = CircleShape,
        ornament = RetroCardOrnament
    )
)
