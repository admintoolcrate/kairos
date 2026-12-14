# Building and testing

## Build

```bash
./gradlew assembleDebug testDebugUnitTest
```

This must pass before every commit. It needs JDK 17+ and the Android SDK (platform 36,
build-tools) with `sdk.dir=` in `local.properties` (git-ignored). AGP 8.11, Gradle 8.14,
compile/target SDK 36, min SDK 26.

## Tests

- **JVM unit tests** for every engine, backup crypto and codec, PIN hashing, `LockTimer` and `CopyTest`.
- **Behaviour tests** (`app/src/test/java/app/kairos/ui/`) run the real activities under
  Robolectric + Hilt. The Compose clock is manual because the breathing guide animates forever:
  call `settle()` from `ui/Harness.kt` after each action, never `performScrollTo()` (it hangs);
  click off-screen rows with `performSemanticsAction(SemanticsActions.OnClick)`.

## Screenshots

```bash
./gradlew testDebugUnitTest -Pscreenshots=true --tests 'app.kairos.screenshots.*'
```

Writes to `app/build/screenshots/`: panic and main flows in light, dark and 2× font, onboarding,
settings, and tall-window shots of Privacy, App lock and About (`privacy-*`). Look at them after
any visual change. Store screenshots (1080×1920): `--tests 'app.kairos.screenshots.StoreScreenshots'`,
then copy `app/build/store-screenshots/` to `docs/play-store/screenshots/`.

## CI (`.github/workflows/build.yml`)

Every push outside `docs/`: tests, a debug APK and Android lint (artifacts: test reports,
`kairos-debug`, `lint-report`). `tools/lint_report.py` turns lint's findings into annotations on the
run and fails it on any lint error; warnings are shown but don't fail it. Locally: `./gradlew lintDebug`.
A `v*` tag, or "Run workflow" with release ticked: the R8 release build, then a signed Play bundle
uploaded to Internal testing once the `UPLOAD_*` and Play service-account secrets exist
(`docs/play-store/RELEASE.md`). `versionCode` is the CI run number; `versionName` is bumped by hand.

## Cloud sessions (Claude Code on the web)

- Use the **toolcrate Android** environment. It allows `dl.google.com` (Google Maven and the SDK)
  and `gcp.mirrors.maven.org`, and its setup script installs the SDK and writes `local.properties`.
  The Default environment can't reach `dl.google.com`.
- If a session was moved onto that environment mid-way (its setup script didn't run), install the
  SDK by hand: unzip the command-line tools into `/opt/android-sdk/cmdline-tools/latest`, then
  `sdkmanager --sdk_root=/opt/android-sdk "platforms;android-36" "build-tools;36.0.0" "platform-tools"`.
- Maven Central often answers HTTP 429. A Gradle init script kept **outside the repo** can put
  Google's Central mirror first, for plugins, dependencies and Robolectric's Android jars:

```groovy
def mirror = "https://maven-central.storage-download.googleapis.com/maven2/"
def front = { repos -> def r = repos.maven { name = "gcsCentral"; url = mirror }; repos.remove(r); repos.add(0, r) }
settingsEvaluated { s -> front(s.pluginManagement.repositories); front(s.dependencyResolutionManagement.repositories) }
allprojects { tasks.withType(Test).configureEach { systemProperty "robolectric.dependency.repo.url", mirror; systemProperty "robolectric.dependency.repo.id", "gcsCentral" } }
```

  Run with `./gradlew -I /path/to/mirror.gradle …`.

## On a device (can't be done in CI)

See "Testing on a device" in `CLAUDE.md`: cold start under 2 s for `PanicActivity` and
`MainActivity`, the tile over the lock screen, app lock never in front of panic help, urge mode,
the tile, widget or shortcuts, TalkBack phase announcements, largest font size.
