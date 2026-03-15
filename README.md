# SkillBoost AI

A modern, student-friendly Android app that combines a **Resume Builder**, **Freelance Proposal Generator**, **Study Planner**, **Homework Solver**, and **Voice Note Summariser** — all free, all offline-first, with optional on-device AI support.

---

## Features

| Tab | Description |
|-----|-------------|
| 📄 **Resume** | Build professional resumes from structured fields; export as Markdown or plain text |
| 📋 **Proposals** | Generate freelance proposals with client details, scope, timeline, and tone |
| 📅 **Planner** | Create weekly study schedules with per-subject checklists |
| 💡 **Solver** | Get guided solutions for math problems, short answers, and essay outlines |
| 🎙️ **Voice** | Record voice notes, auto-transcribe, and produce concise summaries |

### Two generation modes (side-by-side)
Every screen offers a segmented control to switch between:

- **Templates mode** — Instant, fully offline, no setup required. Uses deterministic templates and rule-based engines.
- **On-device AI mode** — Optional local LLM support (disabled by default). No API keys, no cloud, no cost. See [Enabling On-device AI](#enabling-on-device-ai) below.

---

## Tech Stack

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **Navigation Compose** with bottom navigation bar
- **MVVM** — ViewModel + StateFlow UI state
- **Room** for local history/drafts (resume, proposals, plans, Q&A, voice notes)
- **DataStore** for settings (theme, AI enabled flag, model path)
- Manual dependency injection (`AppContainer`) — lightweight, no Hilt required
- **Android SpeechRecognizer** for on-device voice transcription (no API key)

---

## Build & Run

### Prerequisites
- Android Studio Hedgehog (2023.1) or newer
- JDK 17
- Android SDK with compileSdk 35

### Clone and open
```bash
git clone https://github.com/Samarali-lab/skillboost-ai.git
```
Open the root folder in Android Studio. Gradle will sync automatically.

### Build a Debug APK
**Via Android Studio:**
`Build > Build Bundle(s) / APK(s) > Build APK(s)`

**Via command line:**
```bash
cd skillboost-ai
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Build a Release APK
```bash
./gradlew assembleRelease
```
> For a signed release APK, generate a keystore and configure `signingConfigs` in `app/build.gradle.kts` before running this command.

### Run tests
```bash
./gradlew test
```

---

## Enabling On-device AI

On-device AI is **disabled by default**. All five features work perfectly in Templates mode without any setup.

To enable on-device AI:

1. **Download a GGUF-format model** (free options):
   - [Phi-2 Q4](https://huggingface.co/TheBloke/phi-2-GGUF) (2.8 GB, runs on most phones)
   - [Gemma-2B Q4](https://huggingface.co/bartowski/gemma-2-2b-it-GGUF) (~1.5 GB)
   - [Llama-3.2-1B Q4](https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF) (~0.8 GB)

2. **Copy the `.gguf` file to your device storage**, e.g.:
   ```
   /sdcard/models/phi-2.gguf
   ```

3. **Open the app → Settings tab** → enter the full file path under "Model file path".

4. **Toggle "Enable On-device AI"** to on.

5. On any feature screen, select **On-device AI** mode and tap Generate.

> **Note:** The current release uses a `StubLlmEngine` that explains setup steps rather than running real inference. A production integration requires adding llama.cpp Android JNI bindings (see `StubLlmEngine.kt` for the integration point).

---

## Project Structure

```
app/src/main/java/com/samarali/skillboostai/
├── MainActivity.kt
├── SkillBoostApp.kt
├── navigation/           # NavGraph + BottomNavItem
├── ui/
│   ├── theme/            # Material 3 color scheme + typography
│   ├── components/       # ModeSelector, OutputCard, GenerateButton, AiDisabledCard
│   ├── resume/           # ResumeScreen + ResumeViewModel
│   ├── proposal/         # ProposalScreen + ProposalViewModel
│   ├── planner/          # PlannerScreen + PlannerViewModel
│   ├── solver/           # SolverScreen + SolverViewModel
│   ├── voice/            # VoiceScreen + VoiceViewModel
│   └── settings/         # SettingsScreen + SettingsViewModel
├── data/
│   ├── db/               # Room database, entities, DAOs
│   └── datastore/        # AppSettings (DataStore)
├── domain/
│   ├── templates/        # ResumeTemplateEngine, ProposalTemplateEngine, etc.
│   └── llm/              # LocalLlmEngine interface + StubLlmEngine
└── di/                   # AppContainer (manual DI)
```

---

## License

MIT — see LICENSE file.
