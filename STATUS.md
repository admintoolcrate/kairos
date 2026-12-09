# Kairos: where things stand (9 December 2026)

Read `CLAUDE.md` (conventions, safety rules, workflow) and `docs/family-look.md` (the shared
ToolCrate design language) first. This page is the to-do list; update or delete it as work lands.

## Branches
- **Latest work:** `claude/keen-johnson-d558ax` (9 December) builds on
  `claude/kairos-android-architecture-ap2l0b` and adds the settings below; merge it in place of that branch.
- **Earlier work branch:** `claude/kairos-android-architecture-ap2l0b`. It contains everything: the
  family design language from the Visual Style session (`claude/intelligent-bohr-hgyu1x`, teal cloth
  `#0F2628` / aqua foil `#8FD3D3`, opening cover, settings in the shared order) plus tests.
- **`main`** has the app up to the plainer cards and the country question (PR #5), but **not** the
  teal/aqua redesign. The website (kairos.toolcrate.cc) deploys from `main`, so merging the work
  branch publishes the redesign. The Visual Style session is timing that across all five apps.

## Done
- Urge mode, panic help (own activity, over the lock screen, never behind app lock), check-in,
  onboarding (disclaimer, then "Where are you?" country question), settings, history, app lock,
  JSON export/import, encrypted Google Drive backup, Stagira bridge (RECORD_URGE).
- Quick Settings tile, widget (with transparency), shortcuts, baseline profile.
- Website in `docs/`, Play kit in `docs/play-store/` (RELEASE.md, privacy policy, Data safety,
  listing, graphics, screenshots), CI with signed-bundle upload to Internal testing on `v*` tags.
- 75 tests: engines, backup crypto, copy rules, palette, and the real activities under Robolectric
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
- **Play graphics script:** `tools/family_graphics.py` here takes optional `CLOTH FOIL` arguments;
  the Visual Style session still has to copy it to the other four repos and update the spec.
- **Family spec note:** docs/family-look.md lists *Hide widgets while locked* for every app; it could
  say Kairos leaves it out (panic help is never hidden). Change it in all five repos together.
- Redraw the store screenshots if the About or settings pages are ever shown in them (they aren't now).

## Needs the owner (no code)
- Play Console: create the app, upload key, first upload to Internal testing, App content
  (steps and answers in `docs/play-store/RELEASE.md`).
- **Health apps declaration:** Kairos does have health features; check the categories in Play
  Console before submitting (Stagira's notes say a mental-health category was rejected for a
  personal account).
- Google Cloud OAuth client for Drive backup (only if testers should try it).
- Support lines: all 21 checked by web search on 9 December (`documentation/app/support-lines.md`);
  Belgium now has a French line. Decide whether lines that close at night (Portugal, Denmark)
  should show their hours, and re-check each service's own site before release.
- On-device checks in CLAUDE.md: cold start < 2 s, tile over the lock screen, TalkBack, 2x font.

## Environment notes
- The "toolcrate Android" cloud environment's setup script installs the Android SDK and writes
  `local.properties`. The Default environment can't reach dl.google.com; switch to that one.
- Robolectric needs `gcp.mirrors.maven.org` allowed (it is). Maven Central sometimes rate-limits
  (HTTP 429); retry after a minute.
- Test runs that hang are almost always a lookup that didn't match one node: Compose's error
  printer then crawls. See CLAUDE.md (no `performScrollTo()`).
