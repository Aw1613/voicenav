<div align="center">

<img src="assets/logo.png" alt="ElderAssist Logo" width="100%" />

# ElderAssist

**An elder-friendly, voice-and-text-first Android navigation assistant — in English, Hindi & Marathi.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk%2029%20%7C%20targetSdk%2036-3DDC84?logo=android&logoColor=white)
![Node.js](https://img.shields.io/badge/Node.js-22--alpine-339933?logo=nodedotjs&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Version](https://img.shields.io/badge/version-0.2.0-blue)

[▶ Watch the Demo](https://youtu.be/v9RcaAT5df4?si=NGl0jxZGhas71FX9) · [Quick Start](#-quick-start) · [Features](#-features)

</div>

---

## 🎬 Demo Video

[![ElderAssist Demo](https://img.youtube.com/vi/v9RcaAT5df4/maxresdefault.jpg)](https://youtu.be/v9RcaAT5df4?si=NGl0jxZGhas71FX9)

> Click the thumbnail to watch on YouTube: https://youtu.be/v9RcaAT5df4?si=NGl0jxZGhas71FX9

---

## 📖 Overview

**ElderAssist** (also referenced as **VoiceNav** in older docs and the remote repo `Aw1613/voicenav`) is an Android assistant built with **Kotlin** and **Jetpack Compose** that lets elderly users control their phone with simple voice or text commands. It supports **English (en-IN)**, **Hindi (hi-IN)** and **Marathi (mr-IN)**.

The project also ships with a **zero-dependency, Dockerized Node.js web preview** and an **APK download portal**.

**Team:** Team Legendry Kadu

| App metadata | Value |
|---|---|
| `applicationId` | `com.elderassist.app` |
| `versionName` / `versionCode` | `0.2.0` / `1` |
| `minSdk` / `targetSdk` / `compileSdk` | `29` / `36` / `36.1` |

---

## ✨ Features

### 🗣️ Multilingual voice & text commands (offline-first)
- A deterministic parser (`CommandParser.kt`) and router (`IntentRouter.kt`) handle commands **locally, without internet**, in English, Hindi and Marathi — including polite prefixes like "please", "kripya", "कृपया", "जरा".
- **Settings:** Wi-Fi, Bluetooth, Hotspot/Tethering, Mobile Data, Airplane Mode, Display/Brightness, Sound/Volume, Accessibility, Battery Saver, General Settings
- **System navigation:** Home, Back, Recents, Cancel/Stop
- **Contacts:** open, search, create, rename
- **Communication:** phone calls, WhatsApp voice/video calls, SMS/messaging
- **Apps:** launch installed apps (WhatsApp, YouTube, Chrome, Messages, Dialer, Photos, Play Store, etc.)

### 🤖 Optional Gemini AI fallback & bounded UI navigation
- Unmatched phrases can fall back to the **Gemini REST API** (`GeminiClient.kt`) using structured JSON output (`responseMimeType = "application/json"`).
- Model fallback chain: `GEMINI_MODEL` → `gemini-3.5-flash-lite` → `gemini-3.5-flash` → `gemini-flash-latest`.
- **Experimental bounded UI navigation** (`GeneralNavigationAgent.kt`) via `ElderAssistAccessibilityService.kt`:
  - capped at **5 steps**
  - minimum confidence **0.85** (**0.70** for AI intent)
  - **15 s** snapshot freshness (`ActionPolicy.kt`)
- **Zero-key graceful startup:** works out of the box without `GEMINI_API_KEY`; offline commands succeed and the AI fallback politely tells the user the key isn't configured.

### 📱 9 Jetpack Compose screens
| Screen | What it does |
|---|---|
| **Home (Voice Guide)** | Quick settings, mic/text assistant bar, language popup |
| **Master AI** | Toggle Master AI, experimental AI navigation, Accessibility setup |
| **Settings & Navigation** | Direct buttons for settings destinations and Home/Back/Recents |
| **Contacts** | Search, create, rename and disambiguate contacts |
| **Voice & Language** | Mic test, language selector (en-IN, hi-IN, mr-IN), TTS toggle, speech speed (Slow 0.78x / Normal 0.95x), feedback verbosity (Every action / Important only) |
| **Permissions & Privacy** | Runtime permission & Accessibility status controls |
| **Activity History** | Last 100 actions stored locally via Room (`ElderAssistDatabase`), with clear-history option |
| **Help & Tutorials** | Spoken example phrases with one-tap "Try command" |
| **App Settings** | Theme (Light/Dark/System), text scale (Default 1.0x / Large 1.15x / Extra Large 1.30x), haptics, TTS, notifications, reset preferences |

### 🌐 Interactive web preview & APK portal
- Live, interactive 9-screen mobile UI replica in the browser with sample command chips
- Demo videos: `callfeat.mp4`, `langfeat.mp4`, `settingfeat.mp4`, `whatsfeat.mp4`
- Local + Gemini command testing (`POST /api/interpret`)
- Health check (`GET /api/health`)
- APK download endpoint (`GET /download/elderassist.apk`)

---

## 🔐 Permissions & Privacy

- **Batched first-launch runtime permission onboarding** (`MainActivity.kt`): `RECORD_AUDIO`, `READ_CONTACTS`, `CALL_PHONE`.
- **Explicit confirmation dialog** (`PendingConfirmation`) before calls (`PlaceCall`, `PlaceWhatsAppCall`) and contact writes (`CreateContact`, `RenameContact`), plus multi-match contact disambiguation.
- **Phone number masking** (`ActionPolicy.maskPhoneLast4`) and **PII redaction** in activity history.
- **Sensitive package exclusion:** `com.android.packageinstaller`, `com.android.permissioncontroller`, `com.android.keyguard`, `com.android.biometric`, Wallet, PhonePe, Google Pay, Paytm — plus keywords: `bank`, `wallet`, `pay`, `upi`, `auth`, `biometric`, `keyguard`, `lockscreen`, `password`, `credential`.
- Activity history is stored **locally only** (last 100 actions) and can be cleared anytime.

---

## 🧰 Tech Stack

| Layer | Technologies |
|---|---|
| **Android** | Kotlin 2.2.10, Android Gradle Plugin 9.2.0, Gradle Wrapper 9.4.1, KSP 2.2.10-2.0.2, Java 17 |
| **UI** | Jetpack Compose (BOM 2026.05.00), Material 3, Material Icons Extended, Navigation Compose 2.9.0 |
| **Persistence & concurrency** | Room 2.7.0, DataStore Preferences 1.1.4, Kotlinx Coroutines 1.10.2, Kotlinx Serialization JSON 1.8.1 |
| **Testing** | JUnit 4.13.2, kotlinx-coroutines-test, AndroidX JUnit 1.2.1, Espresso 3.6.1, Compose UI Test |
| **Web & container** | Node.js 22-alpine (built-in `node:http`, `node:fs`, `node:path`, `node:url` — zero npm dependencies), Docker & Docker Compose |

---

## 🗂️ Repository Structure

```text
.
├── app/
│   ├── build.gradle.kts            # App module config, BuildConfig secrets, release signing
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml # Permissions, <queries> for apps/settings, MainActivity
│       │   ├── java/com/elderassist/app/
│       │   │   ├── accessibility/  # AccessibilityService, TreeReader, NodeLocator, Executor
│       │   │   ├── core/           # Localization (EN/HI/MR), models, ActionPolicy, AppResult
│       │   │   ├── data/history/   # Room DB & ActivityHistoryRepository
│       │   │   ├── execution/      # ActionDispatcher, ActionValidator, ActionVerifier, IntentExecutor, TaskRunner
│       │   │   ├── feature/        # HomeViewModel, contacts, settings, voice (STT/TTS)
│       │   │   ├── intelligence/   # CommandParser, IntentRouter, GeminiClient, GeneralNavigationAgent
│       │   │   ├── permissions/    # PermissionStateRepository
│       │   │   ├── presentation/   # Compose app, 9 screens, components, SunlitTheme
│       │   │   └── settings/       # DataStore preferences (AppSettings)
│       │   └── res/                # Strings, themes, accessibility service XML
│       └── test/java/com/elderassist/app/
│           ├── ActionPlannerTest.kt
│           ├── ActionValidatorTest.kt
│           ├── ActivityHistorySanitizationTest.kt
│           ├── CommandParserTest.kt
│           ├── GeminiSchemaValidationTest.kt
│           └── IntentRouterTest.kt
├── gradle/libs.versions.toml       # Version catalog
├── web/
│   ├── server.mjs                  # Node.js HTTP server (port 3000)
│   └── public/
│       ├── index.html              # Landing page + interactive 9-screen Android replica
│       └── *.mp4                   # Feature demo clips
├── .env.example                    # Optional PORT, GEMINI_API_KEY, GEMINI_MODEL
├── Dockerfile                      # node:22-alpine image copying web/
└── docker-compose.yml              # Exposes 3000:3000
```

---

## 📋 Prerequisites

- **Web preview:** Docker & Docker Compose, *or* Node.js 22+ (no `npm install` needed)
- **Android app:** JDK 17+ and Android SDK 36.1
- **Optional:** a Gemini API key to enable the AI fallback

---

## 🚀 Quick Start

### Option 1 — Docker Compose (web preview)

```bash
# Optional: configure Gemini API key for AI fallback
cp .env.example .env

# Build and start the web preview portal on http://localhost:3000
docker compose up --build

# Run detached / stop
docker compose up -d --build
docker compose down
```

### Option 2 — Standalone Docker

```bash
docker build -t elderassist-web .
docker run --rm -p 3000:3000 -e GEMINI_API_KEY="your_key" elderassist-web
```

### Option 3 — Local Node.js

```bash
# Node.js v22+ recommended, no npm install required
node web/server.mjs
```

### Option 4 — Android app

```bash
# Install the debug APK onto a connected device/emulator
./gradlew installDebug

# or via adb directly
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## ⚙️ Configuration

### Web / Docker (`.env` is optional — copy from `.env.example`)

| Variable | Default | Description |
|---|---|---|
| `PORT` | `3000` | Port the web server listens on |
| `GEMINI_API_KEY` | — | Optional; enables the Gemini AI fallback |
| `GEMINI_MODEL` | `gemini-3.5-flash-lite` | Preferred Gemini model |

### Android (`local.properties`, git-ignored)

```properties
sdk.dir=/path/to/Android/sdk
GEMINI_API_KEY=your_gemini_api_key_here
GEMINI_MODEL=gemini-3.5-flash-lite

# Optional release signing (can also be passed via environment variables)
RELEASE_STORE_FILE=keystore/elderassist-release.jks
RELEASE_STORE_PASSWORD=your_store_password
RELEASE_KEY_ALIAS=your_key_alias
RELEASE_KEY_PASSWORD=your_key_password
```

> `local.properties`, `.env`, `*.apk` and `keystore/` are all in `.gitignore`.

---

## 🔨 Build, Test & Verify

### Android

```bash
# Run all JVM unit tests (6 test suites)
./gradlew testDebugUnitTest

# Run Android Lint checks
./gradlew lintDebug

# Build debug and release APKs
./gradlew assembleDebug
./gradlew assembleRelease
# or both together
./gradlew assembleDebug assembleRelease

# Build Android App Bundle (AAB)
./gradlew bundleRelease
```

### Web endpoints

```bash
# Health check (returns status, geminiConfigured, apkAvailable)
curl http://localhost:3000/api/health

# Test command interpretation API
curl -X POST http://localhost:3000/api/interpret \
  -H "Content-Type: application/json" \
  -d '{"command":"Open Wi-Fi","language":"ENGLISH"}'
```

### Bundle the APK for the web download portal

`/download/elderassist.apk` serves `web/public/elderassist.apk` when present (otherwise it returns `404 {"error":"Android APK is not bundled yet."}`).

```bash
./gradlew assembleRelease
cp app/build/outputs/apk/release/app-release.apk web/public/elderassist.apk
```

---

## 👥 Team

Built by **Team Legendry Kadu**.

---

<div align="center">

▶ **[Watch the demo on YouTube](https://youtu.be/v9RcaAT5df4?si=NGl0jxZGhas71FX9)**

</div>
