package br.com.rodrigokolb.realguitar.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import br.com.rodrigokolb.realguitar.data.model.AppPreferences
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.GuitarKit
import br.com.rodrigokolb.realguitar.data.model.PlayMode
import br.com.rodrigokolb.realguitar.data.model.ScaleDefinition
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
    scrollRatio: Float,
    onPluckString: (stringIndex: Int, fret: Int) -> Unit,
    onBendString: (stringIndex: Int, semitones: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSoloMode = playMode == PlayMode.SOLO
    val kitDir = selectedKit.assetFolder
    var activeString by remember { mutableIntStateOf(-1) }

    // Real original textures verified from MainActivity.java & resources/assets/kit{0,1,2}/
    val guitarBody = rememberAssetBitmap("$kitDir/guitar.jpg")
    val zeroFret = rememberAssetBitmap("$kitDir/zerofretnew.png") ?: rememberAssetBitmap("$kitDir/zerofret.png")
    val scalePt1 = rememberAssetBitmap("$kitDir/scalept1.png")
    val scalePt2 = rememberAssetBitmap("$kitDir/scalept2.png")
    val stringBitmaps = (1..6).map { idx -> rememberAssetBitmap("$kitDir/string_$idx.png") }
    val dotBitmaps = STRING_DOT_ASSETS.map { rememberAssetBitmap(it) }

    val totalFrets = preferences.scaleLength.coerceIn(12, 22)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(activeChord, isSoloMode, preferences.reverseStrings, scrollRatio, totalFrets) {
                detectTapGestures { offset ->
                    val rawRow = (offset.y / (size.height / 6f)).toInt().coerceIn(0, 5)
                    val sIdx = if (preferences.reverseStrings) 5 - rawRow else rawRow
                    val fret = if (isSoloMode) {
                        val virtualX = (scrollRatio.coerceIn(0f, 1f) * 0.55f + (offset.x / size.width) * 0.45f)
                        (virtualX * totalFrets).toInt().coerceIn(0, totalFrets)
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
        val w = size.width.roundToInt()
        val h = size.height.roundToInt()
        val stringSpacing = h / 6f

        if (!isSoloMode && guitarBody != null) {
            // Chords mode uses the real full guitar body texture (kit{N}/guitar.jpg)
            drawImage(
                image = guitarBody,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(w, h)
            )
        } else if (zeroFret != null && scalePt1 != null && scalePt2 != null) {
            // Solo mode stitches the exact original neck sprites scaled proportionally to height:
            // zerofretnew.png (141x512) + scalept1.png (601x512) + scalept2.png (1521x512)
            val scaleFactor = h / 512f
            val w0 = (zeroFret.width * scaleFactor).roundToInt()
            val w1 = (scalePt1.width * scaleFactor).roundToInt()
            val w2 = (scalePt2.width * scaleFactor).roundToInt()
            val totalNeckW = w0 + w1 + w2
            val maxOffset = (totalNeckW - w).coerceAtLeast(0)
            val scrollX = -(scrollRatio.coerceIn(0f, 1f) * maxOffset).roundToInt()

            drawImage(zeroFret, dstOffset = IntOffset(scrollX, 0), dstSize = IntSize(w0, h))
            drawImage(scalePt1, dstOffset = IntOffset(scrollX + w0, 0), dstSize = IntSize(w1, h))
            drawImage(scalePt2, dstOffset = IntOffset(scrollX + w0 + w1, 0), dstSize = IntSize(w2, h))
        } else {
            drawRect(color = Color(0xFF351A0F))
        }

        // Draw the 6 real individual string sprites (string_1.png high-e at top .. string_6.png low-E at bottom)
        for (visualRow in 0 until 6) {
            val stringNumber = if (preferences.reverseStrings) (6 - visualRow) else (visualRow + 1)
            val bmp = stringBitmaps.getOrNull(stringNumber - 1)
            val y = stringSpacing * (visualRow + 0.5f)
            val strH = (12f + (stringNumber - 1) * 2.5f).roundToInt()

            if (bmp != null) {
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(0, (y - strH / 2f).roundToInt()),
                    dstSize = IntSize(w, strH)
                )
            } else {
                drawLine(
                    color = if (visualRow == activeString) Color(0xFFFFD54F) else Color(0xFFD9C382),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strH.toFloat() * 0.5f
                )
            }

            // Active scale dot sprites in Solo mode
            if (isSoloMode && scale.intervals.isNotEmpty() && zeroFret != null && scalePt1 != null && scalePt2 != null) {
                val scaleFactor = h / 512f
                val w0 = zeroFret.width * scaleFactor
                val neckBodyW = (scalePt1.width + scalePt2.width) * scaleFactor
                val totalNeckW = w0 + neckBodyW
                val maxOffset = (totalNeckW - size.width).coerceAtLeast(0f)
                val scrollX = -(scrollRatio.coerceIn(0f, 1f) * maxOffset)
                val fretW = neckBodyW / totalFrets.toFloat()

                val sIdx = (6 - stringNumber).coerceIn(0, 5)
                val openMidi = preferences.tuning.midiNotes[sIdx]
                val dotBmp = dotBitmaps.getOrNull(sIdx)
                for (f in 1..totalFrets) {
                    val pc = ((openMidi + f - scaleRootMidiOffset) % 12 + 12) % 12
                    if (pc in scale.intervals) {
                        val cx = scrollX + w0 + (f - 0.5f) * fretW
                        if (cx in -40f..(size.width + 40f)) {
                            val dSize = (stringSpacing * 0.52f).roundToInt()
                            if (dotBmp != null) {
                                drawImage(
                                    image = dotBmp,
                                    dstOffset = IntOffset((cx - dSize / 2f).roundToInt(), (y - dSize / 2f).roundToInt()),
                                    dstSize = IntSize(dSize, dSize)
                                )
                            } else {
                                drawCircle(Color(0xFF4FC3F7), dSize / 2.2f, Offset(cx, y))
                            }
                        }
                    }
                }
            }
        }
    }
}
