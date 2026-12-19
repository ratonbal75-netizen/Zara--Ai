# ZARA AI — Android starter project

This is a buildable native Android starter for the ZARA AI assistant.

## Included
- Native Android voice input using the device speech-recognition service.
- One native Text-to-Speech output path.
- Launch YouTube, WhatsApp, Facebook and Google Maps when installed.
- Google web search and YouTube search.
- WhatsApp message handoff: opens WhatsApp with a prepared message for the user to review and send.
- GitHub Actions workflow that builds a debug APK automatically.

## Important limitations
This starter is not yet a full phone-control assistant. Android does not allow an ordinary app to silently control every app or setting. WhatsApp sending requires the user to review and tap Send. Always-listening wake word, background microphone, calls/SMS automation, camera AI and persistent cloud memory are not included.

Gemini API is not embedded in this APK. Do not put a Gemini API key in Android source code or in a public GitHub repository. A secure server-side proxy is needed before adding Gemini chat.

## Build the APK on GitHub using your phone
1. Create or open your GitHub repository.
2. Upload the **contents** of this ZIP so that `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/` and `.github/` are at the repository root.
3. Commit the uploaded files.
4. Open the repository's **Actions** tab.
5. Select **Build ZARA AI APK** and wait for the workflow to finish.
6. Open the successful workflow run, then download the `ZARA-AI-debug-apk` artifact.

The workflow uses Gradle 8.11.1 and Android Gradle Plugin 8.10.1.
