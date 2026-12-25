# Atomic Clock 5

<p>
  <strong>🇬🇧 English</strong> &nbsp;|&nbsp;
  <a href="README.de.md">🇩🇪 Deutsch</a> &nbsp;|&nbsp;
  <a href="README.pl.md">🇵🇱 Polski</a>
</p>

**High-contrast, NTP-synchronized Android desk & bedside clock built with Kotlin, Jetpack Compose, and Material 3 — featuring zero weather bloat, 6 AMOLED themes, synthesized hourly chimes, a single-app multi-language calendar (`EN | DE | PL`) with all 16 German Bundesländer, automatic region detection with a manual override dialog, and battery-aware Eco brightness.**

![Atomic Clock 5 — Neon Green Landscape](docs/01-landscape-neon-green.png)

---

## ✨ Key Features

- **Atomic NTP Time Sync (`NtpTimeProvider`)** — queries `time.google.com`, `time.cloudflare.com`, and `pool.ntp.org` with an HTTPS `Date`-header fallback so displayed time stays accurate independently of device clock drift.
- **Single-App Multi-Language Calendar (`EN | DE | PL`):**
  - Localized weekday, month, date format, 366/366 daily name days (including Feb 29), and fixed + Easter-based movable holidays (Meeus/Jones/Butcher algorithm) built right into `MultiCalendarHelper.kt`.
  - **German (`DE`) — All 16 Bundesländer:** nationwide holidays plus state-specific statutory holidays (`Heilige Drei Könige`, `Internationaler Frauentag`, `Ostersonntag` & `Pfingstsonntag`, `Fronleichnam`, `Mariä Himmelfahrt`, `Weltkindertag`, `Reformationstag`, `Allerheiligen`, `Buß- und Bettag`) for `BW`, `BY`, `BE`, `BB`, `HB`, `HH`, `HE`, `MV`, `NI`, `NW`, `RP`, `SL`, `SN`, `ST`, `SH`, `TH`, and `ALL` (nationwide only).
  - **English (`EN`):** selectable `INTL`, `US`, and `UK` holiday sets plus daily name days.
  - **Polish (`PL`):** full Polish holidays and traditional daily name days.
- **Automatic Region Detection + Manual Override Dialog (`CalendarSettingsDialog`):**
  - Starts instantly offline using device `TimeZone`/`Locale` and optionally refines country/German state once every 24 hours via cached `https://ipwho.is/` IP lookup (no GPS permission required).
  - Tap the discrete bottom-left badge (`◎ AUTO` / `⚙ manual` + language/region code; disabled while screen is locked) to open the Material 3 dialog and toggle **`AUTO` ↔ manual**, switch **`EN | DE | PL`**, or pick any German Bundesland / `INTL` / `US` / `UK` region (persisted in `SharedPreferences`).
- **Two Display Modes:**
  - **`STANDARD`** — full view with hours, minutes, seconds, sub-second indicator, localized date, holidays/name days, and rotating landscape status strip.
  - **`BLOCK`** — ultra-bold 50/50 hours & minutes view with zero distractions for across-the-room visibility.
- **6 Selectable AMOLED Color Themes:** `NEON GREEN`, `CYBERPUNK CYAN`, `AMBER GOLD`, `STEALTH RED`, `INVERTED GREEN`, and `DARK GREY OUTLINE`.
- **4 Invisible Touch Quadrants (Full-Screen Ergonomics):**
  - **Top-Left:** Lock / Unlock screen (prevents accidental taps on bedside tables and disables the region badge).
  - **Top-Right:** Cycle to the next color theme (persisted in `SharedPreferences`).
  - **Bottom-Left:** Toggle `STANDARD` ↔ `BLOCK` mode.
  - **Bottom-Right:** Show brightness slider (auto-hides after 5 s) or hold to dim/brighten smoothly (`1%`–`100%`).
- **Synthesized Hourly Chimes (`ChimePlayer`)** — pure `AudioTrack` waveform synthesis (no audio assets required), with distinct chime cues for noon and midnight.
- **Battery-Aware Eco Brightness & Safe Discharge Protection:**
  - On charger: uses the user's selected brightness.
  - On battery: switches automatically to `28%` daytime (`07:00–20:00`) / `12%` nighttime for low LCD/AMOLED power draw.
  - Keeps the screen awake continuously (`FLAG_KEEP_SCREEN_ON`) until battery drops to `≤ 10%`, displaying a warning banner and releasing wake lock safely.
- **Immersive Edge-to-Edge UI & Full-Sensor Rotation** — automatically adapts between portrait and landscape (`fullSensor`) with transient hidden system bars.
- **No Weather API or GPS Permission Required** — minimal offline-first bedside or wall-mounted display with optional 24-hour IP region detection only.

---

## 📸 Screenshots (Real Android Device, 2412×1084)

### 1. Standard Mode — Neon Green (Default)
![Neon Green Standard Mode](docs/01-landscape-neon-green.png)

### 2. Standard Mode — Cyberpunk Cyan
![Cyberpunk Cyan Standard Mode](docs/02-landscape-cyan.png)

### 3. Block Mode — Amber Gold (High Visibility)
![Amber Gold Block Mode](docs/03-block-mode-amber.png)

### 4. Standard Mode — Stealth Red (Night Vision Friendly)
![Stealth Red Standard Mode](docs/04-landscape-red.png)

### 5. English Mode (`EN / US`) — Holiday & Name Days Cycle
![English US Holiday and Name Days](docs/05-landscape-en-holiday.png)

### 6. English Mode (`EN / US`) — Full Localized Date
![English US Full Date](docs/05b-landscape-en-date.png)

### 7. German Mode (`DE / BY`) — Bavaria Holiday & Name Days Cycle
![German Bavaria Holiday and Name Days](docs/06-landscape-de-holiday.png)

### 8. German Mode (`DE / BY`) — Full Localized Date
![German Bavaria Full Date](docs/06b-landscape-de-date.png)

### 9. Material 3 Language & Region Picker (All 16 German States)
![Language and 16 German States Dialog](docs/07-region-dialog-de.png)

---

## 🏗️ Architecture & Tech Stack

- **Language:** Kotlin `2.2.10`
- **UI Framework:** Jetpack Compose (`composeBom 2026.02.01`) + Material 3 + Edge-to-Edge
- **Concurrency:** Kotlin Coroutines (`Dispatchers.IO` for NTP sync, 24 h region check & chime synthesis)
- **Build System:** Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`), AGP `9.5.3`
- **SDK Targets:** `minSdk 26` (Android 8.0+) • `targetSdk 34` • `compileSdk 37` • `versionName "1.1"`

```mermaid
flowchart LR
    UI["Jetpack Compose UI<br/>Clock5App (Portrait / Landscape)"] --> Q["4 Touch Quadrants<br/>Lock / Theme / Mode / Brightness"]
    NTP["NtpTimeProvider<br/>Google / Cloudflare / Pool NTP<br/>+ HTTPS Date Fallback"] --> UI
    CAL["MultiCalendarHelper<br/>EN / DE (16 States) / PL<br/>+ 366 Daily Name Days"] --> UI
    DLG["CalendarSettingsDialog<br/>Auto (TZ/IP 24h) / Manual"] <--> CAL
    SND["ChimePlayer<br/>AudioTrack PCM Synthesizer"] --> UI
    BAT["BatteryManager & Eco Logic<br/>28% Day / 12% Night / ≤10% Guard"] --> UI
    PREF["SharedPreferences<br/>Theme / Mode / Region / Brightness"] <--> UI
```

---

## 📁 Project Structure

```text
atomic-clock5/
├── clock5/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/clock5/
│       │   ├── MainActivity.kt            # UI, modes, themes, quadrants, NTP, AudioTrack chime, battery guard
│       │   ├── MultiCalendarHelper.kt     # EN/DE/PL holidays, 16 German Bundesländer, 366 name days & Easter algo
│       │   ├── CalendarSettingsDialog.kt  # Bottom-left region pill & Material 3 Language/Region picker
│       │   └── PolishCalendarHelper.kt    # Legacy Polish helper kept for reference
│       └── res/                           # Adaptive launcher icons, theme & strings
├── docs/                                  # Real-device screenshots (2412×1084)
├── gradle/                                # Gradle wrapper & libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                                # MIT
├── README.md                              # English documentation
├── README.de.md                           # German documentation
└── README.pl.md                           # Polish documentation
```

---

## 📱 Tested Hardware & Android Compatibility Matrix

Tested across **5 real physical Android devices** spanning **Android 9 → Android 17** (`API 28` → `API 37`), **3 GB → 8 GB RAM**, **HD+ → FHD+**, and **Qualcomm / MediaTek / Exynos** chipsets (`minSdk 26`):

| Device | Model Code | Android / API | OS Build / Skin | SoC / ABI | RAM | Display | Verified Highlights |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Nothing Phone (2a)** | `A142` (`Pacman`) | **Android 17** (`API 37`) | Nothing OS `C5.0-261203-1127` (Patch `2026-11-01`) | MediaTek `MT6886` (`arm64-v8a`) | ~8 GB (`7.2 GiB`) | `1084×2412` (`420 dpi`) | Primary reference, real-device screenshots & edge-to-edge layout |
| **Samsung Galaxy S20 FE 5G** | `SM-G781B` (`r8q`) | **Android 13** (`API 33`) | One UI `5.1` (`G781BXXSIHYJ1`, Patch `2025-10-01`) | Snapdragon 865 `SM8250` (`arm64-v8a`) | ~8 GB (`7.4 GiB`) | `1080×2400` (`480 dpi`) | Continuous always-on display & adaptive rotation |
| **Samsung Galaxy A21s** | `SM-A217F` (`a21s`) | **Android 12** (`API 31`) | One UI (`A217FXXSCDXE2`, Patch `2024-05-01`) | Samsung `Exynos 850` (`arm64-v8a`) | ~3 GB (`2.6 GiB`) | `720×1600` (`280 dpi`) | Low-RAM & low-DPI readability check |
| **Xiaomi Redmi Note 8T** | `Redmi Note 8T` | **Android 11** (`API 30`) | **MIUI 12.5** (`V125`) | `arm64-v8a` | ~4 GB (`3.55 GiB`) | FHD+ class | Manual APK sideloading & MIUI background behavior |
| **ASUS ZenFone Max Pro M1** | `ASUS_X00TD` | **Android 9** (`API 28`) | Stock-like (`WW_X00TD`) | Snapdragon `SDM636` (`arm64-v8a`) | ~4 GB (`3.66 GiB`) | `1080×2160` (`480 dpi`) | Legacy API 28 & 3-button nav bar compatibility |

---

## 📥 Download APK & Install (Android 8.0+)

A ready-to-install debug APK is attached to the latest GitHub Release:

👉 **[Download `clock5-debug.apk` from Releases](https://github.com/ostrowto/atomic-clock5/releases/latest)**

### Install on a Phone (No Computer Required)
1. Open the [Releases page](https://github.com/ostrowto/atomic-clock5/releases/latest) in your phone browser and download **`clock5-debug.apk`**.
2. Tap the downloaded file and allow **"Install unknown apps"** for your browser or file manager when prompted by Android.
3. Confirm installation. If **Google Play Protect** shows a warning (standard for APKs distributed outside Google Play), tap **More details → Install anyway**.
4. Open **Clock5** — tap the bottom-left region pill anytime to customize language (`EN | DE | PL`) and German Bundesland / region, or leave **`AUTO`** enabled.

### Install via ADB (Optional)
```bash
adb install -r clock5-debug.apk
```

---

## 🚀 Build & Run

### Option 1 — Android Studio
1. Clone the repository and open the root folder in **Android Studio**.
   ```bash
   git clone https://github.com/ostrowto/atomic-clock5.git
   ```
2. Wait for Gradle Sync to finish and run the **`clock5`** configuration on any Android 8.0+ phone or tablet.

### Option 2 — Command Line (Gradle Wrapper)
```bash
git clone https://github.com/ostrowto/atomic-clock5.git
cd atomic-clock5
./gradlew :clock5:assembleDebug
# Or install directly onto a connected device:
./gradlew :clock5:installDebug
```

> **Note:** On Windows, use `gradlew.bat` instead of `./gradlew`.

---

## 📚 Calendar Data Attribution

Daily English and German name-day lists combine open MIT-licensed datasets with the built-in Polish calendar and Easter rule engine:

- [xnekv03/nameday-api](https://github.com/xnekv03/nameday-api) (MIT)
- [WadohS/hacs-ephemeride](https://github.com/WadohS/hacs-ephemeride) (MIT)

---

## Related Projects

- [**atomic-clock6-weather**](https://github.com/ostrowto/atomic-clock6-weather) — enhanced edition with live Open-Meteo weather, hourly forecast, 24-hour GPS/IP detection & multi-language regional holidays.
- [**lg-tv-clock5**](https://github.com/ostrowto/lg-tv-clock5) — LG webOS OLED Smart TV edition with Eco Stealth Block Mode & 16-Bundesland calendar.
- [**stock-clock-one**](https://github.com/ostrowto/stock-clock-one) — dual-timezone market clock & live stock monitor (Top 20 NASDAQ + Warsaw GPW).

---

## License

[MIT](LICENSE) © 2026 ostrowto
