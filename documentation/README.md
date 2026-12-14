# Kairos documentation

The maintainer's handbook for the Kairos app and its website, kept in step with the code.
(`docs/` is the public website itself; this folder is the documentation *about* the app and the site.)

| Page | What it covers |
|---|---|
| [app/overview.md](app/overview.md) | What Kairos does, every screen, and every way in |
| [app/settings.md](app/settings.md) | Every setting: where it lives, its default, where it's stored, whether it's exported |
| [app/architecture.md](app/architecture.md) | Packages, startup, panic help, the app lock, data flow |
| [app/support-lines.md](app/support-lines.md) | The built-in support lines: last check, sources, hours, open questions |
| [app/data-and-privacy.md](app/data-and-privacy.md) | What is stored, exported, backed up and sent, and what never is |
| [app/building-and-testing.md](app/building-and-testing.md) | Build, tests, screenshots, CI, and the cloud environment |
| [website.md](website.md) | kairos.toolcrate.cc: pages, config, deploy, and the rules it follows |
| [changelog.md](changelog.md) | What changed, by date, in words a maintainer can scan |

Related files elsewhere: `CLAUDE.md` (conventions and safety rules), `STATUS.md` (the to-do list),
`docs/family-look.md` (the ToolCrate design language), `docs/play-store/` (Play Console kit).

## Keeping it current

Update these pages **in the same change** as the code or site change they describe:

- A screen, setting, entry point or behaviour a person would notice → `app/overview.md` and/or
  `app/settings.md`.
- Anything stored, exported, backed up or sent → `app/data-and-privacy.md` (and the privacy policy
  and Data safety drafts in `docs/play-store/`).
- A new package, a change to startup, the lock or panic help → `app/architecture.md`.
- A support line added, changed or rechecked → `app/support-lines.md`.
- Build, test, CI or environment changes → `app/building-and-testing.md`.
- Website pages, config or deploy → `website.md`.
- Every merged change → one dated line or short paragraph in `changelog.md`.

If a page says something the code no longer does, the code wins: fix the page.
