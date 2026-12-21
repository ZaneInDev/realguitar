package br.com.rodrigokolb.realguitar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import br.com.rodrigokolb.realguitar.data.model.AppPreferences
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.GuitarKit
import br.com.rodrigokolb.realguitar.data.model.PlayMode
import br.com.rodrigokolb.realguitar.data.model.ScaleDefinition
import br.com.rodrigokolb.realguitar.ui.theme.BrassGold
import br.com.rodrigokolb.realguitar.ui.theme.RosewoodDark
import br.com.rodrigokolb.realguitar.ui.theme.ScaleHighlight
import br.com.rodrigokolb.realguitar.ui.theme.SpruceAmber
import kotlin.math.roundToInt

private val STRING_DOT_ASSETS = listOf(
    "gfx/e_big_dot.png",
    "gfx/a_dot.png",
    "gfx/d_dot.png",
    "gfx/g_dot.png",
    "gfx/b_dot.png",
    "gfx/e_small_dot.png",
)

@Composable
fun FretboardCanvas(
    playMode: PlayMode,
    selectedKit: GuitarKit,
    activeChord: Chord?,
    scale: ScaleDefinition,
    scaleRootMidiOffset: Int,
    preferences: AppPreferences,
    onPluckString: (stringIndex: Int, fret: Int) -> Unit,
    onBendString: (stringIndex: Int, semitones: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSoloMode = playMode == PlayMode.SOLO
    val fretCount = preferences.scaleLength.coerceIn(5, 22)
    var activeString by remember { mutableIntStateOf(-1) }

    // Real original textures from resources/assets/gfx/
    val bgAsset = when (playMode) {
        PlayMode.SOLO -> "gfx/background_solo_bottom.png"
        PlayMode.CHORDS_EASY -> "gfx/chords_easy.png"
        PlayMode.CHORDS_NORMAL -> "gfx/chords_normal.png"
    }
    val stringAsset = when (selectedKit.id) {
        1 -> "gfx/string_nylon.png"
        2 -> "gfx/string_steel.png"
        else -> "gfx/string_bronze.png"
    }

    val backgroundBitmap = rememberAssetBitmap(bgAsset)
    val stringBitmap = rememberAssetBitmap(stringAsset)
    val dotBitmaps = STRING_DOT_ASSETS.map { rememberAssetBitmap(it) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1F140E), RosewoodDark, Color(0xFF180F0A))))
            .pointerInput(activeChord, isSoloMode, preferences.reverseStrings, fretCount) {
                detectTapGestures { offset ->
                    val rawIdx = (offset.y / (size.height / 6f)).toInt().coerceIn(0, 5)
                    val sIdx = if (preferences.reverseStrings) 5 - rawIdx else rawIdx
                    val fret = if (isSoloMode) {
                        ((offset.x / size.width) * fretCount).toInt().coerceIn(0, fretCount)
                    } else {
                        activeChord?.frets?.getOrNull(sIdx) ?: 0
                    }
                    activeString = sIdx
                    onPluckString(sIdx, fret)
                }
            }
            .pointerInput(preferences.bendEnabled) {
                if (preferences.bendEnabled) {
                    detectDragGestures(
                        onDragEnd = { if (activeString >= 0) onBendString(activeString, 0f) },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (activeString >= 0) {
                                val semitones = (-dragAmount.y / 80f).coerceIn(-1.5f, 1.5f)
                                onBendString(activeString, semitones)
                            }
                        }
                    )
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val fretWidth = w / fretCount
        val stringSpacing = h / 6f

        // 1. Original fretboard / chord-mode background texture
        if (backgroundBitmap != null) {
            drawImage(
                image = backgroundBitmap,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(w.roundToInt(), h.roundToInt())
            )
        } else {
            val inlays = setOf(3, 5, 7, 9, 12, 15, 17, 19, 21)
            for (f in 1..fretCount) {
                val x = f * fretWidth
                drawLine(Color(0xFF9EA4B0), Offset(x, 0f), Offset(x, h), strokeWidth = 4f)
                if (f in inlays) {
                    val dotX = x - fretWidth * 0.5f
                    if (f == 12) {
                        drawCircle(Color(0x55FFFFFF), 9f, Offset(dotX, h * 0.3f))
                        drawCircle(Color(0x55FFFFFF), 9f, Offset(dotX, h * 0.7f))
                    } else {
                        drawCircle(Color(0x55FFFFFF), 9f, Offset(dotX, h * 0.5f))
                    }
                }
            }
        }

        // 2. Original string textures + per-string finger dots
        for (visualRow in 0 until 6) {
            val sIdx = if (preferences.reverseStrings) 5 - visualRow else visualRow
            val y = stringSpacing * (visualRow + 0.5f)
            val thickness = (4f + (5 - sIdx) * 1.4f).roundToInt().coerceAtLeast(3)

            if (stringBitmap != null) {
                drawImage(
                    image = stringBitmap,
                    dstOffset = IntOffset(0, (y - thickness / 2f).roundToInt()),
                    dstSize = IntSize(w.roundToInt(), thickness)
                )
            } else {
                drawLine(
                    color = if (sIdx == activeString) BrassGold else Color(0xFFD7C8A9),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = thickness.toFloat()
                )
            }

            if (isSoloMode && scale.intervals.isNotEmpty()) {
                val openMidi = preferences.tuning.midiNotes[sIdx]
                val dotBmp = dotBitmaps.getOrNull(sIdx)
                for (f in 1..fretCount) {
                    val pitchClass = (openMidi + f - scaleRootMidiOffset) % 12
                    if ((pitchClass + 12) % 12 in scale.intervals) {
                        val cx = (f - 0.5f) * fretWidth
                        if (dotBmp != null) {
                            val dSize = (stringSpacing * 0.48f).roundToInt()
                            drawImage(
                                image = dotBmp,
                                dstOffset = IntOffset((cx - dSize / 2f).roundToInt(), (y - dSize / 2f).roundToInt()),
                                dstSize = IntSize(dSize, dSize)
                            )
                        } else {
                            drawCircle(ScaleHighlight.copy(alpha = 0.72f), stringSpacing * 0.18f, Offset(cx, y))
                        }
                    }
                }
            } else if (!isSoloMode) {
                val fret = activeChord?.frets?.getOrNull(sIdx)
                if (fret != null && fret > 0 && fret <= fretCount) {
                    val cx = (fret - 0.5f) * fretWidth
                    val dotBmp = dotBitmaps.getOrNull(sIdx)
                    if (dotBmp != null) {
                        val dSize = (stringSpacing * 0.56f).roundToInt()
                        drawImage(
                            image = dotBmp,
                            dstOffset = IntOffset((cx - dSize / 2f).roundToInt(), (y - dSize / 2f).roundToInt()),
                            dstSize = IntSize(dSize, dSize)
                        )
                    } else {
                        drawCircle(SpruceAmber, stringSpacing * 0.27f, Offset(cx, y))
                    }
                }
            }
        }
    }
}
