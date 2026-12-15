package app.kairos.ui.settings

import androidx.core.net.toUri
import app.kairos.ui.theme.AccentTheme
import app.kairos.ui.theme.KairosType
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import android.app.StatusBarManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.kairos.entry.KairosWidget
import app.kairos.ui.theme.Mono
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kairos.BuildConfig
import app.kairos.R
import app.kairos.data.Defaults
import app.kairos.data.Settings
import app.kairos.engine.BreathPattern
import app.kairos.engine.CrisisLines
import app.kairos.engine.UrgeTimer
import app.kairos.entry.KairosTileService
import app.kairos.entry.KairosWidgetReceiver
import app.kairos.lock.AppLock
import app.kairos.lock.LockTimer
import app.kairos.lock.PinHasher
import app.kairos.ui.components.CountryPicker
import app.kairos.ui.components.PaperCard
import app.kairos.ui.components.PrimaryButton
import app.kairos.ui.components.QuietButton
import app.kairos.ui.theme.MotionPref
import app.kairos.ui.theme.ThemeMode

object SettingsRoutes {
    const val Index = "settings"
    const val Cards = "settings/cards"
    const val Contacts = "settings/contacts"
    const val Crisis = "settings/crisis"
    const val Breathing = "settings/breathing"
    const val Urge = "settings/urge"
    const val Look = "settings/look"
    const val Access = "settings/access"
    const val Lock = "settings/lock"
    const val Backup = "settings/backup"
    const val Stagira = "settings/stagira"
    const val About = "settings/about"
}

@Composable
fun SettingsIndex(vm: SettingsViewModel, onBack: () -> Unit, go: (String) -> Unit, showStagira: Boolean, showBackup: Boolean = true) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cards by vm.cards.collectAsStateWithLifecycle()
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val crisis by vm.crisis.collectAsStateWithLifecycle()
    val secrets by vm.secrets.collectAsStateWithLifecycle()
    val settings = s ?: return
    SettingsPage("Settings", onBack) {
        Body("Set these up while you feel steady, so they're ready when you need them.")
        // The family's shared order (docs/family-look.md, "Settings"): Appearance, the app's own
        // sections, Reminders (Kairos has none), Privacy, Your data, About.
        GroupTitle("Appearance")
        NavRow("Theme and widget", "${settings.theme.label()}, widget ${settings.widgetTransparency} % see-through", { go(SettingsRoutes.Look) })
        GroupTitle("Breathing")
        NavRow("Pace, taps and still circle", "In ${settings.inhaleSeconds}, out ${settings.exhaleSeconds}" + if (settings.haptics) ", gentle taps" else "", { go(SettingsRoutes.Breathing) })
        GroupTitle("Panic help")
        NavRow("Your words", "${cards.size} cards", { go(SettingsRoutes.Cards) })
        NavRow("People to call", if (contacts.isEmpty()) "No one yet" else contacts.joinToString { it.name }, { go(SettingsRoutes.Contacts) })
        NavRow("Support line", crisis?.line?.let { "${it.name}, ${it.number}" } ?: "Not set for your country", { go(SettingsRoutes.Crisis) })
        NavRow("Getting here fast", "Quick Settings tile, widget, lock screen", { go(SettingsRoutes.Access) })
        GroupTitle("Urges")
        NavRow("Urge mode", "${settings.urgeMinutes} minutes, ${settings.distractions.size} things to do", { go(SettingsRoutes.Urge) })
        if (showStagira) NavRow("Stagira", if (settings.stagira) "Offer to record urges" else "Off", { go(SettingsRoutes.Stagira) })
        GroupTitle("Privacy")
        val lockOn = secrets?.enabled == true
        NavRow("App lock", if (lockOn) "On for history and settings, ${lockAfterLabel(settings.lockAfterMinutes).lowercase()}" else "Off", { go(SettingsRoutes.Lock) })
        SwitchRow(
            "Hide in recent apps",
            if (lockOn) "Always on while the app lock is on." else "Blanks Kairos in the app switcher and blocks screenshots.",
            checked = lockOn || settings.hideInRecents,
            enabled = !lockOn,
        ) { on -> vm.update { it.copy(hideInRecents = on) } }
        // The family's "Hide widgets while locked" is left out on purpose: Kairos's widget shows
        // only its two buttons, and panic help must never be hidden.
        Body("The widget shows only its two buttons, never anything of yours, so panic help stays one tap away.")
        Body("No ads, no accounts. Everything stays on your phone.")
        if (showBackup) {
            GroupTitle("Your data")
            NavRow("Export, import and backup", "A file, or your own Google Drive, encrypted", { go(SettingsRoutes.Backup) })
        }
        GroupTitle("About")
        NavRow("About and disclaimer", "Kairos is a self-help tool, not medical care", { go(SettingsRoutes.About) })
    }
}

private fun lockAfterLabel(minutes: Int) = when (minutes) {
    0 -> "Locks straight away"
    1 -> "Locks after 1 minute"
    else -> "Locks after $minutes minutes"
}

private fun ThemeMode.label() = when (this) { ThemeMode.System -> "Follows the phone"; ThemeMode.Light -> "Light"; ThemeMode.Dark -> "Dark" }

@Composable
fun CardsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val cards by vm.cards.collectAsStateWithLifecycle()
    var draft by rememberSaveable { mutableStateOf("") }
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var editText by rememberSaveable { mutableStateOf("") }
    SettingsPage("Your words", onBack) {
        Body("These cards are shown during panic help. Add your own while you feel steady, or keep the built-in ones.")
        cards.forEachIndexed { i, card ->
            PaperCard {
                if (editing == card.id) {
                    OutlinedTextField(editText, { editText = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Card") })
                    Row {
                        SmallAction("Save", { vm.editCard(card, editText); editing = null })
                        SmallAction("Cancel", { editing = null })
                    }
                } else {
                    Text(card.text, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    Row {
                        SmallAction("Edit", { editing = card.id; editText = card.text }, "Edit card ${i + 1}")
                        if (i > 0) SmallAction("Up", { vm.moveCard(card.id, -1) }, "Move card ${i + 1} up")
                        if (i < cards.lastIndex) SmallAction("Down", { vm.moveCard(card.id, 1) }, "Move card ${i + 1} down")
                        SmallAction("Remove", { vm.deleteCard(card.id) }, "Remove card ${i + 1}")
                    }
                }
            }
        }
        if (cards.isEmpty()) Body("With no cards of your own, Kairos shows its built-in ones.")
        SectionTitle("Add a card")
        OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Something true and kind") }, minLines = 2)
        PrimaryButton("Add card", { vm.addCard(draft); draft = "" })
        QuietButton("Restore the built-in cards", vm::restoreCards)
    }
}

/** Picks one phone number from Contacts. The temporary grant means no READ_CONTACTS permission. */
private class PickPhone : ActivityResultContract<Unit, Uri?>() {
    override fun createIntent(context: Context, input: Unit) =
        Intent(Intent.ACTION_PICK).setType(ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE)
    override fun parseResult(resultCode: Int, intent: Intent?): Uri? = intent?.data
}

private fun readPhone(context: Context, uri: Uri): Pair<String, String>? = runCatching {
    context.contentResolver.query(
        uri,
        arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
        null, null, null,
    )?.use { c -> if (c.moveToFirst()) (c.getString(0) ?: "") to (c.getString(1) ?: "") else null }
}.getOrNull()

@Composable
fun ContactsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    val pick = rememberLauncherForActivityResult(PickPhone()) { uri ->
        uri?.let { readPhone(context, it) }?.let { (n, p) -> vm.addContact(n, p) }
    }
    SettingsPage("People to call", onBack) {
        Body("People you trust to answer. During panic help, each one is a single large button that opens your dialer.")
        contacts.forEachIndexed { i, c ->
            PaperCard {
                Text(c.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(c.phone, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    if (i > 0) SmallAction("Up", { vm.moveContact(c.id, -1) }, "Move ${c.name} up")
                    if (i < contacts.lastIndex) SmallAction("Down", { vm.moveContact(c.id, 1) }, "Move ${c.name} down")
                    SmallAction("Remove", { vm.deleteContact(c.id) }, "Remove ${c.name}")
                }
            }
        }
        PrimaryButton("Choose from contacts", { vm.lock.expectReturn(); pick.launch(Unit) })
        SectionTitle("Or type one in")
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Name") }, singleLine = true)
        OutlinedTextField(
            phone, { phone = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Phone number") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )
        QuietButton("Add", { vm.addContact(name, phone); name = ""; phone = "" })
    }
}

@Composable
fun CrisisScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val crisis by vm.crisis.collectAsStateWithLifecycle()
    val settings = s ?: return
    var lineName by rememberSaveable(settings.crisisName) { mutableStateOf(settings.crisisName) }
    var number by rememberSaveable(settings.crisisNumber) { mutableStateOf(settings.crisisNumber) }
    val builtIn = CrisisLines.resolve(settings.regionOverride.ifBlank { vm.detectedRegion })
    SettingsPage("Support line", onBack) {
        Body("A support line shown on the Call page, next to the people you trust.")
        PaperCard {
            Text("Now showing", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(
                crisis?.line?.let { "${it.name}\n${it.number}" } ?: "No support line for your region yet.",
                style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "Emergency services: ${crisis?.emergencyNumber ?: CrisisLines.FALLBACK_EMERGENCY}" +
                    (crisis?.region?.let { " · region $it" } ?: ""),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Body("Built-in numbers can change, and each line has its own hours and call costs. Please check the line works where you live, or add your own.")
        SectionTitle("Where you are")
        Body("Kairos doesn't use your location. It starts from your phone's network or SIM country; choose here to set it yourself.")
        if (settings.regionOverride.isNotBlank()) {
            QuietButton("Use my phone's country (${vm.detectedRegion?.let { CrisisLines.countryName(it) } ?: "unknown"})", { vm.update { it.copy(regionOverride = "") } })
        }
        CountryPicker(
            selected = settings.regionOverride.ifBlank { vm.detectedRegion },
            detected = vm.detectedRegion,
            onSelect = { code -> vm.update { it.copy(regionOverride = code) } },
        )
        SectionTitle("Your own line")
        Body("Optional. This replaces the built-in line${builtIn.line?.let { " (${it.name})" } ?: ""}.")
        OutlinedTextField(lineName, { lineName = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Name") }, singleLine = true)
        OutlinedTextField(
            number, { number = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Number") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )
        PrimaryButton("Save", { vm.update { it.copy(crisisName = lineName.trim(), crisisNumber = number.trim()) } })
        QuietButton("Use the built-in line", {
            lineName = ""; number = ""
            vm.update { it.copy(crisisName = "", crisisNumber = "") }
        })
    }
}

@Composable
fun BreathingSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val settings = s ?: return
    SettingsPage("Breathing", onBack) {
        Body("The out-breath is always longer than the in-breath, and there is never a hold.")
        Stepper("Breathe in", settings.inhaleSeconds, { v ->
            val p = BreathPattern.of(v, settings.exhaleSeconds)
            vm.update { it.copy(inhaleSeconds = p.inhaleSeconds, exhaleSeconds = p.exhaleSeconds) }
        })
        Stepper("Breathe out", settings.exhaleSeconds, { v ->
            val p = BreathPattern.of(settings.inhaleSeconds, v.coerceAtLeast(settings.inhaleSeconds + 1))
            vm.update { it.copy(inhaleSeconds = p.inhaleSeconds, exhaleSeconds = p.exhaleSeconds) }
        })
        QuietButton("Back to 4 in, 6 out", {
            vm.update { it.copy(inhaleSeconds = BreathPattern.Default.inhaleSeconds, exhaleSeconds = BreathPattern.Default.exhaleSeconds) }
        })
        SwitchRow("Gentle taps", "A soft tap as each breath turns, so you can follow with your eyes closed.", settings.haptics) { on -> vm.update { it.copy(haptics = on) } }
        SwitchRow("Still circle", "Keep the circle still and change only the words.", settings.motion == MotionPref.Reduced) { on ->
            vm.update { it.copy(motion = if (on) MotionPref.Reduced else MotionPref.System) }
        }
    }
}

@Composable
fun UrgeSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val settings = s ?: return
    var draft by rememberSaveable { mutableStateOf("") }
    SettingsPage("Urge mode", onBack) {
        SectionTitle("Usual length")
        ChoiceRow(UrgeTimer.CHOICES_MINUTES.map { it to "$it minutes" }, settings.urgeMinutes) { m -> vm.update { it.copy(urgeMinutes = m) } }
        SectionTitle("Things to do while you wait")
        settings.distractions.forEach { d ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(d, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground)
                SmallAction("Remove", { vm.update { it.copy(distractions = it.distractions - d) } }, "Remove $d")
            }
        }
        OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Something that helps you") }, singleLine = true)
        PrimaryButton("Add", {
            val t = draft.trim()
            if (t.isNotEmpty()) vm.update { it.copy(distractions = (it.distractions + t).distinct()) }
            draft = ""
        })
        QuietButton("Restore the built-in list", { vm.update { it.copy(distractions = Defaults.distractions) } })
    }
}

@Composable
fun LookScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val settings = s ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Until you choose, Kairos follows the phone: show whichever it is drawing.
    val dark = MaterialTheme.colorScheme.background == Mono.NightPage
    val shown = when (settings.theme) { ThemeMode.System -> if (dark) ThemeMode.Dark else ThemeMode.Light; else -> settings.theme }
    SettingsPage("Appearance", onBack) {
        SectionTitle("Theme")
        ChoiceRow(listOf(ThemeMode.Light to "Light", ThemeMode.Dark to "Dark"), shown) { t ->
            vm.update { it.copy(theme = t) }
            scope.launch { KairosWidget.refresh(context) }
        }
        SectionTitle("Accent")
        Body("For what you press or have chosen. Text stays black and white.")
        AccentRow(settings.accent, dark) { a ->
            vm.update { it.copy(accent = a) }
            scope.launch { KairosWidget.refresh(context) }
        }
        SwitchRow("Cover on opening", "Open on Kairos's cover for a moment when you start it from your home screen. Panic help never waits for it.", settings.coverAtStart) { on ->
            vm.update { it.copy(coverAtStart = on) }
        }
        SectionTitle("Widget transparency")
        WidgetTransparency(settings.widgetTransparency) { v ->
            vm.update { it.copy(widgetTransparency = v) }
            scope.launch { KairosWidget.refresh(context) }
        }
        Body("Text size follows your phone's font size setting. Kairos is built to stay readable at the largest sizes.")
    }
}

@Composable
fun AccessScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    SettingsPage("Getting here fast", onBack) {
        SectionTitle("Quick Settings tile")
        Body("Swipe down and tap Kairos. It opens panic help even from the lock screen.")
        if (Build.VERSION.SDK_INT >= 33) {
            PrimaryButton("Add the tile", {
                val sbm = context.getSystemService(StatusBarManager::class.java)
                sbm?.requestAddTileService(
                    ComponentName(context, KairosTileService::class.java),
                    context.getString(R.string.tile_label),
                    Icon.createWithResource(context, R.drawable.ic_tile),
                    context.mainExecutor,
                ) { }
            })
        } else {
            Body("Open Quick Settings, tap the pencil to edit, and drag Kairos into your tiles.")
        }
        SectionTitle("Home-screen widget")
        Body("Two buttons: an urge, or panic help. Each is one tap.")
        val awm = AppWidgetManager.getInstance(context)
        if (awm.isRequestPinAppWidgetSupported) {
            QuietButton("Add the widget", { awm.requestPinAppWidget(ComponentName(context, KairosWidgetReceiver::class.java), null, null) })
        } else {
            Body("Long-press your home screen, choose Widgets, and find Kairos.")
        }
        SectionTitle("Lock screen")
        Body(
            "Android doesn't let apps add their own lock-screen shortcuts, but the Quick Settings tile works while your phone is locked. " +
                "Some phones also let you pick lock-screen shortcuts in their settings; choose Kairos there if you can.",
        )
        SectionTitle("App shortcuts")
        Body("Long-press the Kairos icon for panic help, or a 10 or 20 minute urge timer.")
    }
}

@Composable
fun LockScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val secrets by vm.secrets.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var pin by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf<String?>(null) }
    val enabled = secrets?.enabled == true
    val settings by vm.settings.collectAsStateWithLifecycle()
    val bioAvailable = AppLock.biometricAvailable(context)
    SettingsPage("App lock", onBack) {
        Body("Locks your history, settings and backups behind a PIN" + (if (bioAvailable) " or your fingerprint or face" else "") + ".")
        Body("Panic help and urge mode are never locked. They always open straight away, even from the lock screen.", muted = false)
        if (enabled) {
            if (bioAvailable) SwitchRow("Unlock with fingerprint or face", "", secrets?.biometric == true) { vm.setBiometric(it) }
            SectionTitle("Lock after")
            Body("How long Kairos can be in the background before it asks again.")
            ChoiceRow(
                LockTimer.CHOICES_MINUTES.map { it to if (it == 0) "Immediately" else if (it == 1) "1 minute" else "$it minutes" },
                settings?.lockAfterMinutes ?: 0,
            ) { m -> vm.update { it.copy(lockAfterMinutes = m) } }
            QuietButton("Turn app lock off", vm::lockOff)
            SectionTitle("Change PIN")
        } else {
            SectionTitle("Choose a PIN")
        }
        OutlinedTextField(
            pin, { v -> pin = v.filter { it.isDigit() }.take(8) }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("4 to 8 digits") },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        )
        OutlinedTextField(
            confirm, { v -> confirm = v.filter { it.isDigit() }.take(8) }, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, label = { Text("Same PIN again") },
            singleLine = true, visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        )
        note?.let { Body(it) }
        PrimaryButton(if (enabled) "Save new PIN" else "Turn on app lock", {
            note = when {
                !PinHasher.isValidPin(pin) -> "A PIN is 4 to 8 digits."
                pin != confirm -> "Those two PINs don't match yet."
                else -> { vm.setPin(pin, secrets?.biometric ?: true); pin = ""; confirm = ""; "Saved." }
            }
        })
    }
}

@Composable
fun AboutScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val open: (String) -> Unit = { url ->
        vm.lock.expectReturn()
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
    }
    SettingsPage("About Kairos", onBack) {
        PaperCard {
            Text("Please read", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(Defaults.disclaimer, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        Body("Kairos (καιρός) is the Greek word for the right moment: the moment to pause and breathe.")
        Text("version ${BuildConfig.VERSION_NAME}", style = KairosType.meta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SectionTitle("What leaves this phone")
        Body("Nothing, unless you turn on the backup to your own Google Drive, encrypted with your passphrase. No ads, no accounts, no analytics.")
        NavRow("Privacy policy", "kairos.toolcrate.cc/privacy", { open(About.PRIVACY) })
        SectionTitle("Source code")
        NavRow("Kairos on GitHub", "Every line of the app, open to read", { open(About.SOURCE) })
        SectionTitle("Licences")
        Body("Geist and Geist Mono are used under the SIL Open Font License 1.1.")
        SectionTitle("Support us")
        Body("Kairos is free, with no ads, and it stays that way. If it helps you and you'd like to, you can leave a tip.")
        NavRow("Ko-fi", "ko-fi.com/toolcratetips", { open(About.KOFI) })
        SectionTitle("The family")
        Body("Other quiet, private tools from ToolCrate.")
        About.family.forEach { app ->
            FamilyRow(app) { open(app.url) }
        }
    }
}

/** Links and the other four apps, as on the website (docs/_config.yml). */
object About {
    const val PRIVACY = "https://kairos.toolcrate.cc/privacy/"
    const val SOURCE = "https://github.com/admintoolcrate/kairos"
    const val KOFI = "https://ko-fi.com/toolcratetips"

    data class FamilyApp(val name: String, val line: String, val url: String, val mark: Int)

    val family = listOf(
        FamilyApp("Stagira", "A habit tracker. Count the days you keep.", "https://stagira.toolcrate.cc", R.drawable.family_stagira),
        FamilyApp("Lyceum", "A daily journal. One quiet page a day.", "https://lyceum.toolcrate.cc", R.drawable.family_lyceum),
        FamilyApp("Telos", "Tasks and goals. Tasks with a reason.", "https://telos.toolcrate.cc", R.drawable.family_telos),
        FamilyApp("Galene", "A noise machine for focus and sleep.", "https://galene.toolcrate.cc", R.drawable.family_galene),
    )
}

@Composable
private fun FamilyRow(app: About.FamilyApp, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.Image(
                androidx.compose.ui.res.painterResource(app.mark), contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            Column(Modifier.padding(start = 16.dp)) {
                Text(app.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(app.line, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
fun StagiraSettingsScreen(vm: SettingsViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val settings: Settings = s ?: return
    SettingsPage("Stagira", onBack) {
        Body("Stagira is a habit ledger. When an urge passes or eases, Kairos can offer to note it there as an urge resisted.")
        Body("Nothing is sent anywhere: Kairos opens Stagira on this phone, and Stagira asks you to confirm which goal it belongs to.")
        SwitchRow("Offer to record in Stagira", "", settings.stagira) { on -> vm.update { it.copy(stagira = on) } }
    }
}


/**
 * The family's one widget option (docs/family-look.md): how see-through the widget's background
 * is, 0 to 100 percent in steps of 10, with a small preview over a stand-in for the wallpaper.
 */
@Composable
private fun WidgetTransparency(percent: Int, onChange: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var value by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Slider(
            value = value,
            onValueChange = { value = it },
            onValueChangeFinished = { onChange(value.roundToInt()) },
            valueRange = 0f..100f,
            steps = 9,
            modifier = Modifier.weight(1f).semantics { contentDescription = "Widget transparency" },
        )
        Text("${value.roundToInt()} %", style = KairosType.meta, color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp))
    }
    val dark = colors.background == Mono.NightPage
    // A stand-in for a wallpaper: a plain mid grey, so the transparency shows (no gradients).
    val wallpaper = if (dark) Color(0xFF3A3A3A) else Color(0xFFA8A8A8)
    Box(
        Modifier.fillMaxWidth().height(96.dp).clip(MaterialTheme.shapes.large)
            .background(wallpaper).padding(14.dp),
    ) {
        Row(
            Modifier.fillMaxSize().clip(MaterialTheme.shapes.large)
                .background(colors.background.copy(alpha = 1f - value / 100f)).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("An urge", "Panic").forEach { label ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(MaterialTheme.shapes.medium)
                        .background(colors.secondaryContainer.copy(alpha = 1f - value / 100f)).padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) { Text(label, style = MaterialTheme.typography.titleMedium, color = colors.onBackground) }
            }
        }
    }
}

/** Accent: the five themes, each a small swatch beside its name (docs/family-look.md, "Accent themes"). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AccentRow(accent: AccentTheme, dark: Boolean, onSelect: (AccentTheme) -> Unit) {
    val colors = MaterialTheme.colorScheme
    androidx.compose.foundation.layout.FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AccentTheme.entries.forEach { a ->
            val on = a == accent
            val shape = MaterialTheme.shapes.extraSmall
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(shape)
                    .background(if (on) colors.secondaryContainer else colors.background)
                    .border(1.dp, colors.outline, shape)
                    .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(a) })
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(12.dp).background(a.accent(dark), shape))
                Spacer(Modifier.width(8.dp))
                Text(a.label, style = MaterialTheme.typography.labelLarge, color = colors.onBackground)
            }
        }
    }
}
