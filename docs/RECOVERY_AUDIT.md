# Recovery audit (29 Dec 2026)

Base: feature/fix-app-responsiveness-audio (v0.4.0). main is still v0.2.0.

## Architecture
- UI: MainActivity (Android Views, one screen), LanguageCatalog, ML Kit text translation.
- Audio: Oboe output stream fed by a test tone, then EQ, via JNI. No file playback path.
- Planned routing: Media3 ExoPlayer with a custom AudioProcessor calling the C++ EQ/limiter.
  This keeps one player, audio focus and MediaSession; Oboe stays for tone and monitoring.

## Status
- IMPLEMENTED: Compose home and navigation shell (not compiled).
- NOT IMPLEMENTED: playback, playlists UI, recording, DJ, worship studio, settings.
- BLOCKED here: Gradle/APK build (no Android SDK), device test.
- Outstanding in Milestone 2: move EQ and interpreter into Compose, UI tests, tablet layout.
