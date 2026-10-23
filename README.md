# Coletor Apps — Warehouse Data Collection for Android

**Two warehouse floor tools in one Android app: a barcode productivity tracker that syncs to a backend, and a stock location counter that scans with the phone camera and reconciles against a spreadsheet.**

Warehouse teams count stock and log throughput on paper, then someone retypes it into Excel at the end of the shift. This app replaces both halves: operators scan with the device they already carry, the data lands in a local database immediately, and it leaves as a CSV export or an HTTP sync — no retyping, no lost sheets.

Built as a multi-module Android project so each tool is independent and can ship on its own.

---

## The two modules

### 📊 `:feature-coletor-produtividade` — productivity collector

Logs scan events on the floor and turns them into a shift report.

- Barcode entry with field validation before anything is stored
- Local-first: every record goes to **Room** immediately, so the app works with no signal
- Background **sync service** posts pending records to a REST backend when the network returns
- **CSV export** shared through a `FileProvider`, so the operator can send the shift's data from the device
- A report screen summarising what was collected
- Device identification, so records can be traced to the handset that produced them

Built on Views + RecyclerView, which keeps it light on the low-end handhelds warehouses actually buy.

### 📦 `:feature-contagem-enderecos` — stock location count

Walks an operator through counting the stock at each warehouse location.

- **Camera barcode scanning** with CameraX and **ML Kit**, no external scanner needed
- **Spreadsheet import**: load the expected location list from an `.xls` file (jxl)
- Counts stored in Room, with a repository layer and **Hilt** injection
- **CSV export** of the finished count for reconciliation
- Interface in **Jetpack Compose**, Material 3

---

## Tech stack

| Area | Technologies |
|---|---|
| **Language** | Kotlin, JDK 17 |
| **UI** | Jetpack Compose + Material 3 (`:app`, contagem) · Views + RecyclerView (coletor) |
| **Architecture** | Multi-module Gradle, repository pattern, Hilt dependency injection |
| **Persistence** | Room, with exported schemas checked into the repo |
| **Camera / scanning** | CameraX, ML Kit Barcode Scanning |
| **Networking** | Retrofit + Gson |
| **Files** | FileProvider, CSV export, `.xls` import (jxl) |
| **Build** | Gradle Kotlin DSL, ProGuard/R8 on release |
| **Tests** | JUnit unit tests, Espresso instrumentation setup |

---

## Project structure

```
.
├── app/                              Compose entry point, Hilt setup, launcher
│   └── src/main/java/com/coletor/apps/
│       ├── ColetorApplication.kt     @HiltAndroidApp
│       ├── MainActivity.kt           home screen, launches both features
│       └── ui/
├── feature-coletor-produtividade/    productivity collector
│   └── src/main/java/com/coletor/apps/coletor/
│       ├── data/                     Room: AppDatabase, ScanDao, ScanRecord
│       ├── network/                  Retrofit: ApiClient, ScanRecordApi
│       └── ...                       activities, sync service, CSV export
├── feature-contagem-enderecos/       stock location count
│   └── src/main/java/com/coletor/apps/contagem/
│       ├── data/                     Room entities, repository, CSV/XLS helpers
│       ├── di/                       Hilt modules
│       ├── domain/                   models
│       └── ui/                       Compose screens and components
└── settings.gradle.kts
```

---

## Building it

```bash
git clone https://github.com/<your-user>/Coletor-Produtividade.git
cd Coletor-Produtividade

# Point Gradle at your SDK (file is gitignored)
echo "sdk.dir=$HOME/Android/Sdk" > local.properties

./gradlew assembleDebug     # builds the APK
./gradlew test              # runs the unit tests
```

Requires the Android SDK with API 34 and JDK 17. Open it in Android Studio and it syncs as-is.

To try the location count without real data, import
[`examples/sample_locations.csv`](examples/sample_locations.csv) from the app's
**Importar** tab — twelve fictional warehouse positions.

### Pointing it at your backend

The sync backend URL is **not hard-coded**. It comes from a Gradle property:

```properties
# gradle.properties
coletorApiBaseUrl=http://10.0.2.2:8081/
```

The default (`10.0.2.2`) is the host machine as seen from the Android emulator. Override it per build:

```bash
./gradlew assembleRelease -PcoletorApiBaseUrl=https://api.example.com/
```

It reaches the app as `BuildConfig.API_BASE_URL`. If your backend runs without TLS on a private network, add its host to `app/src/main/res/xml/network_security_config.xml` — cleartext stays blocked everywhere else.

---

## Screenshots

### Home — both tools in one app

<img src="docs/screenshots/home.png" width="300">

### Productivity collector

| | |
|---|---|
| <img src="docs/screenshots/coletor-scanning.png" width="280"> | <img src="docs/screenshots/coletor-report.png" width="280"> |
| **Scanning** — each record keeps its location, work order, barcode and quantity | **Daily report** — totals for the shift, with sync and CSV export |

<img src="docs/screenshots/csv-export.png" width="300">

CSV export leaves through the Android share sheet, so the operator can send the shift from the device.

### Stock location count

| | |
|---|---|
| <img src="docs/screenshots/contagem-import.png" width="280"> | <img src="docs/screenshots/contagem-timer.png" width="280"> |
| **Spreadsheet import** — the expected location list loads from CSV or XLS | **Timed count** — each position is timed, which is what turns a count into a productivity metric |
| <img src="docs/screenshots/contagem-finish.png" width="280"> | <img src="docs/screenshots/contagem-report.png" width="280"> |
| **Finishing a position** — elapsed time and an OK / discrepancy status | **Report** — totals, average time per position, filters and CSV export |

> **A note on these captures:** the three inner screens set `FLAG_SECURE`, which blocks
> screenshots by design. These images came from a throwaway local build with that flag
> disabled; the published code keeps the protection.
>
> The sample data is fictional — the location list comes from
> [`examples/sample_locations.csv`](examples/sample_locations.csv), which you can import
> to try the app yourself.
>
> The interface ships in Portuguese (pt-BR).

---

## Need an app or a backend like this?

This one is Android, but the work behind it — offline-first storage, syncing
to a backend, turning scans into a usable export — is the kind of thing I take
on as freelance work. Start here: **[my Fiverr profile](https://www.fiverr.com/eduhz02)**, or go
straight to **[a custom Python script or service](https://www.fiverr.com/eduhz02/automate-your-repetitive-tasks-with-a-custom-python-script)** if the piece
you need is on the server side.

---

## License

MIT — see [LICENSE](LICENSE).
