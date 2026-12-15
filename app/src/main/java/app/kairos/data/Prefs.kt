package app.kairos.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.kairos.engine.BreathPattern
import app.kairos.engine.CrisisLine
import app.kairos.ui.theme.AccentTheme
import app.kairos.ui.theme.MotionPref
import app.kairos.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Everything the user has chosen. Secrets (PIN hash, salt) are kept out of exports. */
@Serializable
data class Settings(
    /** Null until a mode has actually been used. */
    val lastMode: Mode? = null,
    val urgeMinutes: Int = 10,
    val inhaleSeconds: Int = BreathPattern.Default.inhaleSeconds,
    val exhaleSeconds: Int = BreathPattern.Default.exhaleSeconds,
    val haptics: Boolean = true,
    val motion: MotionPref = MotionPref.System,
    val theme: ThemeMode = ThemeMode.System,
    /** The accent theme (docs/family-look.md); Mono until chosen. The widget follows it. */
    val accent: AccentTheme = AccentTheme.Mono,
    /** How see-through the widget's background is, 0 to 100 percent, in steps of 10. */
    val widgetTransparency: Int = 0,
    /**
     * Open on Kairos's cover for a moment when started from the launcher. Off unless chosen:
     * Kairos is opened in hard moments, and nothing should stand between the person and help.
     */
    val coverAtStart: Boolean = false,
    val crisisName: String = "",
    val crisisNumber: String = "",
    val regionOverride: String = "",
    val stagira: Boolean = false,
    /** Minutes in the background before an unlocked app lock locks again: 0, 1 or 5. */
    val lockAfterMinutes: Int = 0,
    /** Blank the app-switcher preview and block screenshots (always on while the lock is on). */
    val hideInRecents: Boolean = false,
    val distractions: List<String> = Defaults.distractions,
    val onboardingDone: Boolean = false,
    val driveBackup: Boolean = false,
    val driveLastBackup: Long = 0,
) {
    val breathPattern: BreathPattern get() = BreathPattern.of(inhaleSeconds, exhaleSeconds)
    val crisisOverride: CrisisLine?
        get() = if (crisisNumber.isBlank()) null else CrisisLine(crisisName.ifBlank { "My crisis line" }, crisisNumber)
}

/** App-lock secrets, stored separately and never exported. */
data class LockSecrets(val enabled: Boolean, val biometric: Boolean, val pinHash: String, val pinSalt: String)

@Singleton
class Prefs @Inject constructor(private val store: DataStore<Preferences>) {

    private object K {
        val lastMode = stringPreferencesKey("lastMode")
        val urgeMinutes = intPreferencesKey("urgeMinutes")
        val inhale = intPreferencesKey("inhale")
        val exhale = intPreferencesKey("exhale")
        val haptics = booleanPreferencesKey("haptics")
        val motion = stringPreferencesKey("motion")
        val theme = stringPreferencesKey("theme")
        val accent = stringPreferencesKey("accent")
        val widgetTransparency = intPreferencesKey("widgetTransparency")
        val coverAtStart = booleanPreferencesKey("coverAtStart")
        val crisisName = stringPreferencesKey("crisisName")
        val crisisNumber = stringPreferencesKey("crisisNumber")
        val region = stringPreferencesKey("region")
        val stagira = booleanPreferencesKey("stagira")
        val lockAfter = intPreferencesKey("lockAfter")
        val hideInRecents = booleanPreferencesKey("hideInRecents")
        val distractions = stringPreferencesKey("distractions")
        val onboarding = booleanPreferencesKey("onboarding")
        val drive = booleanPreferencesKey("drive")
        val driveLast = longPreferencesKey("driveLast")
        val lockOn = booleanPreferencesKey("lockOn")
        val lockBio = booleanPreferencesKey("lockBio")
        val pinHash = stringPreferencesKey("pinHash")
        val pinSalt = stringPreferencesKey("pinSalt")
    }

    /**
     * The stored choices, or none if the file can't be read (a corrupt or unreadable file throws
     * an IOException). Panic help, the tile and the widget read settings through this, so a bad
     * file falls back to the built-in defaults instead of closing the app.
     */
    private val readable: Flow<Preferences> = store.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val settings: Flow<Settings> = readable.map { it.toSettings() }

    /** Read straight from the file on purpose: an unreadable file must never switch the lock off. */
    val lock: Flow<LockSecrets> = store.data.map {
        LockSecrets(it[K.lockOn] ?: false, it[K.lockBio] ?: true, it[K.pinHash] ?: "", it[K.pinSalt] ?: "")
    }

    /** Whether Kairos's screens should be kept out of the app switcher and screenshots. */
    val hideScreen: Flow<Boolean> = store.data.map { (it[K.hideInRecents] ?: false) || (it[K.lockOn] ?: false) }
        // Unreadable: keep the screen hidden, the private choice.
        .catch { e -> if (e is IOException) emit(true) else throw e }
        .distinctUntilChanged()

    suspend fun current(): Settings = settings.first()

    /** The mode actually used last, or null on a fresh install (no default filled in). */
    suspend fun lastUsedMode(): Mode? = current().lastMode

    suspend fun update(change: (Settings) -> Settings) {
        store.edit { p ->
            val s = change(p.toSettings())
            s.lastMode?.let { p[K.lastMode] = it.name }
            p[K.urgeMinutes] = s.urgeMinutes
            val pattern = BreathPattern.of(s.inhaleSeconds, s.exhaleSeconds)
            p[K.inhale] = pattern.inhaleSeconds
            p[K.exhale] = pattern.exhaleSeconds
            p[K.haptics] = s.haptics
            p[K.motion] = s.motion.name
            p[K.theme] = s.theme.name
            p[K.accent] = s.accent.name
            p[K.widgetTransparency] = s.widgetTransparency.coerceIn(0, 100)
            p[K.coverAtStart] = s.coverAtStart
            p[K.crisisName] = s.crisisName
            p[K.crisisNumber] = s.crisisNumber
            p[K.region] = s.regionOverride
            p[K.stagira] = s.stagira
            p[K.lockAfter] = s.lockAfterMinutes.coerceIn(0, 5)
            p[K.hideInRecents] = s.hideInRecents
            p[K.distractions] = s.distractions.joinToString(SEP)
            p[K.onboarding] = s.onboardingDone
            p[K.drive] = s.driveBackup
            p[K.driveLast] = s.driveLastBackup
        }
    }

    suspend fun setLock(secrets: LockSecrets) {
        store.edit {
            it[K.lockOn] = secrets.enabled
            it[K.lockBio] = secrets.biometric
            it[K.pinHash] = secrets.pinHash
            it[K.pinSalt] = secrets.pinSalt
        }
    }

    private fun Preferences.toSettings() = Settings(
        lastMode = this[K.lastMode]?.let { n -> Mode.entries.firstOrNull { it.name == n } },
        urgeMinutes = this[K.urgeMinutes] ?: 10,
        inhaleSeconds = this[K.inhale] ?: BreathPattern.Default.inhaleSeconds,
        exhaleSeconds = this[K.exhale] ?: BreathPattern.Default.exhaleSeconds,
        haptics = this[K.haptics] ?: true,
        motion = enumOr(this[K.motion], MotionPref.System),
        theme = enumOr(this[K.theme], ThemeMode.System),
        accent = enumOr(this[K.accent], AccentTheme.Mono),
        widgetTransparency = (this[K.widgetTransparency] ?: 0).coerceIn(0, 100),
        coverAtStart = this[K.coverAtStart] ?: false,
        crisisName = this[K.crisisName] ?: "",
        crisisNumber = this[K.crisisNumber] ?: "",
        regionOverride = this[K.region] ?: "",
        stagira = this[K.stagira] ?: false,
        lockAfterMinutes = (this[K.lockAfter] ?: 0).coerceIn(0, 5),
        hideInRecents = this[K.hideInRecents] ?: false,
        distractions = this[K.distractions]?.split(SEP)?.filter { it.isNotBlank() } ?: Defaults.distractions,
        onboardingDone = this[K.onboarding] ?: false,
        driveBackup = this[K.drive] ?: false,
        driveLastBackup = this[K.driveLast] ?: 0,
    )

    private inline fun <reified E : Enum<E>> enumOr(name: String?, default: E): E =
        name?.let { n -> enumValues<E>().firstOrNull { it.name == n } } ?: default

    private companion object {
        const val SEP = "\u001F"
    }
}
