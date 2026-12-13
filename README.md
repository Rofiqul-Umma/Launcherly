# Launcherly

A modern, customizable Android TV & Google TV launcher built with Jetpack Compose, featuring four distinct TV design systems (**Glassmorphism**, **Tizen TV OS**, **Fire TV**, and **Zen Mode**), **Google Sans Flex** & **One UI Sans** variable typography, six customizable clock styles (including **Ambient Bar** and **Zen Serene**), flexible date/dock layouts, **Android TV Home Screen Channels (`TvProvider` & Watch Next)**, **Firebase Google Sign-In & Guest Mode**, dynamic image and looping video wallpapers, and smooth D-pad navigation.

![Android TV API 28–36](https://img.shields.io/badge/Android%20TV-API%2028--36-3DDC84?logo=android&logoColor=white)
![Kotlin 2.2.10](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Media3 ExoPlayer](https://img.shields.io/badge/Media3-ExoPlayer%201.8-FF6F00)

![Launcherly Home Screen (Glassmorphism)](docs/screenshots/home-glassmorphism.png)

---

## Table of Contents

- [Features](#features)
  - [1. Four Design Systems (Glassmorphism, Tizen TV OS, Fire TV & Zen Mode)](#1-four-design-systems-glassmorphism-tizen-tv-os-fire-tv--zen-mode)
  - [2. Consolidated Home Widgets & Layout](#2-consolidated-home-widgets--layout)
  - [3. Dynamic Image & Video Wallpapers](#3-dynamic-image--video-wallpapers)
  - [4. Local Media Picker](#4-local-media-picker)
  - [5. App Dock & Favorite Apps Management](#5-app-dock--favorite-apps-management)
  - [6. Home Screen Channels (TvProvider & Watch Next)](#6-home-screen-channels-tvprovider--watch-next)
  - [7. Two-Pane Guided Settings, Focus Safety & Network Controls](#7-two-pane-guided-settings-focus-safety--network-controls)
  - [8. Google Sign-In & Guest Mode (Firebase Authentication)](#8-google-sign-in--guest-mode-firebase-authentication)
- [How to Set Launcherly as the Default Launcher on Android TV](#how-to-set-launcherly-as-the-default-launcher-on-android-tv)
  - [Prerequisites](#prerequisites)
  - [Method 1: Using ADB (Recommended for Android TV & Google TV)](#method-1-using-adb-recommended-for-android-tv--google-tv)
  - [Method 2: On-Device System Settings (Devices with Home App Picker)](#method-2-on-device-system-settings-devices-with-home-app-picker)
  - [Method 3: Without a PC (On-Device Alternatives)](#method-3-without-a-pc-on-device-alternatives)
  - [How to Restore the Stock Launcher](#how-to-restore-the-stock-launcher)
- [Tech Stack & Architecture](#tech-stack--architecture)
- [Getting Started](#getting-started)
- [Troubleshooting](#troubleshooting)

---

## Features

### 1. Four Design Systems (Glassmorphism, Tizen TV OS, Fire TV & Zen Mode)

Switch between four complete visual experiences in **Home Widgets & Layout**, all built on a shared overscan-safe hero layout (`48dp` horizontal safe margins) with wallpaper-legible clock drop shadows and single theme-tuned gradient scrims:

- **Glassmorphism (Default)**: Neutral frosted-glass top command capsule with consistent labeled pills (`All Apps` / `Favorites`, `Settings`, `Online` / `Offline` + status dot), **Google Sans Flex** variable typography (`Thin`–`Black`), and draw-phase-only focus lift animations tuned for smooth D-pad scrolling.
- **Tizen TV OS**: Samsung One UI TV–inspired `104dp` overscan-safe left vertical navigation rail (`All Apps`/`Favorites`, `Settings`, `Online`/`Offline`), bundled **One UI Sans** variable typography, and continuous superellipse **Tizen Squircle** tiles with specular embo rims and full-bleed custom brand artwork for popular TV apps (SmartTube, YouTube, YouTube Music, Netflix, Spotify, Prime Video, Disney+, HBO Max, Vidio, Vision+, iQIYI, Play Store, Play Games, Settings, and Browser — see [APP_ARTWORK.md](app/APP_ARTWORK.md)).
- **Fire TV**: Amazon Fire OS–inspired dark cinema aesthetic featuring **Google Sans Flex** typography, a smoked-glass top command capsule, deep obsidian legibility scrims, and **Fire TV Tiles** — 16:9 full-bleed brand cinema banners with high-contrast white focus borders, obsidian inner separators, and brand-matched ambient focus halos.
- **Zen Mode**: Calm warm-stone & sumi-ink aesthetic (`ZenSumiInk` / `ZenWarmStone` / `ZenWarmIvory`) with **Google Sans Flex** light typography, a borderless whisper utility strip that blooms into a Warm Ivory pill on focus, **Zen Serene** extra-light clock with a soft-sage hairline, **Zen Matte** bottom-center squircle tiles where only the card surface scales on focus while app icons stay unscaled at `1.0x` (with no focus dot underneath), a subtle black transparent background overlay (`36%` wash + balanced black edge scrims), and 12-second ambient idle softening.

| Glassmorphism Theme | Tizen TV OS Theme |
| :---: | :---: |
| ![Glassmorphism Home](docs/screenshots/home-glassmorphism.png) | ![Tizen TV OS Home](docs/screenshots/home-tizen-os.png) |

| Fire TV Theme (`Ambient Bar` Clock) | Zen Mode Theme (`Zen Serene` & `Zen Matte`) |
| :---: | :---: |
| ![Fire TV Theme with Ambient Bar Clock](docs/screenshots/home-fire-tv.png) | ![Zen Mode Home](docs/screenshots/home-zen-mode.png) |

---

### 2. Consolidated Home Widgets & Layout

All theme, clock, date, and app-dock controls live in **Settings → Home Widgets & Layout** alongside a live 16:9 miniature TV preview that reflects clock visibility, active format patterns, `Ambient Bar` / `Zen Serene` styling, and safe widget placement:

- **Bidirectional D-Pad `< Value >` Steppers**: Press **Left / Right** (or **OK**) on any stepper row to step backwards or forwards through options without overshooting:
  - **Design Theme**: `Glassmorphism`, `Tizen TV OS`, `Fire TV`, `Zen Mode`
  - **Show Clock & Date**: `ON` / `OFF` toggle (automatically dims and disables dependent clock/date rows when off)
  - **Clock Format**: `12-hour` (`hh:mm a`), `12-hour with seconds` (`hh:mm:ss a`), `24-hour` (`HH:mm`), `24-hour with seconds` (`HH:mm:ss`), `12-hour compact` (`h:mm a`)
  - **Date Format**: `Full` (`EEEE, MMM dd yyyy`), `Numeric` (`dd/MM/yyyy`)
  - **Clock Style**: `Minimal`, `Glass Card`, `Bold Display`, `Compact Pill`, `Ambient Bar` *(vertical gradient hairline + tabular `tnum` numerals with quiet `AM`/`PM`)*, `Zen Serene` *(airy extra-light `tnum` clock with soft-sage hairline)*
  - **Date Style**: `Below Clock`, `Glass Chip`, `Inline`, `Hidden`
  - **Clock & Date Position**: `Top Left`, `Top Center`, `Top Right`, `Center Hero`
  - **App Row Style**: `Glass Tiles`, `Rounded Cards`, `Floating Dock`, `Minimal Icons`, `Tizen Squircle`, `Fire TV Tiles`, `Zen Matte`
  - **App Row Position**: `Bottom Start`, `Bottom Center`, `Center`, `Top`
- **Confirmed Reset Layout**: Prompts with a **Cancel**-defaulted TV confirmation dialog before restoring default Glassmorphism & positions.
- **Real-Time System Sync**: `TimeChangeReceiver` updates the clock and date on `ACTION_TIME_TICK`, `ACTION_DATE_CHANGED`, `ACTION_TIME_CHANGED`, and `ACTION_TIMEZONE_CHANGED`.

| Live Preview & Bidirectional Steppers | Example: Center Hero + Floating Dock |
| :---: | :---: |
| ![Home Widgets & Layout Settings](docs/screenshots/widget-layout-settings.png) | ![Custom Widgets Home Screen](docs/screenshots/home-custom-widgets.png) |

---

### 3. Dynamic Image & Video Wallpapers

- **Curated Gallery**: **Local Background** is placed first in the 3-column TV grid for one-press access, followed by descriptively named built-in image and looping video wallpapers (supporting remote URLs and automatic Google Drive sharing-link conversion via `GoogleDriveUtils`).
- **Clean Artwork Presentation**: Thumbnails display border-to-border without opaque footers; titles appear in a bottom gradient caption on focus, active selections show a subtle top-left **Active** badge, and video wallpapers display a top-right **VIDEO** pill.
- **Dominant-Color Ambient Glow**: Uses AndroidX `Palette` on downscaled Glide samples to tint the radial focus glow behind each focused wallpaper card.
- **Media3 ExoPlayer Video Playback**: Plays looping full-bleed background videos with lifecycle-aware pause/resume and a smooth fade-in transition once the first video frame renders, falling back cleanly to the bundled ocean wallpaper if playback fails.
- **Low-RAM TV Optimization**: `LauncherlyGlideModule` configures `DecodeFormat.PREFER_RGB_565` and scaled memory/bitmap-pool caches for low-memory Android TV boxes.

![Background Settings Grid](docs/screenshots/background-settings.png)

---

### 4. Local Media Picker

- **4-Column `MediaStore` Browser (`Select Local Media`)**: Browse images and videos from both primary shared storage and mounted removable USB/SD volumes (API 29+), with filenames shown on focus and **VIDEO** badges on video items.
- **Modern Permission Handling & Auto-Refresh**: Supports `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, and `READ_MEDIA_VISUAL_USER_SELECTED` on Android 13+/14+ as well as `READ_EXTERNAL_STORAGE` on API 28–32, automatically re-checking permissions on `ON_RESUME` after returning from App Settings.
- **Offline Reliability**: Copies the chosen local media file into app internal storage (`LocalFileUtils`) so the wallpaper persists even if external media is moved or unmounted.

![Local Media Picker](docs/screenshots/local-file-picker.png)

---

### 5. App Dock & Favorite Apps Management

- **Single-Press Mode Toggle (`Favorites` ↔ `All Apps`)**: Across all four design themes (Glassmorphism top capsule, Tizen TV OS navigation rail, Fire TV command bar, and Zen Mode whisper strip), a single context-aware button switches between pinned favorites and all installed apps.
- **Guided Empty & Error States**: When no favorites are pinned yet, the Home dock offers focusable **Pick Favorite Apps** and **Show All Apps** pills (plus **Retry** on load errors).
- **Favorite Apps Manager**: Star or unstar any installed Leanback or standard launcher app in **Settings → Favorite Apps** with a live pinned counter (`N pinned`), high-contrast **Pinned / Add** status badges, crisp D-pad focus rings, and automatic refresh via `AppChangeReceiver` broadcasts.
- **Launcher Back-Button Safety**: Pressing Back while viewing **All Apps** switches back to **Favorites**; pressing Back on **Favorites** is consumed so the launcher never exits unexpectedly.

![Favorite Apps Settings](docs/screenshots/favorite-apps.png)

---

### 6. Home Screen Channels (TvProvider & Watch Next)

- **Scrollable Below-Dock Content Rows**: Across all four themes (**Glassmorphism**, **Tizen TV OS**, **Fire TV**, and **Zen Mode**), scroll down below the app dock (`↓ Channels`) to browse Android TV `TvProvider` rows published by apps like **SmartTube**, YouTube, Plex, Kodi, and **Watch Next**, featuring aspect-aware thumbnails, watch-progress bars, and direct `intent_uri` launch.
- **Consumer-Friendly Permission & Controls**: Configure channels in **Settings → Home Channels** with runtime `READ_TV_LISTINGS` permission requests, automatic `ON_RESUME` channel re-scanning after returning from App Settings, a collapsible **Advanced: Grant via ADB** tip (`adb shell pm grant com.rofiq.launcherly android.permission.READ_TV_LISTINGS`), a master **Show Channels on Home** toggle, **Refresh Channels**, and per-channel **Visible / Hidden** toggles.

![Home Channels Settings](docs/screenshots/home-channels-settings.png)

---

### 7. Two-Pane Guided Settings, Focus Safety & Network Controls

- **Uncluttered 6-Row Two-Pane Hub**: Left pane displays the live focused setting icon, helper guidance, and action cue; right pane lists 6 consolidated destinations (**System Settings**, **Background Settings**, **Favorite Apps**, **Home Widgets & Layout**, **Home Channels**, and **Account**) that fit on 960×540dp with zero clipping.
- **Focus Restoration & Confirmation Gates**: Preserves the focused row across sub-screen navigation via `rememberSaveable`, uses high-contrast `TvSettingsToggleBadge` pills across all themes, and requires confirmation via `TvConfirmDialog` (defaulting focus to **Cancel**) before signing out or resetting layout.
- **Network & System Shortcuts**: Live Wi-Fi connectivity indicator opens Android TV Wi-Fi/Network settings directly, and **System Settings** jumps straight to device preferences.

![Two-Pane Guided Settings](docs/screenshots/settings-hub.png)

---

### 8. Google Sign-In & Guest Mode (Firebase Authentication)

- **Branded Cold-Start Splash & Auth Check**: `Theme.Launcherly.Starting` (including Android 12+ `values-v31` SplashScreen theming) flows seamlessly into `CheckLoginPage` (`LauncherlySplash`) with the shared Launcherly hero artwork, brand wordmark lockup, and `FocusTileProgressIndicator` while checking authentication or guest status.
- **Split-Hero Sign-In & Guest Mode**: Supports **Firebase Authentication** via **AndroidX Credential Manager** and **Google Identity Services (`GetSignInWithGoogleOption`)** with per-request SHA-256 nonces and Credential Manager state clearing on sign-in and sign-out to prevent stale ID tokens, plus an outer lime focus halo around the primary button and **Continue without signing in** (persisted Guest Mode) for Fire TV or offline/non-GMS devices. Auth errors appear in a non-jumping bottom-end overlay notification.
- **Account Persistence & Safe Sign-Out**: Signed-in TV accounts and Guest Mode persist across launches, and users can sign in or confirm sign-out anytime under **Settings → Account**.

![Sign In Screen](docs/screenshots/login-google-signin.png)

---

## How to Set Launcherly as the Default Launcher on Android TV

`MainActivity` already declares `android.intent.category.HOME` and `android.intent.category.LEANBACK_LAUNCHER` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml), so Android TV recognizes Launcherly as a valid Home app.

On many Android TV and Google TV devices, the stock launcher (`com.google.android.apps.tv.launcherx` or `com.google.android.tvlauncher`) intercepts the remote **Home** button until you assign Launcherly as the Home activity and disable the stock launcher for your user.

### Prerequisites

1. **Install Launcherly** on your Android TV / Google TV device (via `./gradlew installDebug` or `adb install app-release.apk`).
2. **Open Launcherly once** from Apps and complete Google Sign-In (or choose **Continue without signing in**), plus set up your Favorite Apps so your Home screen is ready immediately.
3. **Enable Developer Options & USB / Wireless Debugging** on the TV:
   - Open **Settings → System → About**.
   - Scroll to **Android TV OS build** and press **OK / Select 7 times** until *"You are now a developer!"* appears.
   - Go back to **Settings → System → Developer options** and enable **USB debugging** (and **Wireless debugging** if connecting over Wi-Fi/Ethernet).

### Method 1: Using ADB (Recommended for Android TV & Google TV)

1. Connect to your TV from a computer with `adb` installed (skip `adb connect` if plugged in via USB):
   ```bash
   adb connect <TV_IP_ADDRESS>:5555
   adb devices
   ```
   Accept the **"Allow USB debugging?"** prompt on your TV screen.

2. Check which launcher package is currently installed and set as `HOME`:
   ```bash
   adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
   ```

3. Set Launcherly as the default `HOME` activity:
   ```bash
   adb shell cmd package set-home-activity com.rofiq.launcherly/.MainActivity
   ```

4. Disable the stock launcher for the current user (`--user 0` — safe and completely reversible) so pressing the **Home** button on your remote always opens Launcherly:

   - **Google TV** (Chromecast with Google TV, Google TV Streamer, Sony/TCL Google TV, Android TV 12+ emulators):
     ```bash
     adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
     ```
   - **Classic Android TV** (Nvidia Shield, Mi Box, older Android TV 9–11):
     ```bash
     adb shell pm disable-user --user 0 com.google.android.tvlauncher
     ```

5. Press the **Home** button on your TV remote — Launcherly will open as your TV home screen.

> **Tip:** Verify which launcher package exists on your device first with:
> `adb shell pm list packages | grep launcher`

### Method 2: On-Device System Settings (Devices with Home App Picker)

Some AOSP-based TV boxes and firmware builds expose a built-in default launcher picker:

1. Open Android TV **Settings → Apps → Default apps** (or **See all apps → Default apps**).
2. Select **Home app**.
3. Choose **Launcherly**.

*(If **Home app** is hidden or greyed out by your TV manufacturer, use Method 1 or Method 3.)*

### Method 3: Without a PC (On-Device Alternatives)

If you do not have a computer nearby:

- **On-device ADB manager (e.g., ADB TV)**: Install *ADB TV* from Google Play on your TV, enable Wireless Debugging, grant it permission on the TV, disable `com.google.android.apps.tv.launcherx` (Google TV) or `com.google.android.tvlauncher` (Android TV), and press **Home** to select **Launcherly**.
- **Button Remapper (non-destructive fallback)**: Install a TV remapper such as *tvQuickActions* or *Button Mapper* and remap the **Home** button (or a custom shortcut) to launch **Launcherly** without disabling the stock launcher.

### How to Restore the Stock Launcher

You can revert back to the original Android TV / Google TV launcher at any time:

```bash
# Restore Google TV stock launcher
adb shell pm enable com.google.android.apps.tv.launcherx

# OR restore classic Android TV stock launcher
adb shell pm enable com.google.android.tvlauncher
```

If needed, clear Launcherly as the default Home activity or uninstall it:

```bash
adb shell cmd package set-home-activity com.google.android.apps.tv.launcherx/.home.HomeActivity
# or to uninstall Launcherly:
adb uninstall com.rofiq.launcherly
```

---

## Tech Stack & Architecture

| Component | Details |
| :--- | :--- |
| **Language & Build** | Kotlin `2.2.10`, AGP `9.2.1`, JDK `17`, `minSdk 28` (Android 9), `compileSdk / targetSdk 36` |
| **UI & Typography** | Jetpack Compose (BOM `2025.08.01`), Material 3 (`1.3.2`), AndroidX TV Foundation & TV Material, **Google Sans Flex** & **One UI Sans** variable fonts |
| **Architecture & DI** | MVVM (`ViewModel` + `StateFlow`) with Dagger Hilt (`2.57.1`) and Navigation Compose (`2.9.3`) |
| **Video Playback** | AndroidX Media3 ExoPlayer & UI (`1.8.0`) |
| **Image Loading & Color** | Glide (`4.16.0`) + Glide Compose (`1.0.0-beta09`), AndroidX `Palette` (`1.0.0`) |
| **Authentication** | Firebase Authentication (`firebase-bom 34.10.0`), AndroidX Credentials (`1.6.0`), Google ID (`1.1.1`), plus persisted Guest Mode |
| **Persistence** | `SharedPreferences` + Gson (`2.13.2` / `converter-gson 3.0.0`) |

### Navigation Flow

```text
check_login ──(unauthenticated)──▶ login
     │                               │
(authenticated / guest) ◀────────────┘
     ▼
   home ◀──▶ guided_settings ──▶ background_settings ──▶ local_file_picker
                    ├──▶ favorite_apps_settings
                    ├──▶ home_widget_settings
                    └──▶ tv_channels_settings
```

For deeper documentation, see:
- [ARCHITECTURE.md](ARCHITECTURE.md) — Layering, DI, and module structure
- [CORE.md](CORE.md) — Core utilities and helpers
- [FEATURES.md](FEATURES.md) — Feature breakdown
- [app/APP_ARTWORK.md](app/APP_ARTWORK.md) — Brand marks and Tizen squircle texture details

---

## Getting Started

### Prerequisites

- Android Studio (latest stable) with **JDK 17** and **Android SDK 36**
- An Android TV / Google TV device or emulator running **API 28+** (Android 9.0 or higher)

### Build & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/Rofiqul-Umma/Launcherly.git
   cd Launcherly
   ```

2. Configure Firebase for your own build (if not already present):
   - Create or link a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
   - Enable **Google** under **Authentication → Sign-in method**.
   - Register the Android app (`com.rofiq.launcherly`) with your debug/release **SHA-1** (and **SHA-256**) fingerprints.
   - Download `google-services.json` and place it at `app/google-services.json`.

3. Build and install the debug APK on a connected Android TV device or emulator:
   ```bash
   ./gradlew installDebug
   ```

4. Other useful Gradle tasks:
   ```bash
   ./gradlew assembleDebug       # Build debug APK
   ./gradlew testDebugUnitTest   # Run unit tests
   ./gradlew assembleRelease     # Build minified release APK
   ```

---

## Troubleshooting

- **App does not appear on TV Home / launcher list**: Verify the device runs Android TV (Leanback) on **API 28+** and follow [How to Set Launcherly as the Default Launcher on Android TV](#how-to-set-launcherly-as-the-default-launcher-on-android-tv).
- **Pressing the Home button goes back to Google TV**: Google TV's stock launcher (`com.google.android.apps.tv.launcherx`) takes priority over third-party `HOME` activities until disabled with `adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx`.
- **Local media files are not listed in `Select Local Media`**: Ensure storage/media permissions (`READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` on Android 13+, or `READ_EXTERNAL_STORAGE` on Android 9–12) are granted via the on-screen **Grant Permission** or **App Settings** buttons.
- **Video background shows the default ocean image**: Remote Google Drive video URLs require an active internet connection. If playback fails or the device is offline, Launcherly automatically falls back to the bundled ocean wallpaper.
- **Google Sign-In reports an expired or stale ID token**: Enable **Automatic date & time** in Android TV **System Settings → Date & Time** (clock skew on a TV box or emulator causes Google/Firebase to reject tokens as stale), then sign in again.
