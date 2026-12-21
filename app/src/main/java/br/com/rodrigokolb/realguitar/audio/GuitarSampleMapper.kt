package br.com.rodrigokolb.realguitar.audio

import kotlin.math.abs
import kotlin.math.pow

object GuitarSampleMapper {
    data class SampleAnchor(val fileName: String, val midiNote: Int)
    data class SampleTarget(val assetPath: String, val playbackRate: Float, val midiNote: Int)

    // 15 minor-third multisample anchors in resources/assets/kit{0,1,2}/
    val ANCHORS = listOf(
        SampleAnchor("f_1.mp3", 29), SampleAnchor("g_sharp_1.mp3", 32), SampleAnchor("b_1.mp3", 35),
        SampleAnchor("d_2.mp3", 38), SampleAnchor("f_2.mp3", 41), SampleAnchor("g_sharp_2.mp3", 44),
        SampleAnchor("b_2.mp3", 47), SampleAnchor("d_3.mp3", 50), SampleAnchor("f_3.mp3", 53),
        SampleAnchor("g_sharp_3.mp3", 56), SampleAnchor("b_3.mp3", 59), SampleAnchor("d_4.mp3", 62),
        SampleAnchor("f_4.mp3", 65), SampleAnchor("g_sharp_4.mp3", 68), SampleAnchor("b_4.mp3", 71),
    )

    fun resolveMidi(kitFolder: String, midiNote: Int): SampleTarget {
        val nearest = ANCHORS.minBy { abs(it.midiNote - midiNote) }
        val rate = 2.0.pow((midiNote - nearest.midiNote) / 12.0).toFloat()
        return SampleTarget("$kitFolder/${nearest.fileName}", rate, midiNote)
    }

    fun resolve(kitFolder: String, tuningMidi: IntArray, stringIndex: Int, fret: Int): SampleTarget {
        val clamped = stringIndex.coerceIn(0, tuningMidi.lastIndex)
        return resolveMidi(kitFolder, tuningMidi[clamped] + fret.coerceAtLeast(0))
    }
}
