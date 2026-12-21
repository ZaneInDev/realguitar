package br.com.rodrigokolb.realguitar.data.model

data class PickingNote(val timeMs: Int, val stringNumber: Int)
data class PickingPattern(val id: Int, val name: String, val notes: List<PickingNote>)

data class MetronomeState(
    val bpm: Int = 120,
    val beatsPerBar: Int = 4,
    val isRunning: Boolean = false,
    val currentBeat: Int = 0
)

data class SequencerTrack(
    val chordIndex: Int,
    val steps: List<Boolean> = List(16) { false }
)
