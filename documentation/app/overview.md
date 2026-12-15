# The app: what it does

Kairos is a free companion for riding out urges, cravings and panic. It is a self-help tool,
not medical care. Android 8.0 (API 26) and later; package `cc.toolcrate.kairos`.

## Following a breath

In both modes, the words change between Breathe in and Breathe out. TalkBack gets the
phase as a polite live region and skips the seconds. With Gentle taps on and a vibrator
available, a tip explains how to follow by touch. Resting a thumb on the circle is optional.
Taps follow the same phase changes even with the circle still.

## Two modes

**Urge mode** (`ui/urge/`). Choose 10 or 20 minutes (the usual length is a setting), or start
straight from a shortcut. A countdown in a ring, one calm line at a time
(`Defaults.urgeMessages`), a short breathing guide, and the person's list of things to do while
waiting. The countdown never turns urgent; at zero it simply arrives. Afterwards: "How did it
go?" with outcomes Passed, Eased, Still here or Skipped (none judged), an optional 1–5 check-in,
"Five more minutes", and, when Stagira is installed and the setting is on, an offer to note the
urge there.

**Panic help** (`panic/`, its own `PanicActivity`). Opens straight to slow paced breathing (in 4,
out 6 by default; never a hold) with four pages, no menus:

| Page | What's on it |
|---|---|
| Breathe | The breathing circle (still with reduced motion) |
| Ground | 5-4-3-2-1: name things you can see, hear, feel… with "Can't find one, move on" |
| Words | The person's own cards, or the built-in ones (`Defaults.reassuranceCards`) |
| Call | People to call, the support line for their country (and language, in Belgium and Switzerland; see [support-lines.md](support-lines.md)), and emergency services; each opens the dialer |

"I'm okay now" leaves, with the same optional check-in.

## Other screens (`MainActivity`)

- **Home**: two large cards, Ride out an urge and Panic help, with History and Settings in the header. Call someone you trust opens the Call page without dialing.
- **Onboarding** (first launch from the launcher): welcome, the disclaimer (can't be skipped),
  "Where are you?" (country, for the support line and emergency number), then optional set-up
  shortcuts: write your own cards, add someone to call, check the support line, add the tile or widget.
  The welcome and the disclaimer both offer *Go straight to panic help*, so someone who installs
  Kairos mid-panic gets help in one tap; onboarding waits until they come back.
- **History**: counts of urges given time and panic help sessions, and each entry (removable).
- **Settings**: see [settings.md](settings.md). Includes Export, import and backup (`backup/BackupScreen.kt`).
- **Cover**: Kairos's cover for a moment when started from the launcher, only if "Cover on opening"
  is on (off by default). It never stands in front of panic help, a shortcut, the tile or the widget.

## Ways in

| Entry | Opens | Notes |
|---|---|---|
| Launcher icon | Home (or onboarding) | Optional cover first |
| App shortcuts (`res/xml/shortcuts.xml`) | Panic help; a 10 or 20 minute urge timer | Long-press the icon |
| Quick Settings tile (`entry/KairosTileService.kt`) | Panic help | Works over the lock screen |
| Widget (`entry/KairosWidget.kt`) | Two buttons: An urge, Panic | Follows the theme and the transparency setting |

Panic help shows over the lock screen and is **never** behind the app lock. The app lock covers
History and Settings only (see [architecture.md](architecture.md)).

## Stagira

If Stagira is installed and "Offer to record in Stagira" is on, Kairos can open Stagira's
`RecordUrgeActivity` with an explicit intent (`cc.toolcrate.stagira.action.RECORD_URGE`,
extras `source` and `at`). Stagira asks the person to confirm. Kairos marks the session
`sentToStagira` only on `RESULT_OK`. Nothing else is ever sent, and there is no server.

## Copy

Built-in words are plain, second person, short, with no exclamation marks. They never tell the
person what they are experiencing, never promise they are safe, and never promise a feeling will
pass. `CopyTest` enforces this for built-in cards, urge messages and distractions.
