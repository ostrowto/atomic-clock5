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

## Verwandtes Projekt

Du suchst die erweiterte Version mit **Live-Wetter über Open-Meteo, Stundenvorhersage und intelligenter 24-Stunden-Standorterkennung**?  
👉 Sieh dir [**atomic-clock6-weather**](https://github.com/ostrowto/atomic-clock6-weather) an.

---

## Lizenz

[MIT](LICENSE) © 2026 ostrowto
