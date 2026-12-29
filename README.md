# AFA Spatial Audio

**Native Android audio-processing prototype — v0.2.0**

AFA Spatial Audio is an on-device Android audio-engine experiment. The current prototype combines a Kotlin Android interface, a C++ seven-band parametric equalizer, and an Oboe-based low-latency stereo output stream.

> **Development status:** source snapshot only. An Android APK has not yet been built or tested on a physical device. The Oboe integration is present in source, but a full Gradle/NDK build and real-device playback remain unverified.

## Current implementation

- Native Android application shell written in Kotlin.
- C++17 seven-band parametric peaking-EQ DSP core.
- EQ centre frequencies: 20 Hz, 40 Hz, 120 Hz, 350 Hz, 1 kHz, 4 kHz and 12 kHz.
- Per-band gain range: -9 dB to +9 dB.
- JNI controls for the seven EQ bands.
- Oboe output-stream implementation requesting low-latency, shared, float, stereo output at 48 kHz; the implementation uses the actual opened stream sample rate.
- Low-level 20 Hz calibration tone generated in the Oboe callback and processed through separate left/right EQ instances.
- The Android UI can start and stop the calibration tone and adjust the seven EQ bands.

## What is not implemented or verified

- Local music-file decoding/playback.
- System-wide equalization of audio from other Android apps. Android does not generally permit an ordinary app to intercept and rewrite every other app's audio.
- Automatic wired/Bluetooth device selection or device-specific tuning.
- HRTF/binaural spatial rendering, head tracking or room correction.
- Physical 5.1/7.1 home-theatre output, HDMI/USB multichannel routing or bass management.
- APK build, installation or playback on a physical Android device.
- Full Gradle integration against the actual Android SDK, NDK and Oboe AAR. The native Oboe source was previously syntax-checked against a temporary API stub, which is not equivalent to a real Android build.

Bluetooth stereo output does not, by itself, provide independent 5.1/7.1 speaker channels. Output capabilities must be queried and tested on the actual device and receiver.

## Project structure

```text
app/                 Android application and native C++ engine
  src/main/java/     Kotlin UI and JNI declarations
  src/main/cpp/      Oboe output engine and EQ DSP
native-tests/        Host-side C++ tests for DSP and calibration tone
```

## Host-side native tests

These tests can be compiled on a host with Clang or another C++17 compiler. From the repository root:

```sh
clang++ -std=c++17 -Wall -Wextra -Werror \\
  -Iapp/src/main/cpp \\
  native-tests/eq_engine_test.cpp app/src/main/cpp/eq_engine.cpp \\
  -o /tmp/afa_eq_test
/tmp/afa_eq_test

clang++ -std=c++17 -Wall -Wextra -Werror \\
  -Iapp/src/main/cpp \\
  native-tests/tone_generator_test.cpp \\
  -o /tmp/afa_tone_test
/tmp/afa_tone_test
```

The tests validate DSP math and calibration-tone generation. They do **not** validate Android audio routing, Oboe runtime behavior, the physical audio output or the APK.

## Android build prerequisites

The Android project is configured for:

- Android Gradle Plugin 8.7.3
- Kotlin Gradle Plugin 2.0.21
- JDK 17
- Android SDK Platform 35
- Android NDK and CMake 3.22.1
- Google Oboe dependency `com.google.oboe:oboe:1.11.2`

The Gradle build uses Prefab to consume Oboe and links `oboe::oboe` from CMake. A compatible Gradle 8.9 wrapper should be generated or supplied before building if no wrapper is present.

From the project root, in an environment with the required Android toolchain:

```sh
gradle wrapper --gradle-version 8.9
./gradlew :app:assembleDebug
```

The expected debug APK path is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

No APK is included in this repository because a verified Android build has not yet been produced.

## Audio safety and engineering notes

- Start with a low device volume. The 20 Hz tone may be inaudible on many earbuds and speakers.
- Avoid large low-frequency boosts: they can consume amplifier and transducer excursion/headroom without producing useful audible bass.
- The ±9 dB EQ limit is not a hearing-safety guarantee.
- Real-time audio callbacks should not block, allocate, log or perform file/network I/O.
- Keep audio processing on-device; do not add network calls to the audio callback.

## Roadmap

1. Validate the Oboe integration with a real Android SDK/NDK build and physical-device playback.
2. Add local audio-file playback and route decoded PCM through the DSP.
3. Add output-device discovery and explicit wired/Bluetooth/USB route state.
4. Add a limiter, persistent EQ presets and calibration controls.
5. Investigate binaural spatial processing and optional head tracking.
6. Add multichannel output and room correction only where hardware capabilities are verified.

## Contributing

Bug reports and pull requests are welcome. Please include device model, Android version, output route, reproduction steps and build logs. Do not commit signing keys, passwords, API tokens, `local.properties`, or generated build directories.

## Licensing

No open-source licence has been selected yet. Until a licence is added, public visibility of this repository does not grant general permission to reuse, redistribute or publish modified copies of the code. The owner should choose and add an explicit licence before inviting external reuse.
