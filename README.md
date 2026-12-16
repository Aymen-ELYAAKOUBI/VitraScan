# VitraScan

**Smart Glass Analysis** — an Android application for inspecting automotive glass photos and estimating Visible Light Transmission (VLT).

VitraScan helps users capture or select a vehicle-glass image, review its quality, run an analysis workflow, and keep a local history of previous results. The app presents VLT as an **estimate**, not as a certified photometer measurement.

## Overview

- **Platform:** Android
- **Language:** Kotlin
- **UI:** Jetpack Compose and Material 3
- **Application ID:** `com.tintcheck.app`
- **Minimum Android version:** Android 10 (API 29)
- **Target SDK:** API 37 (as configured in this repository)
- **Current version:** 1.0.0

## Features

- **Camera capture:** Take glass photos through CameraX.
- **Gallery import:** Select an existing image for analysis.
- **Image quality workflow:** A dedicated screen for reviewing image quality before analysis.
- **VLT estimate and tint classification:** Display an estimated VLT percentage and a descriptive tint category.
- **Multiple analysis paths:** The analysis layer supports an embedded LiteRT/TensorFlow Lite model when the expected model asset is available, an image-luminance heuristic when it is not, and an explicitly labelled demo fallback when an image cannot be processed.
- **Results and history:** Review analysis results and access previously saved records.
- **Local persistence:** Store analysis history in a local SQLite database.
- **Modern interface:** Compose-based screens, Material 3 components, and app theming.

## How the analysis works

VitraScan defines a common `TintAnalysisEngine` interface and currently includes these implementations:

| Engine | Behaviour |
| --- | --- |
| LiteRT / TensorFlow Lite | Attempts to load `app/src/main/assets/models/tintcheck_model.tflite` and run image inference. |
| Image heuristic | If the model is unavailable but a real image can be decoded, estimates VLT using image luminance analysis. |
| Demo fallback | Returns a clearly marked demo result when a usable image cannot be decoded. |

### Model status and limitations

The repository's analysis code expects a model at:

```
app/src/main/assets/models/tintcheck_model.tflite
```

The model file is not present in the current repository tree. Therefore, a real on-device model inference result requires the correctly trained and integrated model asset. Without it, the app may use the image-based heuristic; if image decoding fails, it falls back to **DEMO MODE**.

VLT values produced by the model or image heuristic are indicative estimates. They are **not certified measurements** and should not be used as a substitute for calibrated measuring equipment or official compliance testing.

## Technology stack

- Kotlin
- Android SDK
- Jetpack Compose
- Material 3
- Navigation Compose
- CameraX
- Kotlin Coroutines and Flow
- SQLite (Android SQLite APIs)
- Coil Compose
- TensorFlow Lite / LiteRT integration code
- Google Generative AI SDK dependency (Gemini engine code is present; a valid API key and working configuration are required for live API use)

## Project structure

```
app/
└── src/
    ├── main/
    │   ├── java/com/tintcheck/app/
    │   │   ├── ai/             # Analysis engines, image analysis and VLT classification
    │   │   ├── data/           # Database, entities and repository
    │   │   ├── ui/screens/     # Compose screens and navigation
    │   │   ├── ui/theme/       # App theme, colors and typography
    │   │   ├── viewmodel/      # Screen state and presentation logic
    │   │   └── MainActivity.kt
    │   └── res/                # Android resources
    └── test/                   # Local unit tests
```

## Getting started

### Requirements

- Android Studio with Android SDK support
- JDK compatible with the project's Android Gradle Plugin
- Android SDK Platform 37 (the configured compile/target SDK)
- An Android device or emulator running Android 10 (API 29) or newer

### Open and run

1. Clone the repository:

   ```bash
   git clone https://github.com/Aymen-ELYAAKOUBI/VitraScan.git
   cd VitraScan
   ```

2. Open the project in Android Studio and allow Gradle to sync.
3. Connect an Android device or start an emulator.
4. Run the `app` configuration.

### Build from the command line

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
```

The debug APK is generated under:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Running tests

Run local unit tests with:

```bash
./gradlew test
```

Run connected Android tests with:

```bash
./gradlew connectedAndroidTest
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The repository includes unit tests for VLT classification boundaries, demo fallback behaviour, and analysis data. These commands describe how to run the tests; test results depend on the environment in which they are executed.

## Privacy and permissions

The Android manifest currently declares camera permission for the camera workflow. Analysis history is stored locally using the app's SQLite database implementation.

## Disclaimer

VitraScan is an informational software project. Its image-based VLT outputs are estimates and are not a certified optical measurement, legal determination, or replacement for professional testing equipment.

## Author

Developed by [Aymen ELYAAKOUBI](https://github.com/Aymen-ELYAAKOUBI).

---

If you find an issue or have a suggestion, feel free to open a GitHub issue.
