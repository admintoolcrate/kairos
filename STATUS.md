# Kairos: where things stand (15 December 2026)

Read `CLAUDE.md` (conventions, safety rules, workflow) and `docs/family-look.md` (the shared
ToolCrate design language) first. This page is the to-do list; update or delete it as work lands.

## Branches
- **`main`** has everything: the app, the family look,
  the privacy settings and the checked support lines. The website (kairos.toolcrate.cc) deploys from
  it. Work happens on short branches merged by pull request once CI is green.
- The family look and breath opening landed in #20–22. Shared files come from toolcrate-family.
- PR #24 landed on main with the two doors, a direct link to Call and a panic-only tile. Verify the tile after an urge with the phone locked and app lock enabled.
- **Stale branches** (not deleted; the owner decides). Fully merged into `main`:
  `claude/kairos-android-architecture-ap2l0b`, `claude/keen-johnson-d558ax`,
  `claude/intelligent-bohr-hgyu1x`, `claude/awesome-keller-2ax1go`, `claude/admiring-tesla-cjy5sl`,
  `claude/project-thread-yajjbe`, `claude/panic-survives-bad-data`, `claude/repo-health`,
  `claude/onboarding-panic-now`, `claude/urge-extend-full-time`, `claude/support-line-note`,
  `claude/plainer-site-copy`, `claude/new-look-kairos`, `claude/kairos-breath-opening`,
  `kairos/two-door-home`, `kairos/eyes-closed-breathing`, `docs/specialist-framework`,
  `family/new-look` (`family/sync` is reused by toolcrate-family's sync).
  Not merged, superseded by toolcrate-family: `ccr-b8a48d60-dtjtr9` (family look tidy),
  `claude/exciting-euler-mjnfev` (Galene in the family), `claude/lyceum-android-journal-rwvg9x`
  (quotation rules), `claude/zen-goodall-2wl491` (README family links).

## Done
- Urge mode, panic help (own activity, over the lock screen, never behind app lock), check-in,
  onboarding (disclaimer, then "Where are you?" country question), settings, history, app lock,
  JSON export/import, encrypted Google Drive backup, Stagira bridge (RECORD_URGE).
- Quick Settings tile, widget (with transparency), shortcuts, baseline profile.
- Website in `docs/`, Play kit in `docs/play-store/` (RELEASE.md, privacy policy, Data safety,
  listing, graphics, screenshots), CI with signed-bundle upload to Internal testing on `v*` tags.
- Tests: engines, backup crypto, copy rules, palette, and the real activities under Robolectric
  (panic never locked or covered, no breath hold, country question, cover only from the launcher).

## Done on 9 December
- **Privacy settings** in the family order: *Lock after* (Immediately · 1 minute · 5 minutes, on the
  App lock page; `lock/LockTimer.kt`, tested), *Hide in recent apps* (FLAG_SECURE on both activities,
  always on while the app lock is on; panic applies it after its first frame from cached prefs).
  *Hide widgets while locked* is left out on purpose, with a line saying why: the widget shows only
  its two buttons and panic help must never be hidden.
- **About:** What leaves this phone + privacy policy, source code (GitHub), licences, Support us
  (Ko-fi), The family (the other four marks as vector drawables from `docs/assets/family/`).
- **Documentation** started in `documentation/` (app and website handbook, changelog); CLAUDE.md
  asks for it to be updated with every change.
- **Copy that promised it would pass** removed: About and the website FAQ now say "the moment to
  pause and breathe"; two urge messages ("…crest and fall, like a wave", "It will move on")
  replaced. `CopyTest` now bans those phrases.

## Two-door home verification
- The two doors keep fixed positions. History and Settings are in the header and still use
  the app lock. The link opens Call without dialing. Dusk matches the site for new installs.
- Debug build passed with 101 tests and no skips. Automated checks cover onboarding, home, direct and repeat panic requests, the Glance
  widget, the API 35 tile and the panic shortcut. See the [entry map](documentation/app/architecture.md#panic-entry-coverage).
- Reviewed Robolectric screenshots in light and dark and at 2× text. Refreshed all six
  store images on the site. Chromium checks used a local Liquid render at 320, 390 and
  1280 px, including reduced motion.
- Emulator and physical phone were both unavailable. Verify all four routes on a locked
  phone after an urge, including the older tile path. Check real TalkBack phase speech,
  gentle taps, large text, reduced motion and both cold starts under two seconds.

## Eyes-closed breathing
- `kairos/eyes-closed-breathing` adds the optional thumb tip and concentric rings in
  panic and urge mode. The same Gentle taps switch controls both. No touch is required.
- Debug build and all 104 JVM and Robolectric tests passed. New tests cover missing
  vibration hardware, disabling taps and enabling them mid-breath without replay.
  Existing app, widget, tile, shortcut and app-lock tests remain green.
- The 360 × 640 layout test checks the hint and grounding button against the fixed
  controls. Screenshot review includes light, dark, 2× text, still circle and urge mode.
  The website uses the updated breathing screenshot. Chromium checks use a local
  Liquid render at 320, 390 and 1280 px.
- No emulator or physical device was connected. Next, check on a phone that taps
  coincide with the spoken phase and the count stays silent. Repeat with reduced
  motion, Gentle taps off and a custom pace. Complete the entry checks above.

## Open in the app
- **About text (owner's choice):** the "let a wave pass" promise is gone; the owner may still add the
  verified Phaedrus 272a line (Fowler, public domain), “a knowledge of the times for speaking and
  for keeping silence”.
- **Family spec note (in toolcrate-family):** docs/family-look.md lists *Hide widgets while
  locked* for every app; it could say Kairos leaves it out (panic help is never hidden).
- Redraw the store screenshots if the About or settings pages are ever shown in them (they aren't now).

## Needs the owner (no code)
- Play Console: create the app, upload key, first upload to Internal testing, App content
  (steps and answers in `docs/play-store/RELEASE.md`).
- **Health apps declaration:** Kairos does have health features; check the categories in Play
  Console before submitting (Stagira's notes say a mental-health category was rejected for a
  personal account).
- Google Cloud OAuth client for Drive backup (only if testers should try it).
- Support lines: all 22 checked on each service's own site on 14 December
  (`documentation/app/support-lines.md`); re-check before each release. Hours and costs are covered
  by one line on the Call page rather than listed per country.
- On-device checks in CLAUDE.md: cold start < 2 s, tile over the lock screen, TalkBack, 2x font.

## Environment notes
- The "toolcrate Android" cloud environment's setup script installs the Android SDK and writes
  `local.properties`. The Default environment can't reach dl.google.com; switch to that one.
- Robolectric needs `gcp.mirrors.maven.org` allowed (it is). Maven Central sometimes rate-limits
  (HTTP 429); retry after a minute.
- Test runs that hang are almost always a lookup that didn't match one node: Compose's error
  printer then crawls. See CLAUDE.md (no `performScrollTo()`).
