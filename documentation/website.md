# The website: kairos.toolcrate.cc

Jekyll, served by GitHub Pages from `main`, folder `docs/` (`docs/CNAME`). Website-only changes
don't trigger the app build in CI.

## Pages

| URL | Source | What it is |
|---|---|---|
| `/` | `docs/index.html` | Home: the `breath` opening (a breathing circle, 4 s in and 6 s out, still with reduced motion; heading, lede, facts and the self-help disclaimer), then "The app" with the phone showing the store screenshots, how it works, a quoted card, Privacy panel, Questions (FAQ), the family, footer |
| `/support/` | `docs/support.html` | Support us: Ko-fi embed and other ways to help |
| `/privacy/` | `docs/play-store/privacy-policy.md` | Privacy policy (also linked from the app's About and from Play) |
| `/delete-data/` | `docs/delete-data.md` | Delete your data (for Play's Data safety form) |
| `/404.html` | `docs/404.html` | Page not found |

Not published (excluded in `_config.yml`): `family-look.md` and the Play drafting notes
(`RELEASE.md`, `data-safety.md`, `store-listing.md`). `jekyll-sitemap` writes `/sitemap.xml`;
`jekyll-redirect-from` handles old URLs.

## Config (`docs/_config.yml`)

Title, tagline, description, `repo` (GitHub), `kofi`, `cloth` and `foil` (kept, but no longer
used: the sites are black and white), `accent: dusk` (the site's home accent, from
toolcrate-family's identities), `theme_key` (remembers the
light/dark toggle), and `family`: name, URL, mark and one line for each of the five apps
(lines from toolcrate-family's `design/copy.md`, "The family row"; the app's About page lists the same four others, from `ui/settings/SettingsScreens.kt`, `About.family`).

## Shared files

`docs/assets/site.css`, `docs/assets/site.js` and `docs/_layouts/default.html` are identical in
Stagira, Lyceum, Telos, Kairos and Galene: change them in all five. Family marks are in
`docs/assets/family/`; fonts in `docs/assets/fonts/`.

## Rules

- Keep it true to the app (see `CLAUDE.md`, "Website"): a change a person would notice updates the
  home page's features, FAQ or Privacy panel in the same change, with the README, store listing
  and privacy policy where they say the same thing.
- The phone shows `docs/play-store/screenshots/` directly; when screenshots are redrawn, check
  each slide's alt text and `data-name`/`data-desc`.
- Same safety rules as the app: no medical claims, no promise that a feeling will pass, no red,
  no exclamation marks, and the self-help disclaimer stays on the home page. Quote only built-in
  copy or verified passages.

## Preview

```bash
cd docs && jekyll build
```

Or `jekyll serve`, then look at the home page in light, dark and at phone width.
