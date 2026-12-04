# VitraScan — Comprehensive App Architecture & Feature Report

VitraScan (rebranded from TintCheck) is an advanced Android application built with **Jetpack Compose** and **Material 3**, designed for smart glass diagnostics and VLT (Visible Light Transmission) analysis.

---

## 1. Architecture & Tech Stack

- **UI Framework**: Jetpack Compose with Material 3 design system, custom dark/light theme (`Theme.kt`), custom animations, and responsive layouts.
- **Navigation**: Jetpack Navigation Compose (`NavGraph.kt`) managing seamless transitions across screens with custom enter/exit animations.
- **Asynchronous Processing**: Kotlin Coroutines & `StateFlow` / `Flow` for reactive state management.
- **Database & Persistence**: SQLite Database Helper / ORM (`VitraScanDatabase`, `AnalysisRepository`, `AnalysisEntity`) for storing and retrieving past analysis reports offline.
- **Camera & Hardware**: CameraX API (`CameraScreen.kt`) for high-resolution photo capture and live preview feed.
- **Image Processing & Coil**: Coil Compose for asynchronous image loading and caching (`AsyncImage`).

---

## 2. Screen Inventory & User Flows

1. **Splash Screen (`SplashScreen.kt`)**:
   - Initial branded launch screen with smooth animations transitioning to Home.
2. **Home Screen (`HomeScreen.kt`)**:
   - Dashboard displaying today's date, inspector greeting, summary statistics of recent scans, quick access buttons to Scan / Camera, Gallery, History, and Settings.
3. **Camera Screen (`CameraScreen.kt`)**:
   - CameraX viewfinder with capture controls, flash toggle, and image capture pipeline.
4. **Gallery Screen (`GalleryScreen.kt`)**:
   - Image picker to select glass photos from device storage.
5. **Quality Validation Screen (`QualityValidationScreen.kt`)**:
   - Inspects captured or selected images for proper lighting, blur detection, and alignment before analysis.
6. **Analysis Screen (`AnalysisScreen.kt`)**:
   - Real-time processing screen running the AI/TFLite model to evaluate glass transparency and VLT.
7. **Results Screen (`ResultsScreen.kt`)**:
   - Detailed visual breakdown of the analysis: VLT percentage gauge, official tint category bar code, pass/fail status, and options to share or save report.
8. **History Screen (`HistoryScreen.kt`)**:
   - Chronological list of saved past scans with thumbnails, timestamps, and VLT scores. Supports searching, clearing history, and item deletion.
9. **Analysis Details Screen (`AnalysisDetailsScreen.kt`)**:
   - Full expanded view of a specific historical record with options to export/share text reports.
10. **Settings / Profile Screen (`SettingsScreen.kt`)**:
    - App info, academic context (OFPPT M205 project), model specifications, and forthcoming preference controls.

---

## 3. AI & Analysis Engine

- **Analysis Interface (`TintAnalysisEngine.kt`)**:
  - Abstract contract for glass analysis engines.
- **LiteRT / TFLite Engine (`LiteRtTintAnalysisEngine.kt`)**:
  - On-device machine learning inference engine utilizing TensorFlow Lite / LiteRT models to process bitmap image data and compute VLT percentages.
- **Demo Engine (`DemoTintAnalysisEngine.kt`)**:
  - Fallback / simulation engine for testing and offline demonstration.
- **VLT Classifier (`VltClassifier.kt`)**:
  - Categorizes VLT percentages into official tint levels (Very clear, Lightly tinted, Moderately tinted, Dark, Limousine/Privacy) and assigns color-coded indicators.
- **Image Analyzer (`ImageAnalyzer.kt`)**:
  - Preprocesses bitmaps (resizing, normalization, color channel extraction) for neural network inference.

---

## 4. Planned Enhancements (Current Implementation Plan)

- **Gemini AI Integration**: Adding Gemini AI (via ML Kit GenAI Prompt API) for advanced natural language & visual glass diagnostics.
- **Persistent Global Header**: Pinned app header across main tabs (Accueil, Historique, Profil & Info).
- **Dark / Light Mode**: Dynamic theme switching.
- **Multi-Language Support**: French, English, and Arabic with RTL layout support.
