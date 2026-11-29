# ElderAssist (VoiceNav)

An elder-friendly Android voice & text navigation assistant built with **Kotlin** and **Jetpack Compose**, supporting **English**, **Hindi**, and **Marathi**, alongside a Dockerized interactive web preview and APK download portal.

---

## Quick Start with Docker (Port 3000)

Runs cleanly with **no `.env` file** and **no secret keys required**:

```bash
docker compose up --build
```

Then open **http://localhost:3000** in your browser to:
- Try the interactive **ElderAssist** voice/text preview across English, Hindi, and Marathi.
- Test offline commands and optional Gemini AI fallback (`"Gemini API key is not set"` notice when `.env` is omitted).

### Environment Variables (`.env.example`)
If you also want Gemini AI fallback for unfamiliar phrases in Docker or local APK builds:
- Copy `.env.example` to `.env` (optional) and set `GEMINI_API_KEY`.
- Without `GEMINI_API_KEY`, the app starts normally on its main screen, local commands work offline, and AI fallback politely reports that the Gemini API key is not set.

---

## Android Build & Testing

### Prerequisites
- JDK 17+ (verified with OpenJDK 21)
- Android SDK Platform `36.1` (`minSdk = 29`, `targetSdk = 36`)

### Local Configuration (`local.properties`, git-ignored)
Add your Android SDK path and optional Gemini API key / release keystore in `local.properties` (never commit secrets):

```properties
sdk.dir=/path/to/Android/sdk
GEMINI_API_KEY=your_gemini_api_key_here
```

### Build & Test Commands
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug / release APKs
./gradlew assembleDebug assembleRelease

# Run Android lint
./gradlew lintDebug
```

---

## Permissions & Privacy

- **First-launch batch setup:** Requests Microphone (`RECORD_AUDIO`), Contacts (`READ_CONTACTS`), and Calling (`CALL_PHONE`) together cleanly.
- **Confirmed actions:** Calls and contact changes always require explicit confirmation before executing.
- **No secret keys in Git:** API keys stay strictly in git-ignored `local.properties` or runtime environment variables.
