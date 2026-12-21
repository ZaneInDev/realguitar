# Real Guitar — Complete 1:1 Kotlin Jetpack Compose & C++20 Rewrite

Full clean-architecture rewrite of `br.com.rodrigokolb.realguitar` (version 2.9.6) with all ad SDKs, billing boilerplate, and obfuscation removed.

## Source-to-Rewrite Coverage

- **Guitar & Modes** (`GuitarScreen`, `FretboardCanvas`): All 3 modes (`CHORDS_NORMAL`, `CHORDS_EASY`, `SOLO`), pitch bend drag gestures, reverse strings, scale length (5–22 frets), scale note overlay.
- **Chords & Presets** (`ChordDatabaseHelper`, `ChordsBrowserScreen`, `ChordDiagramCanvas`): Reads all 2,618 chords and 22 presets directly from `assets/db/chords_normal.db`.
- **Scales** (`ScaleSelectorScreen`, `ScaleDefinition`): Exact 33 scales across all 7 categories from `ScaleGroupListFragment`.
- **Autoplay Picking Patterns** (`PickingPatternRepository`, `AutoplayScreen`): Reads all 21 patterns from `assets/picks/piking.json` with adjustable BPM.
- **Pedalboard DSP** (`EffectsChain.cpp`, `PedalBoardScreen`): 12 lock-free real-time stereo C++ effects (Overdrive, Distortion, Fuzz, Reverb, Delay, Chorus, Flanger, Phaser, Tremolo, Compressor, EQ, Wah).
- **Audio Engine & Recording** (`SoundManager.cpp`, `AudioRecorder.cpp`, `AudioConverter.cpp`, `jni_bridge.cpp`): 64-voice Oboe mixer, pitch-rate shifting, bend modulation, peak metering (`WaveformVisualizer`), PCM16 WAV recorder, and converter bridge.
- **Metronome & 16-Step Sequencer** (`MetronomeScreen`, `SequencerScreen`).
- **MIDI Input** (`GuitarMidiManager`, `MidiSettingsScreen`).
- **Preferences** (`PreferencesRepository`, `PreferencesScreen`): All 13 settings from `PreferencesActivity`.
