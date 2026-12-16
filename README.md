# VitraScan — Smart Glass Analysis

<p align="center">
  <strong>Android application for automotive-glass image analysis and Visible Light Transmission (VLT) estimation.</strong>
  <br />
  Built with Kotlin, Jetpack Compose, Material 3 and CameraX.
</p>

<p align="center">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" />
  <img alt="Language" src="https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white" />
  <img alt="UI" src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" />
  <img alt="Min SDK" src="https://img.shields.io/badge/Min%20SDK-29-informational" />
  <img alt="License" src="https://img.shields.io/badge/License-See%20Repository-lightgrey" />
</p>

---

## What is VitraScan?

VitraScan is an Android project that provides a guided workflow for inspecting automotive-glass photographs and estimating their Visible Light Transmission (VLT). A user can capture a photo or choose one from the device, review image quality, run the available analysis path, and save the result to a local history.

The project focuses on combining a modern Android interface with image-processing and machine-learning integration points.

> **Important:** VitraScan provides indicative software estimates. It is not a calibrated optical instrument and does not certify legal or regulatory compliance.

## Features

| Area | What the application provides |
| --- | --- |
| Image input | Capture an image using CameraX or select an existing image. |
| Quality checks | Evaluate image brightness and a simple sharpness/blur indicator before analysis. |
| VLT estimation | Run the configured analysis pipeline and display an estimated VLT percentage. |
| Tint classification | Map the estimated value to one of five project classification bands. |
| Results | Present the estimate, classification and information about the analysis path used. |
| Local history | Save, view and delete previous analysis records using SQLite-backed storage. |
| Android UI | Compose screens, Material 3 components and app theming. |

## Analysis pipeline

The analysis layer is built around the `TintAnalysisEngine` interface. The current code contains multiple paths:

1. **LiteRT / TensorFlow Lite path** — attempts to load a model from `app/src/main/assets/models/tintcheck_model.tflite`, preprocess the image as a 224 × 224 RGB tensor, and run inference.
2. **Image-processing fallback** — when the model is unavailable, a real image can be processed using a central-region luminance heuristic to produce an indicative estimate.
3. **Demo fallback** — if a usable image cannot be decoded, the app returns a clearly labelled demo result rather than presenting it as a real image analysis.

### Model availability

The expected model asset is not included in the current repository tree. Consequently, a fresh checkout does not contain the trained model needed for genuine on-device model inference. To enable that path, add a compatible model at:

```
app/src/main/assets/models/tintcheck_model.tflite
```

The integration code expects:

| Tensor | Expected shape | Type |
| --- | --- | --- |
| Input | `[1, 224, 224, 3]` | Float32 RGB, normalized to [0, 1] |
| Output | `[1, 1]` | Float32 VLT estimate, 0–100 |

These are the integration requirements documented in the code; they do not imply that a trained model is currently shipped with this repository.

### VLT classification bands

The application maps estimates to the following project categories:

| VLT estimate | Category |
| ---: | --- |
| 70–100% | Très claire |
| 50–69% | Légèrement teintée |
| 30–49% | Moyennement teintée |
| 15–29% | Fortement teintée |
| 0–14% | Très fortement teintée |

These bands are application classifications, not statements of current road-traffic law.

## Technology

- **Language:** Kotlin
- **UI:** Jetpack Compose and Material 3
- **Navigation:** Navigation Compose
- **Camera:** CameraX
- **Image loading:** Coil Compose
- **Concurrency/state:** Kotlin Coroutines and Flow
- **Local persistence:** Android SQLite APIs
- **Analysis integration:** TensorFlow Lite / LiteRT integration code
- **Generative AI integration:** Google Generative AI SDK dependency and a Gemini analysis engine implementation
- **Tests:** JUnit and AndroidX test dependencies

## Architecture at a glance

The codebase is organized around these application areas:

```text
app/src/main/java/com/tintcheck/app/
├── ai/             # Analysis engines, image processing and VLT classification
├── data/
│   ├── database/   # SQLite database helper
│   ├── entity/     # Analysis record model
│   └── repository/ # Analysis history access
├── ui/
│   ├── screens/    # Compose screens and navigation
│   └── theme/      # App theme and visual styling
├── viewmodel/      # UI state and presentation logic
└── MainActivity.kt
```

## Run locally

### Requirements

- Android Studio with Android SDK support
- JDK 11-compatible toolchain
- Android SDK Platform 37
- Android device or emulator running Android 10 (API 29) or later

### Clone

```bash
git clone https://github.com/Aymen-ELYAAKOUBI/VitraScan.git
cd VitraScan
```

Open the project in Android Studio, allow Gradle to sync, then run the `app` configuration on a connected device or emulator.

### Build a debug APK

**Windows PowerShell:**

```powershell
.\gradlew.bat :app:assembleDebug
```

**macOS / Linux:**

```bash
./gradlew :app:assembleDebug
```

The APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Tests

Run local unit tests:

```bash
./gradlew test
```

Run instrumented tests on a connected Android device or emulator:

```bash
./gradlew connectedAndroidTest
```

On Windows, replace `./gradlew` with `gradlew.bat`.

The repository includes unit tests for VLT classification boundaries, classification accent colours, demo fallback behaviour and analysis data. The commands above run the tests; no test pass result is claimed by this README.

## Permissions and data

- The Android manifest declares the **Camera** permission for the camera capture workflow.
- Analysis history is stored locally using the app's SQLite database implementation.

## Current limitations

- The trained `.tflite` model is not included in the repository.
- The image-luminance path is a heuristic, not a physical VLT measurement.
- Gemini live analysis requires a valid API key and appropriate configuration; the presence of the engine code or SDK dependency alone does not mean a live service is configured.
- Results should be treated as informational estimates only.

## Author

**Aymen ELYAAKOUBI**

- GitHub: [@Aymen-ELYAAKOUBI](https://github.com/Aymen-ELYAAKOUBI)
- Portfolio: [my-portfolio-beta-eight-27.vercel.app](https://my-portfolio-beta-eight-27.vercel.app/)

---

If you encounter a problem or have a suggestion, please open an issue in this repository.
