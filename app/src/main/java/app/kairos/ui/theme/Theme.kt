package app.kairos.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** Light or dark. `System` is only the starting value: until you choose, Kairos follows the phone. */
enum class ThemeMode { System, Light, Dark }
/** `Reduced` is the "Still circle" switch in Breathing; `System` follows the phone. (`Full` is kept so older saved settings still load.) */
enum class MotionPref { System, Reduced, Full }

/** True when animations should be replaced by still images and text. */
val LocalReducedMotion = staticCompositionLocalOf { false }

/** Family shapes: 4 dp chips, 10 dp buttons and fields, 14 dp cards, 20 dp sheets (docs/family-look.md). */
val KairosShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

/** The `off` colour: an empty tick, an empty progress bar. */
val LocalOff = staticCompositionLocalOf { Mono.Off }

/** The Material colour roles for [dark] and [accent] (docs/family-look.md, "Colour"). */
fun kairosColors(dark: Boolean, accent: AccentTheme): ColorScheme {
    val primary = accent.accent(dark)
    val tint = accent.tint(dark)
    val page = Mono.page(dark)
    val ink = Mono.ink(dark)
    fun scheme(card: Color, raised: Color, high: Color, muted: Color, outline: Color, hairline: Color) =
        (if (dark) darkColorScheme() else lightColorScheme()).copy(
            primary = primary, onPrimary = page,
            primaryContainer = tint, onPrimaryContainer = ink,
            secondary = ink, onSecondary = page,
            secondaryContainer = tint, onSecondaryContainer = ink,
            tertiary = primary, onTertiary = page,
            tertiaryContainer = tint, onTertiaryContainer = ink,
            background = page, onBackground = ink,
            surface = page, onSurface = ink,
            surfaceVariant = raised, onSurfaceVariant = muted,
            surfaceContainerLowest = page, surfaceContainerLow = card,
            surfaceContainer = page, surfaceContainerHigh = high, surfaceContainerHighest = raised,
            surfaceBright = page, surfaceDim = page,
            outline = outline, outlineVariant = hairline,
            // No red: an error is said in words, in ink.
            error = ink, onError = page, errorContainer = tint, onErrorContainer = ink,
            inverseSurface = ink, inverseOnSurface = page, inversePrimary = accent.accent(!dark),
            surfaceTint = page, scrim = Color.Black,
        )
    return if (dark) {
        scheme(Mono.NightCard, Mono.NightRaised, Mono.NightHigh, Mono.NightMuted, Mono.NightOutline, Mono.NightHairline)
    } else {
        scheme(Mono.Card, Mono.Raised, Mono.High, Mono.Muted, Mono.Outline, Mono.Hairline)
    }
}

@Composable
fun KairosTheme(
    mode: ThemeMode = ThemeMode.System,
    motion: MotionPref = MotionPref.System,
    accent: AccentTheme = AccentTheme.Dusk,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val context = LocalContext.current
    val systemReduced = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val reduced = when (motion) {
        MotionPref.System -> systemReduced
        MotionPref.Reduced -> true
        MotionPref.Full -> false
    }
    CompositionLocalProvider(LocalReducedMotion provides reduced, LocalOff provides Mono.off(dark)) {
        MaterialTheme(
            colorScheme = remember(dark, accent) { kairosColors(dark, accent) },
            typography = KairosTypography,
            shapes = KairosShapes,
            content = content,
        )
    }
}
