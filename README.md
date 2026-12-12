# KLAUS — Native Android Assistant

**Status: v0.1 source starter, not yet built or device-tested.** This is a real Kotlin Android project, not an APK. Built for Galaxy Tab S8 and other Android 8+ devices.

## Included
- Push-to-talk Android speech recognition (device speech engine may use internet)
- Android text-to-speech with UK English preference
- Local command router: open Chrome/settings, volume adjustment, greetings
- Opt-in Accessibility Service for visible-text taps, scroll and text entry
- GitHub Actions workflow to compile and publish a debug APK artifact

## Not yet implemented
- Always-on "Hey Klaus" wake word or background service
- Reliable voice interaction while other apps are foregrounded
- Gemini/OpenAI model calls, provider switching, memory, Hindi/Hinglish tuning
- Sensitive-action confirmation workflow, autonomous browser execution, desktop client

**Important limitation:** Push-to-talk currently opens Android's speech recognition UI and returns to KLAUS before executing a command. Consequently, screen commands targeting other apps are not reliably usable until an overlay/background control mechanism is built. Do not treat this as a finished assistant.

## Build on GitHub (tablet only)
1. Create or open your GitHub repository.
2. Upload **all project files and directories** at the repository root. GitHub's web uploader may not support directory selection reliably on mobile; use GitHub's web editor or a mobile Git client that can commit a directory tree. The archive is a source ZIP, not a GitHub-ready single-file upload.
3. In GitHub → **Actions** → **Build Android APK**, run the workflow, or wait for the push-triggered run.
4. If the build succeeds, open the run → **Artifacts** → download `klaus-debug-apk`, unzip, and install `app-debug.apk`.
5. Launch KLAUS, grant microphone permission. For accessibility commands, manually enable KLAUS in Android Settings → Accessibility → Installed apps.

## Privacy and security
No API keys or tokens are included. Do not commit credentials. No network permissions are declared. Speech recognition can still be handled online by the installed Android recognizer. Accessibility has powerful access to screen content; only enable if you trust the app. Avoid using this prototype for sensitive apps.

## Development roadmap
1. Get GitHub Actions debug build green and test on tablet.
2. Foreground microphone service, persistent notification, optional overlay and wake-word implementation.
3. Secure Gemini/OpenAI provider adapters with user-configured credentials and explicit sensitive-action approvals.
4. Screen context, structured action planning, audit logs, memory and Windows-compatible shared API.
