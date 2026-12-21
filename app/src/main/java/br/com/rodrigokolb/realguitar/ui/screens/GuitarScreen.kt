package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.rodrigokolb.realguitar.data.model.PlayMode
import br.com.rodrigokolb.realguitar.ui.components.FretboardCanvas
import br.com.rodrigokolb.realguitar.ui.components.WaveformVisualizer
import br.com.rodrigokolb.realguitar.ui.components.rememberAssetBitmap
import kotlin.math.roundToInt

@Composable
fun GuitarScreen(
    state: GuitarUiState,
    viewModel: GuitarViewModel,
    onNavigate: (String) -> Unit
) {
    var scrollRatio by remember { mutableFloatStateOf(if (state.playMode == PlayMode.SOLO) 0.72f else 0f) }
    var menuExpanded by remember { mutableStateOf(false) }

    val topBg = rememberAssetBitmap("gfx/background_solo_top.png")
    val seekBg = rememberAssetBitmap("gfx/seekbackground.png")
    val seekPick = rememberAssetBitmap("gfx/seekindicator.png")
    val btGuitar = rememberAssetBitmap("gfx/bt_setup_guitar.png")
    val btScale = rememberAssetBitmap(if (state.selectedScale.id != "OFF") "gfx/scale_select.png" else "gfx/scale_normal.png")
    val btPlay = rememberAssetBitmap(if (state.isAutoplayRunning) "gfx/bt_stop.png" else "gfx/bt_play.png")
    val btRec = rememberAssetBitmap("gfx/bt_record.png")
    val btStopAll = rememberAssetBitmap("gfx/bt_stop_all.png")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060606))
    ) {
        // 1. Compact black icon bar (5 controls matching original app)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(Color(0xFF050507))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFFD0D4DC), modifier = Modifier.size(28.dp))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Mode: Chords") }, onClick = { viewModel.selectMode(PlayMode.CHORDS_NORMAL); scrollRatio = 0f; menuExpanded = false })
                    DropdownMenuItem(text = { Text("Mode: Easy Chords") }, onClick = { viewModel.selectMode(PlayMode.CHORDS_EASY); scrollRatio = 0f; menuExpanded = false })
                    DropdownMenuItem(text = { Text("Mode: Solo") }, onClick = { viewModel.selectMode(PlayMode.SOLO); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Chord Library") }, onClick = { onNavigate("chords"); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Autoplay Patterns") }, onClick = { onNavigate("autoplay"); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Metronome") }, onClick = { onNavigate("metronome"); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Sequencer") }, onClick = { onNavigate("sequencer"); menuExpanded = false })
                    DropdownMenuItem(text = { Text("MIDI Input") }, onClick = { onNavigate("midi"); menuExpanded = false })
                    DropdownMenuItem(text = { Text("Preferences") }, onClick = { onNavigate("settings"); menuExpanded = false })
                }
            }

            Box(modifier = Modifier.size(38.dp).clickable { onNavigate("kits") }, contentAlignment = Alignment.Center) {
                if (btGuitar != null) Image(btGuitar, "Kits", modifier = Modifier.size(30.dp))
            }
            Box(modifier = Modifier.size(38.dp).clickable {
                onNavigate(if (state.playMode == PlayMode.SOLO) "scales" else "chords")
            }, contentAlignment = Alignment.Center) {
                if (btScale != null) Image(btScale, "Scales", modifier = Modifier.size(28.dp))
            }
            Box(modifier = Modifier.size(38.dp).clickable { viewModel.toggleAutoplay() }, contentAlignment = Alignment.Center) {
                if (btPlay != null) Image(btPlay, "Play", modifier = Modifier.size(28.dp))
            }
            Box(modifier = Modifier.size(38.dp).clickable { viewModel.toggleRecording() }, contentAlignment = Alignment.Center) {
                if (btRec != null) Image(btRec, "Record", modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.weight(1f))
            if (state.isRecording) {
                WaveformVisualizer(levels = state.waveformLevels, modifier = Modifier.width(120.dp).height(26.dp))
            }
        }

        // 2. Stage strip: real background_solo_top.png + bt_stop_all.png + seekbackground.png/seekindicator.png + pedal button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .background(Color(0xFF1A1410))
        ) {
            if (topBg != null) {
                Image(bitmap = topBg, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(width = 60.dp, height = 38.dp).clickable { viewModel.bendString(0, 0f) },
                    contentAlignment = Alignment.Center
                ) {
                    if (btStopAll != null) Image(btStopAll, "Mute / Stop All", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                }

                if (state.playMode == PlayMode.SOLO) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offset -> scrollRatio = (offset.x / size.width).coerceIn(0f, 1f) }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    scrollRatio = (change.position.x / size.width).coerceIn(0f, 1f)
                                }
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val barW = constraints.maxWidth.toFloat()
                        val pickW = 44f
                        val pickX = (scrollRatio.coerceIn(0f, 1f) * (barW - pickW)).roundToInt()

                        if (seekBg != null) {
                            Image(seekBg, "Fret bar", contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxWidth().height(34.dp))
                        }
                        if (seekPick != null) {
                            Image(seekPick, "Fret pick", modifier = Modifier.offset { IntOffset(pickX, 0) }.size(width = 40.dp, height = 44.dp))
                        }
                    }
                } else {
                    LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        items(state.chordSlots) { chord ->
                            val selected = chord.id == state.activeChord?.id
                            Button(
                                onClick = { viewModel.selectChord(chord) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (selected) MaterialTheme.colorScheme.primary else Color(0xCC23262E))
                            ) { Text(chord.fullName) }
                        }
                    }
                }

                val anyPedalOn = state.pedals.any { it.enabled }
                Box(
                    modifier = Modifier
                        .size(width = 62.dp, height = 34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (anyPedalOn) Color(0xFFE53935) else Color(0xFF9E1C1C))
                        .clickable { onNavigate("pedals") },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (anyPedalOn) "FX ON" else "PEDAL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 3. Stitched original kit{N}/ fretboard sprites + string_1..6.png
        FretboardCanvas(
            playMode = state.playMode,
            selectedKit = state.selectedKit,
            activeChord = state.activeChord,
            scale = state.selectedScale,
            scaleRootMidiOffset = state.scaleRootIndex,
            preferences = state.preferences,
            scrollRatio = scrollRatio,
            onPluckString = viewModel::pluckString,
            onBendString = viewModel::bendString,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
    }
}
