package app.kairos.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.kairos.R

/**
 * Type follows the ToolCrate family (docs/family-look.md, "Type"): Geist for everything, Geist
 * Mono for figures and short metadata, both variable fonts with their weights taken from the axis.
 */
@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, weight: FontWeight) = Font(
    res,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Geist = FontFamily(
    variable(R.font.geist, FontWeight.Light),
    variable(R.font.geist, FontWeight.Normal),
    variable(R.font.geist, FontWeight.Medium),
    variable(R.font.geist, FontWeight.SemiBold),
)

val GeistMono = FontFamily(
    variable(R.font.geist_mono, FontWeight.Normal),
    variable(R.font.geist_mono, FontWeight.Medium),
)

private fun geist(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = Geist,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
    fontFeatureSettings = "tnum",
)

private fun mono(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = GeistMono,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
    fontFeatureSettings = "tnum",
)

val KairosTypography = Typography(
    displayLarge = geist(36, 36, FontWeight.SemiBold, -0.035),
    displayMedium = geist(36, 36, FontWeight.SemiBold, -0.035),
    displaySmall = geist(36, 36, FontWeight.SemiBold, -0.035),
    headlineLarge = geist(28, 32, FontWeight.SemiBold, -0.025),
    headlineMedium = geist(28, 32, FontWeight.SemiBold, -0.025),
    headlineSmall = geist(24, 28, FontWeight.SemiBold, -0.025),
    titleLarge = geist(16, 22, FontWeight.Medium, -0.01),
    titleMedium = geist(16, 22, FontWeight.Medium, -0.01),
    titleSmall = geist(16, 22, FontWeight.Medium, -0.01),
    bodyLarge = geist(16, 24, FontWeight.Normal),
    bodyMedium = geist(14, 20, FontWeight.Normal),
    bodySmall = geist(14, 20, FontWeight.Normal),
    labelLarge = geist(13, 18, FontWeight.Medium),
    labelMedium = geist(13, 18, FontWeight.Medium),
    labelSmall = geist(13, 18, FontWeight.Medium),
)

/** A screen's title. */
val ScreenTitle = KairosTypography.displaySmall

/** Kairos's special sizes (docs/family-look.md, "Type"). */
object KairosType {
    /** A calm line to read: an urge message, a reassurance card. */
    val passage = geist(20, 28, FontWeight.Light, -0.01)
    /** A button's label. */
    val button = geist(15, 20, FontWeight.Medium)
    /** The name in the header row. */
    val headerName = geist(15, 20, FontWeight.SemiBold, -0.01)
    /** The urge countdown: a big figure in mono. */
    val timer = mono(64, 68, FontWeight.Medium, -0.04)
    /** A smaller figure: a count in History. */
    val figure = mono(30, 34, FontWeight.Medium, -0.04)
    /** Short lower-case metadata: a date, a state, a version. */
    val meta = mono(12, 16, FontWeight.Normal)
}

/** Very large text for panic screens, where reading must take no effort. */
object PanicText {
    val Phase = geist(56, 64, FontWeight.Medium, -0.03)
    val Prompt = geist(36, 46, FontWeight.Normal, -0.02)
    val Card = geist(32, 42, FontWeight.Light, -0.01)
    val Button = geist(22, 28, FontWeight.Medium)
}

/**
 * Big display type grows with the system font size only up to [max]x, so it never swamps
 * the screen; body text scales fully.
 */
@Composable
fun TextStyle.capped(max: Float = 1.25f): TextStyle {
    val scale = LocalDensity.current.fontScale
    if (scale <= max) return this
    val k = max / scale
    return copy(fontSize = fontSize * k, lineHeight = if (lineHeight.isSp) lineHeight * k else lineHeight)
}
