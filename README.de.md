# Atomic Clock 5

<p>
  <a href="README.md">🇬🇧 English</a> &nbsp;|&nbsp;
  <strong>🇩🇪 Deutsch</strong> &nbsp;|&nbsp;
  <a href="README.pl.md">🇵🇱 Polski</a>
</p>

**Kontrastreiche, NTP-synchronisierte Android-Tisch- und Nachttischuhr mit Kotlin, Jetpack Compose und Material 3 — ablenkungsfrei, mit 6 AMOLED-Farbthemen, synthetisiertem Stundenschlag, polnischen Feiertagen/Namenstagen und akkuschonender Eco-Helligkeit.**

![Atomic Clock 5 — Neon Green Querformat](docs/01-landscape-neon-green.png)

---

## ✨ Hauptfunktionen

- **Atomzeit-Synchronisierung per NTP (`NtpTimeProvider`)** — fragt `time.google.com`, `time.cloudflare.com` und `pool.ntp.org` ab, inkl. HTTPS-`Date`-Header-Fallback, damit die Uhrzeit unabhängig von der Systemuhr präzise bleibt.
- **Zwei Anzeigemodi:**
  - **`STANDARD`** — Vollansicht mit Stunden, Minuten, Sekunden, Subsekunden-Anzeige, Datum, polnischen Feiertagen/Namenstagen (Osterformel nach Meeus/Jones/Butcher) und wechselnder Infoleiste im Querformat.
  - **`BLOCK`** — extrem große 50/50-Darstellung (Stunden & Minuten) ohne Ablenkung für beste Ablesbarkeit aus der Ferne.
- **6 wählbare AMOLED-Farbthemen:** `NEON GREEN`, `CYBERPUNK CYAN`, `AMBER GOLD`, `STEALTH RED`, `INVERTED GREEN` und `DARK GREY OUTLINE`.
- **4 unsichtbare Touch-Quadranten (Vollbild-Bedienung):**
  - **Oben links:** Bildschirm sperren / entsperren (Schutz vor Fehleingaben).
  - **Oben rechts:** Nächstes Farbthema (dauerhaft gespeichert in `SharedPreferences`).
  - **Unten links:** Umschalten zwischen `STANDARD` und `BLOCK`.
  - **Unten rechts:** Helligkeitsregler einblenden (automatisches Ausblenden nach 5 s) oder gedrückt halten zum stufenlosen Dimmen/Aufhellen (`1 %`–`100 %`).
- **Synthetisierter Stundenschlag (`ChimePlayer`)** — reine `AudioTrack`-Wellenformsynth (keine Audiodateien nötig), mit speziellem Signal um Mittag und Mitternacht.
- **Akkuschonende Eco-Helligkeit & Tiefentladeschutz:**
  - Am Ladegerät: vom Nutzer gewählte Helligkeit.
  - Im Akkubetrieb: automatisch `28 %` tagsüber (`07:00–20:00`) bzw. `12 %` nachts.
  - Hält das Display dauerhaft aktiv (`FLAG_KEEP_SCREEN_ON`) bis `≤ 10 %` Akkustand, zeigt dann ein Warnbanner und gibt den Wake-Lock sicher frei.
- **Immersive Edge-to-Edge-Oberfläche & Voll-Sensor-Drehung** — passt sich automatisch an Hoch- und Querformat (`fullSensor`) an.
- **Keine externen Wetter- oder API-Abhängigkeiten** — ideal als minimalistische, offline-fähige Tisch- oder Wanduhr.

---

## 📸 Screenshots (echtes Android-Gerät, 2412×1084)

### 1. Standard-Modus — Neon Green (Standard)
![Neon Green Standard-Modus](docs/01-landscape-neon-green.png)

### 2. Standard-Modus — Cyberpunk Cyan
![Cyberpunk Cyan Standard-Modus](docs/02-landscape-cyan.png)

### 3. Block-Modus — Amber Gold (hohe Sichtbarkeit)
![Amber Gold Block-Modus](docs/03-block-mode-amber.png)

### 4. Standard-Modus — Stealth Red (augenfreundlich bei Nacht)
![Stealth Red Standard-Modus](docs/04-landscape-red.png)

---

## 🏗️ Architektur & Tech-Stack

- **Sprache:** Kotlin `2.2.10`
- **UI-Framework:** Jetpack Compose (`composeBom 2026.02.01`) + Material 3 + Edge-to-Edge
- **Nebenläufigkeit:** Kotlin Coroutines (`Dispatchers.IO` für NTP-Sync & Klangsynthese)
- **Build-System:** Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`), AGP `9.5.3`
- **SDK-Ziele:** `minSdk 26` (Android 8.0+) • `targetSdk 34` • `compileSdk 37`

```mermaid
flowchart LR
    UI["Jetpack Compose UI<br/>Clock5App (Hoch- / Querformat)"] --> Q["4 Touch-Quadranten<br/>Sperre / Thema / Modus / Helligkeit"]
    NTP["NtpTimeProvider<br/>Google / Cloudflare / Pool NTP<br/>+ HTTPS-Date-Fallback"] --> UI
    CAL["PolishCalendarHelper<br/>Feste & bewegliche Feiertage<br/>+ tägliche Namenstage"] --> UI
    SND["ChimePlayer<br/>AudioTrack PCM-Synthesizer"] --> UI
    BAT["BatteryManager & Eco-Logik<br/>28% Tag / 12% Nacht / ≤10% Schutz"] --> UI
    PREF["SharedPreferences<br/>Thema / Modus / Ton / Helligkeit"] <--> UI
```

---

## 📁 Projektstruktur

```text
atomic-clock5/
├── clock5/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/clock5/
│       │   ├── MainActivity.kt            # UI, Modi, Themen, Quadranten, NTP, AudioTrack-Ton, Akkuschutz
│       │   └── PolishCalendarHelper.kt    # Osterformel, feste/bewegliche Feiertage, Namenstage
│       └── res/                           # Adaptive App-Icons, Theme & Strings
├── docs/                                  # Screenshots vom echten Gerät (2412×1084)
├── gradle/                                # Gradle-Wrapper & libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                                # MIT
├── README.md                              # Englische Dokumentation
├── README.de.md                           # Deutsche Dokumentation
└── README.pl.md                           # Polnische Dokumentation
```

---

## 📱 Getestete Hardware & Android-Kompatibilitätsmatrix

Getestet auf **5 echten physischen Android-Geräten** von **Android 9 → Android 17** (`API 28` → `API 37`), **3 GB → 8 GB RAM**, **HD+ → FHD+** sowie **Qualcomm / MediaTek / Exynos**-Plattformen (`minSdk 26`):

| Gerät | Modellcode | Android / API | OS-Build / Oberfläche | SoC / ABI | RAM | Display | Getestete Schwerpunkte |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Nothing Phone (2a)** | `A142` (`Pacman`) | **Android 17** (`API 37`) | Nothing OS `C5.0-261203-1127` (Patch `2026-11-01`) | MediaTek `MT6886` (`arm64-v8a`) | ~8 GB (`7.2 GiB`) | `1084×2412` (`420 dpi`) | Referenzgerät, Screenshots & Edge-to-Edge-Layout |
| **Samsung Galaxy S20 FE 5G** | `SM-G781B` (`r8q`) | **Android 13** (`API 33`) | One UI `5.1` (`G781BXXSIHYJ1`, Patch `2025-10-01`) | Snapdragon 865 `SM8250` (`arm64-v8a`) | ~8 GB (`7.4 GiB`) | `1080×2400` (`480 dpi`) | Dauerbetrieb (Always-On) & adaptive Rotation |
| **Samsung Galaxy A21s** | `SM-A217F` (`a21s`) | **Android 12** (`API 31`) | One UI (`A217FXXSCDXE2`, Patch `2024-05-01`) | Samsung `Exynos 850` (`arm64-v8a`) | ~3 GB (`2.6 GiB`) | `720×1600` (`280 dpi`) | Lesbarkeit bei wenig RAM & niedriger DPI |
| **Xiaomi Redmi Note 8T** | `Redmi Note 8T` | **Android 11** (`API 30`) | **MIUI 12.5** (`V125`) | `arm64-v8a` | ~4 GB (`3.55 GiB`) | FHD+-Klasse | Manuelles APK-Sideloading & MIUI-Hintergrundverhalten |
| **ASUS ZenFone Max Pro M1** | `ASUS_X00TD` | **Android 9** (`API 28`) | Stock-nah (`WW_X00TD`) | Snapdragon `SDM636` (`arm64-v8a`) | ~4 GB (`3.66 GiB`) | `1080×2160` (`480 dpi`) | Legacy-API 28 & 3-Tasten-Navigationsleiste |

---

## 📥 APK herunterladen & installieren (ab Android 8.0+)

Ein installationsfertiges Debug-APK ist im neuesten GitHub-Release hinterlegt:

👉 **[`clock5-debug.apk` unter Releases herunterladen](https://github.com/ostrowto/atomic-clock5/releases/latest)**

### Installation auf dem Smartphone (ohne PC)
1. Öffne die [Releases-Seite](https://github.com/ostrowto/atomic-clock5/releases/latest) im Browser deines Smartphones und lade **`clock5-debug.apk`** herunter.
2. Tippe auf die heruntergeladene Datei und erlaube bei Nachfrage **„Unbekannte Apps installieren“** für deinen Browser oder Dateimanager.
3. Bestätige die Installation. Falls **Google Play Protect** eine Warnung anzeigt (üblich bei APKs außerhalb des Play Store), tippe auf **Weitere Details → Trotzdem installieren**.
4. Öffne **Clock5** und nutze die 4 unsichtbaren Quadranten (Sperre, Farbthema, `STANDARD`/`BLOCK`-Modus, Helligkeit).

### Installation über ADB (optional)
```bash
adb install -r clock5-debug.apk
```

---

## 🚀 Erstellen & Starten

### Option 1 — Android Studio
1. Repository klonen und den Hauptordner in **Android Studio** öffnen.
   ```bash
   git clone https://github.com/ostrowto/atomic-clock5.git
   ```
2. Gradle-Sync abwarten und die Konfiguration **`clock5`** auf einem Android-8.0+-Gerät starten.

### Option 2 — Kommandozeile (Gradle-Wrapper)
```bash
git clone https://github.com/ostrowto/atomic-clock5.git
cd atomic-clock5
./gradlew :clock5:assembleDebug
# Oder direkt auf ein verbundenes Gerät installieren:
./gradlew :clock5:installDebug
```

> **Hinweis:** Unter Windows `gradlew.bat` statt `./gradlew` verwenden.

---

## Verwandte Projekte

- [**atomic-clock6-weather**](https://github.com/ostrowto/atomic-clock6-weather) — erweiterte Edition mit Live-Wetter über Open-Meteo, Stundenvorhersage & intelligenter 24-Stunden-Standorterkennung.
- [**stock-clock-one**](https://github.com/ostrowto/stock-clock-one) — Dual-Zeitzonen-Börsenuhr & Live-Aktienmonitor (Top 20 NASDAQ + Warschau GPW).

---

## Lizenz

[MIT](LICENSE) © 2026 ostrowto
