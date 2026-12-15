# Architecture

Kotlin, Jetpack Compose (Material 3), Hilt with KSP, Room, DataStore Preferences, Glance,
kotlinx.serialization, AndroidX Biometric, Play Services Identity (Drive authorisation only).
Versions in `gradle/libs.versions.toml`. Source root `app/src/main/java/app/kairos/`.

## Packages

| Package | Holds |
|---|---|
| `engine/` | Pure Kotlin, no Android: `BreathingEngine` (in/out only, out longer), `GroundingEngine`, `UrgeTimer`, `CrisisLines` (built-in lines and emergency numbers by country). JVM-tested. |
| `data/` | Room entities and DAOs (`sessions`, `reassurance_cards`, `contacts`), `Prefs` (DataStore), repositories, `Defaults` (built-in words), `RegionDetector` |
| `backup/` | `BackupCodec` (JSON, merge), `Envelope` (PBKDF2-SHA256 210,000 iterations → AES-256-GCM), `DriveClient`, `BackupScreen` |
| `lock/` | `AppLock`, `LockGate`, `LockTimer`, `PinHasher` (with back-off), `hideScreen` (FLAG_SECURE) |
| `panic/` | `PanicActivity`, `PanicScreen`, `PanicViewModel` |
| `entry/` | Quick Settings tile, Glance widget |
| `stagira/` | `StagiraBridge`: the explicit intent to Stagira |
| `ui/` | Theme, components (cover, breathing guide, check-in…), and the home, urge, onboarding, settings and history screens; `ui/nav/KairosNav.kt` is the navigation graph |

## Startup budget (< 2 s cold from widget, tile or lock screen)

- `KairosApp.onCreate` holds nothing but Hilt.
- DataStore and Room are Hilt singletons created on first use; the first reads are off the main thread.
- `PanicViewModel` starts from built-in defaults so the first frame never waits on disk; the
  person's cards, contacts and timings replace them a moment later.
- If the settings file or the database can't be read or written (a damaged file, a full disk),
  panic help keeps the built-in defaults and carries on: `Prefs.settings` falls back to defaults,
  and `PanicViewModel` ignores failed history writes. `Prefs.lock` is read strictly, so a damaged
  file never switches the app lock off; `hideScreen` falls back to hidden.
- `profileinstaller` and a baseline profile are included.

## Two activities

- **`MainActivity`** (a `FragmentActivity` so BiometricPrompt can attach): home, urge, onboarding,
  history, settings. Deep-link extras from shortcuts and the widget route straight to urge mode or
  forward to panic help.
- **`PanicActivity`**: its own task (`taskAffinity cc.toolcrate.kairos.panic`), `showWhenLocked`,
  `turnScreenOn`, keeps the screen on. It never checks the app lock. To dial from over the lock
  screen it asks Android to dismiss the keyguard first, then opens the dialer (no CALL_PHONE).

## The app lock

- `LockGate` wraps History and every settings page in `KairosNav` (`locked { … }`); nothing else.
- `AppLock` holds the unlocked state in memory. It watches the process lifecycle: when Kairos goes
  to the background, `LockTimer` decides whether to lock now (Lock after: Immediately) or on
  return after the grace period (1 or 5 minutes, measured with `elapsedRealtime`). Trips out that
  Kairos starts itself (pickers, a web page) call `expectReturn()` and never count.
- `MainActivity` keeps `AppLock.graceMillis` in step with the setting.
- **Hide in recent apps**: both activities collect `Prefs.hideScreen` (the setting, or the lock
  being on) and set or clear `FLAG_SECURE`. Panic help does this after its first frame.

## Tests (`app/src/test`)

Engines, backup crypto and codec, PIN hashing, `LockTimer`, copy rules (`CopyTest`), the palette,
and behaviour tests that drive the real activities under Robolectric + Hilt (`ui/`): panic never
locked or covered, no breath hold, the country question, the cover only from the launcher,
settings locked, hide in recent apps, Lock after, the urge flow and its optional check-in.

### Panic entry coverage

| Route | Automated check |
| --- | --- |
| App | `MainFlowTest` checks onboarding, locked home, urge access and protected settings and history. |
| Widget | `WidgetEntryTest` renders the Glance widget with app lock on and checks the Panic help action. |
| Quick Settings | `TileEntryTest` checks the Android 14+ pending intent while locked. The tile always opens panic help, even after an urge. |
| Launcher shortcut | `PanicSafetyTest` reads the packaged shortcut, launches its target with app lock and reduced motion, and checks for the polite phase announcement. |
| Direct and repeat launches | `PanicSafetyTest` checks breathing without a cover or PIN, including when a new intent arrives on the Call page. |

The home call link opens the existing Call page in the panic task. It never dials a number.
A fresh panic request returns that task to breathing, dismissing any leave prompt or optional check-in.
On a device, repeat the entry checks with app lock and the system keyguard enabled. Include the
pre-Android 14 tile path, TalkBack speech, gentle taps and cold-start timing.
