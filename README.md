# അക്ഷരക്കളി (Akshara Kali)

Malayalam learning games for children, built for Google Play.

| Game | Age | What the child does |
|------|-----|---------------------|
| 🔤 അക്ഷരക്കളി | 3–6 | Hears/sees a letter, taps the matching picture (ആ → 🐘 ആന) |
| 🃏 ഓർമ്മക്കളി | 4–8 | Finds matching card pairs; 4 levels (4 → 16 cards) |
| 🔢 എണ്ണക്കളി | 5–8 | Counts objects / simple addition; 🐘 walks to the 🏁 |

## Design choices
- **Offline, no data collection**: no INTERNET permission, no ads, no login, no analytics.
  Stars are stored only on the phone.
- **Voice**: uses the phone's on-device Text-to-Speech in Malayalam (`ml-IN`).
  If the Malayalam voice is missing, the home screen offers a button to install it;
  all games still work without sound.
- **Pictures**: standard emoji (no third-party image licences needed).

## Build
Requires JDK 17 and the Android SDK (API 36).

```bash
./gradlew testDebugUnitTest   # game-logic unit tests
./gradlew lintDebug
./gradlew assembleDebug       # app/build/outputs/apk/debug/
./gradlew bundleRelease       # app/build/outputs/bundle/release/
```

GitHub Actions runs all of the above on every push (see `.github/workflows/android.yml`)
and uploads the APK, AAB and reports as artifacts.

## Release signing
Signing keys are **never** committed. The release build is signed only when these
environment variables are set (e.g. from GitHub Secrets):
`RELEASE_KEYSTORE_PATH`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

## Project layout
- `app/src/main/java/.../game/` – pure Kotlin game logic (unit-tested)
- `app/src/main/java/.../ui/` – Jetpack Compose screens
- `app/src/main/java/.../audio/Speaker.kt` – Malayalam text-to-speech wrapper
- `docs/privacy-policy.md` – privacy policy for the Play Store listing
