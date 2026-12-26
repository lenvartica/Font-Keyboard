# ALL FONTS KEYS

**Every Font. Every Symbol. Every Creation.**  
Made by **Decan Konnect** (led by Lenny Muriuki) — [https://decankonnect.co.ke](https://decankonnect.co.ke)

## Overview

ALL FONTS KEYS is a production Android Input Method Editor (IME) keyboard and creative typography studio built with Kotlin, Jetpack Compose, Material 3, Room, and Android `InputMethodService`.

### Key Capabilities

- **Real Android Keyboard (`AllFontsImeService`)**:
  - 7 switchable modes directly inside the keyboard: Normal QWERTY/AZERTY/QWERTZ, Fancy Fonts (live Unicode transformed keycaps), Symbols (23 categories), Emoji, Text Art & Saved Creations, Math & Numbers, and Decorative Wrappers.
  - Built-in local Clipboard Drawer, Shift / Caps Lock, surrogate-safe Backspace (handles mathematical Unicode pairs and combining diacritics), long-press accented alternatives, optional number row, live height adjustment, haptic feedback, and keypress sound.
  - Password field privacy guard: automatically reverts to Normal mode on password fields and never logs sensitive input.
- **42 Unicode Font Styles (`UnicodeFontEngine`)**: Real Unicode character transformations with live preview, character map, favorites, and one-tap copy.
- **Text Art Studio, 23-Category Symbols Library & Emoji Collection**: Multi-symbol combo composer, ASCII/box-drawing templates, bio/username/divider generators, and Room-backed Saved Creations & Favorites.
- **Theme & Geometry Studio**: 10 curated keyboard themes plus granular customization (key colors, gradients, borders, corner radius, spacing, font size, height, and key transparency) synced immediately to the active keyboard.

## Build & Test Instructions

- Build debug APK:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- Run local JVM + Robolectric test suite:
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```

### GitHub Actions CI

The workflow at `.github/workflows/android-build.yml` runs automatically on pushes and pull requests to `main`/`master`, on `v*` tags, and on manual dispatch. It runs unit/Robolectric tests, builds the Debug APK, and uploads it as the `all-fonts-keys-debug-apk` artifact.

For signed release builds (APK + AAB) on `v*` tags or manual runs, add these repository secrets in **GitHub → Settings → Secrets and variables → Actions**:
- `RELEASE_KEYSTORE_BASE64`: Base64-encoded upload keystore (`.jks`, key alias `upload`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

## Enabling the Keyboard on Android

1. Install and launch **ALL FONTS KEYS**.
2. Follow the 5-step Guided Setup (or open **Keyboard Setup** from the Dashboard).
3. Tap **Open Android Keyboard Settings** and enable **ALL FONTS KEYS Keyboard**.
4. Tap **Choose ALL FONTS KEYS** to select it in the system input method picker.
5. Type in the built-in Test Typing Playground or any messaging app.
