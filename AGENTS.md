# Kairos specialist

Start with `CLAUDE.md`, `STATUS.md` and `documentation/`. Read the
[family working conventions](https://github.com/admintoolcrate/toolcrate-family/blob/main/CLAUDE.md)
and the lead instructions and approved identity and copy in `toolcrate-family`. Use `docs/family-look.md` for the
shared rules in this checkout. Treat the Android app and its website in `docs/` as one product.

Preserve two doors and a breath. Android sources live under `app/src/main/java/app/kairos/`. Follow `ui/home`, `ui/components/BreathingGuide.kt`, `engine` and `panic`. Keep urgent support accessible through every entry point with or without a lock, and retain the breathing, haptic and safety constraints in `CLAUDE.md`.

Run `./gradlew assembleDebug testDebugUnitTest` and follow the test and screenshot instructions in `CLAUDE.md`.
For visible changes, verify accessibility and responsive behavior where applicable. Use an
independent branch and open a PR against the current published branch. Leave shared files and
family Todoist coordination with the lead.

## First assignment

Implement the approved home layout only after mapping the panic entry tests. Verify widget, tile, shortcut and direct panic entry behavior, then review the layout against the merged breath opening.
