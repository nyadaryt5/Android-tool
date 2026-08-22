# Building the EXTENDED fork

The fork is a standard multi-module Android Gradle project. Java 8 sources, ndk-build for the
small native layer, R8 minification for release.

## Toolchain

| Requirement | Version | Notes |
|---|---|---|
| JDK | **17** | AGP 8.2 needs JDK 17 to run Gradle; sources stay Java 8 compatible |
| Android SDK | compileSdk **33** | `sdkmanager "platforms;android-33"` |
| Build tools | 33.x | installed with the platform |
| **NDK** | any r23–r25 | `app/src/main/jni` uses **ndk-build** (`Android.mk`) — build fails without it |
| Gradle | 8.2+ | use the wrapper: `./gradlew` |
| Disk | ~2 GB | SDK + NDK + Gradle caches |

```bash
# example SDK setup (Linux)
sdkmanager --install "platform-tools" "platforms;android-33" "build-tools;33.0.2" "ndk;25.2.9519653"
export ANDROID_HOME=$HOME/android-sdk
```

## Build

```bash
# Debug APK (signed with the debug key — fine for your own device)
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Install on a connected device
./gradlew installDebug

# Release APK (minified + resource shrinking)
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release.apk (unsigned unless configured below)

# Lint
./gradlew lint
```

Modules: `:app` (the suite), `:terminal` (built-in terminal), `:chrome-tabs`, `:NeoLang`,
`:Xorg`, `:NeoTermBridge`.

## Release signing

Configure in `~/.gradle/gradle.properties` (or pass via `-P` / environment):

```properties
STRYKER_RELEASE_STORE_FILE=/path/to/keystore.jks
STRYKER_RELEASE_STORE_PASSWORD=...
STRYKER_RELEASE_KEY_ALIAS=...
STRYKER_RELEASE_KEY_PASSWORD=...
```

Without these variables the release build is left unsigned (zipalign/apksigner it yourself).

⚠️ **Signature change:** your build is NOT signed with zalexdev's key, so Android treats it as
a different app. To install over an official StrykerOSS install you must uninstall first —
back up `/sdcard/Stryker` (handshakes, wordlists, Arsenal, exports) beforehand.

## Verifying your build

```bash
sha256sum app/build/outputs/apk/debug/app-debug.apk
apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk
```

## CI notes

- Build on any Linux runner with JDK 17 + Android SDK + NDK preinstalled
  (GitHub Actions: `actions/setup-java@v4` + `android-actions/setup-android@v3`).
- Keep `lint.abortOnError false` (inherited from upstream) — lint is advisory.
- The EXTENDED modules are pure Java and add no new dependencies.

> **Upstream CI workflow:** the upstream `.github/workflows/android.yml` is preserved at
> [`docs/ci/android-workflow.yml`](ci/android-workflow.yml) (moved out of `.github/workflows/`
> because this fork's automation token lacks the `workflows` scope). Restore it to
> `.github/workflows/` once workflow pushes are enabled to get CI builds running.
