package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.rodrigokolb.realguitar.data.model.MetronomeState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetronomeScreen(
    state: MetronomeState,
    onBpmChange: (Int) -> Unit,
    onBeatsChange: (Int) -> Unit,
    onToggle: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Metronome") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("${state.bpm} BPM • Beat ${state.currentBeat + 1}/${state.beatsPerBar}", style = MaterialTheme.typography.headlineMedium)
            Slider(value = state.bpm.toFloat(), onValueChange = { onBpmChange(it.toInt()) }, valueRange = 40f..240f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 6, 8).forEach { b ->
                    FilterChip(selected = state.beatsPerBar == b, onClick = { onBeatsChange(b) }, label = { Text("$b/4") })
                }
            }
            Button(onClick = onToggle, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.isRunning) "Stop Metronome" else "Start Metronome")
            }
        }
    }
}
