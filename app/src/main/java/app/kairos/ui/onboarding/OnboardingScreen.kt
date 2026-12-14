package app.kairos.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kairos.data.Defaults
import app.kairos.data.Prefs
import app.kairos.data.RegionDetector
import app.kairos.engine.CrisisLines
import app.kairos.ui.components.CountryLinePreview
import app.kairos.ui.components.CountryPicker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import app.kairos.ui.components.Heading
import app.kairos.ui.components.LinkButton
import app.kairos.ui.components.PaperCard
import app.kairos.ui.components.PrimaryButton
import app.kairos.ui.components.QuietButton
import app.kairos.ui.settings.SettingsRoutes

@HiltViewModel
class OnboardingViewModel @Inject constructor(private val prefs: Prefs, private val regions: RegionDetector) : ViewModel() {
    val detected: String? = regions.detect()
    fun saveCountry(code: String) = viewModelScope.launch { prefs.update { it.copy(regionOverride = code) } }
}

/**
 * Four short pages: welcome, the disclaimer (can't be skipped), where you are (for the right
 * support line and emergency number; skippable), and optional setup.
 *
 * Someone may install Kairos in the middle of a panic: the first two pages offer panic help
 * straight away, one tap, with nothing to read or set up first. Onboarding waits for later.
 */
@Composable
fun OnboardingScreen(onDone: () -> Unit, onSetUp: (String) -> Unit, onPanic: () -> Unit, vm: OnboardingViewModel = hiltViewModel()) {
    var country by rememberSaveable { mutableStateOf(vm.detected?.takeIf { it in CrisisLines.table }) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(32.dp))
        when (page) {
            0 -> {
                Heading("Kairos", style = MaterialTheme.typography.displayMedium)
                Text(
                    "A quiet place to ride out urges, cravings and panic.",
                    style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "It's free, with no ads and no accounts. Everything stays on your phone.",
                    style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton("Next", { page = 1 })
                LinkButton("Go straight to panic help", onPanic)
            }
            1 -> {
                Heading("Before you start", style = MaterialTheme.typography.displaySmall)
                PaperCard {
                    Text(Defaults.disclaimer, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    "You can find this again in Settings, under About.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PrimaryButton("I understand", { page = 2 })
                LinkButton("Go straight to panic help", onPanic)
            }
            2 -> {
                Heading("Where are you?", style = MaterialTheme.typography.displaySmall)
                Text(
                    "So the Call page shows the right support line and emergency number. " +
                        "Kairos doesn't use your location, and this stays on your phone.",
                    style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CountryLinePreview(country)
                PrimaryButton("Continue", { country?.let(vm::saveCountry); page = 3 })
                LinkButton("Skip for now", { page = 3 })
                CountryPicker(selected = country, detected = vm.detected, onSelect = { country = it })
            }
            else -> {
                Heading("Make it yours", style = MaterialTheme.typography.displaySmall)
                Text(
                    "Optional, and you can do it later. A few minutes now means it's ready when you need it.",
                    style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                QuietButton("Write your own cards", { onSetUp(SettingsRoutes.Cards) })
                QuietButton("Add someone to call", { onSetUp(SettingsRoutes.Contacts) })
                QuietButton("Check your support line", { onSetUp(SettingsRoutes.Crisis) })
                QuietButton("Add the quick tile or widget", { onSetUp(SettingsRoutes.Access) })
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Done", onDone)
                LinkButton("Skip for now", onDone)
            }
        }
    }
}
