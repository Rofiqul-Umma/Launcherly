# Launcherly

A modern, customizable Android TV & Google TV launcher built with Jetpack Compose, featuring four distinct TV design systems (**Glassmorphism**, **Tizen TV OS**, **Fire TV**, and **Zen Mode**), **Google Sans Flex** & **One UI Sans** variable typography, **6 combined hero widget layouts**, **8 customizable clock styles**, a **customizable Weather Widget** (**6 styles** × **5 collision-safe positions** powered by Open-Meteo with daily High/Low, wind, humidity, and 3-hour forecasts), a **TV Input / Port Switcher**, a **5-column All Apps Drawer**, **Quick Search & Voice Assistant**, a **Quick Controls Dock**, **Now Playing** media controls, **Wallpaper Auto-Rotation & Night Dimming**, **USB / Gamepad Hardware Alerts**, **Android TV Home Screen Channels (`TvProvider` & Watch Next)**, **4-Digit PIN Parental & Kids Mode**, **JSON Backup & Restore**, and **Firebase Google Sign-In & Guest Mode**.

![Android TV API 28–36](https://img.shields.io/badge/Android%20TV-API%2028--36-3DDC84?logo=android&logoColor=white)
![Kotlin 2.2.10](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Media3 ExoPlayer](https://img.shields.io/badge/Media3-ExoPlayer%201.8-FF6F00)

![Launcherly Home Screen (Glassmorphism)](docs/screenshots/home-glassmorphism.png)

---

## Table of Contents

- [Features](#features)
  - [1. Four Design Systems (Glassmorphism, Tizen TV OS, Fire TV & Zen Mode)](#1-four-design-systems-glassmorphism-tizen-tv-os-fire-tv--zen-mode)
  - [2. Consolidated Home Widgets, Layout & Live Weather](#2-consolidated-home-widgets-layout--live-weather)
  - [3. Dynamic Image & Video Wallpapers, Auto-Rotation & Night Dimming](#3-dynamic-image--video-wallpapers-auto-rotation--night-dimming)
  - [4. Local Media Picker](#4-local-media-picker)
  - [5. App Dock, All Apps Drawer & App Management](#5-app-dock-all-apps-drawer--app-management)
  - [6. TV Input / Port Switcher](#6-tv-input--port-switcher)
  - [7. Quick Search & Voice Assistant](#7-quick-search--voice-assistant)
  - [8. Quick Controls, Now Playing Media Pill & Hardware Alerts](#8-quick-controls-now-playing-media-pill--hardware-alerts)
  - [9. Home Screen Channels (TvProvider & Watch Next)](#9-home-screen-channels-tvprovider--watch-next)
  - [10. Parental Controls, Kids Mode & Backup / Restore](#10-parental-controls-kids-mode--backup--restore)
  - [11. Two-Pane Guided Settings, Focus Safety & Network Controls](#11-two-pane-guided-settings-focus-safety--network-controls)
  - [12. Google Sign-In & Guest Mode (Firebase Authentication)](#12-google-sign-in--guest-mode-firebase-authentication)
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

Switch between four complete visual experiences in **Home Widgets & Layout**, all built on a shared overscan-safe hero layout (`48dp` horizontal safe margins) with a compact focus-expanding 6-action command bar (`All Apps`, `Search`, `Inputs`, `Quick`, `Settings`, `Online` / `Offline`), wallpaper-legible clock drop shadows, and single theme-tuned gradient scrims:

- **Glassmorphism (Default)**: Neutral frosted-glass top command capsule with compact icon pills that smoothly expand with labels on D-pad focus (preventing overlap with top-left/top-center/top-right clocks), **Google Sans Flex** variable typography (`Thin`–`Black`), and draw-phase-only focus lift animations.
- **Tizen TV OS**: Samsung One UI TV–inspired `104dp` overscan-safe left vertical navigation rail (`All Apps`, `Search`, `Inputs`, `Quick`, `Settings`, `Online` / `Offline`), bundled **One UI Sans** variable typography, continuous superellipse **Tizen Squircle** tiles with specular embo rims and full-bleed custom brand artwork for popular TV apps (see [APP_ARTWORK.md](app/APP_ARTWORK.md)), plus rail-aware bottom overlay insets (`124dp` start padding).
- **Fire TV**: Amazon Fire OS–inspired dark cinema aesthetic featuring **Google Sans Flex** typography, a smoked-glass focus-expanding top command capsule with internal hairline divider, deep obsidian legibility scrims, and **Fire TV Tiles** — 16:9 full-bleed cinema banners with high-contrast white focus borders, obsidian inner separators, and brand-matched ambient focus halos.
- **Zen Mode**: Calm warm-stone & sumi-ink aesthetic (`ZenSumiInk` / `ZenWarmStone` / `ZenWarmIvory`) with **Google Sans Flex** light typography, a borderless whisper utility strip that blooms into a Warm Ivory pill on focus, **Zen Serene** extra-light clock with a soft-sage hairline, **Zen Matte** centered squircle tiles where only the card surface lifts on focus while app icons stay unscaled at `1.0x`, a balanced dark transparent scrim, and 12-second ambient idle softening.

| Glassmorphism (`Glass Card` Weather at Top Right) | Tizen TV OS (`Minimal` Weather + Left Rail) |
| :---: | :---: |
| ![Glassmorphism Home](docs/screenshots/home-glassmorphism.png) | ![Tizen TV OS Home](docs/screenshots/home-tizen-os.png) |

| Fire TV (`Detailed Bar` Weather Above Dock) | Zen Mode (`Zen Serene` & `Zen Matte`) |
| :---: | :---: |
| ![Fire TV Home](docs/screenshots/home-fire-tv.png) | ![Zen Mode Home](docs/screenshots/home-zen-mode.png) |

---

### 2. Consolidated Home Widgets, Layout & Live Weather

All theme, clock, date, weather, and app-dock controls live in **Settings → Home Widgets & Layout** alongside a live 16:9 miniature TV preview that reflects clock visibility, active format patterns, Weather style & position, and collision-safe placement:

- **Bidirectional D-Pad `< Value >` Steppers**: Press **Left / Right** (or **OK**) on any stepper row to step backwards or forwards through options without overshooting:
  - **Design Theme**: `Glassmorphism`, `Tizen TV OS`, `Fire TV`, `Zen Mode`
  - **Show Clock & Date**: `On` / `Off` toggle (dims and disables dependent clock/date rows when off)
  - **Hero Widget Layout**: `Separate Widgets`, `Unified Glass Hub`, `Editorial Horizon`, `Stacked Bento Duo`, `Floating Capsule Ribbon`, `Zen Vertical Monolith`, `Forecast Panorama Card` *(when a combined hero layout is active, duplicate standalone weather widgets are automatically suppressed while Clock/Date Format, Position, Show Weather, City, and Temperature Unit remain customizable)*
  - **Clock Format**: `12-hour` (`03:30 pm`), `12-hour with seconds` (`03:30:45 pm`), `24-hour` (`15:30`), `24-hour with seconds` (`15:30:45`), `12-hour compact` (`3:30 pm`)
  - **Date Format**: `Full` (`EEEE, MMM dd yyyy`), `Numeric` (`dd/MM/yyyy`)
  - **Clock Style**: `Minimal`, `Glass Card`, `Bold Display`, `Compact Pill`, `Ambient Bar` *(vertical gradient hairline + tabular `tnum` numerals)*, `Zen Serene` *(airy extra-light `tnum` clock with soft-sage hairline)*, `Inline Horizon` *(time & date aligned on one baseline)*, `Split Flip Tiles` *(dual frosted hour & minute tiles)*
  - **Date Style**: `Below Clock`, `Glass Chip`, `Inline`, `Hidden`
  - **Clock & Date Position**: `Top Left`, `Top Center`, `Top Right`, `Center Hero`
  - **App Row Style**: `Glass Tiles`, `Rounded Cards`, `Floating Dock`, `Minimal Icons`, `Tizen Squircle`, `Fire TV Tiles`, `Zen Matte`
  - **App Row Position**: `Bottom Start`, `Bottom Center`, `Center`, `Top`
  - **Show Weather**: `On` / `Off` toggle backed by live Open-Meteo forecasts (no API key required, 30-minute SharedPreferences cache with daily High/Low, wind speed, humidity, and 3-hour forecast slots)
  - **Weather Style**: `Compact Pill`, `Minimal`, `Glass Card`, `Temp Only`, `Detailed Bar` *(condition, city, daily High/Low & wind speed)*, `3-Hour Forecast` *(current weather + next 3 forecast slots)*
  - **Weather Position**: `With Clock`, `Top Left`, `Top Center`, `Top Right`, `Bottom Right` *(automatically stacks cleanly below the command bar or lifts above the app dock to prevent collisions)*
  - **Weather City**: 10 global city presets (`Jakarta`, `Singapore`, `Tokyo`, `Seoul`, `London`, `New York`, `Los Angeles`, `Sydney`, `Dubai`, `Berlin`)
  - **Temperature Unit**: `°C` / `°F`
- **Confirmed Reset Layout**: Prompts with a **Cancel**-defaulted TV confirmation dialog before restoring default Glassmorphism, Weather, and Home positions.
- **Real-Time System Sync**: `TimeChangeReceiver` updates clock and date on `ACTION_TIME_TICK`, `ACTION_DATE_CHANGED`, `ACTION_TIME_CHANGED`, and `ACTION_TIMEZONE_CHANGED`.

![Home Widgets & Layout Settings with Hero Layouts & Weather Customization](docs/screenshots/widget-layout-settings.png)

| Forecast Panorama Card Hero | Split Flip Tiles & 3-Hour Forecast |
| :---: | :---: |
| ![Forecast Panorama Card Hero](docs/screenshots/hero-forecast-panorama.png) | ![Split Flip Tiles & 3-Hour Forecast](docs/screenshots/widgets-flip-tiles-forecast.png) |

---

### 3. Dynamic Image & Video Wallpapers, Auto-Rotation & Night Dimming

- **Curated Gallery & Live Ambience Pills**: **Local Background** sits first in the 3-column TV grid for one-press access, followed by descriptively named built-in image and looping video wallpapers (with Google Drive sharing-link resolution via `GoogleDriveUtils`). Header pills let you cycle **Wallpaper Auto-Rotation** (`Manual`, `Every 30 min`, `Every 1 hour`, `Daily`) and **Day/Night Ambience Dimming** (`Off`, `Auto (Night)`, `Always On`).
- **Clean Artwork Presentation**: Thumbnails display border-to-border without opaque footers; active selections show a subtle top-left **Active** badge, and video wallpapers display a top-right video badge.
- **Dominant-Color Ambient Glow & Media3 Video Playback**: Uses AndroidX `Palette` for radial focus glow, Media3 `ExoPlayer` for smooth looping video backgrounds with lifecycle-aware pause/resume, and `LauncherlyGlideModule` (`DecodeFormat.PREFER_RGB_565`) for low-RAM TV hardware.

![Background Settings Grid with Rotation & Night Dimming](docs/screenshots/background-settings.png)

---

### 4. Local Media Picker

- **4-Column `MediaStore` Browser (`Select Local Media`)**: Browse images and videos from primary shared storage and mounted removable USB/SD volumes (API 29+).
- **Modern Permission Handling & Offline Reliability**: Supports `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED` (Android 13+/14+), and `READ_EXTERNAL_STORAGE` (API 28–32) with automatic `ON_RESUME` re-checking, copying chosen local media into internal storage (`LocalFileUtils`).

![Local Media Picker](docs/screenshots/local-file-picker.png)

---

### 5. App Dock, All Apps Drawer & App Management

- **5-Column All Apps Grid Drawer**: Selecting **All Apps** from the command bar or Tizen rail opens a full-screen 5-column drawer with live category filter pills (`All`, `TV Apps`, `Games`, `Sideloaded`).
- **Long-Press / Menu App Context Dock**: Hold **OK / Enter** (or press the remote **Menu** button) on any app tile on Home or inside All Apps to open a floating bottom action dock: **Move Left**, **Move Right**, **Pin / Unpin Favorite**, **Hide App**, **App Info**, and **Uninstall** *(automatically locked when Kids Mode is active)*.
- **Favorite Apps & Hidden Apps Managers**: Configure pinned Home dock apps in **Settings → Favorite Apps**, restore hidden apps anytime in **Settings → Hidden Apps**, and stay synced via `AppChangeReceiver` broadcasts.

| All Apps 5-Column Drawer | Long-Press App Context Menu |
| :---: | :---: |
| ![All Apps Drawer](docs/screenshots/all-apps-drawer.png) | ![App Context Menu](docs/screenshots/app-context-menu.png) |

![Favorite Apps Settings](docs/screenshots/favorite-apps.png)

---

### 6. TV Input / Port Switcher

- **Bottom Input Dock (`TvInputManager` & `TvContract`)**: Open **Inputs** from the command bar or Tizen rail to switch HDMI ports (`HDMI 1`, `HDMI 2`, `HDMI 3 (eARC)`, etc.), **Live TV** tuners, Composite/Component inputs, and linked CEC devices.
- **Connection Status & Clean 10ft Tiles**: Shows live connected/standby state in a focused header readout with a quick **Preview** toggle when supported on device, styled adaptively for all four themes and padded cleanly past the Tizen left rail.

![TV Input Switcher Bottom Dock](docs/screenshots/tv-input-switcher.png)

---

### 7. Quick Search & Voice Assistant

- **Unified Instant Filter**: Select **Search** from the top bar or rail to filter across all installed TV apps, sideloaded apps, and active `TvProvider` Home Channel programs.
- **TV-Safe Text Editing & Voice Input**: Press **OK** on the search bar to enter on-screen keyboard typing without breaking D-pad **Back** navigation, or press **Voice** to trigger Android TV's `RecognizerIntent` / `ACTION_ASSIST` speech search.

![Quick Search & Voice Assistant Overlay](docs/screenshots/tv-search-overlay.png)

---

### 8. Quick Controls, Now Playing Media Pill & Hardware Alerts

- **Quick Controls Bottom Dock**: One-click TV utility strip with **Bluetooth**, **Display & Sound**, a live **Storage** meter (`free / total GB` with low-storage warning), **Screensaver**, **Kids Mode** toggle (PIN-protected to exit when locked), **Night Dimming** cycler, and **Now Playing Media Access** shortcut.
- **Now Playing Floating Pill (`NotificationListenerService`)**: Automatically appears in a collision-free screen corner when background audio/media playback is active, letting you **Play / Pause** or **Skip Next** right from Home.
- **Hardware Connection Banners**: `HardwareEventReceiver` detects mounted USB storage drives and connected gamepads, surfacing an actionable floating banner to jump to **Local Media Picker** or **All Apps → Games**.

![Quick Controls Bottom Dock](docs/screenshots/quick-controls.png)

---

### 9. Home Screen Channels (TvProvider & Watch Next)

- **Scrollable Below-Dock Content Rows**: Across all four themes, scroll down below the app dock (`↓ Channels`) to browse Android TV `TvProvider` rows published by apps like **SmartTube**, YouTube, Plex, Kodi, and **Watch Next**, featuring aspect-aware thumbnails, watch-progress bars, and direct `intent_uri` launch.
- **Consumer-Friendly Permission & Controls**: Configure channels in **Settings → Home Channels** with runtime `READ_TV_LISTINGS` permission requests, automatic `ON_RESUME` channel re-scanning, a collapsible **Advanced: Grant via ADB** tip (`adb shell pm grant com.rofiq.launcherly android.permission.READ_TV_LISTINGS`), **Show Channels on Home** toggle, and per-channel visibility toggles.

![Home Channels Settings](docs/screenshots/home-channels-settings.png)

---

### 10. Parental Controls, Kids Mode & Backup / Restore

- **4-Digit PIN & Kids Mode (`Settings → Parental & Kids Mode`)**: Set a SHA-256 salted 4-digit PIN via a TV D-pad `PinPadOverlay`, lock access to **Settings** and **Favorite Apps**, toggle **Kids Mode**, and whitelist only curated apps for the Home dock & All Apps drawer *(disables app reordering/hiding/uninstalling from Home while Kids Mode is active)*.
- **JSON Backup & Restore (`Settings → Backup & Restore`)**: Export or restore your theme, clock/date, weather preferences, ambience settings, favorites, custom app order, hidden apps, Kids allow-list, and channel settings to app-external storage (`Documents/launcherly-backup.json`) and an account-keyed profile snapshot, with legacy backup compatibility.

| Parental & Kids Mode | Backup & Restore |
| :---: | :---: |
| ![Parental & Kids Mode](docs/screenshots/parental-kids-mode.png) | ![Backup & Restore](docs/screenshots/backup-restore.png) |

---

### 11. Two-Pane Guided Settings, Focus Safety & Network Controls

- **Two-Pane Guided Settings Hub**: Left pane displays the live focused setting icon, helper guidance, and action cue; right pane organizes 9 destinations (**System Settings**, **Background Settings**, **Favorite Apps**, **Home Widgets & Layout**, **Home Channels**, **Hidden Apps**, **Parental & Kids Mode**, **Backup & Restore**, and **Account**).
- **Focus Safety & Confirmation Gates**: Preserves the focused row across sub-screen navigation via `rememberSaveable`, uses clear `On` / `Off` `TvSettingsToggleBadge` pills, and requires confirmation via `TvConfirmDialog` (defaulting focus to **Cancel**) before signing out or resetting layout.

![Two-Pane Guided Settings](docs/screenshots/settings-hub.png)

---

### 12. Google Sign-In & Guest Mode (Firebase Authentication)

- **Branded Cold-Start Splash & Auth Check**: `Theme.Launcherly.Starting` (including Android 12+ `values-v31` SplashScreen theming) flows into `CheckLoginPage` (`LauncherlySplash`) while checking Firebase Auth or Guest Mode status.
- **Split-Hero Sign-In & Guest Mode**: Supports **Firebase Authentication** via **AndroidX Credential Manager** and **Google Identity Services (`GetSignInWithGoogleOption`)** with per-request SHA-256 nonces, plus **Continue without signing in** (persisted Guest Mode) for Fire TV or offline/non-GMS devices.

![Sign In Screen](docs/screenshots/login-google-signin.png)

---

## How to Set Launcherly as the Default Launcher on Android TV

`MainActivity` declares `android.intent.category.HOME` and `android.intent.category.LEANBACK_LAUNCHER` in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml), so Android TV recognizes Launcherly as a valid Home app.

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
| **System Services & APIs** | `TvInputManager` & `TvProvider`, `NotificationListenerService` (`MediaSessionManager`), Open-Meteo Forecast API, `StatFs` storage status, `InputManager` / `UsbManager` hardware receivers |
| **Persistence** | `SharedPreferences` + Gson (`2.13.2` / `converter-gson 3.0.0`) with JSON backup export/restore |

### Navigation Flow

```text
check_login ──(unauthenticated)──▶ login
     │                               │
(authenticated / guest) ◀────────────┘
     ▼
   home ◀──(overlays)──▶ [ Inputs | All Apps | Search | Quick Controls | App Menu | PIN Pad ]
     │
     ▼
guided_settings ──▶ background_settings ──▶ local_file_picker
     ├──▶ favorite_apps_settings
     ├──▶ home_widget_settings
     ├──▶ tv_channels_settings
     ├──▶ hidden_apps_settings
     ├──▶ parental_controls_settings
     └──▶ backup_sync_settings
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
- **Now Playing controls do not appear**: Grant Notification Access under **Quick Controls → Media Access** (or Android TV System Settings) so `LauncherlyNotificationListener` can read active `MediaSession` metadata.
- **Local media files are not listed in `Select Local Media`**: Ensure storage/media permissions (`READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` on Android 13+, or `READ_EXTERNAL_STORAGE` on Android 9–12) are granted via the on-screen **Grant Permission** or **App Settings** buttons.
- **Video background shows the default ocean image**: Remote Google Drive video URLs require an active internet connection. If playback fails or the device is offline, Launcherly automatically falls back to the bundled ocean wallpaper.
- **Google Sign-In reports an expired or stale ID token**: Enable **Automatic date & time** in Android TV **System Settings → Date & Time** (clock skew on a TV box or emulator causes Google/Firebase to reject tokens as stale), then sign in again.
