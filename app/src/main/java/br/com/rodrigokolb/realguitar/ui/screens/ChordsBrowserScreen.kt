package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.Chord
import br.com.rodrigokolb.realguitar.data.model.ChordPreset
import br.com.rodrigokolb.realguitar.ui.components.ChordDiagramCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordsBrowserScreen(
    chords: List<Chord>,
    presets: List<ChordPreset>,
    onSelectChord: (Chord) -> Unit,
    onApplyPreset: (ChordPreset) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(chords, query) {
        if (query.isBlank()) chords.take(120)
        else chords.filter { it.fullName.contains(query, ignoreCase = true) }.take(120)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chords & Presets (${chords.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(12.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { preset ->
                    AssistChip(onClick = { onApplyPreset(preset); onBack() }, label = { Text(preset.name) })
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search chord (e.g. C, Am7, F#)") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                singleLine = true
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 136.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { chord ->
                    Card(modifier = Modifier.clickable { onSelectChord(chord) }) {
                        ChordDiagramCanvas(chord = chord)
                    }
                }
            }
        }
    }
}
