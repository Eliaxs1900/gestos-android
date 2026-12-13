# Gestos

**Touch and multi-touch gesture tester for Android.** A list of 17 tests, from a single tap to
five fingers at once. Each test says how to do it and when it passes, and shows it with simulated
fingers. At the end there is a report to share or to compare two devices.

[Español](README.md) · Detailed documentation is in Spanish: [tests and criteria](docs/pruebas.md),
[adb usage](docs/adb.md), [architecture](docs/arquitectura.md), [references](docs/referencias.md).

Gestos was made to show what the Android emulator lacks on the Mac. The stock emulator receives
a single finger, like a mouse: no pinch, no rotate, no two-finger tap. Run Gestos on two emulators
side by side, one with multi-touch and one without, and the difference is obvious. It works the
same on a phone or a tablet: it tells you which gestures Android recognises on that screen and how
many fingers arrive at once.

## What it has

| Screen | Purpose |
|---|---|
| **Test list** | The 17 tests by category (one finger, several fingers), each with its status: ✓ passed, ✗ not working, – skipped, ○ pending. A summary, a colour strip and what the touchscreen claims to support. |
| **One test** | How to do it, when it passes (the criterion, with its numbers) and an animated demo (still, with the path drawn, if system animations are turned off). Below, the area where you do it; it passes by itself when the gesture is recognised. A fixed bar with “Not working”, “Skip” and “Next”, also on the keyboard (Enter, F, S). |
| **Free play** | Every test on one screen, to record two devices side by side. With `--ez autoprueba true` it runs by itself. |
| **Show fingers** | The whole screen to touch, with each finger’s data (id, position, speed, pressure, size, tool), the most fingers at once and samples per second, like Android’s “Pointer location”. |
| **Report** | Device, screen, touch support and every test with its time and measurement. Share it as text, copy it as JSON, or read the saved file with adb. |

When a gesture falls just short, the app says what was missing: a pinch that was too small, a
rotation under 12°, a multi-finger tap that took too long. A gesture that Android cancels does not
count, and the app says so. Results are kept when the app closes. It is in English and Spanish,
switchable inside the app. It asks for no permissions, does not use the network, and has no
libraries: just Java and the Android SDK.

## Screenshots

On the Android Studio emulator, after the self-test (16 of 17: “back from the edge” is done with a
finger).

| Test list | One test | Free play | Report |
|---|---|---|---|
| <img src="docs/capturas/en/1-lista.png" width="200" alt="Test list with 16 of 17 passed"> | <img src="docs/capturas/en/2-prueba.png" width="200" alt="The “Two-finger rotate” test, passed"> | <img src="docs/capturas/en/3-zona-libre.png" width="200" alt="Free play with every test at once"> | <img src="docs/capturas/en/4-informe.png" width="200" alt="Report of the device and every test"> |

## The tests

| One finger | Several fingers |
|---|---|
| Tap · Double tap · Long press · Drag · Fling (600 dp/s or more) · Double-tap and drag · Drag and drop · Back from the edge | Pinch out · Pinch in · Two-finger rotate (12° or more) · Two-finger drag · Two-finger tap · Three-finger tap · Three-finger swipe · Two chips at once · Five fingers at once |

## Build and install

Gestos needs Android 11 or later.

```bash
git clone https://github.com/Eliaxs1900/gestos-android
```

```bash
cd gestos-android && ./gradlew assembleDebug
```

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

You need JDK 17 or later and the Android SDK with platform 37. Release builds (`assembleRelease`)
are unsigned, as F-Droid expects. To sign locally, set `GESTOS_KEYSTORE`,
`GESTOS_KEYSTORE_PASSWORD`, `GESTOS_KEY_ALIAS` and `GESTOS_KEY_PASSWORD`.

## From the computer

```bash
adb shell am start -n io.github.eliaxs1900.gestos/.PlaygroundActivity --es variante modificado --ez reiniciar true
```

```bash
adb shell cat /sdcard/Android/data/io.github.eliaxs1900.gestos/files/informe.json
```

Every recognised gesture is logged with the tag `Gestos` (`HIT <ID>: …`). All extras, log lines
and the report format are in [docs/adb.md](docs/adb.md).

## Automated tests

| Where | What | How |
|---|---|---|
| Computer (JVM) | The Android-free logic: gesture classifier, rotation, results, JSON report and the simulated-finger scripts | `./gradlew testDebugUnitTest` |
| Emulator or device | Each of the 17 tests with simulated fingers injected into the system; every screen opens; the report is saved; the self-test | `./gradlew connectedDebugAndroidTest` |

The same simulated-finger scripts drive the in-app demo, the self-test and the device tests.

## Design

The structure (a list with the status on every row, one screen per test with its criterion and a
fixed bar, and a report) comes from studying 35 similar free-software projects, among them
Android’s CTS Verifier, Fairphone Checkup, ChromeOS Factory, Canonical’s Checkbox, AOSP’s Pointer
Location, libinput and the Jetpack Compose gesture demos. [docs/referencias.md](docs/referencias.md)
lists each one with its licence, the commit that was read and the idea taken from it. No code was
copied: all of Gestos’ code is original.

## Contributing

Reports from other devices are very welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) (Spanish;
issues and pull requests in English are fine too) and [SECURITY.md](SECURITY.md).

## Licences

- **Code and documentation:** EUPL v. 1.2. Copyright © 2026 Elías Martín
  ([Eliaxs1900](https://github.com/Eliaxs1900)). Official text in [LICENSE](LICENSE) (English) and
  [LICENCIA](LICENCIA) (Spanish).
- **Test libraries** (JUnit and AndroidX Test) are used only for testing and are not shipped in
  the app.

Details in [docs/licencias.md](docs/licencias.md).
