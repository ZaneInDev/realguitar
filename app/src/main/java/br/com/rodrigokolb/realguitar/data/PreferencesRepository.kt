package br.com.rodrigokolb.realguitar.data

import android.content.Context
import br.com.rodrigokolb.realguitar.data.model.AppPreferences
import br.com.rodrigokolb.realguitar.data.model.GuitarTuning

class PreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("real_guitar_prefs", Context.MODE_PRIVATE)

    fun load(): AppPreferences = AppPreferences(
        muteStringsOnChordChange = prefs.getBoolean("mute_strings_change_chord", true),
        playFullChord = prefs.getBoolean("play_full_chord", true),
        tuning = GuitarTuning.entries.getOrElse(prefs.getInt("tuning", 0)) { GuitarTuning.STANDARD },
        bendEnabled = prefs.getBoolean("bend", true),
        letRing = prefs.getBoolean("let_ring", true),
        lockZeroFret = prefs.getBoolean("lock_zero_fret", false),
        scaleLength = prefs.getInt("scale_length", 12),
        reverseStrings = prefs.getBoolean("reverse_strings", false),
        guitarVolume = prefs.getFloat("guitar_volume", 0.9f),
        loopsVolume = prefs.getFloat("loops_volume", 0.7f),
        allowRotate = prefs.getBoolean("rotate", false),
        decreaseVolumeWhenRecording = prefs.getBoolean("decrease_volume", false),
        recordBackgroundSong = prefs.getBoolean("record_background_song", true),
    )

    fun save(p: AppPreferences) {
        prefs.edit()
            .putBoolean("mute_strings_change_chord", p.muteStringsOnChordChange)
            .putBoolean("play_full_chord", p.playFullChord)
            .putInt("tuning", p.tuning.ordinal)
            .putBoolean("bend", p.bendEnabled)
            .putBoolean("let_ring", p.letRing)
            .putBoolean("lock_zero_fret", p.lockZeroFret)
            .putInt("scale_length", p.scaleLength)
            .putBoolean("reverse_strings", p.reverseStrings)
            .putFloat("guitar_volume", p.guitarVolume)
            .putFloat("loops_volume", p.loopsVolume)
            .putBoolean("rotate", p.allowRotate)
            .putBoolean("decrease_volume", p.decreaseVolumeWhenRecording)
            .putBoolean("record_background_song", p.recordBackgroundSong)
            .apply()
    }
}
