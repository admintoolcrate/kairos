package app.kairos.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kairos.engine.CrisisLines

/**
 * Pick a country for the support line and emergency number. The detected country comes first;
 * then every country with a built-in line; then "Somewhere else". [selected] is a country code,
 * [CrisisLines.ELSEWHERE], or null for "nothing chosen yet".
 */
@Composable
fun CountryPicker(selected: String?, detected: String?, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val all = CrisisLines.countries()
    val first = detected?.takeIf { it in CrisisLines.table }
    val order = listOfNotNull(first) + all.filter { it != first } + CrisisLines.ELSEWHERE
    Column(modifier.fillMaxWidth().selectableGroup()) {
        order.forEach { code ->
            val label = if (code == CrisisLines.ELSEWHERE) "Somewhere else" else CrisisLines.countryName(code)
            val note = when (code) {
                first -> "From your phone"
                CrisisLines.ELSEWHERE -> "You can add your local line yourself"
                else -> null
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("country-$code")
                    .selectable(selected = code == selected, role = Role.RadioButton, onClick = { onSelect(code) }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = code == selected, onClick = null)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                    note?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

/** What the Call page will show for [code]: the support line (if any) and the emergency number. */
@Composable
fun CountryLinePreview(code: String?) {
    val r = CrisisLines.resolve(code)
    PaperCard {
        Text(
            r.line?.let { "${it.name}\n${it.number}" } ?: "No built-in support line here yet. You can add your own in Settings, under Support line.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            "Emergency services: ${r.emergencyNumber}",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
