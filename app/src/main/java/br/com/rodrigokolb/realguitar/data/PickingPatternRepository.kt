package br.com.rodrigokolb.realguitar.data

import android.content.Context
import br.com.rodrigokolb.realguitar.data.model.PickingNote
import br.com.rodrigokolb.realguitar.data.model.PickingPattern
import org.json.JSONArray

class PickingPatternRepository {
    fun loadFromAssets(context: Context): List<PickingPattern> {
        return runCatching {
            val raw = context.assets.open("picks/piking.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val notes = o.getJSONArray("notes")
                PickingPattern(
                    id = o.getInt("id"),
                    name = o.getString("name"),
                    notes = List(notes.length()) { j ->
                        val n = notes.getJSONObject(j)
                        PickingNote(n.getInt("time"), n.getInt("string"))
                    }
                )
            }
        }.getOrDefault(defaultPatterns())
    }

    private fun defaultPatterns() = listOf(
        PickingPattern(1, "Acoustic 1", listOf(PickingNote(0, 6), PickingNote(250, 3), PickingNote(500, 2), PickingNote(750, 3), PickingNote(1000, 1), PickingNote(1250, 3))),
        PickingPattern(2, "Full Strum", listOf(PickingNote(0, 0), PickingNote(500, 0), PickingNote(1000, 0), PickingNote(1500, 0)))
    )
}
