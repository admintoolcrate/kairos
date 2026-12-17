# Changelog

Newest first. One entry per merged change, in plain words. Dates are when the work was committed.

## 2026-12-17
- Outlines at 3:1: a new outline grey (`#8E8E8E` by day, `#636363` at night) is the Material
  outline role, so buttons, fields, chips, the accent choices and the two choice cards have edges
  the WCAG minimum of 3:1 against the page. Cards keep the soft line. `PaletteTest` checks text
  at 4.5:1 and outlines at 3:1. Follows the family guide (toolcrate-family#17). The cover on
  opening was already off by default, as the guide now says for every app.

## 2026-12-15
- Lint tidy: an unused colour removed, the launcher icon folder loses a version suffix that minimum
  SDK 26 makes redundant, and two links use `toUri()`. No visible change.
- CI: artifact uploads move to the Node 24 action, and lint adds one notice counting every kind of
  finding (GitHub shows only ten warnings). STATUS lists the branches merged since 14 December.
- Urge mode: the session ends when the timer is done (or ended early), so an urge given time counts
  in History even if the person leaves without answering "Did the urge pass?". Removes an unused
  `abandon()` that claimed to do this.
- Both breathing guides show how to follow by touch when Gentle taps is on and the phone
  has a vibrator. Two still rings frame the circle. Changing taps or motion mid-breath no
  longer repeats a tap. The website and Play listing explain the optional cue.
- Home has two fixed choices, Ride out an urge and Panic help. Call someone you trust opens the Call page. History and Settings stay behind the same lock in the header. The tile always opens breathing, even after an urge. Dusk is the starting accent, matching the website. Existing accent choices stay in place.
- Website opening: the shared `breath` opening (a circle to breathe with, still with reduced motion)
  replaces the hero; heading "Help, straight from the lock screen.", new lede, facts line and footer
  line from toolcrate-family's approved copy; the disclaimer stays on the opening word for word.
  The site starts on the Dusk accent. The phone with the screenshots moves to its own section.
  The family lines are the new one-line promises.
- The new family look ("precise and quiet"): black and white with five accents (Mono, Slate, Sage,
  Dusk, Tide) under Appearance, Mono until chosen, kept as `accent`; Geist and Geist Mono instead of
  EB Garamond and Inter; 10 dp buttons, 4 dp chips, 14 dp cards; no rules under titles. Home starts
  with the header row; the cover on opening is true black (still off by default). The urge timer is
  a mono figure over a 4 dp bar; the one-minute breathing shows its six rounds as ticks. The widget
  uses the accent's tint. Store screenshots lead with dark; Play graphics are white on black.

## 2026-12-14
- Call page: one calm line under the support line, "Support lines have their own hours and call
  costs.", instead of listing hours per country. Settings no longer calls every built-in line free.
- CI runs Android lint and fails on lint errors. STATUS.md's branch notes brought up to date, with the
  stale branches listed. The store listing and README say what a tap on a call does (it fills in the
  dialer) and that backup is the one thing that leaves the phone.
- Urge mode: *Five more minutes* after the countdown reaches zero now gives a full five minutes; time
  spent on the finished screen used to count against it.
- First launch: the welcome and the disclaimer pages offer *Go straight to panic help*, one tap,
  with nothing to set up first.
- Panic help, the tile and the widget keep working if the settings file or the database can't be
  read or written: they fall back to the built-in settings and cards (`PrefsTest`). Urge mode's
  timer and the home screen's two buttons carry on too; only the history entry is lost.
- Every built-in support line checked again, this time on each service's own website: all 22
  numbers match. Hours corrected in `app/support-lines.md` (Denmark 09:00–05:00, Italy 10:00–24:00,
  Sweden 24/7), and open questions added for the Netherlands and Norway.

## 2026-12-09 (later)
- All 21 built-in support lines checked against current sources (`app/support-lines.md`).
- Belgium: French-speaking phones now get the Centre de Prévention du Suicide (0800 32 123)
  instead of the Dutch-only Zelfmoordlijn 1813. Switzerland: 143 is named La Main Tendue or
  Telefono Amico on French or Italian phones.
- Website: the Privacy panel folds "out of the app switcher" into the app-lock item (four items, as before).

## 2026-12-09
- **Privacy settings** in the family order: *Lock after* (Immediately, 1 minute, 5 minutes) and
  *Hide in recent apps* (blanks the app switcher and blocks screenshots; always on with the app lock,
  in panic help too). *Hide widgets while locked* deliberately left out.
- **About** gains What leaves this phone, the privacy policy, source code, Ko-fi and The family.
- Choice chips wrap instead of breaking words at large font sizes.
- Copy no longer promises a feeling will pass: About and the website FAQ ("the moment to pause and
  breathe") and two urge messages. `CopyTest` bans those phrases.
- Website: Privacy panel mentions Lock after and hiding in recent apps. Store listing updated.
- This documentation folder started.

## 2026-12-08
- Opening cover (off by default), never in front of panic help or a shortcut; tests for it.
- Website: cloth bar, band and footer; softer dark mode. `STATUS.md` added.

## 2026-12-07
- Family design language: black and white with Kairos's cover colours (teal cloth, aqua foil),
  Light/Dark theme, widget transparency, settings in the shared order.
- Store screenshots and Play graphics in teal and aqua.
- Onboarding asks where the person is, for the right support line and emergency number.
- Plainer built-in cards, in the app and on the website.

## 2026-11-20
- Website at kairos.toolcrate.cc: home, privacy policy at /privacy/, delete-your-data page.
- First family look (Mono, like Stagira).

## 2026-11-19
- The app's first milestones: urge mode, panic help, check-in, onboarding, settings, history,
  app lock, JSON export/import, encrypted Google Drive backup, Stagira bridge, tile, widget,
  shortcuts, accessibility pass, behaviour tests and screenshots, Play internal-testing kit.
