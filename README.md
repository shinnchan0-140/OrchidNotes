# Orchid Notes

An original Android notes app starter inspired by the supplied dark-purple xnotes preferences screenshots. It is not the original xnotes application and does not contain xnotes proprietary source code.

## Included in this starter
- Jetpack Compose Android app
- Dark Orchid-style interface and navigation rail
- Notes dashboard, search, create, edit and delete
- Local offline text-note persistence
- Drawing canvas with pen/highlighter/eraser modes, colour and width controls
- Lined writing area
- Preferences for dark appearance, accent colour and spacing
- GitHub Actions workflow to build a debug APK

## Build on GitHub
1. Create a new GitHub repository named `OrchidNotes`.
2. Upload the contents of this folder to the repository root (not the enclosing folder).
3. Open **Actions** and run **Build Orchid Notes APK**, or push to `main`.
4. Open the completed workflow run and download the `OrchidNotes-debug-apk` artifact.
5. Extract the artifact ZIP and install `app-debug.apk` on your Android device. Allow installation from your browser/file manager if Android asks.

## Build locally
Requires Android Studio, JDK 17, Android SDK 35 and Gradle 8.7-compatible tooling:

```bash
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Important current limitations
This is a functional starter, not a feature-complete commercial note app. Ink strokes are currently held in the editor session and are not yet serialized with notes; the current eraser mode is a white overlay rather than true stroke removal. PDF import/annotation, multi-page notebooks, image insertion, cloud sync, export/restore UI, advanced pressure curves and production-grade database migration are not implemented yet. The supplied xnotes settings ZIP is a configuration export, not the original app source code.
