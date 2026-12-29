# AFA Spatial Audio — Audio Studio Roadmap

## Product definition

AFA Spatial Audio is intended to grow from a DSP/equalizer prototype into a phone-first audio player, DJ workstation, beat-making kit, multitrack arranger and recording studio. Keep one shared audio-session model and a real-time-safe render pipeline; do not create disconnected demo screens that claim to process sound when they do not.

## Core architecture

- **Android app layer (Kotlin):** media-library picker, playlists, transport controls, recording permissions, project browser and accessible studio UI.
- **Media source/decoder:** Android Media3/MediaExtractor or another licensed decoder path reads supported local files and supplies PCM buffers. File decoding and storage I/O must happen off the real-time audio callback.
- **Audio graph:** source nodes → gain/EQ/effects → mixer/buses → limiter → Oboe output. Use preallocated buffers and bounded processing in the callback.
- **Oboe output:** owns the low-latency output stream; handles device changes, stream restart and audio focus.
- **Native DSP (C++):** EQ, filters, gain, limiter, metering and later time/pitch effects. Any new real-time DSP requires tests and device profiling.
- **Project model:** serializable metadata for playlists, beat patterns, arrangement clips, automation and recording takes. Audio assets remain user-controlled local files.
- **Recording input:** a separate Oboe/AAudio input stream or Android AudioRecord path with explicit permission, timestamp alignment, input monitoring and tested echo/noise processing.

## Player and playlists

- Playlist A and Playlist B are independent saved track lists.
- Each playlist supports add, remove, reorder, queue selection and track metadata.
- Transport: play, pause, stop, seek, previous, next and volume.
- Repeat modes: Off (play the current list once), One (repeat current track), All (wrap to the start of the active list).
- Loop selection: A/B loop points inside the current track, distinct from playlist repeat.
- Shuffle uses a persisted permutation so queue order is predictable and restorable.
- "Play in list order" means shuffle off; "repeat according to list" should be exposed as list-order playback plus a separate repeat-all toggle to avoid ambiguous behavior.

## DJ deck

- Two independent decks with source, transport, gain, cue point, pitch/tempo and per-deck EQ.
- Crossfader with constant-power curve; headphone cue/monitor path only when the device exposes a separate output route.
- Beat grid and BPM estimation; phase-aware sync only after measured beat detection is implemented.
- Beat transitions, filters, echo and reverb are effects nodes in the audio graph.
- Do not promise scratch or vinyl emulation until time-stretch/pitch algorithms and touch latency are measured on target hardware.

## Beat-making kit

- Pattern sequencer with BPM, time signature, swing, step length and metronome.
- Drum lanes (kick, snare, clap, closed/open hat, percussion) and sample slots.
- Instrument/MIDI tracks where supported; local sample packs should be optional and licence-cleared.
- Quantized pattern editing, loop playback, song sections and WAV export.
- Keep sample assets optional so the app remains small and works offline.

## Song arranger and recorder

- Multitrack timeline with vocal, instrument, drum, bass and effects tracks.
- Record audio takes, overdub, trim, split, move, mute, solo, gain and pan.
- Non-destructive edits stored as project metadata; source recordings are retained.
- Mixer buses, automation and offline mixdown/export.
- Recording UI must show input level, clipping, permission state, sample rate and available storage.
- Test audio input/output coexistence and monitoring latency on the actual Tecno device before enabling low-latency overdub by default.

## Delivery sequence

1. **Queue foundation (current source milestone):** dual-list state, repeat modes, previous/next and shuffle ordering with host tests.
2. **Local player:** Android file picker, decoder, PCM handoff, Oboe playback, seek/progress and media session controls.
3. **Recording:** microphone permission, input capture, WAV writer on a background thread, meter and saved takes.
4. **Mixer graph:** connect EQ and limiter to decoded music and recorded audio; add gain, pan and bus routing.
5. **DJ dual deck:** two real PCM sources, crossfader, cue and tempo controls; benchmark latency and CPU.
6. **Beat kit:** sequencer, drum sample playback, metronome and export.
7. **Arranger:** multitrack timeline, non-destructive editing and offline render.
8. **Advanced intelligence:** pitch/key/chord/tempo tracking, AI accompaniment, stem separation and multilingual tools after compute, licensing and offline/online boundaries are validated.

## Multilingual work interpreter

- Work-language catalogue covers Nigeria, India, Brazil and South Africa.
- Text translation uses Google ML Kit on-device models. The user explicitly downloads a source/target model pair; after download, translation is on-device.
- Model coverage in this adapter: English, Hindi, Bengali, Tamil, Telugu, Marathi, Gujarati, Kannada, Urdu, Portuguese and Afrikaans.
- Catalogued but not translated by this adapter: Igbo, Yoruba, Hausa, Nigerian Pidgin, Malayalam, Punjabi, isiZulu, isiXhosa, Sesotho, Sepedi, Setswana, siSwati, Tshivenda, Xitsonga and isiNdebele.
- Text-to-speech delegates to voices installed on Android. Device voice availability is checked at runtime.
- Text translation is not speech recognition or live interpretation. Safety-critical work instructions require human confirmation.
- Next milestones: speech input with privacy/online status, verified ASR for each language/dialect, maintenance/manufacturing glossary and AFA-hosted interpreted calls.

## Resource and quality constraints

- Free-first; no paid API, cloud compute or subscription dependency by default.
- Prefer local processing and optional downloadable model/sample packs.
- Keep UI usable on mid-range Android phones; expose a low-resource mode.
- No disk/network access, heap allocation, blocking locks or verbose logging in the Oboe real-time callback.
- Report a feature as implemented only when source, tests and relevant device behavior support that claim.
- Host tests prove state/DSP logic only. They do not prove Android media decoding, physical routing, microphone behavior or latency.
