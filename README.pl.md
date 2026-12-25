# Atomic Clock 5

<p>
  <a href="README.md">🇬🇧 English</a> &nbsp;|&nbsp;
  <a href="README.de.md">🇩🇪 Deutsch</a> &nbsp;|&nbsp;
  <strong>🇵🇱 Polski</strong>
</p>

**Wysokokontrastowy zegar biurkowy i nocny na Androida zsynchronizowany z czasem atomowym NTP, napisany w Kotlinie, Jetpack Compose i Material 3 — bez rozpraszaczy, z 6 motywami AMOLED, syntezowanym kurantem godzinowym, polskimi świętami/imieninami i trybem oszczędzania baterii Eco.**

![Atomic Clock 5 — Neon Green poziom](docs/01-landscape-neon-green.png)

---

## ✨ Najważniejsze funkcje

- **Synchronizacja z czasem atomowym NTP (`NtpTimeProvider`)** — odpytuje `time.google.com`, `time.cloudflare.com` oraz `pool.ntp.org`, z zapasowym mechanizmem odczytu nagłówka `Date` po HTTPS.
- **Dwa tryby wyświetlania:**
  - **`STANDARD`** — pełny widok z godzinami, minutami, sekundami, ułamkami sekund, datą, polskimi świętami i imieninami (algorytm Meeusa/Jonesa/Butchera dla Wielkanocy) oraz rotacyjnym paskiem w poziomie.
  - **`BLOCK`** — ogromne cyfry 50/50 (godziny i minuty) bez żadnych rozpraszaczy, czytelne z drugiego końca pokoju.
- **6 motywów kolorystycznych AMOLED:** `NEON GREEN`, `CYBERPUNK CYAN`, `AMBER GOLD`, `STEALTH RED`, `INVERTED GREEN` i `DARK GREY OUTLINE`.
- **4 niewidoczne ćwiartki dotykowe (ergonomia pełnego ekranu):**
  - **Góra lewa:** Blokada / odblokowanie ekranu (ochrona przed przypadkowym dotknięciem).
  - **Góra prawa:** Przełączanie kolejnego motywu kolorystycznego (zapisywane w `SharedPreferences`).
  - **Dół lewy:** Przełączanie trybu `STANDARD` ↔ `BLOCK`.
  - **Dół prawy:** Suwak jasności (auto-ukrywanie po 5 s) lub przytrzymanie do płynnego przyciemniania/rozjaśniania (`1%`–`100%`).
- **Syntezowany kurant godzinowy (`ChimePlayer`)** — generowanie dźwięku przez `AudioTrack` (bez plików audio), z osobnym sygnałem o północy i w południe.
- **Tryb Eco i ochrona baterii:**
  - Na ładowarce: pełna jasność wybrana przez użytkownika.
  - Na baterii: automatycznie `28%` w dzień (`07:00–20:00`) i `12%` w nocy.
  - Utrzymuje ekran włączony (`FLAG_KEEP_SCREEN_ON`) aż do krytycznego poziomu `≤ 10%`, gdzie wyświetla ostrzeżenie i bezpiecznie zwalnia blokadę wygaszania.
- **Pełny ekran Edge-to-Edge i obrót `fullSensor`** — płynne przełączanie między pionem i poziomem z ukrytymi paskami systemowymi.
- **Brak zależności od zewnętrznych API pogodowych** — idealny jako lekki, niezawodny zegar biurkowy lub ścienny.

---

## 📸 Zrzuty ekranu (prawdziwy telefon Android, 2412×1084)

### 1. Tryb Standard — Neon Green (domyślny)
![Neon Green Tryb Standard](docs/01-landscape-neon-green.png)

### 2. Tryb Standard — Cyberpunk Cyan
![Cyberpunk Cyan Tryb Standard](docs/02-landscape-cyan.png)

### 3. Tryb Block — Amber Gold (maksymalna czytelność)
![Amber Gold Tryb Block](docs/03-block-mode-amber.png)

### 4. Tryb Standard — Stealth Red (przyjazny dla wzroku w nocy)
![Stealth Red Tryb Standard](docs/04-landscape-red.png)

---

## 🏗️ Architektura i technologie

- **Język:** Kotlin `2.2.10`
- **UI:** Jetpack Compose (`composeBom 2026.02.01`) + Material 3 + Edge-to-Edge
- **Wielowątkowość:** Kotlin Coroutines (`Dispatchers.IO` dla NTP i syntezy dźwięku)
- **System budowania:** Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`), AGP `9.5.3`
- **Wersje SDK:** `minSdk 26` (Android 8.0+) • `targetSdk 34` • `compileSdk 37`

```mermaid
flowchart LR
    UI["Jetpack Compose UI<br/>Clock5App (Pion / Poziom)"] --> Q["4 ćwiartki dotykowe<br/>Blokada / Motyw / Tryb / Jasność"]
    NTP["NtpTimeProvider<br/>Google / Cloudflare / Pool NTP<br/>+ HTTPS Date Fallback"] --> UI
    CAL["PolishCalendarHelper<br/>Święta stałe i ruchome<br/>+ codzienne imieniny"] --> UI
    SND["ChimePlayer<br/>Syntezator PCM AudioTrack"] --> UI
    BAT["BatteryManager i logika Eco<br/>28% dzień / 12% noc / ≤10% ochrona"] --> UI
    PREF["SharedPreferences<br/>Motyw / Tryb / Kurant / Jasność"] <--> UI
```

---

## 📁 Struktura projektu

```text
atomic-clock5/
├── clock5/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/clock5/
│       │   ├── MainActivity.kt            # UI, tryby, motywy, ćwiartki, NTP, kurant AudioTrack, bateria
│       │   └── PolishCalendarHelper.kt    # Algorytm Wielkanocy, święta stałe/ruchome, imieniny
│       └── res/                           # Ikony adaptacyjne, styl i napisy
├── docs/                                  # Zrzuty ekranu z urządzenia (2412×1084)
├── gradle/                                # Gradle wrapper i libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
├── LICENSE                                # MIT
├── README.md                              # Dokumentacja angielska
├── README.de.md                           # Dokumentacja niemiecka
└── README.pl.md                           # Dokumentacja polska
```

---

## 📱 Testowany sprzęt i kompatybilność z Androidem

Przetestowane na **5 fizycznych telefonach z Androidem** w zakresie **Android 9 → Android 17** (`API 28` → `API 37`), **3 GB → 8 GB RAM**, **HD+ → FHD+** oraz na układach **Qualcomm / MediaTek / Exynos** (`minSdk 26`):

| Urządzenie | Kod modelu | Android / API | Wersja systemu / nakładka | SoC / ABI | RAM | Ekran | Zweryfikowane obszary |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Nothing Phone (2a)** | `A142` (`Pacman`) | **Android 17** (`API 37`) | Nothing OS `C5.0-261203-1127` (łatki `2026-11-01`) | MediaTek `MT6886` (`arm64-v8a`) | ~8 GB (`7.2 GiB`) | `1084×2412` (`420 dpi`) | Urządzenie referencyjne, zrzuty ekranu i układ edge-to-edge |
| **Samsung Galaxy S20 FE 5G** | `SM-G781B` (`r8q`) | **Android 13** (`API 33`) | One UI `5.1` (`G781BXXSIHYJ1`, łatki `2025-10-01`) | Snapdragon 865 `SM8250` (`arm64-v8a`) | ~8 GB (`7.4 GiB`) | `1080×2400` (`480 dpi`) | Ciągły tryb podglądu i adaptacyjny obrót |
| **Samsung Galaxy A21s** | `SM-A217F` (`a21s`) | **Android 12** (`API 31`) | One UI (`A217FXXSCDXE2`, łatki `2024-05-01`) | Samsung `Exynos 850` (`arm64-v8a`) | ~3 GB (`2.6 GiB`) | `720×1600` (`280 dpi`) | Test czytelności przy mniejszym RAM i niższym DPI |
| **Xiaomi Redmi Note 8T** | `Redmi Note 8T` | **Android 11** (`API 30`) | **MIUI 12.5** (`V125`) | `arm64-v8a` | ~4 GB (`3.55 GiB`) | klasa FHD+ | Ręczna instalacja APK i działanie w tle pod MIUI |
| **ASUS ZenFone Max Pro M1** | `ASUS_X00TD` | **Android 9** (`API 28`) | Czysty Android (`WW_X00TD`) | Snapdragon `SDM636` (`arm64-v8a`) | ~4 GB (`3.66 GiB`) | `1080×2160` (`480 dpi`) | Starsze API 28 i pasek nawigacji 3-przyciskowej |

---

## 📥 Pobranie i instalacja APK (Android 8.0+)

Gotowy plik APK (wersja `debug`) jest dołączony do najnowszego wydania na GitHubie:

👉 **[Pobierz `clock5-debug.apk` z zakładki Releases](https://github.com/ostrowto/atomic-clock5/releases/latest)**

### Instalacja na telefonie (bez komputera)
1. Otwórz [stronę Releases](https://github.com/ostrowto/atomic-clock5/releases/latest) w przeglądarce na telefonie i pobierz **`clock5-debug.apk`**.
2. Stuknij pobrany plik i zezwól na **„Instalowanie nieznanych aplikacji”** dla przeglądarki lub menedżera plików.
3. Potwierdź instalację. Jeśli **Google Play Protect** wyświetli ostrzeżenie (standard dla plików APK spoza Sklepu Play), wybierz **Więcej szczegółów → Zainstaluj mimo to**.
4. Otwórz **Clock5** i korzystaj z 4 niewidocznych kwadrantów ekranu (blokada, motyw, tryb `STANDARD`/`BLOCK`, jasność).

### Instalacja przez ADB (opcjonalnie)
```bash
adb install -r clock5-debug.apk
```

---

## 🚀 Budowanie i uruchomienie

### Opcja 1 — Android Studio
1. Sklonuj repozytorium i otwórz główny katalog w **Android Studio**.
   ```bash
   git clone https://github.com/ostrowto/atomic-clock5.git
   ```
2. Poczekaj na zakończenie Gradle Sync i uruchom konfigurację **`clock5`** na telefonie lub tablecie z Androidem 8.0+.

### Opcja 2 — Wiersz poleceń (Gradle Wrapper)
```bash
git clone https://github.com/ostrowto/atomic-clock5.git
cd atomic-clock5
./gradlew :clock5:assembleDebug
# Lub instalacja bezpośrednio na podłączonym urządzeniu:
./gradlew :clock5:installDebug
```

> **Wskazówka:** Na systemie Windows użyj `gradlew.bat` zamiast `./gradlew`.

---

## Powiązane projekty

- [**atomic-clock6-weather**](https://github.com/ostrowto/atomic-clock6-weather) — rozbudowana wersja z pogodą na żywo (Open-Meteo), prognozą godzinową i inteligentnym sprawdzaniem lokalizacji co 24 h.
- [**stock-clock-one**](https://github.com/ostrowto/stock-clock-one) — podwójny zegar giełdowy i monitor notowań (Top 20 NASDAQ + GPW Warszawa).

---

## Licencja

[MIT](LICENSE) © 2026 ostrowto
