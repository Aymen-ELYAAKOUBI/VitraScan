# Implementation Plan - Gemini AI Integration, Persistent Header, Theme Switcher, & Multi-Language Support

Integrate Gemini AI (via ML Kit GenAI Prompt API / Gemini AI engine) for intelligent glass tint analysis, implement a persistent top header across main tabs (Accueil, Historique, Profil & Info), add Dark/Light mode theme switching, and provide 3-language support (English, French, Arabic) with RTL layout handling.

## User Review Required

> [!IMPORTANT]
> - **Gemini AI Engine**: Add a new `GeminiTintAnalysisEngine` powered by Gemini AI (ML Kit GenAI Prompt API / Gemini) to analyze glass images, compute VLT percentages, and provide professional glass diagnostics.
> - **Global Header**: Pin the top app bar (VS logo, app name, and context actions) at the top of the main tabs (Accueil, Historique, Profil & Info) in the main Scaffold so it remains fixed and does not scroll away.
> - **Theme Support**: Add Dark and Light mode toggles to the Settings screen with dynamic color palette switching.
> - **Languages**: Add French, English, and Arabic language switching in Settings, including RTL layout direction support for Arabic.

## Proposed Changes

### AI Engine
#### [NEW] [GeminiTintAnalysisEngine.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ai/GeminiTintAnalysisEngine.kt)
- Implement `TintAnalysisEngine` using Gemini AI (ML Kit GenAI Prompt API or Gemini API) to process images of glass and return accurate VLT percentage, tint category, and diagnostic analysis.

### App State & Settings
#### [NEW] [SettingsViewModel.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/viewmodel/SettingsViewModel.kt)
- Manage app preferences:
  - `isDarkMode` (Boolean)
  - `currentLanguage` (String: "fr", "en", "ar")
  - `aiEngineType` (Gemini vs TFLite)

### UI & Navigation
#### [MODIFY] [NavGraph.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ui/screens/NavGraph.kt)
- Move the top header bar into the main `Scaffold` top bar area when `isTabActive` is true, ensuring it stays fixed at the top across Accueil, Historique, and Profil & Info.
- Support RTL layout configuration for Arabic.

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ui/screens/HomeScreen.kt)
- Remove duplicate scrolling top bar (now in global scaffold header).

#### [MODIFY] [HistoryScreen.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ui/screens/HistoryScreen.kt)
- Remove duplicate scrolling top bar.

#### [MODIFY] [SettingsScreen.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ui/screens/SettingsScreen.kt)
- Add Gemini AI engine selector / toggle.
- Add Dark / Light theme selector.
- Add Language selector (French, English, Arabic).

#### [MODIFY] [Theme.kt](file:///C:/Users/user/AndroidStudioProjects/VitraScan/app/src/main/java/com/tintcheck/app/ui/theme/Theme.kt)
- Update theme composable to accept `darkTheme` parameter.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:testDebugUnitTest` to ensure unit tests pass.

### Manual Verification
- Deploy app to emulator/device.
- Verify Gemini AI analysis in the scanner/analysis flow.
- Verify that the header remains fixed at the top when scrolling through Accueil, Historique, and Profil & Info.
- Test switching between Dark Mode and Light Mode in Settings.
- Test switching between French, English, and Arabic languages in Settings (including verifying Arabic RTL layout).
