package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.PlayMode
import br.com.rodrigokolb.realguitar.ui.components.FretboardCanvas
import br.com.rodrigokolb.realguitar.ui.components.WaveformVisualizer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuitarScreen(
    state: GuitarUiState,
    viewModel: GuitarViewModel,
    onNavigate: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real Guitar • ${state.selectedKit.name}") },
                actions = {
                    IconButton(onClick = viewModel::toggleAutoplay) {
                        Icon(if (state.isAutoplayRunning) Icons.Default.Stop else Icons.Default.PlayArrow, "Autoplay")
                    }
                    IconButton(onClick = viewModel::toggleRecording) {
                        Icon(Icons.Default.FiberManualRecord, "Record", tint = if (state.isRecording) Color.Red else MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = { onNavigate("chords") }) { Icon(Icons.Default.LibraryMusic, "Chords") }
                    IconButton(onClick = { onNavigate("scales") }) { Icon(Icons.Default.MusicNote, "Scales") }
                    IconButton(onClick = { onNavigate("autoplay") }) { Icon(Icons.Default.PlayArrow, "Patterns") }
                    IconButton(onClick = { onNavigate("metronome") }) { Icon(Icons.Default.Speed, "Metronome") }
                    IconButton(onClick = { onNavigate("sequencer") }) { Icon(Icons.Default.GridView, "Sequencer") }
                    IconButton(onClick = { onNavigate("pedals") }) { Icon(Icons.Default.Tune, "Pedalboard") }
                    IconButton(onClick = { onNavigate("kits") }) { Icon(Icons.Default.GraphicEq, "Kits") }
                    IconButton(onClick = { onNavigate("midi") }) { Icon(Icons.Default.Piano, "MIDI") }
                    IconButton(onClick = { onNavigate("settings") }) { Icon(Icons.Default.Settings, "Settings") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayMode.entries.forEach { mode ->
                    FilterChip(selected = state.playMode == mode, onClick = { viewModel.selectMode(mode) }, label = { Text(mode.label) })
                }
            }

            if (state.isRecording) {
                WaveformVisualizer(levels = state.waveformLevels, modifier = Modifier.padding(horizontal = 12.dp))
            }

            if (state.playMode != PlayMode.SOLO) {
                LazyRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.chordSlots) { chord ->
                        val selected = chord.id == state.activeChord?.id
                        Button(
                            onClick = { viewModel.selectChord(chord) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            )
                        ) { Text(chord.fullName) }
                    }
                }
            }

            FretboardCanvas(
                playMode = state.playMode,
                selectedKit = state.selectedKit,
                activeChord = state.activeChord,
                scale = state.selectedScale,
                scaleRootMidiOffset = state.scaleRootIndex,
                preferences = state.preferences,
                onPluckString = viewModel::pluckString,
                onBendString = viewModel::bendString,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
