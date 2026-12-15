# Settings reference

Settings follow the ToolCrate family order (`docs/family-look.md`, "Settings"): Appearance, the
app's own sections, Reminders (Kairos has none), Privacy, Your data, About. Screens are in
`ui/settings/SettingsScreens.kt`; values in `data/Prefs.kt` (DataStore, file `kairos`).

"Exported" means included in Export, the Drive backup and Import (the `Settings` class is
serialised whole). App-lock secrets are kept apart and never exported.

| Section → page | Setting | Default | Stored as | Exported |
|---|---|---|---|---|
| Appearance → Theme and widget | Theme: Light · Dark (follows the phone until chosen) | Follows the phone | `theme` | Yes |
| | Accent: Mono · Slate · Sage · Dusk · Tide | Mono | `accent` | Yes |
| | Cover on opening | Off | `coverAtStart` | Yes |
| | Widget transparency, 0–100 % in steps of 10 | 0 % | `widgetTransparency` | Yes |
| Breathing | Breathe in / Breathe out (out always longer, never a hold) | 4 / 6 s | `inhale`, `exhale` | Yes |
| | Gentle taps | On | `haptics` | Yes |
| | Still circle | Off (follows the phone's animation setting) | `motion` | Yes |
| Panic help → Your words | The person's cards | Six built-in cards | Room `reassurance_cards` | Yes |
| Panic help → People to call | Name and number, ordered | None | Room `contacts` | Yes |
| Panic help → Support line | Country; your own line's name and number | Phone's network/SIM country; built-in line | `region`, `crisisName`, `crisisNumber` | Yes |
| Panic help → Getting here fast | Help adding the tile and widget (no stored value) | | | |
| Urges → Urge mode | Usual length (10 or 20 minutes) | 10 | `urgeMinutes` | Yes |
| | Things to do while you wait | Eight built-in | `distractions` | Yes |
| Urges → Stagira (only if installed) | Offer to record in Stagira | Off | `stagira` | Yes |
| Privacy → App lock | PIN (4–8 digits), fingerprint or face | Off | `lockOn`, `lockBio`, `pinHash`, `pinSalt` | **Never** |
| Privacy → App lock (when on) | Lock after: Immediately · 1 minute · 5 minutes | Immediately | `lockAfter` | Yes |
| Privacy | Hide in recent apps (always on while the app lock is on) | Off | `hideInRecents` | Yes |
| Your data | Export, import (merge or replace), Drive backup | Drive off | `drive`, `driveLast` | Yes |
| About | Disclaimer, version, what leaves this phone, privacy policy, source code, licences, Ko-fi, the family | | | |

Also stored but not a setting: `lastMode` (for the tile) and `onboarding` (done or not).

## Deliberate differences from the family spec

- **Cover on opening** is off by default in Kairos (the spec allows this): nothing should stand
  between the person and help.
- **Hide widgets while locked** is left out. Kairos's widget shows only its two buttons, nothing
  personal, and panic help must never be hidden. The Privacy section says so in one line.
- **Import** offers Merge or Replace. The spec says import "merges, never deletes"; Replace
  is only offered after an explicit choice in a dialog.
