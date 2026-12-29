# AFA Spatial Audio — online call integration

## Android platform boundary

A normal third-party Android app cannot act as a universal virtual microphone for other apps. During an active voice call, Android gives the call priority for microphone input. Ordinary apps do not receive the call uplink/downlink; privileged/system permissions are not available to a normal Play-distributed app.

Android AudioPlaybackCapture is consent-based and only captures eligible playback streams whose source app permits capture. It is not a method for tapping WhatsApp/Instagram/Zoom call audio or injecting processed sound into their microphone path.

## Supported integration paths

1. **AFA-hosted call/interpreter room:** Build calls inside AFA using WebRTC or a real-time communications SDK. AFA owns both audio tracks and can process microphone input, perform echo cancellation/noise suppression, transcribe, translate and return generated speech. Participants must consent to transcription and translation.
2. **Android companion mode:** AFA can show captions or translate nearby audible speech when Android grants microphone access. A competing call app may own the microphone, so access is not guaranteed. This mode cannot inject processed audio into a third-party call.
3. **External USB audio interface/mixer:** A compatible interface can route a processed AFA output into the call microphone path. Duplex routing and phone/adapter compatibility must be tested with the exact hardware; a basic USB-C audio adapter is not guaranteed to support it.
4. **Desktop companion:** A separate desktop app can expose an OS virtual microphone/speaker device for supported desktop conferencing apps. This is not a browser extension or an Android APK feature.

## Noise terminology

- **AEC (acoustic echo cancellation):** removes far-end playback leaking into the microphone.
- **NS (noise suppression):** reduces background noise in microphone capture.
- **AGC/compression:** controls level variation; must avoid pumping and clipping.
- **ENC:** not one universal Android switch. Document the actual encoder and denoising pipeline rather than promising generic ENC.
- **ANC (active noise cancellation):** requires a compatible acoustic feedback/reference path and hardware. Software can suppress noise in microphone capture or reduce playback noise, but cannot turn ordinary earbuds into true ANC hardware.

## Interpreter

Plan separate modes for live captions, one-way translation, two-way conversation, and interpreted AFA-hosted calls. Initial language priorities: English, Igbo, Nigerian Pidgin, Yoruba, Hausa, French, Swahili, Arabic and Portuguese, then additional global languages. A language is only labelled supported after testing speech recognition, translation and speech synthesis for its dialects.

## Stem separation

Use a model-based separator for vocals, drums, bass and accompaniment stems. This is compute-intensive. Measure model size, RAM, latency, licence and offline capability on the target Tecno phone. Begin with optional model download and short-file processing; do not claim real-time separation until benchmarked. Never upload private recordings without explicit consent.

## AI Accompanist

AFA can implement a live accompanist in its own audio pipeline. Analyse singer pitch, key, tempo, beat phase and chord changes, then generate MIDI/instrument events. Start with worship piano, then praise, gospel, reggae, highlife, Afrobeat, Afrobeats and Amapiano. The engine must follow the singer, recover from tempo drift and avoid simply playing a fixed backing track.

## Release gates

- Verify APK build and physical-device playback.
- Add microphone capture and test AEC/NS on a dedicated AFA audio session.
- Add local music playback and recording.
- Test USB duplex routing with named compatible hardware.
- Only then claim compatibility with any named third-party call app.
