# Kairos: where things stand (14 December 2026)

Read `CLAUDE.md` (conventions, safety rules, workflow) and `docs/family-look.md` (the shared
ToolCrate design language) first. This page is the to-do list; update or delete it as work lands.

## Branches
- **`main`** has everything: the app, the family look (teal cloth `#0F2628`, aqua foil `#8FD3D3`),
  the privacy settings and the checked support lines. The website (kairos.toolcrate.cc) deploys from
  it. Work happens on short branches merged by pull request once CI is green.
- **Design is on hold** while the family look is reworked in `admintoolcrate/toolcrate-family`
  (black-and-white with switchable accents). No colour, font or layout changes here until it lands;
  the shared files arrive by that repo's sync pull requests (`family/sync`).
- **Stale branches** (not deleted; the owner decides): fully merged into `main`:
  `claude/kairos-android-architecture-ap2l0b`, `claude/keen-johnson-d558ax`,
  `claude/intelligent-bohr-hgyu1x`, `claude/awesome-keller-2ax1go`, `claude/admiring-tesla-cjy5sl`.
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
- Redraw the store screenshots before release: the Call page gained that line.
- On-device checks in CLAUDE.md: cold start < 2 s, tile over the lock screen, TalkBack, 2x font.

## Environment notes
- The "toolcrate Android" cloud environment's setup script installs the Android SDK and writes
  `local.properties`. The Default environment can't reach dl.google.com; switch to that one.
- Robolectric needs `gcp.mirrors.maven.org` allowed (it is). Maven Central sometimes rate-limits
  (HTTP 429); retry after a minute.
- Test runs that hang are almost always a lookup that didn't match one node: Compose's error
  printer then crawls. See CLAUDE.md (no `performScrollTo()`).
