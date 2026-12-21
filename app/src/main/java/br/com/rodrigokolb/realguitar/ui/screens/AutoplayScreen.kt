package br.com.rodrigokolb.realguitar.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import br.com.rodrigokolb.realguitar.data.model.PickingPattern

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoplayScreen(
    patterns: List<PickingPattern>,
    activePattern: PickingPattern?,
    bpm: Int,
    isRunning: Boolean,
    onSelectPattern: (PickingPattern) -> Unit,
    onBpmChange: (Int) -> Unit,
    onToggleRun: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Autoplay Picking Patterns") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tempo: $bpm BPM", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onToggleRun) {
                    Icon(if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                    Text(if (isRunning) "Stop" else "Play")
                }
            }
            Slider(value = bpm.toFloat(), onValueChange = { onBpmChange(it.toInt()) }, valueRange = 50f..220f)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                items(patterns, key = { it.id }) { p ->
                    val selected = p.id == activePattern?.id
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onSelectPattern(p) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text("${p.notes.size} notes", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
