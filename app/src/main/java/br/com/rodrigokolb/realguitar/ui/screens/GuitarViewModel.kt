package br.com.rodrigokolb.realguitar.ui.screens

import android.app.Application
import android.media.midi.MidiDeviceInfo
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.rodrigokolb.realguitar.audio.GuitarAudioEngine
import br.com.rodrigokolb.realguitar.audio.GuitarMidiManager
import br.com.rodrigokolb.realguitar.audio.OboeRecorder
import br.com.rodrigokolb.realguitar.data.ChordDatabaseHelper
import br.com.rodrigokolb.realguitar.data.PickingPatternRepository
import br.com.rodrigokolb.realguitar.data.PreferencesRepository
import br.com.rodrigokolb.realguitar.data.model.AppPreferences
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.ChordPreset
import br.com.rodrigokolb.realguitar.data.model.EffectType
import br.com.rodrigokolb.realguitar.data.model.GuitarKit
import br.com.rodrigokolb.realguitar.data.model.MetronomeState
import br.com.rodrigokolb.realguitar.data.model.PedalEffect
import br.com.rodrigokolb.realguitar.data.model.PickingPattern
import br.com.rodrigokolb.realguitar.data.model.PlayMode
import br.com.rodrigokolb.realguitar.data.model.ScaleDefinition
import br.com.rodrigokolb.realguitar.data.model.SequencerTrack
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuitarUiState(
    val playMode: PlayMode = PlayMode.CHORDS_NORMAL,
    val selectedKit: GuitarKit = GuitarKit.DEFAULT_KITS.first(),
    val availableKits: List<GuitarKit> = GuitarKit.DEFAULT_KITS,
    val allChords: List<Chord> = emptyList(),
    val chordSlots: List<Chord> = emptyList(),
    val activeChord: Chord? = null,
    val presets: List<ChordPreset> = emptyList(),
    val patterns: List<PickingPattern> = emptyList(),
    val activePattern: PickingPattern? = null,
    val isAutoplayRunning: Boolean = false,
    val autoplayBpm: Int = 120,
    val isRecording: Boolean = false,
    val lastRecordedPath: String? = null,
    val waveformLevels: List<Float> = List(32) { 0f },
    val pedals: List<PedalEffect> = EffectType.entries.map { PedalEffect(it) },
    val selectedScale: ScaleDefinition = ScaleDefinition.ALL_SCALES.first(),
    val scaleRootIndex: Int = 0,
    val metronome: MetronomeState = MetronomeState(),
    val sequencerTracks: List<SequencerTrack> = (0..3).map { SequencerTrack(it) },
    val isSequencerPlaying: Boolean = false,
    val sequencerStep: Int = 0,
    val preferences: AppPreferences = AppPreferences(),
    val midiDevices: List<MidiDeviceInfo> = emptyList(),
    val connectedMidiDeviceName: String? = null
)

class GuitarViewModel(application: Application) : AndroidViewModel(application) {
    private val audioEngine = GuitarAudioEngine()
    private val recorder = OboeRecorder()
    private val chordDb = ChordDatabaseHelper(application)
    private val patternRepo = PickingPatternRepository()
    private val prefsRepo = PreferencesRepository(application)
    private val midiManager = GuitarMidiManager(application) { _, note, vel ->
        audioEngine.playMidiNote(note, vel)
    }

    private val _uiState = MutableStateFlow(GuitarUiState())
    val uiState: StateFlow<GuitarUiState> = _uiState.asStateFlow()

    private var autoplayJob: Job? = null
    private var metronomeJob: Job? = null
    private var sequencerJob: Job? = null
    private var meterJob: Job? = null

    init {
        val loadedPrefs = prefsRepo.load()
        val chords = chordDb.loadAllChords()
        val slots = chords.take(8)
        val presets = chordDb.loadPresets()
        val patterns = patternRepo.loadFromAssets(application)
        audioEngine.initSfx()
        audioEngine.loadKit(GuitarKit.DEFAULT_KITS.first())

        _uiState.value = GuitarUiState(
            allChords = chords,
            chordSlots = slots,
            activeChord = slots.firstOrNull(),
            presets = presets,
            patterns = patterns,
            activePattern = patterns.firstOrNull(),
            preferences = loadedPrefs,
            midiDevices = midiManager.listDevices()
        )
        startMeterLoop()
    }

    private fun startMeterLoop() {
        meterJob = viewModelScope.launch {
            while (true) {
                val peak = audioEngine.outputPeak()
                _uiState.update { st ->
                    if (!st.isRecording && peak < 0.01f) st
                    else st.copy(waveformLevels = (st.waveformLevels.drop(1) + peak))
                }
                delay(65L)
            }
        }
    }

    fun selectMode(mode: PlayMode) = _uiState.update { it.copy(playMode = mode) }

    fun selectChord(chord: Chord) {
        if (_uiState.value.preferences.muteStringsOnChordChange) audioEngine.stopAll()
        _uiState.update { it.copy(activeChord = chord) }
        if (_uiState.value.preferences.playFullChord) {
            viewModelScope.launch {
                audioEngine.strumChord(chord, _uiState.value.preferences.tuning, volume = _uiState.value.preferences.guitarVolume)
            }
        }
    }

    fun applyPreset(preset: ChordPreset) {
        val byId = _uiState.value.allChords.associateBy { it.id }
        val newSlots = preset.chordIds.mapNotNull { byId[it] }
        if (newSlots.isNotEmpty()) {
            _uiState.update { it.copy(chordSlots = newSlots, activeChord = newSlots.first()) }
        }
    }

    fun replaceChordSlot(slotIndex: Int, chord: Chord) {
        _uiState.update { st ->
            val updated = st.chordSlots.toMutableList()
            if (slotIndex in updated.indices) updated[slotIndex] = chord else updated.add(chord)
            st.copy(chordSlots = updated)
        }
    }

    fun selectKit(kit: GuitarKit) {
        audioEngine.loadKit(kit)
        _uiState.update { it.copy(selectedKit = kit) }
    }

    fun pluckString(stringIndex: Int, fret: Int) {
        audioEngine.pluckString(stringIndex, fret, _uiState.value.preferences.tuning, _uiState.value.preferences.guitarVolume)
    }

    fun bendString(stringIndex: Int, semitones: Float) {
        audioEngine.setBend(stringIndex, semitones)
    }

    fun togglePedal(type: EffectType) {
        _uiState.update { st ->
            st.copy(pedals = st.pedals.map { p ->
                if (p.type == type) p.copy(enabled = !p.enabled).also(audioEngine::updateEffect) else p
            })
        }
    }

    fun updatePedalIntensity(type: EffectType, value: Float) {
        _uiState.update { st ->
            st.copy(pedals = st.pedals.map { p ->
                if (p.type == type) p.copy(intensity = value).also(audioEngine::updateEffect) else p
            })
        }
    }

    fun resetPedals() {
        audioEngine.removeAllEffects()
        _uiState.update { st -> st.copy(pedals = EffectType.entries.map { PedalEffect(it) }) }
    }

    fun selectScale(scale: ScaleDefinition) = _uiState.update { it.copy(selectedScale = scale) }
    fun selectScaleRoot(rootIndex: Int) = _uiState.update { it.copy(scaleRootIndex = rootIndex % 12) }

    fun setAutoplayPattern(pattern: PickingPattern) = _uiState.update { it.copy(activePattern = pattern) }
    fun setAutoplayBpm(bpm: Int) = _uiState.update { it.copy(autoplayBpm = bpm.coerceIn(50, 220)) }

    fun toggleAutoplay() {
        if (_uiState.value.isAutoplayRunning) {
            autoplayJob?.cancel()
            _uiState.update { it.copy(isAutoplayRunning = false) }
            return
        }
        val pattern = _uiState.value.activePattern ?: _uiState.value.patterns.firstOrNull() ?: return
        _uiState.update { it.copy(isAutoplayRunning = true) }
        autoplayJob = viewModelScope.launch {
            while (true) {
                val scale = 120f / _uiState.value.autoplayBpm.coerceAtLeast(40)
                var elapsed = 0
                for (note in pattern.notes) {
                    val waitMs = ((note.timeMs - elapsed).coerceAtLeast(0) * scale).toLong()
                    if (waitMs > 0) delay(waitMs)
                    elapsed = note.timeMs
                    val chord = _uiState.value.activeChord ?: continue
                    val pref = _uiState.value.preferences
                    if (note.stringNumber == 0) {
                        audioEngine.strumChord(chord, pref.tuning, volume = pref.guitarVolume)
                    } else {
                        val idx = (6 - note.stringNumber).coerceIn(0, 5)
                        val fret = chord.frets.getOrNull(idx) ?: continue
                        audioEngine.pluckString(idx, fret, pref.tuning, pref.guitarVolume)
                    }
                }
                delay((250L * scale).toLong())
            }
        }
    }

    fun setMetronomeBpm(bpm: Int) = _uiState.update { it.copy(metronome = it.metronome.copy(bpm = bpm.coerceIn(40, 240))) }
    fun setMetronomeBeats(beats: Int) = _uiState.update { it.copy(metronome = it.metronome.copy(beatsPerBar = beats.coerceIn(2, 12))) }

    fun toggleMetronome() {
        if (_uiState.value.metronome.isRunning) {
            metronomeJob?.cancel()
            _uiState.update { it.copy(metronome = it.metronome.copy(isRunning = false, currentBeat = 0)) }
            return
        }
        _uiState.update { it.copy(metronome = it.metronome.copy(isRunning = true)) }
        metronomeJob = viewModelScope.launch {
            var beat = 0
            while (true) {
                val m = _uiState.value.metronome
                audioEngine.playMetronomeClick(beat == 0, _uiState.value.preferences.loopsVolume)
                _uiState.update { it.copy(metronome = it.metronome.copy(currentBeat = beat)) }
                beat = (beat + 1) % m.beatsPerBar
                delay((60_000L / m.bpm.coerceAtLeast(40)))
            }
        }
    }

    fun toggleSequencerStep(trackIdx: Int, stepIdx: Int) {
        _uiState.update { st ->
            val updated = st.sequencerTracks.mapIndexed { i, track ->
                if (i == trackIdx) {
                    val steps = track.steps.toMutableList()
                    steps[stepIdx] = !steps[stepIdx]
                    track.copy(steps = steps)
                } else track
            }
            st.copy(sequencerTracks = updated)
        }
    }

    fun toggleSequencer() {
        if (_uiState.value.isSequencerPlaying) {
            sequencerJob?.cancel()
            _uiState.update { it.copy(isSequencerPlaying = false, sequencerStep = 0) }
            return
        }
        _uiState.update { it.copy(isSequencerPlaying = true) }
        sequencerJob = viewModelScope.launch {
            var step = 0
            while (true) {
                val st = _uiState.value
                _uiState.update { it.copy(sequencerStep = step) }
                st.sequencerTracks.forEach { track ->
                    if (track.steps.getOrNull(step) == true) {
                        val chord = st.chordSlots.getOrNull(track.chordIndex)
                        if (chord != null) {
                            launch { audioEngine.strumChord(chord, st.preferences.tuning, spreadMs = 10L, volume = st.preferences.guitarVolume) }
                        }
                    }
                }
                step = (step + 1) % 16
                delay((60_000L / st.metronome.bpm.coerceAtLeast(40)) / 4)
            }
        }
    }

    fun toggleRecording() {
        val ctx = getApplication<Application>()
        if (_uiState.value.isRecording) {
            val saved = recorder.stop()
            _uiState.update { it.copy(isRecording = false, lastRecordedPath = saved) }
        } else {
            val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
            val path = recorder.start(ctx, dir, "real_guitar_${System.currentTimeMillis()}")
            _uiState.update { it.copy(isRecording = true, lastRecordedPath = path) }
        }
    }

    fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        _uiState.update { st ->
            val updated = transform(st.preferences)
            prefsRepo.save(updated)
            st.copy(preferences = updated)
        }
    }

    fun refreshMidiDevices() = _uiState.update { it.copy(midiDevices = midiManager.listDevices()) }

    fun connectMidiDevice(info: MidiDeviceInfo) {
        midiManager.connect(info) { ok ->
            _uiState.update {
                it.copy(connectedMidiDeviceName = if (ok) info.properties.getString(MidiDeviceInfo.PROPERTY_NAME) ?: "MIDI Device" else null)
            }
        }
    }

    override fun onCleared() {
        autoplayJob?.cancel()
        metronomeJob?.cancel()
        sequencerJob?.cancel()
        meterJob?.cancel()
        midiManager.disconnect()
        recorder.forceStop()
        audioEngine.releaseAll()
        super.onCleared()
    }
}
