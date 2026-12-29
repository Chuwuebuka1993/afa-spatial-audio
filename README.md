# AFA Spatial Audio

**Native Android audio studio prototype — multilingual work-interpreter milestone (app version 0.4.0)**

AFA Spatial Audio is an on-device audio-studio project built with Kotlin, C++17 DSP and Google's Oboe low-latency audio I/O.

## Implemented in source

- Native Android app shell with a mobile-first dark interface.
- Seven-band parametric EQ: 20 Hz, 40 Hz, 120 Hz, 350 Hz, 1 kHz, 4 kHz and 12 kHz; gain range ±9 dB.
- Oboe stereo float output stream and 440 Hz audible-range calibration tone.
- Stereo-linked peak limiter with 0.92 full-scale ceiling and 80 ms release.
- Sixteen selectable tonal profiles: Worship, Praise, Gospel, Reggae, Igbo Highlife, Afrobeat, Afrobeats, Amapiano, Afro-fusion, Hip-hop, R&B, Acoustic, Choir, Spoken word, Classical and Custom/Flat.
- Optional illuminated edge border.
- Native dual-playlist queue controller (Playlist A/B), list order, repeat-one, repeat-all, previous/next and shuffle ordering. It is a tested queue/state component, not yet connected to audio-file decoding or the Android player UI.
- GitHub Actions native DSP/queue tests and Android debug APK build.

**Genre profiles are tonal EQ starting points only. They are not yet AI-generated backing arrangements or genre-aware accompaniment.**

## Audio Studio product direction

The planned studio combines a music player, DJ decks, beat-making workspace, multitrack arranger and recorder around a shared audio session. Detailed architecture and milestone boundaries are in [docs/AUDIO_STUDIO_ROADMAP.md](docs/AUDIO_STUDIO_ROADMAP.md).

## Verification

Host-side tests cover EQ, calibration tone, limiter, genre preset data and dual-playlist queue behavior. Check the GitHub Actions tab for the current Android build status. A successful build still requires installation and physical playback testing on the target phone.

## Multilingual worker interpreter

- Work-language catalogue covers Nigeria, India, Brazil and South Africa.
- On-device text translation is integrated through Google ML Kit; users explicitly prepare a language pair and download its model before use. Translation then runs on-device.
- Current ML Kit text-model support in this integration: English, Hindi, Bengali, Tamil, Telugu, Marathi, Gujarati, Kannada, Urdu, Portuguese and Afrikaans.
- Igbo, Yoruba, Hausa, Nigerian Pidgin, Malayalam, Punjabi, isiZulu, isiXhosa and the other listed South African languages are catalogued but are **not supported by this ML Kit adapter**. They need another verified model/provider before translation can be claimed.
- Android text-to-speech uses voices installed on the phone; voice availability varies by device and language.
- Speech recognition and live call interpretation are not implemented.

## Not yet implemented

- Local music-file playback/decoding and Android media-library UI.
- Queue-to-Oboe PCM playback integration.
- Microphone capture and vocal recording/monitoring.
- Device-tested AEC, NS, AGC or microphone noise processing.
- DJ dual-deck audio mixing, beat sync, cue and crossfader.
- Beat sequencer, instrument tracks and MIDI/audio export.
- Multitrack song arranger, editing and mixdown.
- Stem separation (vocals, drums, bass, accompaniment).
- Live pitch, key, tempo and chord detection.
- AI Accompanist and instrument arrangement generation.
- Live multilingual transcription, interpretation and speech translation.
- AFA-owned video/audio calls.
- Third-party app virtual microphone injection.
- HRTF spatial rendering, head tracking or verified multichannel output.

## Online calls

A normal Android app cannot universally intercept or replace the microphone inside WhatsApp, Facebook, Instagram, TikTok or Zoom. Android gives active calls priority for microphone input; privileged call-capture permissions are not available to ordinary apps. Integration paths are an AFA-hosted call room, a best-effort companion for nearby speech, a compatible external USB audio interface/mixer, or a separate desktop virtual-audio companion. See [docs/ONLINE_CALL_INTEGRATION.md](docs/ONLINE_CALL_INTEGRATION.md).

## Build

GitHub Actions builds a debug APK with JDK 17, Gradle 8.9, Android SDK 35, NDK 27.0.12077973, CMake 3.22.1 and Oboe 1.11.2. When the Android build succeeds, download the afa-spatial-audio-debug-apk artifact from the Actions run. It is a debug APK, not a Play Store release.

## Host tests

Run from the repository root with Clang, C++17 and include path `app/src/main/cpp`:
- EQ: `native-tests/eq_engine_test.cpp` with `app/src/main/cpp/eq_engine.cpp`.
- Tone: `native-tests/tone_generator_test.cpp`.
- Limiter: `native-tests/audio_limiter_test.cpp`.
- Genre profiles: `native-tests/genre_presets_test.cpp`.
- Dual playlists: `native-tests/playback_queue_test.cpp`.

Each executable should print PASS.

## Audio safety

Use low volume for calibration. The limiter protects against digital peaks; it is not a hearing-safety guarantee and cannot prevent excessive sound pressure or speaker distortion. Real-time callbacks must not block, allocate, log or perform file/network I/O.

## Licence

No open-source licence has been selected. Public repository visibility does not itself grant reuse or redistribution rights.
