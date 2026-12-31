package fr.sommelle.core.designsystem

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue

/** Contraste WCAG des paires texte / fond du thème : 4,5:1 pour le texte, 3:1 pour les bordures d'état. */
class ContrastTest {

    private fun channel(c: Float): Double = if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun luminance(c: Color) = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun ratio(a: Color, b: Color): Double {
        val (hi, lo) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    private val C = SommelleColors

    @Test
    fun `les paires texte et fond declarees atteignent 4,5 pour 1`() {
        val pairs = mapOf(
            "LightInk / LightBg" to (C.LightInk to C.LightBg),
            "LightInk / LightSurface" to (C.LightInk to C.LightSurface),
            "LightInkMuted / LightBg" to (C.LightInkMuted to C.LightBg),
            "LightInkMuted / LightSurface" to (C.LightInkMuted to C.LightSurface),
            "LightInkMuted / LightContainer" to (C.LightInkMuted to C.LightContainer),
            "LightInkMuted / LightSurfaceVariant" to (C.LightInkMuted to C.LightSurfaceVariant),
            "LightAccent / LightBg" to (C.LightAccent to C.LightBg),
            "LightAccent / LightSurface" to (C.LightAccent to C.LightSurface),
            "LightAccent / LightContainer" to (C.LightAccent to C.LightContainer),
            "LightBg / LightAccent" to (C.LightBg to C.LightAccent),
            "LightError / LightBg" to (C.LightError to C.LightBg),
            "DarkInk / DarkBg" to (C.DarkInk to C.DarkBg),
            "DarkInk / DarkSurface" to (C.DarkInk to C.DarkSurface),
            "DarkInk / DarkContainer" to (C.DarkInk to C.DarkContainer),
            "DarkInkMuted / DarkBg" to (C.DarkInkMuted to C.DarkBg),
            "DarkInkMuted / DarkSurface" to (C.DarkInkMuted to C.DarkSurface),
            "DarkInkMuted / DarkContainer" to (C.DarkInkMuted to C.DarkContainer),
            "DarkAccent / DarkBg" to (C.DarkAccent to C.DarkBg),
            "DarkAccent / DarkSurface" to (C.DarkAccent to C.DarkSurface),
            "DarkBg / DarkAccent" to (C.DarkBg to C.DarkAccent),
            "DarkError / DarkBg" to (C.DarkError to C.DarkBg),
        )
        pairs.forEach { (name, p) -> assertTrue(ratio(p.first, p.second) >= 4.5, "$name : ${ratio(p.first, p.second)}") }
    }

    @Test
    fun `les bordures de choix atteignent 3 pour 1`() {
        val borders = mapOf(
            "LightBorder / LightBg" to (C.LightBorder to C.LightBg),
            "LightBorder / LightSurface" to (C.LightBorder to C.LightSurface),
            "LightBorder / LightContainer" to (C.LightBorder to C.LightContainer),
            "DarkBorder / DarkBg" to (C.DarkBorder to C.DarkBg),
            "DarkBorder / DarkSurface" to (C.DarkBorder to C.DarkSurface),
            "DarkBorder / DarkContainer" to (C.DarkBorder to C.DarkContainer),
        )
        borders.forEach { (name, p) -> assertTrue(ratio(p.first, p.second) >= 3.0, "$name : ${ratio(p.first, p.second)}") }
    }
}
