package app.kairos.ui

import androidx.compose.ui.graphics.Color
import app.kairos.ui.theme.AccentTheme
import app.kairos.ui.theme.Mono
import app.kairos.ui.theme.kairosColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/** "No red alerts": nothing in the palette or the accent themes is a saturated red. */
class PaletteTest {
    private fun hueAndSaturation(c: Color): Pair<Float, Float> {
        val r = c.red; val g = c.green; val b = c.blue
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val d = mx - mn
        if (d == 0f) return 0f to 0f
        val h = when (mx) {
            r -> 60 * (((g - b) / d) % 6)
            g -> 60 * (((b - r) / d) + 2)
            else -> 60 * (((r - g) / d) + 4)
        }.let { if (it < 0) it + 360 else it }
        return h to d / mx
    }

    private fun assertNotRed(name: String, c: Color) {
        val (h, s) = hueAndSaturation(c)
        val red = (h < 15f || h > 345f) && s > 0.45f
        assertFalse("$name is too close to an alarm red (hue $h, saturation $s)", red)
    }

    @Test fun `no colour in the palette is a saturated red`() {
        val all = Mono::class.java.declaredFields.filter { it.type == Long::class.javaPrimitiveType }.map {
            it.isAccessible = true
            it.name to Color(it.getLong(Mono).toULong())
        }
        check(all.size >= 18) { "expected the Mono colours, found ${all.size}" }
        all.forEach { (name, c) -> assertNotRed(name, c) }
    }

    @Test fun `no accent theme is red`() {
        AccentTheme.entries.forEach { a ->
            listOf(false, true).forEach { dark ->
                assertNotRed("${a.label} accent", a.accent(dark))
                assertNotRed("${a.label} tint", a.tint(dark))
            }
        }
    }

    @Test fun `errors are ink, whatever the accent`() {
        AccentTheme.entries.forEach { a ->
            assertEquals(Mono.Ink, kairosColors(false, a).error)
            assertEquals(Mono.NightInk, kairosColors(true, a).error)
        }
    }

    @Test fun `text on the accent is the page`() {
        AccentTheme.entries.forEach { a ->
            assertEquals(Mono.Page, kairosColors(false, a).onPrimary)
            assertEquals(Mono.NightPage, kairosColors(true, a).onPrimary)
        }
    }

    private fun luminance(c: Color): Double {
        fun ch(v: Float): Double = if (v <= 0.03928f) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val hi = max(luminance(a), luminance(b)); val lo = min(luminance(a), luminance(b))
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test fun `text reads at 4_5 to 1 and outlines show at 3 to 1`() {
        listOf(false, true).forEach { dark ->
            val s = kairosColors(dark, AccentTheme.Mono)
            listOf(s.background, s.surfaceContainerLow).forEach { bg ->
                assertTrue("ink, dark=$dark", contrast(s.onBackground, bg) >= 4.5)
                assertTrue("muted, dark=$dark", contrast(s.onSurfaceVariant, bg) >= 4.5)
                assertTrue("outline, dark=$dark", contrast(s.outline, bg) >= 3.0)
            }
        }
    }

    @Test fun `mono is the ink itself`() {
        assertEquals(Mono.Ink, AccentTheme.Mono.accent(false))
        assertEquals(Mono.NightInk, AccentTheme.Mono.accent(true))
    }
}
