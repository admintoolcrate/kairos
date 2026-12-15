package app.kairos.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kairos.ui.components.AppHeader
import app.kairos.ui.components.ChoiceCard
import app.kairos.ui.components.KairosIdentity
import app.kairos.ui.components.LinkButton

@Composable
fun HomeScreen(
    onUrge: () -> Unit,
    onPanic: () -> Unit,
    onCall: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    // Share the viewport equally, but let the whole page scroll when labels wrap.
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight).height(IntrinsicSize.Min),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppHeader(KairosIdentity) {
                IconButton(onClick = onHistory) { Icon(Icons.AutoMirrored.Filled.List, "History") }
                IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, "Settings") }
            }
            val door = Modifier.weight(1f).padding(horizontal = 20.dp)
            ChoiceCard("Ride out an urge", "10 or 20 minutes", onUrge, door)
            Spacer(Modifier.height(12.dp))
            ChoiceCard("Panic help", "Breathing and grounding", onPanic, door, emphasised = true)
            LinkButton("Call someone you trust", onCall, Modifier.padding(8.dp))
        }
    }
}
