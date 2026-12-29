# AFA Spatial Audio

**Native Android audio-processing prototype — v0.2.1 development milestone**

AFA Spatial Audio is an on-device Android audio-engine project using a Kotlin interface, C++ DSP and Google's Oboe low-latency audio I/O library.

> **Verification status:** host-side DSP tests have been run locally. GitHub Actions is configured to run the host tests and compile a debug APK; the Android build is not considered verified until its workflow succeeds. Physical-device playback still requires installation and testing on the target phone.

## Current implementation

- Native Android application shell written in Kotlin.
- C++17 seven-band parametric peaking-EQ DSP core.
- EQ centre frequencies: 20 Hz, 40 Hz, 120 Hz, 350 Hz, 1 kHz, 4 kHz and 12 kHz.
- Per-band gain range: -9 dB to +9 dB.
- JNI controls for the seven EQ bands.
- Oboe output-stream implementation requesting low-latency, shared, float, stereo output at 48 kHz; the implementation uses the actual opened stream sample rate.
- 20 Hz calibration tone generated in the Oboe callback and processed through separate left/right EQ instances.
- Stereo-linked peak limiter after EQ, with a 0.92 full-scale ceiling and 80 ms release. Its shared detector preserves left/right balance when one channel peaks.
- Non-finite output samples are silenced by the limiter.
- GitHub Actions workflow for host DSP tests and Android debug APK compilation.

## What is not implemented or verified

- Local music-file decoding/playback.
- Microphone capture, live pitch/key/tempo detection or AI accompaniment.
- System-wide equalization of audio from other Android apps. Android does not generally permit an ordinary app to intercept and rewrite every other app's audio.
- Automatic wired/Bluetooth device selection or device-specific tuning.
- HRTF/binaural spatial rendering, head tracking or room correction.
- Successful Android APK build and physical-device playback until the first GitHub Actions run and on-device test pass.

Bluetooth stereo output does not, by itself, provide independent 5.1/7.1 speaker channels. Output capabilities must be queried and tested on the actual device and receiver.

## Project structure

```text
app/                 Android application and native C++ engine
  src/main/java/     Kotlin UI and JNI declarations
  src/main/cpp/      Oboe output engine and EQ/limiter DSP
native-tests/        Host-side C++ tests for DSP and calibration tone
.github/workflows/   CI tests and Android APK build
```

## Host-side native tests

Run these commands from the repository root with Clang installed:

```sh
clang++ -std=c++17 -Wall -Wextra -Werror -Iapp/src/main/cpp native-tests/eq_engine_test.cpp app/src/main/cpp/eq_engine.cpp -o /tmp/afa_eq_test
/tmp/afa_eq_test

clang++ -std=c++17 -Wall -Wextra -Werror -Iapp/src/main/cpp native-tests/tone_generator_test.cpp -o /tmp/afa_tone_test
/tmp/afa_tone_test

clang++ -std=c++17 -Wall -Wextra -Werror -Iapp/src/main/cpp native-tests/audio_limiter_test.cpp -o /tmp/afa_limiter_test
/tmp/afa_limiter_test
```

These tests validate DSP math, calibration-tone generation and limiter behavior. They do **not** validate Android audio routing, Oboe runtime behavior or physical output.

## Android build

GitHub Actions builds the debug APK with:

- Android Gradle Plugin 8.7.3
- Kotlin Gradle Plugin 2.0.21
- JDK 17 and Gradle 8.9
- Android SDK Platform 35
- Android NDK 27.2.12479018 and CMake 3.22.1
- Google Oboe dependency `com.google.oboe:oboe:1.11.2`

Open the repository's **Actions** tab, select **Android build and native DSP tests**, and inspect the latest run. When the `android-apk` job succeeds, download the `afa-spatial-audio-debug-apk` artifact. The APK is a debug build for testing, not a Play Store release.

A local build can use an installed Gradle 8.9 and the same Android SDK/NDK packages:

```sh
gradle --no-daemon :app:assembleDebug
```

Expected APK path: `app/build/outputs/apk/debug/app-debug.apk`.

## Audio safety and engineering notes

- Start with a low device volume. The 20 Hz tone may be inaudible on many earbuds and speakers.
- Avoid large low-frequency boosts: they can consume amplifier and transducer excursion/headroom without producing useful audible bass.
- The limiter reduces digital peak overload; it is not a hearing-safety guarantee and cannot prevent speaker distortion or excessive sound pressure.
- Real-time audio callbacks should not block, allocate, log or perform file/network I/O.
- Keep audio processing on-device; do not add network calls to the audio callback.

## Roadmap

1. Confirm the GitHub Actions Android build and install/test the APK on a physical Android phone.
2. Add local audio-file decoding/playback and route decoded PCM through EQ and limiter.
3. Add output-device discovery, route state, persistent EQ presets and input/output level meters.
4. Add microphone capture and live pitch/key/tempo analysis.
5. Build the AFA AI Accompanist Studio: worship piano first, then praise, gospel, reggae, highlife and other selectable arrangements.
6. Add binaural spatial processing and optional head tracking where device support allows.
7. Add multichannel output and room correction only where hardware capabilities are verified.

## Contributing

Bug reports and pull requests are welcome. Please include device model, Android version, output route, reproduction steps and build logs. Do not commit signing keys, passwords, API tokens, `local.properties`, or generated build directories.

## Licensing

No open-source licence has been selected yet. Until a licence is added, public visibility of this repository does not grant general permission to reuse, redistribute or publish modified copies of the code. The owner should choose and add an explicit licence before inviting external reuse.
