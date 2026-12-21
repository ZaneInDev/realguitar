package br.com.rodrigokolb.realguitar.data.model

enum class PlayMode(val id: Int, val route: String, val label: String) {
    CHORDS_NORMAL(0, "chords_normal", "Chords"),
    CHORDS_EASY(1, "chords_easy", "Easy Chords"),
    SOLO(2, "solo", "Solo");
    companion object {
        fun fromId(id: Int) = entries.firstOrNull { it.id == id } ?: CHORDS_NORMAL
    }
}

enum class GuitarTuning(val label: String, val midiNotes: IntArray) {
    STANDARD("Standard (E A D G B E)", intArrayOf(40, 45, 50, 55, 59, 64)),
    DROP_D("Drop D (D A D G B E)", intArrayOf(38, 45, 50, 55, 59, 64)),
    HALF_STEP_DOWN("Eb Standard", intArrayOf(39, 44, 49, 54, 58, 63)),
    OPEN_G("Open G (D G D G B D)", intArrayOf(38, 43, 50, 55, 59, 62)),
    OPEN_D("Open D (D A D F# A D)", intArrayOf(38, 45, 50, 54, 57, 62)),
    DADGAD("DADGAD", intArrayOf(38, 45, 50, 55, 57, 62)),
}

data class Chord(
    val id: Int,
    val fullName: String,
    val keyName: String,
    val modName: String? = null,
    val alternativeName: String? = null,
    val frets: List<Int?>,
    val fingers: List<Int?>,
    val bassString: Int = 6,
    val voicingType: Int = 1
) {
    val baseFret: Int
        get() {
            val played = frets.filterNotNull().filter { it > 0 }
            val max = played.maxOrNull() ?: 0
            val min = played.minOrNull() ?: 1
            return if (max > 5) min else 1
        }
}

data class ChordPreset(val id: Int, val name: String, val chordIds: List<Int>)

data class GuitarKit(val id: Int, val name: String, val assetFolder: String, val description: String) {
    companion object {
        val DEFAULT_KITS = listOf(
            GuitarKit(0, "Acoustic Steel", "kit0", "Warm steel-string acoustic"),
            GuitarKit(1, "Acoustic Nylon", "kit1", "Classical nylon-string tone"),
            GuitarKit(2, "Electric Clean", "kit2", "Bright studio electric guitar"),
        )
    }
}

enum class EffectType(val nativeId: Int, val label: String) {
    OVERDRIVE(0, "Overdrive"),
    DISTORTION(1, "Distortion"),
    FUZZ(2, "Fuzz"),
    REVERB(3, "Reverb"),
    DELAY(4, "Delay"),
    CHORUS(5, "Chorus"),
    FLANGER(6, "Flanger"),
    PHASER(7, "Phaser"),
    TREMOLO(8, "Tremolo"),
    COMPRESSOR(9, "Compressor"),
    EQUALIZER(10, "EQ"),
    WAH(11, "Wah"),
}

data class PedalEffect(val type: EffectType, val enabled: Boolean = false, val intensity: Float = 0.5f)

data class ScaleDefinition(val id: String, val category: String, val label: String, val intervals: Set<Int>) {
    companion object {
        val NOTE_NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        // Exact 7 categories & 33 scales from ScaleGroupListFragment.java
        val ALL_SCALES = listOf(
            ScaleDefinition("OFF", "None", "Off", emptySet()),
            // Basic
            ScaleDefinition("MAJOR", "Basic", "Major", setOf(0, 2, 4, 5, 7, 9, 11)),
            ScaleDefinition("MINOR", "Basic", "Minor", setOf(0, 2, 3, 5, 7, 8, 10)),
            ScaleDefinition("MAJOR_PENTATONIC", "Basic", "Major Pentatonic", setOf(0, 2, 4, 7, 9)),
            ScaleDefinition("MINOR_PENTATONIC", "Basic", "Minor Pentatonic", setOf(0, 3, 5, 7, 10)),
            ScaleDefinition("BLUES_MAJOR_PENT", "Basic", "Blues Major", setOf(0, 2, 3, 4, 7, 9)),
            ScaleDefinition("BLUES_MINOR_PENT", "Basic", "Blues Minor", setOf(0, 3, 5, 6, 7, 10)),
            // Greek Modes
            ScaleDefinition("IONIAN", "Greek Modes", "Ionian", setOf(0, 2, 4, 5, 7, 9, 11)),
            ScaleDefinition("DORIAN", "Greek Modes", "Dorian", setOf(0, 2, 3, 5, 7, 9, 10)),
            ScaleDefinition("PHRYGIAN", "Greek Modes", "Phrygian", setOf(0, 1, 3, 5, 7, 8, 10)),
            ScaleDefinition("LYDIAN", "Greek Modes", "Lydian", setOf(0, 2, 4, 6, 7, 9, 11)),
            ScaleDefinition("MIXOLYDIAN", "Greek Modes", "Mixolydian", setOf(0, 2, 4, 5, 7, 9, 10)),
            ScaleDefinition("AEOLIAN", "Greek Modes", "Aeolian", setOf(0, 2, 3, 5, 7, 8, 10)),
            ScaleDefinition("LOCRIAN", "Greek Modes", "Locrian", setOf(0, 1, 3, 5, 6, 8, 10)),
            // Advanced minors
            ScaleDefinition("HARMONIC_MINOR", "Advanced minors", "Harmonic Minor", setOf(0, 2, 3, 5, 7, 8, 11)),
            ScaleDefinition("MELODIC_MINOR", "Advanced minors", "Melodic Minor", setOf(0, 2, 3, 5, 7, 9, 11)),
            // Modes of the melodic minor
            ScaleDefinition("DORIAN_B2", "Modes of the melodic minor", "Dorian b2", setOf(0, 1, 3, 5, 7, 9, 10)),
            ScaleDefinition("LYDIAN_AUGMENTED", "Modes of the melodic minor", "Lydian Augmented", setOf(0, 2, 4, 6, 8, 9, 11)),
            ScaleDefinition("LYDIAN_DOMINANT", "Modes of the melodic minor", "Lydian Dominant", setOf(0, 2, 4, 6, 7, 9, 10)),
            ScaleDefinition("MIXOLYDIAN_B6", "Modes of the melodic minor", "Mixolydian b6", setOf(0, 2, 4, 5, 7, 8, 10)),
            ScaleDefinition("LOCRIAN_SHARP2", "Modes of the melodic minor", "Locrian #2", setOf(0, 2, 3, 5, 6, 8, 10)),
            ScaleDefinition("ALTERED", "Modes of the melodic minor", "Altered", setOf(0, 1, 3, 4, 6, 8, 10)),
            // Symmetrical
            ScaleDefinition("DIMINISHED_WHOLE_HALF", "Symmetrical", "Diminished W-H", setOf(0, 2, 3, 5, 6, 8, 9, 11)),
            ScaleDefinition("DIMINISHED_HALF_WHOLE", "Symmetrical", "Diminished H-W", setOf(0, 1, 3, 4, 6, 7, 9, 10)),
            ScaleDefinition("WHOLE_TONE", "Symmetrical", "Whole Tone", setOf(0, 2, 4, 6, 8, 10)),
            ScaleDefinition("AUGMENTED_SYM", "Symmetrical", "Augmented", setOf(0, 3, 4, 7, 8, 11)),
            // Exotics
            ScaleDefinition("HUNGARIAN_MINOR", "Exotics", "Hungarian Minor", setOf(0, 2, 3, 6, 7, 8, 11)),
            ScaleDefinition("HUNGARIAN_GYPSY", "Exotics", "Hungarian Gypsy", setOf(0, 2, 3, 6, 7, 8, 10)),
            ScaleDefinition("PHRYGIAN_DOMINANT", "Exotics", "Phrygian Dominant", setOf(0, 1, 4, 5, 7, 8, 10)),
            ScaleDefinition("BYZANTINE", "Exotics", "Byzantine", setOf(0, 1, 4, 5, 7, 8, 11)),
            ScaleDefinition("ARABIC", "Exotics", "Arabic", setOf(0, 2, 4, 5, 6, 8, 10)),
            ScaleDefinition("PERSIAN", "Exotics", "Persian", setOf(0, 1, 4, 5, 6, 8, 11)),
            ScaleDefinition("RAGA_GENERIC", "Exotics", "Raga", setOf(0, 1, 4, 6, 7, 8, 11)),
            // Japanese
            ScaleDefinition("HIRAJOSHI", "Japanese", "Hirajoshi", setOf(0, 2, 3, 7, 8)),
            ScaleDefinition("IN_SEN", "Japanese", "In Sen", setOf(0, 1, 5, 7, 10)),
            ScaleDefinition("YO", "Japanese", "Yo", setOf(0, 2, 5, 7, 9)),
        )
    }
}

data class AppPreferences(
    val muteStringsOnChordChange: Boolean = true,
    val playFullChord: Boolean = true,
    val tuning: GuitarTuning = GuitarTuning.STANDARD,
    val bendEnabled: Boolean = true,
    val letRing: Boolean = true,
    val lockZeroFret: Boolean = false,
    val scaleLength: Int = 12,
    val reverseStrings: Boolean = false,
    val guitarVolume: Float = 0.9f,
    val loopsVolume: Float = 0.7f,
    val allowRotate: Boolean = false,
    val decreaseVolumeWhenRecording: Boolean = false,
    val recordBackgroundSong: Boolean = true
)
