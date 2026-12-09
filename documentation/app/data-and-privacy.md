# Data and privacy

The promise, said the family way: **No ads, no accounts. Everything stays on your phone.**
Optional backup goes to "your own Google Drive, encrypted with your passphrase".

## On the phone

| What | Where |
|---|---|
| Sessions (mode, start/end, planned minutes, outcome, optional 1–5 intensity, note, sent to Stagira) | Room `sessions` |
| The person's cards | Room `reassurance_cards` |
| People to call | Room `contacts` (picked with the system picker: no READ_CONTACTS permission) |
| Settings | DataStore `kairos` (see [settings.md](settings.md)) |
| App-lock PIN | DataStore, as a salted hash; never exported |

`allowBackup` is false, so Android's own cloud backup never copies any of it.

## What can leave the phone

| Path | When | What |
|---|---|---|
| Export to a file | The person chooses it | Cards, contacts, settings, history as JSON; encrypted (AES-256-GCM) if a passphrase is given, plain text otherwise. Never the PIN. |
| Google Drive backup | Only if the person turns it on and backs up | The same, always encrypted with a passphrase of at least 8 characters, in the hidden `appDataFolder` of their own Drive (`drive.appdata` scope). The only network use in the app. |
| Stagira | Only if installed, the setting is on, and the person confirms | An explicit intent on the phone with `source` and `at`. No server. |
| Dialer | When the person taps a number | Opens the dialer with the number filled in; the person presses call. |
| Links in About | When the person taps one | Opens the browser (privacy policy, source code, Ko-fi, family sites). Kairos itself sends nothing. |

## What never happens

No analytics, crash reporting, ads, advertising ID (`AD_ID` removed in the manifest), accounts,
location permission (the country comes from the network or SIM), or servers of our own.

## Keep these in step

The privacy policy (`docs/play-store/privacy-policy.md`, served at /privacy/), the Data safety
answers (`docs/play-store/data-safety.md`), the delete-your-data page (`docs/delete-data.md`) and
the website's Privacy panel all say the same things. Change them together with this page.
