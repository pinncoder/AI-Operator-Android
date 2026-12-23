# AI Operator Android

An Android voice-operated assistant prototype. The long-term goal is a voice-first agent that observes the current app UI, plans actions, performs them through Android Accessibility, and checks the result.

## Current MVP
- Indonesian speech recognition using Android SpeechRecognizer (may require device speech services / network).
- Simple command display and starter command router.
- Accessibility service skeleton to inspect visible UI nodes.
- Button to open Android Accessibility settings.
- GitHub Actions workflow to compile a debug APK.

## Important limits
This is a starter prototype, **not** a fully autonomous AI phone operator yet. It does not currently connect an LLM, independently plan complex edits, or guarantee that it can control every app. Android permissions, app UI changes, and user confirmation can limit actions. Accessibility service must be enabled manually in Android Settings.

## Build
GitHub Actions runs on pushes and pull requests. Open **Actions → Android Debug APK → latest run → Artifacts** to download the APK when the build succeeds.

For local builds with Android Studio:
```bash
gradle assembleDebug
```

Package: `com.pinncoder.aioperator`
