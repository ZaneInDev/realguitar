package br.com.rodrigokolb.realguitar.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.ChordPreset
import java.io.File

/**
 * Directly reads assets/db/chords_normal.db (2,618 chords, 22 presets) when bundled,
 * gracefully falling back to built-in starter chords if assets have not been copied yet.
 */
class ChordDatabaseHelper(private val context: Context) {
    private val dbFile: File get() = File(context.filesDir, "chords_normal.db")

    private fun ensureCopied(): Boolean {
        if (dbFile.exists()) return true
        return runCatching {
            context.assets.open("db/chords_normal.db").use { input ->
                dbFile.outputStream().use { output -> input.copyTo(output) }
            }
            true
        }.getOrDefault(false)
    }

    fun loadAllChords(): List<Chord> {
        if (!ensureCopied()) return starterChords
        return runCatching {
            SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                val list = mutableListOf<Chord>()
                db.rawQuery("SELECT id, full_name, key_name, mod_name, alternative_name, fret_s6, fret_s5, fret_s4, fret_s3, fret_s2, fret_s1, finger_s6, finger_s5, finger_s4, finger_s3, finger_s2, finger_s1, bass, type FROM chords", null).use { c ->
                    while (c.moveToNext()) {
                        fun parseFret(idx: Int): Int? = c.getString(idx)?.takeIf { it != "*" }?.toIntOrNull()
                        list.add(
                            Chord(
                                id = c.getInt(0),
                                fullName = c.getString(1).orEmpty(),
                                keyName = c.getString(2).orEmpty(),
                                modName = c.getString(3),
                                alternativeName = c.getString(4),
                                frets = listOf(parseFret(5), parseFret(6), parseFret(7), parseFret(8), parseFret(9), parseFret(10)),
                                fingers = listOf(parseFret(11), parseFret(12), parseFret(13), parseFret(14), parseFret(15), parseFret(16)),
                                bassString = c.getInt(17),
                                voicingType = c.getInt(18)
                            )
                        )
                    }
                }
                if (list.isEmpty()) starterChords else list
            }
        }.getOrDefault(starterChords)
    }

    fun loadPresets(): List<ChordPreset> {
        if (!ensureCopied()) return starterPresets
        return runCatching {
            SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                val list = mutableListOf<ChordPreset>()
                db.rawQuery("SELECT id, name, chord1, chord2, chord3, chord4, chord5, chord6, chord7, chord8 FROM presets", null).use { c ->
                    while (c.moveToNext()) {
                        val ids = (2..9).map { c.getInt(it) }.filter { it >= 0 }
                        list.add(ChordPreset(c.getInt(0), c.getString(1).orEmpty(), ids))
                    }
                }
                if (list.isEmpty()) starterPresets else list
            }
        }.getOrDefault(starterPresets)
    }

    companion object {
        val starterChords = listOf(
            Chord(0, "C", "C", null, "Cmaj", listOf(null, 3, 2, 0, 1, 0), listOf(null, 3, 2, null, 1, null), 5),
            Chord(1, "G", "G", null, "Gmaj", listOf(3, 2, 0, 0, 0, 3), listOf(2, 1, null, null, null, 3), 6),
            Chord(2, "Am", "A", "m", "Amin", listOf(null, 0, 2, 2, 1, 0), listOf(null, null, 2, 3, 1, null), 5),
            Chord(3, "F", "F", null, "Fmaj", listOf(1, 3, 3, 2, 1, 1), listOf(1, 3, 4, 2, 1, 1), 6),
            Chord(4, "D", "D", null, "Dmaj", listOf(null, null, 0, 2, 3, 2), listOf(null, null, null, 1, 3, 2), 4),
            Chord(5, "Em", "E", "m", "Emin", listOf(0, 2, 2, 0, 0, 0), listOf(null, 2, 3, null, null, null), 6),
            Chord(6, "Dm", "D", "m", "Dmin", listOf(null, null, 0, 2, 3, 1), listOf(null, null, null, 2, 3, 1), 4),
            Chord(7, "E", "E", null, "Emaj", listOf(0, 2, 2, 1, 0, 0), listOf(null, 2, 3, 1, null, null), 6),
        )
        val starterPresets = listOf(
            ChordPreset(1, "Demons", listOf(0, 1, 2, 3)),
            ChordPreset(2, "I Will Survive", listOf(2, 6, 1, 0)),
            ChordPreset(3, "Acoustic Ballad", listOf(1, 5, 0, 4)),
        )
    }
}
