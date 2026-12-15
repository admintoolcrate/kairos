package app.kairos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import app.kairos.ui.theme.PanicText
import app.kairos.ui.theme.capped
import app.kairos.ui.theme.KairosType
import app.kairos.ui.theme.LocalOff
import app.kairos.ui.theme.LocalReducedMotion
import kotlin.math.roundToInt

/** Family shapes (docs/family-look.md, "Shape and space"): cards and tiles 14 dp, buttons 10 dp. */
val CardShape = RoundedCornerShape(14.dp)
val TileShape = RoundedCornerShape(14.dp)

@Composable
fun Heading(text: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.headlineMedium, center: Boolean = false) {
    Text(
        text,
        style = style,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = if (center) TextAlign.Center else null,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, style: TextStyle = KairosType.button) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    ) { Text(text, style = style, textAlign = TextAlign.Center) }
}

@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, style: TextStyle = KairosType.button) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
    ) { Text(text, style = style, color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center) }
}

@Composable
fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp), shape = MaterialTheme.shapes.medium) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
    }
}

/** A large tappable paper card used for the two mode choices. */
@Composable
fun ChoiceCard(
    title: String,
    body: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emphasised: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 140.dp).semantics { role = Role.Button },
        shape = CardShape,
        color = if (emphasised) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (emphasised) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
    ) {
        Column(
            Modifier.padding(horizontal = 8.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, style = PanicText.Prompt.capped(), color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Text(body, style = KairosType.meta, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun PaperCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content) }
}

/**
 * Progress as a row of tally ticks (docs/family-look.md, "Tally ticks"): [count] segments 3 dp apart,
 * 10 dp tall, 1 dp corners; the first [fraction] of them in the accent, the rest `off`. In Kairos
 * they appear only for the breathing rounds.
 */
@Composable
fun TickBar(fraction: Float, modifier: Modifier = Modifier, count: Int = 25) {
    val target = (fraction.coerceIn(0f, 1f) * count).roundToInt()
    val reduced = LocalReducedMotion.current
    val filled by animateFloatAsState(
        target.toFloat(),
        animationSpec = if (reduced) snap() else tween(300, easing = FastOutSlowInEasing),
        label = "ticks",
    )
    val on = MaterialTheme.colorScheme.primary
    val off = LocalOff.current
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val gap = 3.dp.toPx()
        val w = (size.width - gap * (count - 1)) / count
        val r = CornerRadius(1.dp.toPx())
        for (i in 0 until count) {
            drawRoundRect(
                color = if (i < filled.roundToInt()) on else off,
                topLeft = Offset(i * (w + gap), 0f),
                size = Size(w, size.height),
                cornerRadius = r,
            )
        }
    }
}

/**
 * Progress with no natural count (the urge timer): a 4 dp bar, the accent on `off`. It never
 * changes colour or speed near the end.
 */
@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    val on = MaterialTheme.colorScheme.primary
    val off = LocalOff.current
    Canvas(modifier.fillMaxWidth().height(4.dp)) {
        val r = CornerRadius(2.dp.toPx())
        drawRoundRect(off, cornerRadius = r)
        drawRoundRect(on, size = Size(size.width * fraction.coerceIn(0f, 1f), size.height), cornerRadius = r)
    }
}

/** A passage (a calm line to read) with a 2 dp accent line down its left side, 14 dp from the text. */
@Composable
fun PassageLine(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.primary))
        Spacer(Modifier.width(14.dp))
        content()
    }
}

/** Chips (docs/family-look.md, "Components"): ink text, a 1 dp `line` outline, the tint when chosen. */
@Composable
fun chipColors() = androidx.compose.material3.FilterChipDefaults.filterChipColors(
    containerColor = MaterialTheme.colorScheme.background,
    labelColor = MaterialTheme.colorScheme.onBackground,
    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onBackground,
)

@Composable
fun chipBorder(selected: Boolean) = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
    enabled = true, selected = selected,
    borderColor = MaterialTheme.colorScheme.outline, selectedBorderColor = MaterialTheme.colorScheme.outline,
)
